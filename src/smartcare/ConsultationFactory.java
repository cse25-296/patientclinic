package smartcare;

public final class ConsultationFactory {
    private ConsultationFactory() {
    }

    public static Consultation create(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Consultation type is required.");
        }
        switch (type.trim().toLowerCase()) {
            case "general checkup":
            case "general":
            case "1":
                return new GeneralCheckup();
            case "specialist visit":
            case "specialist":
            case "2":
                return new SpecialistVisit();
            case "emergency visit":
            case "emergency":
            case "3":
                return new EmergencyVisit();
            default:
                throw new IllegalArgumentException("Unknown consultation type: " + type);
        }
    }
}
