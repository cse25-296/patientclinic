package smartcare;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Optional keyboard-driven menu that demonstrates loops, option handling, and array reporting.
 */
public class ConsoleMenuApp {
    private final Scanner scanner;
    private final PatientRegistry registry;
    private final RecordRepository repository;

    public ConsoleMenuApp(Scanner scanner, PatientRegistry registry, RecordRepository repository) {
        this.scanner = scanner;
        this.registry = registry;
        this.repository = repository;
    }

    public static void main(String[] args) {
        new ConsoleMenuApp(new Scanner(System.in), new PatientRegistry(), new RecordRepository()).run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    addPatientBillingRecord();
                    break;
                case "2":
                    displayRecords(registry.getAllRecords());
                    break;
                case "3":
                    searchCurrentRecords();
                    break;
                case "4":
                    filterByGender();
                    break;
                case "5":
                    displayPatientAmountsOwed();
                    break;
                case "6":
                    displayPatientLaboratoryTests();
                    break;
                case "7":
                    countConsultationType();
                    break;
                case "8":
                    searchSavedFileRecords();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose a number from the menu.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== SmartCare Patient Billing Menu ===");
        System.out.println("1. Add patient billing record");
        System.out.println("2. Show all current patient records");
        System.out.println("3. Search current records by patient ID or name");
        System.out.println("4. Display male or female patients");
        System.out.println("5. Display all patients and amounts owed");
        System.out.println("6. Search patient and display laboratory tests performed");
        System.out.println("7. Count patients by consultation type");
        System.out.println("8. Search saved file records by patient ID");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private void addPatientBillingRecord() {
        try {
            System.out.print("Patient ID: ");
            String id = scanner.nextLine();
            System.out.print("Patient Name: ");
            String name = scanner.nextLine();
            System.out.print("Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Gender (MALE/FEMALE/OTHER): ");
            Gender gender = Gender.fromDisplayText(scanner.nextLine());
            Patient patient = new Patient(id, name, age, gender);
            Consultation consultation = promptConsultation();
            List<LabTest> labTests = promptLabTests();
            BillingRecord record = new BillingRecord(patient, consultation, labTests);
            registry.addRecord(record);
            repository.save(record);
            System.out.println("\nRecord added and saved successfully.");
            System.out.println(record.toReceipt());
        } catch (NumberFormatException ex) {
            System.out.println("Invalid age. Please enter a whole number.");
        } catch (IllegalArgumentException | IllegalStateException | IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private Consultation promptConsultation() {
        System.out.println("Consultation Type:");
        System.out.println("1. General Checkup (BWP 300)");
        System.out.println("2. Specialist Visit (BWP 500)");
        System.out.println("3. Emergency Visit (BWP 1000)");
        System.out.print("Choose one type: ");
        return ConsultationFactory.create(scanner.nextLine());
    }

    private List<LabTest> promptLabTests() {
        List<LabTest> tests = new ArrayList<>();
        if (yesNo("Blood Test? (y/n): ")) {
            tests.add(LabTest.BLOOD_TEST);
        }
        if (yesNo("X-Ray? (y/n): ")) {
            tests.add(LabTest.X_RAY);
        }
        if (yesNo("COVID Test? (y/n): ")) {
            tests.add(LabTest.COVID_TEST);
        }
        return tests;
    }

    private boolean yesNo(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim().equalsIgnoreCase("y");
    }

    private void searchCurrentRecords() {
        System.out.print("Enter patient ID or name: ");
        displayRecords(registry.searchByPatientIdOrName(scanner.nextLine()));
    }

    private void filterByGender() {
        System.out.print("Enter gender to display (MALE/FEMALE/OTHER): ");
        displayRecords(registry.filterByGender(Gender.fromDisplayText(scanner.nextLine())));
    }

    private void displayPatientAmountsOwed() {
        List<BillingRecord> records = registry.getAllRecords();
        if (records.isEmpty()) {
            System.out.println("No current session records.");
            return;
        }
        for (BillingRecord record : records) {
            System.out.printf("%s | %s | Amount owed: BWP %.2f%n",
                    record.getPatient().getPatientId(),
                    record.getPatient().getName(),
                    record.getTotal());
        }
    }

    private void displayPatientLaboratoryTests() {
        System.out.print("Enter patient ID or name: ");
        List<BillingRecord> records = registry.searchByPatientIdOrName(scanner.nextLine());
        if (records.isEmpty()) {
            System.out.println("No matching patient found.");
            return;
        }
        for (BillingRecord record : records) {
            System.out.printf("%s | %s | Laboratory Tests: %s%n",
                    record.getPatient().getPatientId(),
                    record.getPatient().getName(),
                    record.labTestsAsText());
        }
    }

    private void countConsultationType() {
        Consultation consultation = promptConsultation();
        int total = registry.countByConsultation(consultation.getDescription());
        System.out.printf("Total patients for %s: %d%n", consultation.getDescription(), total);
    }

    private void searchSavedFileRecords() {
        System.out.print("Enter patient ID: ");
        try {
            displayRecords(repository.findByPatientId(scanner.nextLine()));
        } catch (IOException ex) {
            System.out.println("Error reading saved records: " + ex.getMessage());
        }
    }

    private void displayRecords(List<BillingRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (BillingRecord record : records) {
            System.out.println(record.toReceipt());
        }
    }
}
