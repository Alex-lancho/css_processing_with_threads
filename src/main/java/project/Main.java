package project;

import project.threads.Manager;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    static void main() throws InterruptedException, IOException {

       // ruta del csv para leer
        Path file = Path.of(
        "/home/Alex/Documentos/Alex Lancho Ramos/UNAM/Programacion_avanzada/nacimiento/base_inegi_nacimientos_1985_2024.csv"
        ).toAbsolutePath().normalize();

        Path outputDirectory = Path.of("resources/data/outputs").toAbsolutePath().normalize();

        int processors = Runtime.getRuntime().availableProcessors();
        int consumerCount = Math.max(1, processors-4);

        System.out.println("Procesadores disponibles: " + processors);
        System.out.println("Consumidores: " + consumerCount);

        Manager manager = new Manager(
                file,
                outputDirectory,
                consumerCount
        );

        manager.start();
    }
}
