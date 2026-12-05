package proyecto.data_queue.out;

import proyecto.data_queue.Queue;
import proyecto.model.YearResult;

public class YearQueue extends Queue<YearResult> {

    public YearQueue(int capacity) {
        super(capacity);
    }
}
