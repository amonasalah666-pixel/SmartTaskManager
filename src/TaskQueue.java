
public class TaskQueue {
    private QueueNode front;
    private QueueNode rear;
    private int size;
    // Constructor
    public TaskQueue() {
        front = null;
        rear = null;
        size = 0;
    }
    // Check if queue is empty
    public boolean isEmpty() {
        return front == null;
    }
    // Add task at the rear
    public void enqueue(Task task) {

        QueueNode newNode = new QueueNode(task);

        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }

        size++;
    }
    // Remove and return the front task
    public Task dequeue() {

        if (isEmpty()) {
            return null;
        }

        Task removedTask = front.data;

        front = front.next;

        if (front == null) {
            rear = null;
        }

        size--;

        return removedTask;
    }
    // Return front task without removing it
    public Task peek() {

        if (isEmpty()) {
            return null;
        }
        return front.data;
    }
    // Return number of tasks
    public int getSize() {
        return size;
    }

    // Remove a task using its ID
    public void removeById(int id) {

        if (isEmpty()) {
            return;
        }

        if (front.data.getId() == id) {
            dequeue();
            return;
        }

        QueueNode current = front;

        while (current.next != null) {

            if (current.next.data.getId() == id) {

                current.next = current.next.next;

                if (current.next == null) {
                    rear = current;
                }

                size--;
                return;
            }

            current = current.next;
        }
    }

    // Convert queue tasks to an array
    public Task[] toArray() {

        Task[] tasks = new Task[size];

        QueueNode current = front;
        int index = 0;

        while (current != null) {

            tasks[index] = current.data;

            current = current.next;
            index++;
        }
        return tasks;
    }
}
