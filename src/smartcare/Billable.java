package smartcare;

/**
 * Abstraction for anything that can appear on a clinic bill.
 */
public interface Billable {
    String getDescription();
    double getCost();
}
