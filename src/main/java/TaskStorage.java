import java.util.List;

public interface TaskStorage {
    List<Task> loadTasks();

    int addTasks(Task task);
    void updateTasks(Task task);
    void deleteTasks(int taskId);
}