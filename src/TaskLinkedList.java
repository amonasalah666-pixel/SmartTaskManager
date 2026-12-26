public class TaskLinkedList {
    private TaskNode head;
    private TaskNode tail;
    private int size;

    public void addLast(Task task) {
        TaskNode newNode = new TaskNode(task);

        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    public Task findById(int id) {
        TaskNode current = head;

        while (current != null) {
            if (current.data.getId() == id) {
                return current.data;
            }

            current = current.next;
        }

        return null;
    }

    public boolean removeById(int id) {
        if (head == null) {
            return false;
        }

        if (head.data.getId() == id) {
            head = head.next;
            size--;

            if (head == null) {
                tail = null;
            }

            return true;
        }

        TaskNode previous = head;
        TaskNode current = head.next;

        while (current != null) {
            if (current.data.getId() == id) {
                previous.next = current.next;

                if (current == tail) {
                    tail = previous;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }

    public Task[] toArray() {
        Task[] result = new Task[size];

        TaskNode current = head;
        int index = 0;

        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }

        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }
}