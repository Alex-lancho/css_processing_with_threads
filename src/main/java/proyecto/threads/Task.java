package proyecto.threads;

public abstract class Task implements Runnable {
    private final String name;

    protected Task(String name) {
        this.name = name;
    }

    public final String getName() {
        return name;
    }

    @Override
    public final void run() {

        onStart();

        try {

            execute();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            onInterrupted();

            throw new IllegalStateException("Tarea interrumpida: " + name,e);
        } catch (Exception e) {

            onError(e);

            throw new IllegalStateException(
                    "Error ejecutando: " + name, e
            );

        } finally {

            onFinish();
        }
    }

    protected abstract void execute() throws Exception;

    protected void onStart() {
        System.out.println(name + " iniciado");
    }

    protected void onFinish() {
        System.out.println(name + " finalizado");
    }

    protected void onInterrupted() {
        System.err.println(name + " interrumpido");
    }

    protected void onError(Exception e) {
        System.err.println(
                name + ": " + e.getMessage()
        );
    }
}
