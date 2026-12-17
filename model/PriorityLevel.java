package model;

public enum PriorityLevel {
    EMERGENCY(1),
    URGENT(2),
    ELDERLY(3),
    NORMAL(4);

    private final int weight;

    PriorityLevel(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}