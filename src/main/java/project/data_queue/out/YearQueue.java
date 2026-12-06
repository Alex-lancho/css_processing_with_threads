package project.data_queue.out;

import project.data_queue.Queue;
import project.model.ProcessResult;

public class YearQueue extends Queue<ProcessResult> {

    public YearQueue(int capacity) {
        super(capacity);
    }
}
