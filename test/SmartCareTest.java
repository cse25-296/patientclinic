import smartcare.BillingRecord;
import smartcare.EmergencyVisit;
import smartcare.Gender;
import smartcare.GeneralCheckup;
import smartcare.LabTest;
import smartcare.Patient;
import smartcare.PatientRegistry;
import smartcare.RecordRepository;
import smartcare.SpecialistVisit;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class SmartCareTest {
    public static void main(String[] args) throws Exception {
        testBillingCalculation();
        testRepositoryAppendAndSearch();
        testPatientRegistrySearchFiltersAndCounts();
        System.out.println("All SmartCare tests passed.");
    }

    private static void testBillingCalculation() {
        Patient patient = new Patient("P001", "Neo Moyo", 34, Gender.FEMALE);
        BillingRecord record = new BillingRecord(patient, new SpecialistVisit(), Arrays.asList(LabTest.BLOOD_TEST, LabTest.X_RAY));
        assertEquals(800.00, record.getSubtotal(), "Subtotal should include consultation plus two lab tests");
        assertEquals(112.00, record.getVat(), "VAT should be 14 percent of subtotal");
        assertEquals(912.00, record.getTotal(), "Total should include VAT");
    }

    private static void testRepositoryAppendAndSearch() throws Exception {
        Path tempFile = Files.createTempFile("clinic_records", ".txt");
        RecordRepository repository = new RecordRepository(tempFile);
        BillingRecord first = new BillingRecord(new Patient("P100", "Kabo Dube", 42, Gender.MALE), new GeneralCheckup(), Arrays.asList());
        BillingRecord second = new BillingRecord(new Patient("P100", "Kabo Dube", 42, Gender.MALE), new EmergencyVisit(), Arrays.asList(LabTest.COVID_TEST));

        repository.save(first);
        repository.save(second);

        List<BillingRecord> matches = repository.findByPatientId("P100");
        assertEquals(2, matches.size(), "Repository should append records and find both visits");
        assertEquals(2, Files.readAllLines(tempFile).size(), "File should contain two historical lines");
        Files.deleteIfExists(tempFile);
    }

    private static void testPatientRegistrySearchFiltersAndCounts() {
        PatientRegistry registry = new PatientRegistry();
        registry.addRecord(new BillingRecord(new Patient("P200", "Amantle Stone", 27, Gender.FEMALE), new GeneralCheckup(), Arrays.asList(LabTest.BLOOD_TEST)));
        registry.addRecord(new BillingRecord(new Patient("P201", "Thabo K", 31, Gender.MALE), new EmergencyVisit(), Arrays.asList(LabTest.X_RAY)));
        registry.addRecord(new BillingRecord(new Patient("P202", "Tiro K", 50, Gender.MALE), new GeneralCheckup(), Arrays.asList()));

        assertEquals(1, registry.searchByPatientIdOrName("Amantle").size(), "Search should match patient names");
        assertEquals(2, registry.filterByGender(Gender.MALE).size(), "Gender filter should return male patients only");
        assertEquals(2, registry.countByConsultation("General Checkup"), "Consultation count should include matching records");
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(message + " Expected " + expected + " but got " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " Expected " + expected + " but got " + actual);
        }
    }
}
