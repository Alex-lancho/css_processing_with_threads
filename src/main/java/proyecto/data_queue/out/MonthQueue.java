package proyecto.data_queue.out;

import proyecto.data_queue.Queue;
import proyecto.model.MonthResult;

public class MonthQueue extends Queue<MonthResult> {

    public MonthQueue(int capacity) {
        super(capacity);
    }
}
