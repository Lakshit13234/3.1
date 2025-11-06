/********************************************************************************************
* FULL JAVA WEB PROJECT
* USING JDBC + SERVLET + JSP + MVC + DATABASE INTEGRATION
********************************************************************************************/

/* =========================================================================================
   🗄️  SECTION 1: SQL SCRIPT  (Run this in MySQL)
   =========================================================================================
CREATE DATABASE company_db;
USE company_db;

CREATE TABLE Employee (
    EmpID INT PRIMARY KEY AUTO_INCREMENT,
    Name VARCHAR(100),
    Age INT,
    Salary DOUBLE
);

CREATE TABLE Product (
    ProductID INT PRIMARY KEY AUTO_INCREMENT,
    ProductName VARCHAR(100),
    Price DOUBLE,
    Quantity INT
);

CREATE TABLE Student (
    StudentID INT PRIMARY KEY AUTO_INCREMENT,
    Name VARCHAR(100),
    Department VARCHAR(50),
    Marks DOUBLE
);

CREATE TABLE Attendance (
    AttendanceID INT PRIMARY KEY AUTO_INCREMENT,
    StudentID INT,
    Date DATE,
    Status VARCHAR(10),
    FOREIGN KEY (StudentID) REFERENCES Student(StudentID)
);

INSERT INTO Employee (Name, Age, Salary) VALUES 
('Alice', 25, 55000),
('Bob', 30, 72000),
('Ravi', 22, 40000);

INSERT INTO Product (ProductName, Price, Quantity) VALUES 
('Laptop', 65000, 10),
('Mouse', 800, 50);

INSERT INTO Student (Name, Department, Marks) VALUES 
('Ravi', 'CSE', 82),
('Mira', 'ECE', 68);
========================================================================================= */


/* =========================================================================================
   ☕ SECTION 2: JAVA BACKEND CLASSES (MODEL + DAO + DB CONNECTION)
   ========================================================================================= */

import java.sql.*;
import java.util.*;
import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

/*** Database Connection Utility ***/
class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/company_db";
    private static final String USER = "root";
    private static final String PASS = "root";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

/*** Employee Model ***/
class Employee {
    private int empID;
    private String name;
    private int age;
    private double salary;

    public Employee(int empID, String name, int age, double salary) {
        this.empID = empID;
        this.name = name;
        this.age = age;
        this.salary = salary;
    }
    public int getEmpID() { return empID; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getSalary() { return salary; }

    @Override
    public String toString() {
        return empID + " - " + name + " - " + age + " - " + salary;
    }
}

/*** Employee DAO ***/
class EmployeeDAO {
    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Employee")) {
            while (rs.next()) {
                list.add(new Employee(
                    rs.getInt("EmpID"),
                    rs.getString("Name"),
                    rs.getInt("Age"),
                    rs.getDouble("Salary")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void addEmployee(String name, int age, double salary) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Employee (Name, Age, Salary) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setDouble(3, salary);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}


/* =========================================================================================
   🚀 SECTION 3: JAVA SERVLETS (Controllers)
   ========================================================================================= */

/*** Login Servlet ***/
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String user = req.getParameter("username");
        String pass = req.getParameter("password");

        if ("admin".equals(user) && "1234".equals(pass)) {
            out.println("<h2>Welcome, " + user + "!</h2>");
            out.println("<a href='employee'>View Employees</a><br>");
            out.println("<a href='attendance.jsp'>Mark Attendance</a>");
        } else {
            out.println("<h3>Invalid credentials. Try again!</h3>");
        }
    }
}

/*** Employee Servlet ***/
public class EmployeeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();
        EmployeeDAO dao = new EmployeeDAO();
        List<Employee> empList = dao.getAllEmployees();

        empList.sort((e1, e2) -> Double.compare(e2.getSalary(), e1.getSalary()));

        out.println("<h2>Employee List (Sorted by Salary Desc)</h2>");
        out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Age</th><th>Salary</th></tr>");
        for (Employee e : empList) {
            out.println("<tr><td>" + e.getEmpID() + "</td><td>" + e.getName() + "</td><td>" +
                        e.getAge() + "</td><td>" + e.getSalary() + "</td></tr>");
        }
        out.println("</table>");
    }
}

/*** Attendance Servlet ***/
public class AttendanceServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        int sid = Integer.parseInt(req.getParameter("studentID"));
        String date = req.getParameter("date");
        String status = req.getParameter("status");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Attendance (StudentID, Date, Status) VALUES (?, ?, ?)")) {
            ps.setInt(1, sid);
            ps.setString(2, date);
            ps.setString(3, status);
            ps.executeUpdate();
            out.println("<h3>Attendance Recorded Successfully!</h3>");
        } catch (Exception e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}


/* =========================================================================================
   🌐 SECTION 4: HTML + JSP (View Layer)
   ========================================================================================= */

/*** login.html ***/
String loginHTML = """
<!DOCTYPE html>
<html>
<head><title>Login</title></head>
<body>
<h2>User Login</h2>
<form action="login" method="post">
    Username: <input type="text" name="username"><br><br>
    Password: <input type="password" name="password"><br><br>
    <input type="submit" value="Login">
</form>
</body>
</html>
""";

/*** attendance.jsp ***/
String attendanceJSP = """
<%@ page language="java" %>
<html>
<head><title>Student Attendance</title></head>
<body>
<h2>Mark Attendance</h2>
<form action="attendance" method="post">
    Student ID: <input type="text" name="studentID"><br><br>
    Date: <input type="date" name="date"><br><br>
    Status: 
    <select name="status">
        <option value="Present">Present</option>
        <option value="Absent">Absent</option>
    </select><br><br>
    <input type="submit" value="Submit Attendance">
</form>
</body>
</html>
""";


/* =========================================================================================
   ⚙️ SECTION 5: WEB.XML (Servlet Configuration)
   ========================================================================================= */

String webXML = """
<web-app>
    <servlet>
        <servlet-name>LoginServlet</servlet-name>
        <servlet-class>LoginServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>LoginServlet</servlet-name>
        <url-pattern>/login</url-pattern>
    </servlet-mapping>

    <servlet>
        <servlet-name>EmployeeServlet</servlet-name>
        <servlet-class>EmployeeServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>EmployeeServlet</servlet-name>
        <url-pattern>/employee</url-pattern>
    </servlet-mapping>

    <servlet>
        <servlet-name>AttendanceServlet</servlet-name>
        <servlet-class>AttendanceServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>AttendanceServlet</servlet-name>
        <url-pattern>/attendance</url-pattern>
    </servlet-mapping>
</web-app>
""";

/********************************************************************************************
* END OF PROJECT
* Files included:
* 1️⃣ SQL Script for Database
* 2️⃣ Java Backend Classes (DBConnection, Model, DAO)
* 3️⃣ Servlets for Login, Employee, and Attendance
* 4️⃣ Frontend (HTML + JSP)
* 5️⃣ web.xml Configuration
********************************************************************************************/
