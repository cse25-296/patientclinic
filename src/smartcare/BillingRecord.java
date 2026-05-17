package smartcare;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Stores one patient bill and does the simple bill calculations.
 */
public class BillingRecord {
    public static final double VAT_RATE = 0.14;

    private Patient patient;
    private Consultation consultation;
    private ArrayList<LabTest> labTests;
    private double subtotal;
    private double vat;
    private double total;
    private String dateTime;

    public BillingRecord(Patient patient, Consultation consultation, List<LabTest> labTests) {
        this(patient, consultation, labTests, currentDateTime());
    }

    public BillingRecord(Patient patient, Consultation consultation, List<LabTest> labTests, String dateTime) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }
        if (consultation == null) {
            throw new IllegalArgumentException("Consultation is required.");
        }

        this.patient = patient;
        this.consultation = consultation;
        this.labTests = new ArrayList<LabTest>();
        if (labTests != null) {
            this.labTests.addAll(labTests);
        }
        this.dateTime = dateTime;
        calculateBill();
    }

    private static String currentDateTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return formatter.format(new Date());
    }

    private void calculateBill() {
        subtotal = consultation.getCost();

        for (int i = 0; i < labTests.size(); i++) {
            subtotal = subtotal + labTests.get(i).getCost();
        }

        vat = subtotal * VAT_RATE;
        total = subtotal + vat;
    }

    public Patient getPatient() {
        return patient;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public ArrayList<LabTest> getLabTests() {
        return labTests;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getVat() {
        return vat;
    }

    public double getTotal() {
        return total;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String labTestsAsText() {
        if (labTests.size() == 0) {
            return "None";
        }

        String text = "";
        for (int i = 0; i < labTests.size(); i++) {
            text = text + labTests.get(i).getDescription();
            if (i < labTests.size() - 1) {
                text = text + ", ";
            }
        }
        return text;
    }

    public String toFileLine() {
        return clean(dateTime) + "|"
                + clean(patient.getPatientId()) + "|"
                + clean(patient.getName()) + "|"
                + patient.getAge() + "|"
                + clean(patient.getGender().name()) + "|"
                + clean(consultation.getDescription()) + "|"
                + clean(labTestsAsText()) + "|"
                + String.format("%.2f", subtotal) + "|"
                + String.format("%.2f", vat) + "|"
                + String.format("%.2f", total);
    }

    public static BillingRecord fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 10) {
            throw new IllegalArgumentException("Invalid record line: " + line);
        }

        Patient patient = new Patient(parts[1], parts[2], Integer.parseInt(parts[3]), Gender.fromDisplayText(parts[4]));
        Consultation consultation = ConsultationFactory.create(parts[5]);
        ArrayList<LabTest> tests = readLabTests(parts[6]);
        return new BillingRecord(patient, consultation, tests, parts[0]);
    }

    private static ArrayList<LabTest> readLabTests(String text) {
        ArrayList<LabTest> tests = new ArrayList<LabTest>();

        if (text == null || text.equalsIgnoreCase("None") || text.trim().length() == 0) {
            return tests;
        }

        String[] names = text.split(",");
        for (int i = 0; i < names.length; i++) {
            String testName = names[i].trim();
            if (testName.equalsIgnoreCase("Blood Test")) {
                tests.add(LabTest.BLOOD_TEST);
            } else if (testName.equalsIgnoreCase("X-Ray")) {
                tests.add(LabTest.X_RAY);
            } else if (testName.equalsIgnoreCase("COVID Test")) {
                tests.add(LabTest.COVID_TEST);
            }
        }

        return tests;
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/");
    }

    public String toReceipt() {
        return "Date: " + dateTime + "\n"
                + "Patient ID: " + patient.getPatientId() + "\n"
                + "Name: " + patient.getName() + "\n"
                + "Age: " + patient.getAge() + "\n"
                + "Gender: " + patient.getGender() + "\n"
                + "Consultation: " + consultation.getDescription() + "\n"
                + "Laboratory Tests: " + labTestsAsText() + "\n"
                + String.format("Subtotal: BWP %.2f\n", subtotal)
                + String.format("VAT (14%%): BWP %.2f\n", vat)
                + String.format("Final Total: BWP %.2f\n", total);
    }
}
