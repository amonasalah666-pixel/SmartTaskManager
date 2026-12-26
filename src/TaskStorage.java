import java.io.*;
import java.time.LocalDate;

public class TaskStorage {
    private static final String FILE_NAME = "tasks_manual_ds.dat";

    public static void saveTasks(Task[] tasks) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(
                        new FileOutputStream(FILE_NAME)))) {

            out.writeInt(tasks.length);

            for (Task task : tasks) {
                out.writeInt(task.getId());
                out.writeUTF(task.getTitle());
                out.writeUTF(task.getDescription());
                out.writeUTF(task.getPriority());
                out.writeUTF(task.getDueDate().toString());
                out.writeBoolean(task.isCompleted());
            }
        }
    }

    public static Task[] loadTasks() throws IOException {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return new Task[0];
        }

        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream(file)))) {

            int count = in.readInt();

            if (count < 0 || count > 100000) {
                throw new IOException("Invalid task file.");
            }

            Task[] tasks = new Task[count];

            for (int i = 0; i < count; i++) {
                int id = in.readInt();
                String title = in.readUTF();
                String description = in.readUTF();
                String priority = in.readUTF();
                LocalDate dueDate = LocalDate.parse(in.readUTF());
                boolean completed = in.readBoolean();

                tasks[i] = new Task(
                        id,
                        title,
                        description,
                        priority,
                        dueDate,
                        completed
                );
            }

            return tasks;
        }
    }
}