package project.model;

import java.util.List;

public final class BirthRecordMapper {

    // indices del arreglo de una fila
    private static final int SEX_INDEX = 16;
    private static final int MOTHER_AGE_INDEX = 18;
    private static final int MONTH_INDEX = 22;
    private static final int YEAR_INDEX = 23;

    private BirthRecordMapper() {
    }

    public static BirthRecord convert(List<String> row) {

        return new BirthRecord(
                parseInt(row, YEAR_INDEX),
                parseInt(row, MONTH_INDEX),
                parseInt(row, MOTHER_AGE_INDEX),
                parseInt(row, SEX_INDEX)
        );
    }

    private static int parseInt(List<String> row, int index) {

        if (index >= row.size()) {
            return BirthRecord.UNKNOWN;
        }

        String value = row.get(index).strip();

        if (value.isEmpty()) {
            return BirthRecord.UNKNOWN;
        }

        try { // convierte a entero para su evalucion
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return BirthRecord.UNKNOWN;
        }
    }
}
