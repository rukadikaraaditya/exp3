//package MyPackage;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.IOException;
//
///**
// * Servlet implementation class MyServlet
// */
//@WebServlet("/MyServlet")
//public class MyServlet extends HttpServlet {
//	private static final long serialVersionUID = 1L;
//       
//    /**
//     * @see HttpServlet#HttpServlet()
//     */
//    public MyServlet() {
//        super();
//        // TODO Auto-generated constructor stub
//    }
//
//	/**
//	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
//	 */
//	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//		// TODO Auto-generated method stub
//		response.getWriter().append("Served at: ").append(request.getContextPath());
//	}
//
//	/**
//	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
//	 */
//	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//		// TODO Auto-generated method stub
//		doGet(request, response);
//	}
//
//}


package MyPackage;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/MyServlet")
public class MyServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String roll_no = request.getParameter("roll_no");
        String first_name = request.getParameter("first_name");
        String last_name = request.getParameter("last_name");
        String academic_year = request.getParameter("academic_year");
        String gender = request.getParameter("gender");
        String[] qualification = request.getParameterValues("qualification");

        // Combine qualifications into a single string
        StringBuilder qual = new StringBuilder();
        if (qualification != null) {
            for (String q : qualification) {
                qual.append(q).append(" ");
            }
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3307/studentdb", "root", "@Einstein143150");

            // Check if student already exists
            PreparedStatement psCheck = con.prepareStatement("SELECT * FROM student WHERE roll_no=?");
            psCheck.setString(1, roll_no);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                out.println("<h3 style='color:red;'>This student is already registered.</h3>");
            } else {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO student(roll_no, first_name, last_name, academic_year, gender, qualification) VALUES(?,?,?,?,?,?)");
                ps.setString(1, roll_no);
                ps.setString(2, first_name);
                ps.setString(3, last_name);
                ps.setString(4, academic_year);
                ps.setString(5, gender);
                ps.setString(6, qual.toString().trim());

                int i = ps.executeUpdate();
                if (i > 0) {
                    out.println("<h3 style='color:green;'>Student successfully registered!</h3>");
                } else {
                    out.println("<h3 style='color:red;'>Error while registering student.</h3>");
                }
                ps.close();
            }

            con.close();
        } catch (Exception e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace(out);
        }
    }
}

