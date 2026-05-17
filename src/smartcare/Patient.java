package smartcare;

/**
 * Encapsulates the patient details captured by the clinic receptionist.
 */
public class Patient {
    private final String patientId;
    private final String name;
    private final int age;
    private final Gender gender;

    public Patient(String patientId, String name, int age, Gender gender) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name is required.");
        }
        if (age <= 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 1 and 130.");
        }
        this.patientId = patientId.trim();
        this.name = name.trim();
        this.age = age;
        this.gender = gender == null ? Gender.OTHER : gender;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Gender getGender() {
        return gender;
    }

    public String toDisplayString() {
        return String.format("%s - %s, %d, %s", patientId, name, age, gender);
    }
}
