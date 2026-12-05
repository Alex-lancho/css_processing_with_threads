package proyecto.threads;

import proyecto.data_queue.InputQueue;
import proyecto.data_queue.out.AgeQueue;
import proyecto.data_queue.out.MonthQueue;
import proyecto.data_queue.out.YearQueue;
import proyecto.model.*;

import java.util.List;

public class Consumer extends Task{

    private final InputQueue inputQueue;

    private final YearQueue yearQueue;
    private final AgeQueue ageQueue;
    private final MonthQueue monthQueue;

    private final long[][] birthsByYear = new long[BirthRecord.YEAR_COUNT][3];
    private final long[][] birthsByAge = new long[BirthRecord.YEAR_COUNT][100];
    private final long[][] birthsByMonth = new long[BirthRecord.YEAR_COUNT][13];

    private long processedRecords = 0;
    private long excludedRecords = 0;
    private long processedBatches = 0;

    public Consumer(
            int id,
            InputQueue inputQueue,
            YearQueue yearQueue,
            AgeQueue ageQueue,
            MonthQueue monthQueue
    ) {
        super("Consumer-" + id);

        this.inputQueue = inputQueue;
        this.yearQueue = yearQueue;
        this.ageQueue = ageQueue;
        this.monthQueue = monthQueue;
    }

    @Override
    protected void execute() throws InterruptedException {

        while (true) {

            Batch batch = inputQueue.take();

            // Finalizó la lectura.
            if (batch.isEnd()) {
                sendResults();

                break;
            }

            processBatch(batch);

            processedBatches++;
        }

        System.out.println("[" + getName() + "]"+ " Lotes: " + processedBatches+ " | Registros: " + processedRecords+ " | Excluidos: " + excludedRecords);
    }

    private void processBatch(Batch batch) throws InterruptedException {

        for (List<String> row : batch.getRows()) {

            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }

            BirthRecord birth = BirthRecordMapper.convert(row);

            processedRecords++;

            // Verificar que el año pertenezca al periodo.
            if (!birth.isValidYear()) {
                excludedRecords++;
                continue;
            }

            int yearIndex = birth.yearIndex();

            processYear(birth, yearIndex);
            processAge(birth, yearIndex);
            processMonth(birth, yearIndex);
        }
    }

    // Procesamiento 1: nacimiento por año y sexo.
    private void processYear(BirthRecord birth, int yearIndex) {

        int sexIndex = switch (birth.sex()) {
            case 1 -> 0; // Hombre
            case 2 -> 1; // Mujer
            default -> 2; // No especificado
        };

        birthsByYear[yearIndex][sexIndex]++;
    }

    // Procesamiento 2: nacimiento por edad materna.
    private void processAge(BirthRecord birth, int yearIndex) {

        int age = birth.motherAge();

        // Rango provisional para la primera prueba.
        int ageIndex = (age >= 10 && age <= 59) ? age : 99;

        birthsByAge[yearIndex][ageIndex]++;
    }

    // Procesamiento 3: nacimiento por mes y año.
    private void processMonth(BirthRecord birth, int yearIndex) {

        int month = birth.month();
        int monthIndex =(month >= 1 && month <= 12)? month - 1: 12;

        birthsByMonth[yearIndex][monthIndex]++;
    }

    // Transferir los resultados acumulados.
    private void sendResults() throws InterruptedException {

        yearQueue.put(new YearResult(getName(),birthsByYear));
        ageQueue.put(new AgeResult(getName(),birthsByAge));
        monthQueue.put(new MonthResult(getName(),birthsByMonth));
    }
}
