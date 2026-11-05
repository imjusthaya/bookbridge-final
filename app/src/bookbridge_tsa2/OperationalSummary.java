package bookbridge_tsa2;

/** Immutable calculated summary for a completed set of loan records. */
public final class OperationalSummary {
    private final int approvedCount;
    private final int reservedCount;
    private final int deniedCount;
    private final LoanRecord greatestRequestedDaysRecord;
    private final double totalEstimatedLateCharge;

    private OperationalSummary(int approved, int reserved, int denied,
                               LoanRecord greatest, double totalCharge) {
        this.approvedCount = approved;
        this.reservedCount = reserved;
        this.deniedCount = denied;
        this.greatestRequestedDaysRecord = greatest;
        this.totalEstimatedLateCharge = totalCharge;
    }

    public static OperationalSummary calculate(LoanRecord[] records) {
        if (records == null || records.length == 0) {
            throw new IllegalArgumentException("At least one loan record is required.");
        }
        int approved = 0, reserved = 0, denied = 0;
        double total = 0.0;
        LoanRecord greatest = null;
        for (LoanRecord record : records) {
            if (record == null) continue;
            switch (record.getOutcome()) {
                case APPROVED: approved++; break;
                case RESERVED: reserved++; break;
                case DENIED: denied++; break;
                default: throw new IllegalStateException("Unexpected loan outcome.");
            }
            total += record.getEstimatedLateCharge();
            if (greatest == null || record.getRequestedDays() > greatest.getRequestedDays()) {
                greatest = record;
            }
        }
        if (greatest == null) throw new IllegalArgumentException("No completed loan records to summarize.");
        return new OperationalSummary(approved, reserved, denied, greatest, total);
    }

    public int getApprovedCount() { return approvedCount; }
    public int getReservedCount() { return reservedCount; }
    public int getDeniedCount() { return deniedCount; }
    public LoanRecord getGreatestRequestedDaysRecord() { return greatestRequestedDaysRecord; }
    public double getTotalEstimatedLateCharge() { return totalEstimatedLateCharge; }
}
