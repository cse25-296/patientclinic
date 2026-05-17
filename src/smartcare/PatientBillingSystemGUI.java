package smartcare;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Swing interface for SmartCare's patient billing workflow.
 */
public class PatientBillingSystemGUI extends JFrame {
    private final JTextField patientNameField = new JTextField();
    private final JTextField patientIdField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JComboBox<Gender> genderBox = new JComboBox<>(Gender.values());
    private final JRadioButton generalButton = new JRadioButton("General Checkup (BWP 300)", true);
    private final JRadioButton specialistButton = new JRadioButton("Specialist Visit (BWP 500)");
    private final JRadioButton emergencyButton = new JRadioButton("Emergency Visit (BWP 1000)");
    private final JCheckBox bloodTestBox = new JCheckBox("Blood Test (BWP 150)");
    private final JCheckBox xRayBox = new JCheckBox("X-Ray (BWP 150)");
    private final JCheckBox covidTestBox = new JCheckBox("COVID Test (BWP 150)");
    private final JTextField searchField = new JTextField();
    private final JTextArea outputArea = new JTextArea(18, 60);
    private final RecordRepository repository;
    private final PatientRegistry registry = new PatientRegistry();

    public PatientBillingSystemGUI() {
        this(new RecordRepository());
    }

    public PatientBillingSystemGUI(RecordRepository repository) {
        super("SmartCare Patient Billing System");
        this.repository = repository;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
        outputArea.setEditable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        formPanel.add(buildPatientPanel());
        formPanel.add(buildConsultationPanel());
        formPanel.add(buildLabPanel());
        return formPanel;
    }

    private JPanel buildPatientPanel() {
        JPanel patientPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        patientPanel.setBorder(BorderFactory.createTitledBorder("Patient Information"));
        patientPanel.add(new JLabel("Patient Name:"));
        patientPanel.add(patientNameField);
        patientPanel.add(new JLabel("Patient ID:"));
        patientPanel.add(patientIdField);
        patientPanel.add(new JLabel("Age:"));
        patientPanel.add(ageField);
        patientPanel.add(new JLabel("Gender:"));
        patientPanel.add(genderBox);
        return patientPanel;
    }

    private JPanel buildConsultationPanel() {
        JPanel consultationPanel = new JPanel(new GridLayout(3, 1));
        consultationPanel.setBorder(BorderFactory.createTitledBorder("Consultation Type"));
        ButtonGroup group = new ButtonGroup();
        group.add(generalButton);
        group.add(specialistButton);
        group.add(emergencyButton);
        consultationPanel.add(generalButton);
        consultationPanel.add(specialistButton);
        consultationPanel.add(emergencyButton);
        return consultationPanel;
    }

    private JPanel buildLabPanel() {
        JPanel labPanel = new JPanel(new GridLayout(3, 1));
        labPanel.setBorder(BorderFactory.createTitledBorder("Laboratory Tests"));
        labPanel.add(bloodTestBox);
        labPanel.add(xRayBox);
        labPanel.add(covidTestBox);
        return labPanel;
    }

    private JPanel buildButtonPanel() {
        JPanel container = new JPanel(new BorderLayout(5, 5));
        JPanel actionPanel = new JPanel();
        JButton calculateButton = new JButton("Calculate & Save Bill");
        JButton clearButton = new JButton("Clear Form");
        JButton showAllButton = new JButton("Show Current Records");
        calculateButton.addActionListener(this::calculateAndSave);
        clearButton.addActionListener(event -> clearForm());
        showAllButton.addActionListener(event -> showRecords(registry.getAllRecords(), "Current Session Records"));
        actionPanel.add(calculateButton);
        actionPanel.add(clearButton);
        actionPanel.add(showAllButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Saved Billing Records by Patient ID"));
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(this::searchRecord);
        searchPanel.add(new JLabel("Patient ID:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        container.add(actionPanel, BorderLayout.NORTH);
        container.add(searchPanel, BorderLayout.SOUTH);
        return container;
    }

    private void calculateAndSave(ActionEvent event) {
        try {
            Patient patient = buildPatient();
            BillingRecord record = new BillingRecord(patient, selectedConsultation(), selectedLabTests());
            repository.save(record);
            registry.addRecord(record);
            outputArea.setText(record.toReceipt() + "\nSaved to: " + repository.getFilePath());
        } catch (IllegalArgumentException | IOException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Billing Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Patient buildPatient() {
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Age must be a whole number.");
        }
        return new Patient(patientIdField.getText(), patientNameField.getText(), age, (Gender) genderBox.getSelectedItem());
    }

    private Consultation selectedConsultation() {
        if (specialistButton.isSelected()) {
            return new SpecialistVisit();
        }
        if (emergencyButton.isSelected()) {
            return new EmergencyVisit();
        }
        return new GeneralCheckup();
    }

    private List<LabTest> selectedLabTests() {
        List<LabTest> tests = new ArrayList<>();
        if (bloodTestBox.isSelected()) {
            tests.add(LabTest.BLOOD_TEST);
        }
        if (xRayBox.isSelected()) {
            tests.add(LabTest.X_RAY);
        }
        if (covidTestBox.isSelected()) {
            tests.add(LabTest.COVID_TEST);
        }
        return tests;
    }

    private void searchRecord(ActionEvent event) {
        try {
            List<BillingRecord> matches = repository.findByPatientId(searchField.getText());
            showRecords(matches, "Saved Records for Patient ID: " + searchField.getText().trim());
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRecords(List<BillingRecord> records, String heading) {
        if (records.isEmpty()) {
            outputArea.setText(heading + "\nNo records found.");
            return;
        }
        StringBuilder builder = new StringBuilder(heading).append("\n\n");
        for (BillingRecord record : records) {
            builder.append(record.toReceipt()).append("------------------------------\n");
        }
        outputArea.setText(builder.toString());
    }

    private void clearForm() {
        patientNameField.setText("");
        patientIdField.setText("");
        ageField.setText("");
        genderBox.setSelectedItem(Gender.MALE);
        generalButton.setSelected(true);
        bloodTestBox.setSelected(false);
        xRayBox.setSelected(false);
        covidTestBox.setSelected(false);
        outputArea.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientBillingSystemGUI().setVisible(true));
    }
}
