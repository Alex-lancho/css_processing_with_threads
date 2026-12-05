package proyecto.threads;

import proyecto.data_queue.InputQueue;
import proyecto.data_queue.out.AgeQueue;
import proyecto.data_queue.out.MonthQueue;
import proyecto.data_queue.out.YearQueue;
import proyecto.threads.writers.WriteAge;
import proyecto.threads.writers.WriteMonth;
import proyecto.threads.writers.WriterYear;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Manager {

    private static final int WRITER_COUNT = 3;

    private static final int INPUT_CAPACITY = 5;
    private static final int OUTPUT_CAPACITY = 5;

    private final Path file;
    private final Path outputDirectory;
    private final int consumerCount;
    private final InputQueue inputQueue;
    private final YearQueue yearQueue;
    private final AgeQueue ageQueue;
    private final MonthQueue monthQueue;

    public Manager(Path file, Path outputDirectory, int consumerCount) {

        if (consumerCount <= 0) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un consumidor"
            );
        }

        this.file = file;
        this.outputDirectory = outputDirectory;
        this.consumerCount = consumerCount;

        this.inputQueue = new InputQueue(INPUT_CAPACITY);

        this.yearQueue = new YearQueue(OUTPUT_CAPACITY);
        this.ageQueue = new AgeQueue(OUTPUT_CAPACITY);
        this.monthQueue = new MonthQueue(OUTPUT_CAPACITY);
    }

    public void start() throws IOException, InterruptedException {

        // Crear la carpeta de archivos de salida.
        Files.createDirectories(outputDirectory);

        int totalThreads = 1 + consumerCount + WRITER_COUNT;
        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        ExecutorCompletionService<Void> completionService = new ExecutorCompletionService<>(executor);
        List<Future<Void>> futures = new ArrayList<>(totalThreads);
        long startTime = System.nanoTime();
        boolean success = false;

        try {

            // 1. Crear los tres escritores.

            WriterYear writerYear = new WriterYear(
                    yearQueue,
                    consumerCount,
                    outputDirectory.resolve("Year.csv")
            );

            WriteAge writeAge = new WriteAge(
                    ageQueue,
                    consumerCount,
                    outputDirectory.resolve("Age.csv")
            );

            WriteMonth writeMonth = new WriteMonth(
                    monthQueue,
                    consumerCount,
                    outputDirectory.resolve("Month.csv")
            );

            futures.add(completionService.submit(writerYear, null));
            futures.add(completionService.submit(writeAge, null));
            futures.add(completionService.submit(writeMonth, null));

            // 2. Crear los consumidores.

            for (int i = 1; i <= consumerCount; i++) {

                Consumer consumer = new Consumer(
                        i,
                        inputQueue,
                        yearQueue,
                        ageQueue,
                        monthQueue
                );

                futures.add(completionService.submit(consumer, null));
            }

            // 3. Crear el productor.

            Producer producer = new Producer(
                    file,
                    inputQueue,
                    consumerCount
            );

            futures.add(completionService.submit(producer, null));

            // 4. Supervisar todas las tareas.

            for (int i = 0; i < totalThreads; i++) {

                Future<Void> completedTask = completionService.take();
                completedTask.get();
                System.out.println(
                        "[MANAGER] Tareas finalizadas: "
                                + (i + 1)
                                + "/"
                                + totalThreads
                );
            }

            success = true;

        } catch (ExecutionException e) {

            throw new IllegalStateException(
                    "Error durante el procesamiento",
                    e.getCause()
            );

        } finally {

            if (success) {

                executor.shutdown();

            } else {

                for (Future<Void> future : futures) {

                    future.cancel(true);
                }

                executor.shutdownNow();
            }

            try {

                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {

                    executor.shutdownNow();

                    System.err.println(
                            "El executor no terminó dentro del límite"
                    );
                }

            } catch (InterruptedException e) {

                executor.shutdownNow();

                Thread.currentThread().interrupt();

                throw e;

            } finally {

                long endTime = System.nanoTime();
                double elapsedTime =(endTime - startTime)/ 1_000_000_000.0;

                System.out.println("========== MANAGER ==========");
                System.out.println("Hilos de trabajo: " + totalThreads);
                System.out.println("Consumidores: " + consumerCount);
                System.out.println("Escritores: " + WRITER_COUNT);
                System.out.println("Estado: "+ (success ? "Completado" : "Fallido"));
                System.out.printf("Tiempo de ejecución: %.3f segundos%n",elapsedTime);
            }
        }
    }
}