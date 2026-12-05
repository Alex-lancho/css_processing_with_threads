package proyecto.data_queue.out;

import proyecto.data_queue.Queue;
import proyecto.model.AgeResult;

public class AgeQueue extends Queue<AgeResult> {

    public AgeQueue(int capacity) {
        super(capacity);
    }
}
