package bookbridge.model;

import bookbridge.exception.ValidationException;

/** Faculty borrowing policy: up to 30 days and PHP 2 per late day. */
public final class FacultyMember extends Member {
    public static final int MAXIMUM_LOAN_DAYS = 30;
    public static final double DAILY_FINE = 2.0;

    public FacultyMember(String memberId, String memberName) throws ValidationException {
        super(memberId, memberName);
    }

    @Override public int getMaximumLoanDays() { return MAXIMUM_LOAN_DAYS; }
    @Override public double getDailyFine() { return DAILY_FINE; }
    @Override public String getMembershipType() { return "FACULTY"; }
}
