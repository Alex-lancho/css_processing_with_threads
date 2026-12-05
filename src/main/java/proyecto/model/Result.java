package proyecto.model;

public record Result(
    String consumerName,
    int processedRecords,
    boolean end
) {
    public static Result endSignal(String consumerName) {

        return new Result(consumerName, 0, true);
    }
}
