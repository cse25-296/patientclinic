package smartcare;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores up to 20 patient billing records in an array to satisfy the assignment rubric.
 */
public class PatientRegistry {
    public static final int MAX_RECORDS = 20;
    private final BillingRecord[] records = new BillingRecord[MAX_RECORDS];
    private int count = 0;

    public void addRecord(BillingRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Record is required.");
        }
        if (count >= MAX_RECORDS) {
            throw new IllegalStateException("Maximum of 20 patient records has been reached.");
        }
        records[count] = record;
        count++;
    }

    public int size() {
        return count;
    }

    public List<BillingRecord> getAllRecords() {
        List<BillingRecord> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(records[i]);
        }
        return result;
    }

    public List<BillingRecord> searchByPatientIdOrName(String searchText) {
        List<BillingRecord> result = new ArrayList<>();
        String query = searchText == null ? "" : searchText.trim().toLowerCase();
        for (int i = 0; i < count; i++) {
            Patient patient = records[i].getPatient();
            if (patient.getPatientId().equalsIgnoreCase(query) || patient.getName().toLowerCase().contains(query)) {
                result.add(records[i]);
            }
        }
        return result;
    }

    public List<BillingRecord> filterByGender(Gender gender) {
        List<BillingRecord> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (records[i].getPatient().getGender() == gender) {
                result.add(records[i]);
            }
        }
        return result;
    }

    public List<BillingRecord> filterByConsultation(String consultationType) {
        List<BillingRecord> result = new ArrayList<>();
        String query = consultationType == null ? "" : consultationType.trim();
        for (int i = 0; i < count; i++) {
            if (records[i].getConsultation().getDescription().equalsIgnoreCase(query)) {
                result.add(records[i]);
            }
        }
        return result;
    }

    public int countByConsultation(String consultationType) {
        return filterByConsultation(consultationType).size();
    }
}
