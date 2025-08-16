/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package service;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.Calendar;
import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import netscape.javascript.JSObject;

import util.*;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author supan
 */
@WebServlet(name = "employees", urlPatterns = {"/empService"})
public class employees extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     * @throws java.sql.SQLException
     */

    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, SQLException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
            
        PrintWriter out = response.getWriter();
        JSONObject jsonResult = new JSONObject();
        
        try {
            
            // Todo: Call function
            String func = request.getParameter("func");
            
            switch (func) {
                case "addEmp":
                    jsonResult = addEmployee(request);
                    break;

                case "getAllEmp":
                    jsonResult = getAllEmployees(request);
                    break;
                
                case "getEmp":
                    jsonResult = getEmployee(request);
                    break;

                case "updateEmp":
                    jsonResult = updateEmployee(request);
                    break;

                case "deleteEmp":
                    jsonResult = deleteEmployee(request);
                    break;

                default:
                    throw new IllegalAccessException("function not fond");
            }
            

        } catch (IllegalAccessException e) {
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
        } finally {
            out.print(jsonResult);
            out.flush();
        }
    }

    // Todo: Create employees
    private JSONObject addEmployee(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement insertEmp = null;
    
        try {
            
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
            String[] roles = {"ผู้จัดการ", "เจ้าของร้าน"};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }

            // Todo: Employee data
            String idCard = request.getParameter("idCard");
            String name = request.getParameter("name");
            String surname = request.getParameter("surname");
            String tel = request.getParameter("tel");
            String bDay = request.getParameter("bDay");
            String role = request.getParameter("role");
            String salary = request.getParameter("salary");

            if (!userRole.equals("เจ้าของร้าน") && (role.equals("เจ้าของร้าน") || role.equals("ผู้จัดการ"))) {
                role = "พนักงาน";
            }
            
            // Todo: Password
            Random random = new Random();
            char passDigit0 = (char) ('A' + random.nextInt(26));
            int passDigit1_5 = 11111 + random.nextInt(88889);
            String password = passDigit0 + String.valueOf(passDigit1_5);

            // Todo: ID
            char digit1 = (char) ('A' + random.nextInt(26));

            Date date = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);

            int getHours = cal.get(Calendar.HOUR_OF_DAY) * 3600;
            int getMin = cal.get(Calendar.MINUTE) * 60;
            int getSec = cal.get(Calendar.SECOND);
            int secVal = getHours + getMin + getSec + 12937;

            Calendar start = Calendar.getInstance();
            start.set(cal.get(Calendar.YEAR), 0, 0);
            long diff = cal.getTimeInMillis() - start.getTimeInMillis();
            long oneDay = 1000 * 60 * 60 * 24;
            int day = (int) (diff / oneDay);
            int getYear = cal.get(Calendar.YEAR) - 2000;
            int dateVal = day + getYear + 4856;

            String digit2_3 = Integer.toString(dateVal).substring(0, 2);
            String digit4_6 = Integer.toString(secVal).substring(Integer.toString(secVal).length() - 3);
            String digit7_8 = Integer.toString(secVal).substring(0, 2);
            String digit9_10 = Integer.toString(dateVal).substring(Integer.toString(dateVal).length() - 2);
            String id = digit1 + digit2_3 + digit4_6 + digit7_8 + digit9_10;

            // Todo: Insert to database
            String sql = "INSERT INTO employees(id, id_card, name, surname, tel_no, `b-day`, password, role, salary) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?);";
            insertEmp = connection.prepareStatement(sql);

            insertEmp.setString(1, id);
            insertEmp.setString(2, idCard);
            insertEmp.setString(3, name);
            insertEmp.setString(4, surname);
            insertEmp.setString(5, tel);
            insertEmp.setString(6, bDay);
            insertEmp.setString(7, Auth.hashPassword(password));
            insertEmp.setString(8, role);
            insertEmp.setString(9, salary);

            if (insertEmp.executeUpdate() < 1) {
                throw new SQLException("Failed to insert employee");
            }

            jsonResult.put("status", "success");
            jsonResult.put("id", id);
            jsonResult.put("password", password);
            jsonResult.put("role", role);
    
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (insertEmp != null) { insertEmp.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read all employees
    private JSONObject getAllEmployees(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement empQuery = null;
    
        // Todo: Sql query result
        ResultSet empResult = null;
    
        try {
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
            String userName = (String) session.getAttribute("name");
            String timestamp = (String) session.getAttribute("timestamp");
            String[] roles = {"ผู้จัดการ", "เจ้าของร้าน"};

            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);

            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }

            // Todo: Query Employees
            JSONArray employees = new JSONArray();

            empQuery = connection.prepareStatement("SELECT * FROM employees;");
            empResult = empQuery.executeQuery();

            while (empResult.next()) {
                
                String id = empResult.getString(2);
                String idCard = empResult.getString(3);
                String name = empResult.getString(4);
                String surname = empResult.getString(5);
                String tel = empResult.getString(6);
                String bDay = empResult.getString(7);
                String role = empResult.getString(10);
                String salary = empResult.getString(11);
                
                if (!role.equals("พนักงาน") ? (userRole.equals("เจ้าของร้าน") || userId.equals(id)) : true) {
                    JSONObject employee = new JSONObject();
                    
                    employee.put("id", id);
                    employee.put("idCard", idCard);
                    employee.put("name", name);
                    employee.put("surname", surname);
                    employee.put("tel", tel);
                    employee.put("bDay", bDay);
                    employee.put("role", role);
                    employee.put("salary", salary);
                    employee.put("me", id.equals(userId));
                    
                    employees.put(employee);
                }

            }

            jsonResult.put("status", "success");
            jsonResult.put("data", employees);
            jsonResult.put("name", userName);
            jsonResult.put("role", userRole);
            jsonResult.put("timestamp", timestamp);
    
        } catch (ClassCastException | IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (empQuery != null) { empQuery.close(); }
            if (empResult != null) { empResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read employee
    private JSONObject getEmployee(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement empQuery = null;
    
        // Todo: Sql query result
        ResultSet empResult = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query data from database
            String searchId = request.getParameter("id");

            empQuery = connection.prepareStatement("SELECT * FROM employees WHERE id = BINARY ?");
            empQuery.setString(1, searchId);

            empResult = empQuery.executeQuery();

            if (empResult.next() && (!userRole.equals("พนักงาน") || userId.equals(searchId))) {
                String id = empResult.getString(2);
                String idCard = empResult.getString(3);
                String name = empResult.getString(4);
                String surname = empResult.getString(5);
                String tel = empResult.getString(6);
                String bDay = empResult.getString(7);
                String role = empResult.getString(10);
                String salary = empResult.getString(11);

                JSONObject employee = new JSONObject();
                
                if (!role.equals("พนักงาน") ? (userRole.equals("เจ้าของร้าน") || userId.equals(id)) : true) {
                    
                    employee.put("id", id);
                    employee.put("idCard", idCard);
                    employee.put("name", name);
                    employee.put("surname", surname);
                    employee.put("tel", tel);
                    employee.put("bDay", bDay);
                    employee.put("role", role);
                    employee.put("salary", salary);

                    jsonResult.put("status", "success");
                    jsonResult.put("data", employee);
                    
                } else {
                    throw new SQLException("You don't have permission to access");
                }

            } else {
                throw new SQLException("Employee not fond");
            }
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (empQuery != null) { empQuery.close(); }
            if (empResult != null) { empResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }
    
    // Todo: Update employee
    private JSONObject updateEmployee(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement updateEmp = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
            String[] roles = {"ผู้จัดการ", "เจ้าของร้าน"};

            
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
            
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Employee data
            String id = request.getParameter("id");
            String idCard = request.getParameter("idCard");
            String name = request.getParameter("name");
            String surname = request.getParameter("surname");
            String tel = request.getParameter("tel");
            String bDay = request.getParameter("bDay");
            String role = request.getParameter("role");
            String salary = request.getParameter("salary");
            
            if (!userRole.equals("เจ้าของร้าน") && (role.equals("เจ้าของร้าน") || role.equals("ผู้จัดการ"))) {
                role = "พนักงาน";
            }

            // Todo: Update to database
            String sql = "UPDATE employees SET `id_card` = ?, `name` = ?, `surname` = ?, `tel_no` = ?, `b-day` = ?, `role` = ?, `salary` = ? WHERE `id` = BINARY ?;";
            updateEmp = connection.prepareStatement(sql);

            updateEmp.setString(1, idCard);
            updateEmp.setString(2, name);
            updateEmp.setString(3, surname);
            updateEmp.setString(4, tel);
            updateEmp.setString(5, bDay);
            updateEmp.setString(6, role);
            updateEmp.setString(7, salary);
            updateEmp.setString(8, id);
            
            if (updateEmp.executeUpdate() < 1) {
                throw new SQLException("Failed to update employee");
            }

            jsonResult.put("status", "success");
    
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (updateEmp != null) { updateEmp.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Delete employee
    private JSONObject deleteEmployee(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement deleteEmp = null;
    
        try {
    
            // Todo: Get session  value
            String id = request.getParameter("id");
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {"ผู้จัดการ", "เจ้าของร้าน"};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Delete employee from database
            deleteEmp = connection.prepareStatement("DELETE FROM employees WHERE id = BINARY ?;");
            deleteEmp.setString(1, id);

            if (deleteEmp.executeUpdate() < 1) {
                throw new SQLException("Failed to delete employee");
            } 

            jsonResult = getAllEmployees(request);
            
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (deleteEmp != null) { deleteEmp.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }
    
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            Logger.getLogger(employees.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (SQLException ex) {
            Logger.getLogger(employees.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
