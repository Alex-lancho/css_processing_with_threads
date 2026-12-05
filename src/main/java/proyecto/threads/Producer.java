package proyecto.threads;

import proyecto.data_queue.InputQueue;
import proyecto.model.Batch;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Producer extends Task{

    private final Path file;
    private final InputQueue inputQueue;
    private final int consumerCount;

    public Producer(Path file, InputQueue inputQueue, int consumerCount) {
        super("Productor");
        this.file = file;
        this.inputQueue = inputQueue;
        this.consumerCount = consumerCount;
    }

    @Override
    protected void execute()throws IOException, InterruptedException{

        long totalRecords = 0;
        long batchCounter = 0;

        try(BufferedReader reader = Files.newBufferedReader(this.file)){

            String header = reader.readLine();

            if (header == null) {
                throw new IOException("El archivo está vacío");
            }

            Batch.header = Batch.formatRow(header);

            Batch batch = new Batch();
            String row;

            while (batchCounter<1_000_000 && (row = reader.readLine()) != null){

                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }

                batch.addRecords(Batch.formatRow(row));
                totalRecords++;

                if(batch.isFull()){
                    inputQueue.put(batch);
                    batchCounter++;

                    batch = new Batch();
                }
            }

            // Enviar el último lote incompleto.
            if (!batch.isEmpty()) {
                inputQueue.put(batch);
                batchCounter++;
            }
        }

        // Notificar la finalización a los consumidores.
        for (int i = 0; i < consumerCount; i++) {
            inputQueue.put(Batch.endSignal());
        }

        System.out.println("Total registros: " + totalRecords++);
        System.out.println("Total lotes: " + batchCounter++);
    }
}
