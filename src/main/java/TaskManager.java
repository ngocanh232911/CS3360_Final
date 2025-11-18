import java.util.*;

public class TaskManager {
    private List<Task> listTasks;
    private final TaskStorage storage; // Giữ nguyên TaskStorage interface

    // ========================================
    // Constructor
    // ========================================
    public TaskManager (){
        this.storage = new SqlTaskStorage(); // <--- DÙNG SQL
        this.listTasks = new ArrayList<>();
        loadTasks();
    }

    // ========================================
    // Get all Tasks
    // ========================================
    public List<Task> getAllTasks() {

        return listTasks;
    }


    // ========================================
    // Save tasks (Không dùng nữa, nhưng giữ để tránh lỗi)
    // ========================================
    public void saveTasks(){
        // storage.saveTasks(listTasks); // Phương thức này đã bị bỏ, không gọi nữa.
    }


    // ========================================
    // Load tasks from SQL
    // ========================================
    public void loadTasks(){
        listTasks.clear();
        listTasks.addAll(storage.loadTasks());
    }


    // ========================================
    // Add a new task (Sử dụng SQL INSERT)
    // ========================================
    public void addTask(Task newTask){
        storage.addTasks(newTask); // Thêm vào CSDL
        loadTasks(); // Tải lại để cập nhật danh sách và có ID mới
    }


    // ========================================
    // Delete a task (Sử dụng SQL DELETE)
    // ========================================
    public void deleteTask(int index){
        if (index >= 0 && index < listTasks.size()){
            int taskId = listTasks.get(index).getId(); // Lấy ID CSDL
            listTasks.remove(index); // Xóa khỏi danh sách hiện tại
            storage.deleteTasks(taskId); // Xóa khỏi CSDL
            loadTasks(); // Tải lại để đảm bảo đồng bộ
        }
    }


    // ========================================
    // Edit a task's information (Sử dụng SQL UPDATE)
    // ========================================
    public void editTask(int index, Task newTask){
        if (index >= 0 && index < listTasks.size()){
            // Lấy ID CSDL cũ và gán cho task mới
            newTask.setId(listTasks.get(index).getId());

            listTasks.remove(index); // Xóa khỏi danh sách hiện tại
            listTasks.add(index, newTask); // Thêm lại vào vị trí cũ (hoặc chỉ cần load lại)

            storage.updateTasks(newTask); // Cập nhật CSDL
            loadTasks(); // Tải lại để đảm bảo đồng bộ
        }
    }


    // ========================================
    // Mark task as completed (Sử dụng SQL UPDATE)
    // ========================================
    public void markAsCompleted(int index){
        if (index >= 0 && index < listTasks.size()){
            Task taskToUpdate = listTasks.get(index);
            taskToUpdate.setStatus("Done");
            storage.updateTasks(taskToUpdate); // Cập nhật trạng thái trong CSDL
            loadTasks(); // Tải lại
        }
    }


    // ========================================
    // Sort tasks by deadline
    // ========================================
    public void sortByDeadline(){
        listTasks.sort(Comparator.comparing(Task::getDeadline));

    }


    // ========================================
    // Sort tasks by priority
    // ========================================
    public void sortByPriority(){
        listTasks.sort(Comparator.comparing(Task::getPriority).reversed());     // HIGH > MEDIUM > LOW
    }

}