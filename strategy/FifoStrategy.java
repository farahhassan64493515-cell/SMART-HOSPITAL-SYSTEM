package strategy;

import model.QueueEntry;

public class FifoStrategy implements QueueOrderingStrategy {
    @Override
    public String getName() {
        return "FIFO (Arrival Order)";
    }

    @Override
    public int compare(QueueEntry a, QueueEntry b) {
        return a.getArrivalTime().compareTo(b.getArrivalTime());
    }
}