package proyecto.threads.writers;

import proyecto.data_queue.out.AgeQueue;
import proyecto.model.AgeResult;
import proyecto.model.BirthRecord;
import proyecto.threads.Task;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WriteAge extends Task {

    private final AgeQueue ageQueue;

    private final int consumerCount;

    private final Path outputFile;

    private final long[][] totals =
            new long[BirthRecord.YEAR_COUNT][100];

    public WriteAge(
            AgeQueue ageQueue,
            int consumerCount,
            Path outputFile
    ) {

        super("WriteAge");

        this.ageQueue = ageQueue;
        this.consumerCount = consumerCount;
        this.outputFile = outputFile;
    }

    @Override
    protected void execute()
            throws IOException, InterruptedException {

        for (int i = 0; i < consumerCount; i++) {

            AgeResult result = ageQueue.take();

            MatrixUtils.merge(totals, result.data());

            System.out.println(
                    "[WriteAge] Recibido de "
                            + result.consumerName()
            );
        }

        writeCsv();
    }

    private void writeCsv() throws IOException {

        try (BufferedWriter writer =
                     Files.newBufferedWriter(outputFile)) {

            writer.write("anio,edad_madre,total");

            writer.newLine();

            for (int i = 0; i < totals.length; i++) {

                int year = BirthRecord.START_YEAR + i;

                for (int age = 0;
                     age < totals[i].length;
                     age++) {

                    long total = totals[i][age];

                    // No escribir categorías sin registros.
                    if (total == 0) {
                        continue;
                    }

                    String ageValue =
                            age == 99
                                    ? "NO_ESPECIFICADA"
                                    : String.valueOf(age);

                    writer.write(
                            year + ","
                                    + ageValue + ","
                                    + total
                    );

                    writer.newLine();
                }
            }
        }

        System.out.println(
                "[WriteAge] Archivo generado: " + outputFile
        );
    }
}
