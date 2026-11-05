package bookbridge.model;

import bookbridge.exception.ValidationException;

/** Student borrowing policy: up to 14 days and PHP 5 per late day. */
public final class StudentMember extends Member {
    public static final int MAXIMUM_LOAN_DAYS = 14;
    public static final double DAILY_FINE = 5.0;

    public StudentMember(String memberId, String memberName) throws ValidationException {
        super(memberId, memberName);
    }

    @Override public int getMaximumLoanDays() { return MAXIMUM_LOAN_DAYS; }
    @Override public double getDailyFine() { return DAILY_FINE; }
    @Override public String getMembershipType() { return "STUDENT"; }
}
