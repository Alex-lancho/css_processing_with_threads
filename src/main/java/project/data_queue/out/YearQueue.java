package project.data_queue.out;

import project.data_queue.Queue;
import project.model.YearResult;

public class YearQueue extends Queue<YearResult> {

    public YearQueue(int capacity) {
        super(capacity);
    }
}
