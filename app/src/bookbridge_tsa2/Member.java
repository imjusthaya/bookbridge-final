package bookbridge_tsa2;

/** Shared identity and policy contract for every library member type. */
public abstract class Member {
    private final String memberId;
    private final String memberName;

    protected Member(String memberId, String memberName) {
        this.memberId = requireText(memberId, "Member ID");
        this.memberName = requireText(memberName, "Member name");
    }

    public final String getMemberId() { return memberId; }
    public final String getMemberName() { return memberName; }

    public abstract int getMaximumLoanDays();
    public abstract double getDailyFine();
    public abstract String getMembershipType();

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return memberName + " (" + memberId + ", " + getMembershipType() + ")";
    }
}
