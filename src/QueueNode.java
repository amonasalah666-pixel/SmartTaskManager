public class QueueNode {
    Task data;
    QueueNode next;

    public QueueNode(Task data) {
        this.data = data;
        this.next = null;
    }
}