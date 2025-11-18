import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class SqlTaskStorage implements TaskStorage {

    // CHUỖI KẾT NỐI SỬ DỤNG WINDOWS AUTHENTICATION
    // Lưu ý: Thay đổi serverName nếu không phải là 'localhost'
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=TodoApp;integratedSecurity=true;trustServerCertificate=true;";

    // ========================================
    // Kết nối CSDL
    // ========================================
    private Connection getConnection() throws SQLException {
        // Kết nối không cần user/pass nhờ integratedSecurity=true
        return DriverManager.getConnection(DB_URL);
    }

    // ========================================
    // LOAD: Tải danh sách tác vụ từ CSDL
    // ========================================
    @Override
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT Id, Name, Description, CreateDate, DateDeadline, TimeDeadline, Priority, Status FROM Tasks ORDER BY DateDeadline, TimeDeadline";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Lấy dữ liệu từ ResultSet
                int id = rs.getInt("Id");
                String name = rs.getString("Name");
                String description = rs.getString("Description");

                // Chuyển đổi kiểu dữ liệu SQL sang Java Time API
                LocalDateTime createdDate = rs.getTimestamp("CreateDate").toLocalDateTime();
                LocalDate dateDeadline = rs.getDate("DateDeadline").toLocalDate();
                String timeDeadline = rs.getString("TimeDeadline");
                Task.Priority priority = Task.Priority.valueOf(rs.getString("Priority"));
                String status = rs.getString("Status");

                // Tạo đối tượng Task sử dụng Constructor mới (có ID)
                Task task = new Task(id, name, description, dateDeadline, timeDeadline, priority);

                // Set lại các giá trị Load từ CSDL
                task.setCreatedDate(createdDate);
                task.setStatus(status);
                tasks.add(task);
            }

        } catch (SQLException e) {
            System.err.println("Error loading tasks from SQL Server. Check JDBC driver/DLL setup and SQL permissions.");
            e.printStackTrace();
        }
        return tasks;
    }

    // ========================================
    // ADD: Thêm tác vụ mới vào CSDL
    // ========================================
    @Override
    public int addTasks(Task task) {
        // Sử dụng PreparedStatement để bảo mật và lấy ID tự sinh
        String sql = "INSERT INTO Tasks (Name, Description, CreateDate, DateDeadline, TimeDeadline, Priority, Status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        int newId = -1;

        try (Connection conn = getConnection();
             // Thêm Statement.RETURN_GENERATED_KEYS để lấy ID
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, task.getName());
            ps.setString(2, task.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(task.getCreatedDate()));
            ps.setDate(4, Date.valueOf(task.getDateDeadline()));
            ps.setString(5, task.getTimeDeadline());
            ps.setString(6, task.getPriority().name());
            ps.setString(7, task.getStatus());

            ps.executeUpdate();

            // Lấy ID tự sinh từ CSDL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    newId = rs.getInt(1);
                    task.setId(newId); // Cập nhật ID cho đối tượng Java
                }
            }

        } catch (SQLException e) {
            System.err.println("Error adding task to SQL Server: " + e.getMessage());
        }
        return newId;
    }

    // ========================================
    // DELETE: Xóa tác vụ theo ID
    // ========================================
    @Override
    public void deleteTasks(int taskId) {
        String sql = "DELETE FROM Tasks WHERE Id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error deleting task from SQL Server: " + e.getMessage());
        }
    }

    // ========================================
    // UPDATE: Cập nhật thông tin tác vụ
    // ========================================
    @Override
    public void updateTasks(Task task) {
        // KHÔNG CẬP NHẬT CreateDate vì nó không thay đổi
        String sql = "UPDATE Tasks SET Name=?, Description=?, DateDeadline=?, TimeDeadline=?, Priority=?, Status=? WHERE Id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.getName());
            ps.setString(2, task.getDescription());
            ps.setDate(3, Date.valueOf(task.getDateDeadline()));
            ps.setString(4, task.getTimeDeadline());
            ps.setString(5, task.getPriority().name());
            ps.setString(6, task.getStatus());
            ps.setInt(7, task.getId()); // Điều kiện WHERE

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating task in SQL Server: " + e.getMessage());
        }
    }
}