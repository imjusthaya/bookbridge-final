package bookbridge.model;

import bookbridge.exception.ValidationException;
import java.util.Locale;

/** Shared identity and policy contract for every library member type (same rules as TSA2). */
public abstract class Member {
    /** Longest ID and name the database columns can store. */
    public static final int MAX_ID_LENGTH = 20;
    public static final int MAX_NAME_LENGTH = 100;

    private final String memberId;
    private String memberName;

    protected Member(String memberId, String memberName) throws ValidationException {
        this.memberId = Validator.requireText(memberId, "Member ID", MAX_ID_LENGTH);
        this.memberName = Validator.requireText(memberName, "Member name", MAX_NAME_LENGTH);
    }

    /** Creates the right subclass for STUDENT, FACULTY or GUEST (case-insensitive). */
    public static Member create(String type, String memberId, String memberName) throws ValidationException {
        String normalized = Validator.requireText(type, "Membership type").toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "STUDENT": return new StudentMember(memberId, memberName);
            case "FACULTY": return new FacultyMember(memberId, memberName);
            case "GUEST": return new GuestMember(memberId, memberName);
            default: throw new ValidationException("Membership type must be STUDENT, FACULTY or GUEST.");
        }
    }

    public final String getMemberId() { return memberId; }
    public final String getMemberName() { return memberName; }

    public void rename(String newName) throws ValidationException {
        this.memberName = Validator.requireText(newName, "Member name", MAX_NAME_LENGTH);
    }

    public abstract int getMaximumLoanDays();
    public abstract double getDailyFine();
    public abstract String getMembershipType();

    @Override
    public String toString() {
        return memberName + " (" + memberId + ", " + getMembershipType() + ")";
    }
}
