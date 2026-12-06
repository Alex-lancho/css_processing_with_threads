package project.model;

public record BirthRecord(
        int year,
        int month,
        int motherAge,
        int sex
) {

    public static final int START_YEAR = 1985;

    public static final int END_YEAR = 2024;

    public static final int YEAR_COUNT = END_YEAR - START_YEAR + 1;

    public static final int UNKNOWN = 99;

    public boolean isValidYear() {
        return year >= START_YEAR && year <= END_YEAR;
    }

    public int yearIndex() {
        return year - START_YEAR;
    }
}