package smartcare;

public enum Gender {
    MALE,
    FEMALE,
    OTHER;

    public static Gender fromDisplayText(String value) {
        if (value == null) {
            return OTHER;
        }
        String normalised = value.trim().toUpperCase();
        for (Gender gender : values()) {
            if (gender.name().equals(normalised)) {
                return gender;
            }
        }
        return OTHER;
    }
}
