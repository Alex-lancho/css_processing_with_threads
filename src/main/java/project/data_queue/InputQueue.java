package project.data_queue;

import project.model.Batch;

public class InputQueue extends Queue<Batch>{

    public InputQueue(int capacity){
        super(capacity);
    }
}
