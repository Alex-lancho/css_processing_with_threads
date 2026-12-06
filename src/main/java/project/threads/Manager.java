package project.threads;

import project.data_queue.InputQueue;
import project.data_queue.out.AgeQueue;
import project.data_queue.out.MonthQueue;
import project.data_queue.out.YearQueue;
import project.threads.writers.WriteAge;
import project.threads.writers.WriteMonth;
import project.threads.writers.WriterYear;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class Manager {

    private static final int WRITER_COUNT = 3; // solo tenemos 3 archivos y solo necesitamos e hilos

    private static final int INPUT_CAPACITY = 20;
    private static final int OUTPUT_CAPACITY = 20;

    private final InputQueue inputQueue;

    private final YearQueue yearQueue;
    private final AgeQueue ageQueue;
    private final MonthQueue monthQueue;

    private final Path file;
    private final Path outputDirectory;
    private final int consumerCount;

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

        // Creando la carpeta de archivos de salida.
        Files.createDirectories(outputDirectory);

        int totalThreads = 1 + consumerCount + WRITER_COUNT; // 1: productor, n: consumidor, 3: escritores

        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        ExecutorCompletionService<Void> completionService = new ExecutorCompletionService<>(executor);
        Map<Future<Void>, String> futures = new HashMap<>(totalThreads);

        long startTime = System.nanoTime();
        boolean success = false;

        try {

            // 1: Creacion el productor
            Producer producer = new Producer(file, inputQueue, consumerCount);
            futures.put(completionService.submit(producer, null), "producer");

            // 2: Creacion los consumidores
            for (int i = 1; i <= consumerCount; i++) {
                Consumer consumer = new Consumer(i, inputQueue, yearQueue, ageQueue, monthQueue);
                futures.put( completionService.submit(consumer, null), "Concumer-"+i);
            }

            // 3: Creacion de los tres escritores para .csv
            WriterYear writerYear = new WriterYear(yearQueue, consumerCount, outputDirectory.resolve("Year.csv"));
            WriteAge writeAge = new WriteAge(ageQueue, consumerCount, outputDirectory.resolve("Age.csv"));
            WriteMonth writeMonth = new WriteMonth(monthQueue, consumerCount, outputDirectory.resolve("Month.csv"));

            // agregando los resultados futuros despues de procesar
            futures.put(completionService.submit(writerYear, null), "Writer-Year");
            futures.put( completionService.submit(writeAge, null), "Writer-Age");
            futures.put(completionService.submit(writeMonth, null), "Writer-Month");

            // 4:Supervisar todas las tareas.
            for (int i = 0; i < totalThreads; i++) {

                Future<Void> completedTask = completionService.take();

                String taskName =  futures.get(completedTask); // supervisa si hubo exception o fallo

                try {
                    completedTask.get();
                    System.out.println(
                            "[MANAGER] " + taskName +
                            " finalizado: "+ (i + 1) + "/" + futures.size()
                    );
                } catch (ExecutionException e) {
                    throw new IllegalStateException(
                            "Error en la tarea: " + taskName,
                            e.getCause()
                    );
                }
            }

            success = true;

        } finally {

            if (success) {
                executor.shutdown();
            } else {
                for (Map.Entry<Future<Void>, String > future : futures.entrySet()) {
                    future.getKey().cancel(true);
                }

                executor.shutdownNow();
            }

            try {
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    System.err.println("El executor no terminó dentro del límite");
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