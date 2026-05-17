package smartcare;

/**
 * Superclass for all consultations. Subclasses demonstrate inheritance and polymorphism.
 */
public abstract class Consultation implements Billable {
    private final String description;
    private final double cost;

    protected Consultation(String description, double cost) {
        this.description = description;
        this.cost = cost;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getCost() {
        return cost;
    }

    @Override
    public String toString() {
        return String.format("%s (BWP %.2f)", description, cost);
    }
}
