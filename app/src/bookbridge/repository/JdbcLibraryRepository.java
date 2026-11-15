package bookbridge.repository;

import bookbridge.exception.LibraryException;
import bookbridge.exception.StorageException;
import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.LoanStatus;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores the library in MariaDB through JDBC. It implements the same LibraryRepository contract
 * as the in-memory version, so the service rules and the screens do not change.
 *
 * Safety rules used in every method:
 *  - every value goes in through a PreparedStatement "?" (never joined into the SQL text);
 *  - every Connection, Statement and ResultSet is closed by try-with-resources;
 *  - every INSERT/UPDATE checks that exactly one row was affected;
 *  - objects are rebuilt through the normal model constructors, so stored data is validated again.
 *
 * Without a transaction each call opens its own short connection, so the program recovers by itself
 * after MySQL was stopped and started again. Inside inTransaction(...) all calls on the same thread
 * share one connection, and everything is committed or rolled back together.
 */
public final class JdbcLibraryRepository implements LibraryRepository {

    private static final String LOAN_SELECT =
            "SELECT l.loan_id, l.member_id, l.isbn, l.requested_days, l.status, l.issue_date, l.return_date, "
            + "m.full_name, m.member_type, b.title, b.total_copies, b.available_copies "
            + "FROM loans l JOIN members m ON m.member_id = l.member_id JOIN books b ON b.isbn = l.isbn ";

    private static final String RESERVATION_SELECT =
            "SELECT r.reservation_id, r.member_id, r.isbn, r.status, "
            + "m.full_name, m.member_type, b.title, b.total_copies, b.available_copies "
            + "FROM reservations r JOIN members m ON m.member_id = r.member_id JOIN books b ON b.isbn = r.isbn ";

    /** One piece of JDBC work that returns a value. */
    @FunctionalInterface
    private interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private final DbConfig config;
    private final ThreadLocal<Connection> transaction = new ThreadLocal<>();

    public JdbcLibraryRepository(DbConfig config) {
        if (config == null) throw new IllegalArgumentException("Database settings are required.");
        this.config = config;
    }

    /**
     * Opens one connection and reads the tables once, so a wrong password, a stopped MySQL or a missing
     * schema is found at start-up. Throws a StorageException that says what to fix.
     */
    public void checkConnection() {
        for (String table : new String[] {"members", "books", "loans", "reservations"}) {
            withConnection(c -> {
                // The table name comes from this fixed list, never from user input.
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    return null;
                }
            });
        }
    }

    // ------------------------------------------------------------------ transactions

    @Override
    public <T> T inTransaction(Work<T> work) throws LibraryException {
        if (transaction.get() != null) {
            return work.run();              // already inside a transaction: join it
        }
        Connection connection;
        try {
            connection = config.open();
            connection.setAutoCommit(false);
        } catch (SQLException problem) {
            throw config.problem(problem);
        }
        transaction.set(connection);
        boolean committed = false;
        try {
            T result = work.run();
            connection.commit();
            committed = true;
            return result;
        } catch (SQLException problem) {    // only commit() can throw this here
            throw config.problem(problem);
        } finally {
            transaction.remove();
            if (!committed) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                    // the connection is probably gone; the server rolls back by itself
                }
            }
            try {
                connection.close();
            } catch (SQLException ignored) {
                // nothing more to do
            }
        }
    }

    private <T> T withConnection(SqlWork<T> work) {
        Connection shared = transaction.get();
        try {
            if (shared != null) {
                return work.run(shared);    // the transaction owns (and later closes) this connection
            }
            try (Connection connection = config.open()) {
                return work.run(connection);
            }
        } catch (SQLException problem) {
            throw config.problem(problem);
        }
    }

    private boolean insideTransaction() {
        return transaction.get() != null;
    }

    // ------------------------------------------------------------------ members

    @Override
    public void saveMember(Member member) {
        withConnection(c -> {
            try (PreparedStatement update = c.prepareStatement(
                    "UPDATE members SET full_name = ?, member_type = ? WHERE member_id = ?")) {
                update.setString(1, member.getMemberName());
                update.setString(2, member.getMembershipType());
                update.setString(3, member.getMemberId());
                if (update.executeUpdate() == 1) return null;
            }
            try (PreparedStatement insert = c.prepareStatement(
                    "INSERT INTO members (member_id, full_name, member_type) VALUES (?, ?, ?)")) {
                insert.setString(1, member.getMemberId());
                insert.setString(2, member.getMemberName());
                insert.setString(3, member.getMembershipType());
                requireOneRow(insert.executeUpdate(), "save member " + member.getMemberId());
            }
            return null;
        });
    }

    @Override
    public Optional<Member> findMember(String memberId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT member_id, full_name, member_type FROM members WHERE member_id = ?")) {
                ps.setString(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(member(rs, "member_id", "full_name", "member_type"))
                            : Optional.<Member>empty();
                }
            }
        });
    }

    @Override
    public List<Member> findAllMembers() {
        return withConnection(c -> {
            List<Member> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT member_id, full_name, member_type FROM members ORDER BY member_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(member(rs, "member_id", "full_name", "member_type"));
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ books

    @Override
    public void saveBook(Book book) {
        withConnection(c -> {
            try (PreparedStatement update = c.prepareStatement(
                    "UPDATE books SET title = ?, total_copies = ?, available_copies = ? WHERE isbn = ?")) {
                update.setString(1, book.getTitle());
                update.setInt(2, book.getTotalCopies());
                update.setInt(3, book.getAvailableCopies());
                update.setString(4, book.getIsbn());
                if (update.executeUpdate() == 1) return null;
            }
            try (PreparedStatement insert = c.prepareStatement(
                    "INSERT INTO books (isbn, title, total_copies, available_copies) VALUES (?, ?, ?, ?)")) {
                insert.setString(1, book.getIsbn());
                insert.setString(2, book.getTitle());
                insert.setInt(3, book.getTotalCopies());
                insert.setInt(4, book.getAvailableCopies());
                requireOneRow(insert.executeUpdate(), "save book " + book.getIsbn());
            }
            return null;
        });
    }

    @Override
    public Optional<Book> findBook(String isbn) {
        // Inside a transaction the row is locked, so nobody else can take the same copy meanwhile.
        String sql = "SELECT isbn, title, total_copies, available_copies FROM books WHERE isbn = ?"
                + (insideTransaction() ? " FOR UPDATE" : "");
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, isbn);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(book(rs, "isbn", "title", "total_copies", "available_copies"))
                            : Optional.<Book>empty();
                }
            }
        });
    }

    @Override
    public List<Book> findAllBooks() {
        return withConnection(c -> {
            List<Book> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT isbn, title, total_copies, available_copies FROM books ORDER BY isbn");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(book(rs, "isbn", "title", "total_copies", "available_copies"));
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ loans

    @Override
    public Loan saveLoan(Loan loan) {
        return withConnection(c -> {
            if (loan.getLoanId() == 0) {
                try (PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO loans (member_id, isbn, requested_days, status, issue_date, due_date, "
                                + "return_date, late_days, fee_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    bindLoan(insert, loan);
                    requireOneRow(insert.executeUpdate(), "insert loan");
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("The database did not return the new loan ID.");
                        loan.assignId(keys.getLong(1));
                    }
                }
            } else {
                try (PreparedStatement update = c.prepareStatement(
                        "UPDATE loans SET status = ?, return_date = ?, late_days = ?, fee_amount = ? "
                                + "WHERE loan_id = ?")) {
                    update.setString(1, loan.getStatus().name());
                    setDate(update, 2, loan.getReturnDate());
                    update.setInt(3, loan.getLateDays());
                    update.setBigDecimal(4, BigDecimal.valueOf(loan.getFee()));
                    update.setLong(5, loan.getLoanId());
                    requireOneRow(update.executeUpdate(), "update loan #" + loan.getLoanId());
                }
            }
            return loan;
        });
    }

    private static void bindLoan(PreparedStatement ps, Loan loan) throws SQLException {
        ps.setString(1, loan.getMember().getMemberId());
        ps.setString(2, loan.getBook().getIsbn());
        ps.setInt(3, loan.getRequestedDays());
        ps.setString(4, loan.getStatus().name());
        setDate(ps, 5, loan.getIssueDate());
        setDate(ps, 6, loan.getDueDate());
        setDate(ps, 7, loan.getReturnDate());
        ps.setInt(8, loan.getLateDays());
        ps.setBigDecimal(9, BigDecimal.valueOf(loan.getFee()));
    }

    @Override
    public Optional<Loan> findLoan(long loanId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(LOAN_SELECT + "WHERE l.loan_id = ?")) {
                ps.setLong(1, loanId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(loan(rs)) : Optional.<Loan>empty();
                }
            }
        });
    }

    @Override
    public List<Loan> findAllLoans() {
        return withConnection(c -> {
            List<Loan> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(LOAN_SELECT + "ORDER BY l.loan_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(loan(rs));
            }
            return list;
        });
    }

    @Override
    public List<Loan> findActiveLoansByMember(String memberId) {
        return withConnection(c -> {
            List<Loan> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    LOAN_SELECT + "WHERE l.status = 'ACTIVE' AND l.member_id = ? ORDER BY l.loan_id")) {
                ps.setString(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(loan(rs));
                }
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ reservations

    @Override
    public Reservation saveReservation(Reservation reservation) {
        return withConnection(c -> {
            if (reservation.getReservationId() == 0) {
                try (PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO reservations (member_id, isbn, status) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    insert.setString(1, reservation.getMember().getMemberId());
                    insert.setString(2, reservation.getBook().getIsbn());
                    insert.setString(3, reservation.getStatus().name());
                    requireOneRow(insert.executeUpdate(), "insert reservation");
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("The database did not return the new reservation ID.");
                        reservation.assignId(keys.getLong(1));
                    }
                }
            } else {
                try (PreparedStatement update = c.prepareStatement(
                        "UPDATE reservations SET status = ? WHERE reservation_id = ?")) {
                    update.setString(1, reservation.getStatus().name());
                    update.setLong(2, reservation.getReservationId());
                    requireOneRow(update.executeUpdate(), "update reservation #" + reservation.getReservationId());
                }
            }
            return reservation;
        });
    }

    @Override
    public Optional<Reservation> findReservation(long reservationId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(RESERVATION_SELECT + "WHERE r.reservation_id = ?")) {
                ps.setLong(1, reservationId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(reservation(rs)) : Optional.<Reservation>empty();
                }
            }
        });
    }

    @Override
    public List<Reservation> findAllReservations() {
        return withConnection(c -> {
            List<Reservation> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(RESERVATION_SELECT + "ORDER BY r.reservation_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(reservation(rs));
            }
            return list;
        });
    }

    @Override
    public List<Reservation> findWaitingReservations(String isbn) {
        return withConnection(c -> {
            List<Reservation> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    RESERVATION_SELECT + "WHERE r.status = 'WAITING' AND r.isbn = ? ORDER BY r.reservation_id")) {
                ps.setString(1, isbn);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(reservation(rs));
                }
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ row -> object

    private static Member member(ResultSet rs, String idColumn, String nameColumn, String typeColumn)
            throws SQLException {
        try {
            return Member.create(rs.getString(typeColumn), rs.getString(idColumn), rs.getString(nameColumn));
        } catch (LibraryException problem) {
            throw invalidRow("member", problem);
        }
    }

    private static Book book(ResultSet rs, String isbn, String title, String total, String available)
            throws SQLException {
        try {
            return new Book(rs.getString(isbn), rs.getString(title), rs.getInt(total), rs.getInt(available));
        } catch (LibraryException problem) {
            throw invalidRow("book", problem);
        }
    }

    /** Rebuilds a loan. A RETURNED loan is replayed through markReturned, which recomputes days and fee. */
    private static Loan loan(ResultSet rs) throws SQLException {
        try {
            Member member = member(rs, "member_id", "full_name", "member_type");
            Book book = book(rs, "isbn", "title", "total_copies", "available_copies");
            Loan loan = new Loan(member, book, rs.getInt("requested_days"),
                    rs.getDate("issue_date").toLocalDate());
            loan.assignId(rs.getLong("loan_id"));
            if (LoanStatus.valueOf(rs.getString("status")) == LoanStatus.RETURNED) {
                loan.markReturned(rs.getDate("return_date").toLocalDate());
            }
            return loan;
        } catch (LibraryException | IllegalArgumentException | NullPointerException problem) {
            throw invalidRow("loan", problem);
        }
    }

    private static Reservation reservation(ResultSet rs) throws SQLException {
        try {
            Member member = member(rs, "member_id", "full_name", "member_type");
            Book book = book(rs, "isbn", "title", "total_copies", "available_copies");
            Reservation reservation = new Reservation(member, book);
            reservation.assignId(rs.getLong("reservation_id"));
            ReservationStatus status = ReservationStatus.valueOf(rs.getString("status"));
            if (status == ReservationStatus.FULFILLED) reservation.fulfill();
            if (status == ReservationStatus.CANCELLED) reservation.cancel();
            return reservation;
        } catch (LibraryException | IllegalArgumentException problem) {
            throw invalidRow("reservation", problem);
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static void setDate(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(date));
        }
    }

    private static void requireOneRow(int rows, String action) throws SQLException {
        if (rows != 1) {
            throw new SQLException("Expected to change exactly 1 row when trying to " + action + " but changed " + rows + ".");
        }
    }

    private static SQLException invalidRow(String what, Exception cause) {
        return new SQLException("A stored " + what + " record is not valid: " + cause.getMessage(), cause);
    }
}
