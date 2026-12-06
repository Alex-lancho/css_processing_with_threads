package project.data_queue.out;

import project.data_queue.Queue;
import project.model.ProcessResult;

public class AgeQueue extends Queue<ProcessResult> {

    public AgeQueue(int capacity) {
        super(capacity);
    }
}
