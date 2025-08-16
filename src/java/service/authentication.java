package service;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.*;
import util.*;
import org.json.JSONObject;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.NoSuchElementException;

import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "authentication", urlPatterns = {"/authService"})
public class authentication extends HttpServlet {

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
                case "login":
                    jsonResult = login(request);
                    break;

                case "checkAuth":
                    jsonResult = checkAuth(request);
                    break;
            
                case "logout":
                    jsonResult = logout(request);
                    break;
            
                case "changePassword":
                    jsonResult = changePassword(request);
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

    // Todo: Set session
    private void setSession(HttpServletRequest request, String key, String Value) {
        HttpSession session = request.getSession();
        
        session.setAttribute(key, Value);
    }

    // Todo: Login
    private JSONObject login(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
        
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();

        // Todo: Create sql statement
        PreparedStatement queryEmp = null;
        PreparedStatement insertLog = null;
        PreparedStatement queryLog = null;
        
        // Todo: Sql query result
        ResultSet empResult = null;
        ResultSet logResult = null;
        
        try {
            logout(request);

            // Todo: Get parameter
            String employeeId = request.getParameter("username");
            String password = request.getParameter("password");

            // Todo: Query data from database
            queryEmp = connection.prepareStatement("SELECT name, password, role, new_user FROM employees WHERE id = BINARY ?");
            queryEmp.setString(1, employeeId);

            empResult = queryEmp.executeQuery();
            
            // Todo: Check Authentication
            if (empResult.next() && Auth.checkPassword(password, empResult.getString(2))) {
                
                // Todo: Insert login history to database
                insertLog = connection.prepareStatement("INSERT INTO login_log(emp_id, role) VALUES(?, ?);");
                insertLog.setString(1, employeeId);
                insertLog.setString(2, empResult.getString(3));
                
                if (insertLog.executeUpdate() > 0) {
                    
                    String querySql = "select token, date_start from login_log WHERE emp_id = ? AND date_end IS NULL ORDER BY date_start DESC LIMIT 1";
                    queryLog = connection.prepareStatement(querySql);
                    queryLog.setString(1, employeeId);
                    logResult = queryLog.executeQuery();
                    
                    
                    if (logResult.next()) {
                        
                        // Todo: Set result
                        jsonResult.put("status", "success");
                        jsonResult.put("newUser", empResult.getString(4));

                        // Todo: Set session
                        setSession(request, "emp_id", employeeId);
                        setSession(request, "name", empResult.getString(1));
                        setSession(request, "role", empResult.getString(3));

                        setSession(request, "token", logResult.getString(1));
                        setSession(request, "timestamp", logResult.getString(2));
                        
                        session.setMaxInactiveInterval(10 * 60 * 60); // หมดอายุใน 10 ชม.
                        
                    } 
                    
                }
                
            } else {
                throw new IllegalArgumentException("Username or password is incorrect");
            }

            
        } catch (IllegalArgumentException | SQLException e) {

            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        } finally {
            
            if (queryEmp != null) { queryEmp.close(); }
            if (insertLog != null) { insertLog.close(); }
            if (queryLog != null) { queryLog.close(); }

            if (empResult != null) { empResult.close(); }
            if (logResult != null) { logResult.close(); }
            
            connection.close();
        }
        
        return jsonResult;
    }

    // Todo: Check Authentication
    private JSONObject checkAuth(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();

        try {
            // Todo: Get session & parameter value
            String token = (String) session.getAttribute("token");
            String empId = (String) session.getAttribute("emp_id");

            String role = (String) session.getAttribute("role");
            String name = (String) session.getAttribute("name");
            String timestamp = (String) session.getAttribute("timestamp");

            String roleParam = request.getParameter("roles");
            String[] roles = null;

            if (roleParam != null) { roles = roleParam.split(", "); }
            
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, empId, roles);
            
            if (AuthResult.getString("status").equals("success")) {
                
                jsonResult.put("status", "success");
                jsonResult.put("name", name);
                jsonResult.put("role", role);
                jsonResult.put("timestamp", timestamp);

            } else {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            
        } catch (IllegalArgumentException e) {
            
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        }

        return jsonResult;
    }

    // Todo: Logout
    private JSONObject logout(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();

        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();

        // Todo: Create sql statement
        PreparedStatement logUpdate = null;

        try {
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String empId = (String) session.getAttribute("emp_id");
            
            // Todo: Update login log
            logUpdate = connection.prepareStatement("UPDATE login_log SET date_end = ? WHERE token = ? AND emp_id = ?;");
            logUpdate.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            logUpdate.setString(2, token);
            logUpdate.setString(3, empId);

            if (logUpdate.executeUpdate() > 0) {
                jsonResult.put("status", "success");
            } 

        } catch (SQLException e) {
            
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        } finally {

            if (logUpdate != null) { logUpdate.close(); }
            connection.close();

        }

        session.invalidate();
        return jsonResult;
    }

    // Todo: Change password
    private JSONObject changePassword(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryPassword = null;
        PreparedStatement updatePassword = null;

        // Todo: Sql query result
        ResultSet passwordResult = null;
    
        try {
    
            // Todo: Get session & parameter value
            String oldPassword = request.getParameter("oldPassword");
            String newPassword = request.getParameter("newPassword");

            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query old password
            queryPassword = connection.prepareStatement("SELECT password FROM employees WHERE id = BINARY ?;");
            queryPassword.setString(1, userId);
            passwordResult = queryPassword.executeQuery();

            if (!passwordResult.next()) {
                throw new SQLException("No employee data found");
            }

            // Todo: Update password
            String hashOldPassword = passwordResult.getString("password");
            
            if (!Auth.checkPassword(oldPassword, hashOldPassword)) {
                throw new IllegalArgumentException("Old password is not collet");
            }

            updatePassword = connection.prepareStatement("UPDATE employees SET password = ?, new_user = ? WHERE id = BINARY ?;");
            updatePassword.setString(1, Auth.hashPassword(newPassword));
            updatePassword.setInt(2, 0);
            updatePassword.setString(3, userId);

            if (updatePassword.executeUpdate() < 1) {
                throw new SQLException("No employee data found");
            } 
            
            jsonResult.put("status", "success");
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryPassword != null) { queryPassword.close(); }
            if (updatePassword != null) { updatePassword.close(); }
            if (passwordResult != null) { passwordResult.close(); }
    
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
            Logger.getLogger(authentication.class.getName()).log(Level.SEVERE, null, ex);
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
            Logger.getLogger(authentication.class.getName()).log(Level.SEVERE, null, ex);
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
