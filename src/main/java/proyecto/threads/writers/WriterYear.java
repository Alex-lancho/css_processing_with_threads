package proyecto.threads.writers;

import proyecto.data_queue.out.YearQueue;
import proyecto.model.BirthRecord;
import proyecto.model.YearResult;
import proyecto.threads.Task;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WriterYear extends Task {

    private final YearQueue yearQueue;

    private final int consumerCount;

    private final Path outputFile;

    private final long[][] totals =
            new long[BirthRecord.YEAR_COUNT][3];

    public WriterYear(
            YearQueue yearQueue,
            int consumerCount,
            Path outputFile
    ) {

        super("WriterYear");

        this.yearQueue = yearQueue;
        this.consumerCount = consumerCount;
        this.outputFile = outputFile;
    }

    @Override
    protected void execute()throws IOException, InterruptedException {

        // Recibir los resultados de cada consumidor.
        for (int i = 0; i < consumerCount; i++) {
            YearResult result = yearQueue.take();
            MatrixUtils.merge(totals, result.data());

            System.out.println("[WriterYear] Recibido de "+ result.consumerName());
        }

        writeCsv();
    }

    private void writeCsv() throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {

            writer.write("anio,ninos,ninas,no_especificado,total");

            writer.newLine();

            for (int i = 0; i < totals.length; i++) {

                int year = BirthRecord.START_YEAR + i;

                long boys = totals[i][0];
                long girls = totals[i][1];
                long unknown = totals[i][2];

                long total = boys + girls + unknown;

                writer.write(year + ","+ boys + ","+ girls + ","+ unknown + ","+ total);

                writer.newLine();
            }
        }

        System.out.println(
                "[WriterYear] Archivo generado: " + outputFile
        );
    }
}
