package proyecto.threads.writers;

public class MatrixUtils {

    private MatrixUtils() {
    }

    static void merge(long[][] target, long[][] source) throws InterruptedException {

        if (target.length != source.length) {
            throw new IllegalArgumentException(
                    "Matrices incompatibles"
            );
        }

        for (int i = 0; i < target.length; i++) {

            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }

            if (target[i].length != source[i].length) {
                throw new IllegalArgumentException(
                        "Matrices incompatibles"
                );
            }

            for (int j = 0; j < target[i].length; j++) {

                target[i][j] += source[i][j];
            }
        }
    }

    static long sum(long[] row) {

        long total = 0;

        for (long value : row) {
            total += value;
        }

        return total;
    }
}
