package proyecto.data_queue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public abstract class Queue<T> {

    private final BlockingQueue<T> queue;

    protected Queue(int capacity){
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    public void put(T data) throws InterruptedException {
        queue.put(data);
    }

    public T take() throws InterruptedException {
        return queue.take();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int remainingCapacity() {
        return queue.remainingCapacity();
    }
}
