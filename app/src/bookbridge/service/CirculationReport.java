package bookbridge.service;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Immutable snapshot of library activity on one date. */
public final class CirculationReport {
    private final int totalTitles;
    private final int totalCopies;
    private final int availableCopies;
    private final int activeLoans;
    private final int overdueLoans;
    private final int returnedLoans;
    private final int waitingReservations;
    private final double totalFeesCharged;
    private final Map<String, Integer> activeLoansByMembershipType;

    CirculationReport(int totalTitles, int totalCopies, int availableCopies, int activeLoans,
                      int overdueLoans, int returnedLoans, int waitingReservations,
                      double totalFeesCharged, Map<String, Integer> activeLoansByMembershipType) {
        this.totalTitles = totalTitles;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
        this.returnedLoans = returnedLoans;
        this.waitingReservations = waitingReservations;
        this.totalFeesCharged = totalFeesCharged;
        this.activeLoansByMembershipType = Collections.unmodifiableMap(new TreeMap<>(activeLoansByMembershipType));
    }

    public int getTotalTitles() { return totalTitles; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getActiveLoans() { return activeLoans; }
    public int getOverdueLoans() { return overdueLoans; }
    public int getReturnedLoans() { return returnedLoans; }
    public int getWaitingReservations() { return waitingReservations; }
    public double getTotalFeesCharged() { return totalFeesCharged; }
    public Map<String, Integer> getActiveLoansByMembershipType() { return activeLoansByMembershipType; }
}
