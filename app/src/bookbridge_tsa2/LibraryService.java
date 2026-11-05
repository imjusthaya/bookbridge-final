package bookbridge_tsa2;

import java.util.Arrays;

/** Coordinates loan processing and the fixed five-transaction TSA2 console run. */
public final class LibraryService {
    public static final int REQUIRED_TRANSACTIONS = 5;
    private final LoanRecord[] records;
    private int recordCount;

    public LibraryService() {
        this(REQUIRED_TRANSACTIONS);
    }

    public LibraryService(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be positive.");
        records = new LoanRecord[capacity];
    }

    public LoanRecord processLoan(Member member, LibraryBook book, int requestedDays, int lateDays) {
        if (recordCount >= records.length) {
            throw new IllegalStateException("The configured transaction capacity has been reached.");
        }
        LoanRecord record = new LoanRecord(member, book, requestedDays, lateDays);
        records[recordCount++] = record;
        return record;
    }

    public int getRecordCount() { return recordCount; }

    public LoanRecord[] getRecords() {
        return Arrays.copyOf(records, recordCount);
    }

    public OperationalSummary getSummary() {
        if (recordCount == 0) throw new IllegalStateException("No transactions have been recorded.");
        return OperationalSummary.calculate(getRecords());
    }
}
