public class TaskAlgorithms {

    // Linear Search
    public Task[] linearSearch(Task[] tasks, String keyword) {
        if (tasks == null || keyword == null) {
            return new Task[0];
        }

        String key = keyword.trim().toLowerCase();

        if (key.isEmpty()) {
            return tasks;
        }

        Task[] temp = new Task[tasks.length];
        int count = 0;

        for (Task task : tasks) {
            if (task.getTitle().toLowerCase().contains(key)
                    || task.getDescription().toLowerCase().contains(key)) {
                temp[count++] = task;
            }
        }

        return copyFirst(temp, count);
    }

    // Insertion Sort: High, then Medium, then Low.
    public Task[] insertionSort(Task[] tasks) {
        Task[] sorted = new Task[tasks.length];

        for (int i = 0; i < tasks.length; i++) {
            sorted[i] = tasks[i];
        }

        for (int i = 1; i < sorted.length; i++) {
            Task current = sorted[i];
            int j = i - 1;

            while (j >= 0 &&
                    priorityRank(sorted[j].getPriority()) >
                            priorityRank(current.getPriority())) {

                sorted[j + 1] = sorted[j];
                j--;
            }

            sorted[j + 1] = current;
        }

        return sorted;
    }

    // Filter tasks by priority.
    public Task[] filterByPriority(Task[] tasks, String priority) {
        if ("All Priorities".equals(priority)) {
            return tasks;
        }

        Task[] temp = new Task[tasks.length];
        int count = 0;

        for (Task task : tasks) {
            if (task.getPriority().equalsIgnoreCase(priority)) {
                temp[count++] = task;
            }
        }

        return copyFirst(temp, count);
    }

    private int priorityRank(String priority) {
        if ("High".equalsIgnoreCase(priority)) {
            return 1;
        }

        if ("Medium".equalsIgnoreCase(priority)) {
            return 2;
        }

        return 3;
    }

    private Task[] copyFirst(Task[] source, int count) {
        Task[] result = new Task[count];

        for (int i = 0; i < count; i++) {
            result[i] = source[i];
        }

        return result;
    }

    // Find the highest-priority pending task.
    public Task highestPriorityPending(Task[] tasks) {
        Task[] pending = new Task[tasks.length];
        int count = 0;

        for (Task task : tasks) {
            if (!task.isCompleted()) {
                pending[count++] = task;
            }
        }

        if (count == 0) {
            return null;
        }

        Task[] sorted = insertionSort(copyFirst(pending, count));

        return sorted[0];
    }
}