public class TaskManager {
    private final TaskLinkedList tasks = new TaskLinkedList();
    private final TaskQueue pendingQueue = new TaskQueue();

    public void addTask(Task task) {
        if (task == null || findTaskById(task.getId()) != null) {
            return;
        }

        tasks.addLast(task);

        if (!task.isCompleted()) {
            pendingQueue.enqueue(task);
        }
    }

    public Task findTaskById(int id) {
        return tasks.findById(id);
    }

    public boolean editTask(int id, String title, String description,
                            String priority, java.time.LocalDate dueDate) {
        Task task = findTaskById(id);

        if (task == null) {
            return false;
        }

        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setDueDate(dueDate);

        return true;
    }

    public boolean deleteTask(int id) {
        pendingQueue.removeById(id);
        return tasks.removeById(id);
    }

    public boolean toggleTaskStatus(int id) {
        Task task = findTaskById(id);

        if (task == null) {
            return false;
        }

        task.setCompleted(!task.isCompleted());

        if (task.isCompleted()) {
            pendingQueue.removeById(id);
        } else {
            pendingQueue.enqueue(task);
        }

        return true;
    }

    public Task[] getAllTasks() {
        return tasks.toArray();
    }

    public Task[] getPendingQueue() {
        return pendingQueue.toArray();
    }

    public Task getNextPendingTask() {
        return pendingQueue.peek();
    }

    public Task callNextPendingTask() {
        return pendingQueue.dequeue();
    }

    public int getTotalTasks() {
        return tasks.size();
    }

    public int getCompletedTasks() {
        int count = 0;

        for (Task task : tasks.toArray()) {
            if (task.isCompleted()) {
                count++;
            }
        }

        return count;
    }

    public int getPendingTasks() {
        return getTotalTasks() - getCompletedTasks();
    }

    public int getNextId() {
        int max = 0;

        for (Task task : tasks.toArray()) {
            if (task.getId() > max) {
                max = task.getId();
            }
        }

        return max + 1;
    }
}