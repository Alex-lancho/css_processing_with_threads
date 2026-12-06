package project.model;

import java.util.ArrayList;
import java.util.List;

public class Batch{

    public static List<String> header;
    private static final int BATCH_SIZE = 1000;

    private final List<List<String>> rows = new ArrayList<>(BATCH_SIZE);
    private final boolean end;

    public Batch() {
        this(false);
    }

    private Batch(boolean end) {
        this.end = end;
    }

    public void addRecords(List<String> row){

        if (end || isFull()) {
            throw new IllegalStateException(
                    "No se pueden agregar más registros"
            );
        }

        rows.add(List.copyOf(row));
    }

    public static List<String>  formatRow(String row){
        return List.of(row.replace("\"", "").split(",",-1));
    }

    public boolean isFull(){
        return this.rows.size() == BATCH_SIZE;
    }

    public boolean isEmpty(){
        return this.rows.isEmpty();
    }

    public int size() {
        return this.rows.size();
    }

    public List<List<String>> getRows() {
        return List.copyOf(rows);
    }

    public boolean isEnd() {
        return end;
    }

    public static Batch endSignal() {
        return new Batch(true);
    }
}
