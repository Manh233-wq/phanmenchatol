import java.sql.*;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class DatabaseManager {
    // CHÚ Ý: Thay user (sa) và pass (123456) đúng với máy của bạn
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=JavaChatDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; 
    private static final String PASS = "D@t622006"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Lưu tin nhắn vào SQL Server
    public static void saveMessage(String sender, String msg) {
        String sql = "INSERT INTO ChatHistory (Sender, Message) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setNString(1, sender);
            pstmt.setNString(2, msg);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi lưu DB: " + e.getMessage());
        }
    }

    // Tải dữ liệu từ SQL lên bảng JTable trên giao diện Host
    public static void loadDataToTable(DefaultTableModel model) {
        model.setRowCount(0); 
        String sql = "SELECT Sender, Message, TimeSent FROM ChatHistory ORDER BY TimeSent DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Vector row = new Vector();
                row.add(rs.getString("Sender"));
                row.add(rs.getNString("Message"));
                row.add(rs.getTimestamp("TimeSent"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi load DB: " + e.getMessage());
        }
    }
}