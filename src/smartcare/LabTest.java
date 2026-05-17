package smartcare;

public enum LabTest implements Billable {
    BLOOD_TEST("Blood Test"),
    X_RAY("X-Ray"),
    COVID_TEST("COVID Test");

    public static final double STANDARD_COST = 150.00;

    private final String description;

    LabTest(String description) {
        this.description = description;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getCost() {
        return STANDARD_COST;
    }

    @Override
    public String toString() {
        return String.format("%s (BWP %.2f)", description, getCost());
    }
}
