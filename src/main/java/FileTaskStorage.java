import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.time.LocalDateTime;
public class FileTaskStorage implements TaskStorage {
    private final String filePath;

    public FileTaskStorage(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return tasks;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 7) {
                    String name = parts[0];
                    String description = parts[1].replace("\\n", "\n");
                    LocalDateTime createdDate = LocalDateTime.parse(parts[2]);
                    LocalDate dateDeadline = LocalDate.parse(parts[3]);
                    String timeDeadline = parts[4];
                    Task.Priority priority = Task.Priority.valueOf(parts[5]);
                    String status = parts[6];
                    Task task = new Task(name, description, dateDeadline, timeDeadline, priority);
                    task.setCreatedDate(createdDate);
                    task.setStatus(status);
                    tasks.add(task);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }
    @Override
    public void updateTasks(Task task) {
        List<Task> tasks = loadTasks();
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (t.getId() == task.getId()) {
                tasks.set(i, task);
                break;
            }
        }
        saveTasks(tasks);
    }

    @Override
    public void deleteTasks(int taskId) {
        List<Task> tasks = loadTasks();
        tasks.removeIf(t -> t.getId() == taskId);
        saveTasks(tasks);
    }


    @Override
    public int addTasks(Task task) {
        List<Task> tasks = loadTasks();
        tasks.add(task);
        saveTasks(tasks);
        return tasks.size();
    }

    private void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Task t : tasks) {
                String safeDescription = t.getDescription().replaceAll("\n", "\\n");
                writer.write(
                        t.getName() + "|" + safeDescription + "|" + t.getCreatedDate() + "|" + t.getDateDeadline() + "|" + t.getTimeDeadline() + "|" + t.getPriority().name() + "|" + t.getStatus()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }
}
