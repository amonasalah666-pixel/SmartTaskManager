import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;

public class TaskManagerGUI extends JFrame {
    private final Color BACKGROUND = new Color(18, 18, 30);
    private final Color CARD_COLOR = new Color(30, 30, 48);
    private final Color TEXT_COLOR = new Color(240, 240, 245);
    private final Color PURPLE = new Color(145, 100, 255);
    private final Color RED = new Color(210, 75, 85);
    private final Color GREEN = new Color(55, 160, 115);

    private final TaskManager manager = new TaskManager();
    private final TaskAlgorithms algorithms = new TaskAlgorithms();

    private JLabel totalLabel, pendingLabel, completedLabel;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> priorityFilter;
    private boolean sortedByPriority;

    public TaskManagerGUI() {
        loadSavedTasks();

        setTitle("Smart Task Manager - Manual Data Structures");
        setSize(1100, 750);
        setMinimumSize(new Dimension(850, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(BACKGROUND);

        JLabel title = new JLabel("Smart Task Manager");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        // Dashboard
        JPanel dashboard = new JPanel(new GridLayout(1, 3, 15, 0));
        dashboard.setBackground(BACKGROUND);

        totalLabel = createCard(dashboard, "Total Tasks");
        pendingLabel = createCard(dashboard, "Pending Tasks");
        completedLabel = createCard(dashboard, "Completed Tasks");

        mainPanel.add(dashboard, BorderLayout.NORTH);

        // Search and filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(BACKGROUND);

        searchField = new JTextField(16);
        searchField.setToolTipText("Search by title or description");

        JButton searchButton = createButton("Search", PURPLE);
        JButton showAllButton = createButton("Show All", GREEN);

        priorityFilter = new JComboBox<>(
                new String[]{"All Priorities", "High", "Medium", "Low"}
        );

        JButton filterButton = createButton("Filter", PURPLE);
        JButton sortButton = createButton(
                "Sort by Priority",
                new Color(80, 110, 190)
        );

        filterPanel.add(createLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(showAllButton);
        filterPanel.add(createLabel("Priority:"));
        filterPanel.add(priorityFilter);
        filterPanel.add(filterButton);
        filterPanel.add(sortButton);

        // Tasks table
        String[] columns = {
                "ID", "Title", "Priority", "Due Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(30);
        taskTable.setBackground(CARD_COLOR);
        taskTable.setForeground(TEXT_COLOR);
        taskTable.setGridColor(new Color(60, 60, 80));
        taskTable.setSelectionBackground(PURPLE);
        taskTable.setSelectionForeground(Color.WHITE);

        taskTable.getTableHeader().setBackground(PURPLE);
        taskTable.getTableHeader().setForeground(Color.WHITE);
        taskTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(BACKGROUND);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actions.setBackground(BACKGROUND);

        JButton addButton = createButton("+ Add Task", PURPLE);
        JButton editButton = createButton(
                "Edit Task",
                new Color(80, 110, 190)
        );
        JButton deleteButton = createButton("Delete Task", RED);
        JButton completeButton = createButton("Complete / Undo", GREEN);

        JButton nextImportantButton = createButton(
                "Next Important Task",
                new Color(190, 125, 45)
        );

        JButton nextQueueButton = createButton(
                "Next in Queue",
                new Color(40, 135, 150)
        );

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(completeButton);
        actions.add(nextImportantButton);
        actions.add(nextQueueButton);

        mainPanel.add(actions, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> showTaskDialog(null));
        editButton.addActionListener(e -> editSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> toggleSelectedTask());

        nextImportantButton.addActionListener(
                e -> showNextImportantTask()
        );

        nextQueueButton.addActionListener(
                e -> showNextQueueTask()
        );

        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        filterButton.addActionListener(e -> refreshTable());
        priorityFilter.addActionListener(e -> refreshTable());

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            priorityFilter.setSelectedIndex(0);
            sortedByPriority = false;
            refreshTable();
        });

        sortButton.addActionListener(e -> {
            sortedByPriority = true;
            refreshTable();
        });

        updateDashboard();
        refreshTable();

        setVisible(true);
    }

    // Load tasks from file.
    private void loadSavedTasks() {
        try {
            Task[] saved = TaskStorage.loadTasks();

            for (Task task : saved) {
                manager.addTask(task);
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Could not load saved tasks: " + ex.getMessage()
            );
        }
    }

    // Save tasks to file.
    private void saveTasks() {
        try {
            TaskStorage.saveTasks(manager.getAllTasks());

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save tasks: " + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_COLOR);
        return label;
    }

    // Create dashboard cards.
    private JLabel createCard(JPanel panel, String heading) {
        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel(heading);
        title.setForeground(Color.LIGHT_GRAY);
        title.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel value = new JLabel("0");
        value.setForeground(PURPLE);
        value.setFont(new Font("Arial", Font.BOLD, 30));

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(value);

        panel.add(card);

        return value;
    }

    // Create styled buttons.
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Add or edit a task.
    private void showTaskDialog(Task existingTask) {
        boolean editing = existingTask != null;

        JTextField titleField = new JTextField(
                editing ? existingTask.getTitle() : ""
        );

        JTextField descriptionField = new JTextField(
                editing ? existingTask.getDescription() : ""
        );

        JComboBox<String> priorityBox = new JComboBox<>(
                new String[]{"High", "Medium", "Low"}
        );

        JTextField dateField = new JTextField(
                editing
                        ? existingTask.getDueDate().toString()
                        : LocalDate.now().toString()
        );

        if (editing) {
            priorityBox.setSelectedItem(existingTask.getPriority());
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

        form.add(new JLabel("Task Title:"));
        form.add(titleField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Priority:"));
        form.add(priorityBox);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        form.add(dateField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                editing ? "Edit Task" : "Add New Task",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String title = titleField.getText().trim();
        String description = descriptionField.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Task title cannot be empty!"
            );
            return;
        }

        try {
            String priority = (String) priorityBox.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            if (editing) {
                manager.editTask(
                        existingTask.getId(),
                        title,
                        description,
                        priority,
                        date
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Task updated successfully!"
                );

            } else {
                manager.addTask(
                        new Task(
                                manager.getNextId(),
                                title,
                                description,
                                priority,
                                date
                        )
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Task added successfully!"
                );
            }

            saveTasks();
            refreshAll();

        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date! Use YYYY-MM-DD.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Get selected task from table.
    private Task getSelectedTask() {
        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task first!"
            );

            return null;
        }

        int modelRow = taskTable.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        return manager.findTaskById(id);
    }

    private void editSelectedTask() {
        Task task = getSelectedTask();

        if (task != null) {
            showTaskDialog(task);
        }
    }

    private void deleteSelectedTask() {
        Task task = getSelectedTask();

        if (task == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Delete this task?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            manager.deleteTask(task.getId());

            saveTasks();
            refreshAll();
        }
    }

    private void toggleSelectedTask() {
        Task task = getSelectedTask();

        if (task == null) {
            return;
        }

        manager.toggleTaskStatus(task.getId());

        saveTasks();
        refreshAll();

        JOptionPane.showMessageDialog(
                this,
                task.isCompleted()
                        ? "Task marked Completed."
                        : "Task marked Pending."
        );
    }

    // Show highest-priority pending task.
    private void showNextImportantTask() {
        Task task = algorithms.highestPriorityPending(
                manager.getAllTasks()
        );

        if (task == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no pending tasks."
            );

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    task.toString(),
                    "Next Important Task",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Show the first task in the FIFO queue.
    private void showNextQueueTask() {
        Task task = manager.getNextPendingTask();

        if (task == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "The pending queue is empty."
            );

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    task.toString(),
                    "Next Task in FIFO Queue",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Apply search, filter, and sorting.
    private Task[] getFilteredTasks() {
        Task[] result = manager.getAllTasks();

        String keyword = searchField.getText().trim();

        if (!keyword.isEmpty()) {
            result = algorithms.linearSearch(result, keyword);
        }

        result = algorithms.filterByPriority(
                result,
                (String) priorityFilter.getSelectedItem()
        );

        if (sortedByPriority) {
            result = algorithms.insertionSort(result);
        }

        return result;
    }

    // Refresh table data.
    private void refreshTable() {
        tableModel.setRowCount(0);

        for (Task task : getFilteredTasks()) {
            tableModel.addRow(
                    new Object[]{
                            task.getId(),
                            task.getTitle(),
                            task.getPriority(),
                            task.getDueDate(),
                            task.isCompleted()
                                    ? "Completed"
                                    : "Pending"
                    }
            );
        }
    }

    // Update dashboard numbers.
    private void updateDashboard() {
        totalLabel.setText(
                String.valueOf(manager.getTotalTasks())
        );

        pendingLabel.setText(
                String.valueOf(manager.getPendingTasks())
        );

        completedLabel.setText(
                String.valueOf(manager.getCompletedTasks())
        );
    }

    private void refreshAll() {
        refreshTable();
        updateDashboard();
    }
}