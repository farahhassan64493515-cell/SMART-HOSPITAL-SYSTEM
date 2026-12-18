package strategy;

import model.QueueEntry;

public class PriorityFirstStrategy implements QueueOrderingStrategy {
    @Override
    public String getName() {
        return "Priority First";
    }

    @Override
    public int compare(QueueEntry a, QueueEntry b) {
        // Lower numeric weight = higher urgency (e.g., EMERGENCY=1, NORMAL=4)
        int weightCompare = Integer.compare(
            a.getPriority().getWeight(),
            b.getPriority().getWeight()
        );
        if (weightCompare != 0) {
            return weightCompare;
        }
        // Tie-breaker: whoever arrived first
        return a.getArrivalTime().compareTo(b.getArrivalTime());
    }
}