import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/instructor")
public class StatsServlet extends HttpServlet {

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set response to HTML so the browser renders it properly
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        // Database credentials
        String url = "jdbc:mysql://localhost:3306/clicker?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        String username = "myuser"; 
        String password = "xxxx";     

        // Variables to hold the vote counts
        int countA = 0, countB = 0, countC = 0, countD = 0;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(url, username, password)) {
                
                // We reuse this statement for each choice
                String sql = "SELECT count(*) AS total FROM responses WHERE questionNo = 1 AND choice = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    // Count A
                    pstmt.setString(1, "a");
                    ResultSet rsA = pstmt.executeQuery();
                    if (rsA.next()) countA = rsA.getInt("total");

                    // Count B
                    pstmt.setString(1, "b");
                    ResultSet rsB = pstmt.executeQuery();
                    if (rsB.next()) countB = rsB.getInt("total");

                    // Count C
                    pstmt.setString(1, "c");
                    ResultSet rsC = pstmt.executeQuery();
                    if (rsC.next()) countC = rsC.getInt("total");

                    // Count D
                    pstmt.setString(1, "d");
                    ResultSet rsD = pstmt.executeQuery();
                    if (rsD.next()) countD = rsD.getInt("total");
                }
            }
        } catch (Exception e) {
            out.println("<h3>Database Error: " + e.getMessage() + "</h3>");
            return;
        }

        // --- GENERATE THE HTML DASHBOARD ---
        out.println("<html><head>");
        out.println("<title>Instructor Console</title>");
        // This meta tag refreshes the page automatically every 2 seconds!
        out.println("<meta http-equiv='refresh' content='2'>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
        out.println(".bar { height: 20px; background-color: #4CAF50; margin-top: 5px; color: white; text-align: right; padding-right: 5px; }");
        out.println("</style>");
        out.println("</head><body>");

        // 1. Display the Question
        out.println("<h2>Question 1: What is the main benefit of using a PreparedStatement in Java?</h2>");
        out.println("<ul>");
        out.println("<li>A. It makes the code run 10x faster</li>");
        out.println("<li>B. It prevents SQL Injection attacks</li>");
        out.println("<li>C. It automatically creates the database</li>");
        out.println("<li>D. It writes the HTML for you</li>");
        out.println("</ul>");

        out.println("<hr>");

        // 2. Display the Statistics (with simple visual bars)
        out.println("<h2>Live Results:</h2>");
        
        // We multiply the count by 20 pixels just to make the bars visible on the screen
        out.println("<p>Choice A (" + countA + " votes): <div class='bar' style='width:" + (countA * 20 + 20) + "px'>" + countA + "</div></p>");
        out.println("<p>Choice B (" + countB + " votes): <div class='bar' style='width:" + (countB * 20 + 20) + "px'>" + countB + "</div></p>");
        out.println("<p>Choice C (" + countC + " votes): <div class='bar' style='width:" + (countC * 20 + 20) + "px'>" + countC + "</div></p>");
        out.println("<p>Choice D (" + countD + " votes): <div class='bar' style='width:" + (countD * 20 + 20) + "px'>" + countD + "</div></p>");

        out.println("</body></html>");
    }
}