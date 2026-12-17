package strategy;

import model.QueueEntry;

public class AgeBasedStrategy implements QueueOrderingStrategy {
    @Override
    public String getName() {
        return "Age-Based (Older First)";
    }

    @Override
    public int compare(QueueEntry a, QueueEntry b) {
        // Higher age comes first, so compare b's age against a's age
        int ageCompare = Integer.compare(b.getPatientAge(), a.getPatientAge());
        if (ageCompare != 0) {
            return ageCompare;
        }

        // Tie-breaker: earlier arrival time goes first
        return a.getArrivalTime().compareTo(b.getArrivalTime());
    }
}