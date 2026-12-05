package project.data_queue.out;

import project.data_queue.Queue;
import project.model.AgeResult;

public class AgeQueue extends Queue<AgeResult> {

    public AgeQueue(int capacity) {
        super(capacity);
    }
}
