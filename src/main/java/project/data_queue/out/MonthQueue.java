package project.data_queue.out;

import project.data_queue.Queue;
import project.model.MonthResult;

public class MonthQueue extends Queue<MonthResult> {

    public MonthQueue(int capacity) {
        super(capacity);
    }
}
