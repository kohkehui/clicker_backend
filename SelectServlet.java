import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

// The @WebServlet annotation routes the URL "http://localhost:9999/clicker/select" exactly to this servlet
@WebServlet("/select")
public class SelectServlet extends HttpServlet {

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
            
        // 1. Set the response MIME type
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        // 2. Retrieve the GET parameter sent by your Android app (?choice=b)
        String choice = request.getParameter("choice");

        if (choice == null || choice.trim().isEmpty()) {
            out.println("Error: No choice received.");
            return;
        }

        // Database connection details
        String url = "jdbc:mysql://localhost:3306/clicker?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        String username = "myuser"; // Change if your MySQL username is different
        String password = "xxxx";     // Insert your MySQL password here

        // 3. Connect to database and execute INSERT
        try {
            // Load the MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(url, username, password)) {
                
                // Use PreparedStatement to prevent SQL injection and handle parameters safely
                String sql = "INSERT INTO responses (questionNo, choice) VALUES (1, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    pstmt.setString(1, choice); // Replaces the '?' with the actual choice
                    int rowsInserted = pstmt.executeUpdate();
                    
                    if (rowsInserted > 0) {
                        out.println("Success! Recorded choice: " + choice);
                    } else {
                        out.println("Failed to record choice.");
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            out.println("Error: MySQL JDBC Driver not found. Did you restart Tomcat?");
            e.printStackTrace(out);
        } catch (SQLException e) {
            out.println("Database Error: " + e.getMessage());
            e.printStackTrace(out);
        }
    }
}