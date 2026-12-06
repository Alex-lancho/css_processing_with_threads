package project.data_queue.out;

import project.data_queue.Queue;
import project.model.ProcessResult;

public class MonthQueue extends Queue<ProcessResult> {

    public MonthQueue(int capacity) {
        super(capacity);
    }
}
