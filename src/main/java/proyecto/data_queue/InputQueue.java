package proyecto.data_queue;

import proyecto.model.Batch;

public class InputQueue extends Queue<Batch>{

    public InputQueue(int capacity){
        super(capacity);
    }
}
