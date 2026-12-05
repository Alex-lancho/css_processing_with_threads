package proyecto.threads.writers;

import proyecto.data_queue.out.MonthQueue;
import proyecto.model.BirthRecord;
import proyecto.model.MonthResult;
import proyecto.threads.Task;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WriteMonth extends Task {

    private final MonthQueue monthQueue;

    private final int consumerCount;

    private final Path outputFile;

    private final long[][] totals =
            new long[BirthRecord.YEAR_COUNT][13];

    private static final String[] MONTHS = {
            "Enero",
            "Febrero",
            "Marzo",
            "Abril",
            "Mayo",
            "Junio",
            "Julio",
            "Agosto",
            "Septiembre",
            "Octubre",
            "Noviembre",
            "Diciembre",
            "NO_ESPECIFICADO"
    };

    public WriteMonth(
            MonthQueue monthQueue,
            int consumerCount,
            Path outputFile
    ) {

        super("WriteMonth");

        this.monthQueue = monthQueue;
        this.consumerCount = consumerCount;
        this.outputFile = outputFile;
    }

    @Override
    protected void execute()
            throws IOException, InterruptedException {

        for (int i = 0; i < consumerCount; i++) {

            MonthResult result = monthQueue.take();

            MatrixUtils.merge(totals, result.data());

            System.out.println(
                    "[WriteMonth] Recibido de "
                            + result.consumerName()
            );
        }

        writeCsv();
    }

    private void writeCsv() throws IOException {

        try (BufferedWriter writer =
                     Files.newBufferedWriter(outputFile)) {

            writer.write("anio,mes,mes_nombre,total");

            writer.newLine();

            for (int i = 0; i < totals.length; i++) {

                int year = BirthRecord.START_YEAR + i;

                for (int month = 0;
                     month < totals[i].length;
                     month++) {

                    int monthNumber =
                            month == 12 ? 99 : month + 1;

                    writer.write(
                            year + ","
                                    + monthNumber + ","
                                    + MONTHS[month] + ","
                                    + totals[i][month]
                    );

                    writer.newLine();
                }
            }
        }

        System.out.println(
                "[WriteMonth] Archivo generado: " + outputFile
        );
    }
}
