package bookbridge.model;

import bookbridge.exception.ValidationException;

/** Guest borrowing policy: up to 7 days and PHP 10 per late day. */
public final class GuestMember extends Member {
    public static final int MAXIMUM_LOAN_DAYS = 7;
    public static final double DAILY_FINE = 10.0;

    public GuestMember(String memberId, String memberName) throws ValidationException {
        super(memberId, memberName);
    }

    @Override public int getMaximumLoanDays() { return MAXIMUM_LOAN_DAYS; }
    @Override public double getDailyFine() { return DAILY_FINE; }
    @Override public String getMembershipType() { return "GUEST"; }
}
