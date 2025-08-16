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

import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.NoSuchElementException;

import util.Auth;
import util.ConnectDB;

/**
 *
 * @author supan
 */
@WebServlet(name = "member", urlPatterns = {"/memberService"})
public class member extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject jsonResult = new JSONObject();
        
        try {
            
            // Todo: Call function
            String func = request.getParameter("func");
            
            switch (func) {
                case "addMember":
                    jsonResult = addMember(request);
                    break;
                
                case "getAllMember":
                    jsonResult = getAllMember(request);
                    break;
                
                case "getMember":
                    jsonResult = getMember(request);
                    break;

                case "getMemWithTel":
                    jsonResult = getMemWithTel(request);
                    break;

                case "updateMember":
                    jsonResult = updateMember(request);
                    break;

                case "deleteMember":
                    jsonResult = deleteMember(request);
                    break;

                case "managePoint":
                    jsonResult = managePoint(request);
                    break;

                default:
                    throw new IllegalAccessException("function not fond");
            }
            

        } catch (IllegalAccessException | SQLException e) {
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
        } finally {
            out.print(jsonResult);
            out.flush();
        }
    }

    // Todo: Add Member
    private JSONObject addMember(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement insertMember = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Insert Member
            String idCard = request.getParameter("idCard");
            String name = request.getParameter("name");
            String surname = request.getParameter("surname");
            String tel = request.getParameter("tel");
        
            insertMember = connection.prepareStatement("INSERT INTO member(id_card, name, surname, tel_no) VALUES(?, ?, ?, ?);");
            insertMember.setString(1, idCard);
            insertMember.setString(2, name);
            insertMember.setString(3, surname);
            insertMember.setString(4, tel);

            if (insertMember.executeUpdate() > 0) {
                jsonResult.put("status", "success");
            } else {
                throw new SQLException("Failed to insert member");
            }
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (insertMember != null) { insertMember.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read all member
    private JSONObject getAllMember(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement memberQuery = null;
    
        // Todo: Sql query result
        ResultSet memberResult = null;
    
        try {
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
            String userName = (String) session.getAttribute("name");
            String timestamp = (String) session.getAttribute("timestamp");

            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);

            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query member
            JSONArray members = new JSONArray();

            memberQuery = connection.prepareStatement("SELECT * FROM member;");
            memberResult = memberQuery.executeQuery();

            while (memberResult.next()) {
                String regisDate = memberResult.getString("regis_date");
                String idCard = memberResult.getString("id_card");
                String name = memberResult.getString("name");
                String surname = memberResult.getString("surname");
                String tel = memberResult.getString("tel_no");
                int point = memberResult.getInt("point");
                
                JSONObject member = new JSONObject();
                
                member.put("regisDate", regisDate);
                member.put("idCard", idCard);
                member.put("name", name);
                member.put("surname", surname);
                member.put("tel", tel);
                member.put("point", point);
                
                members.put(member);
            }

            jsonResult.put("status", "success");
            jsonResult.put("data", members);
            jsonResult.put("name", userName);
            jsonResult.put("role", userRole);
            jsonResult.put("timestamp", timestamp);
    
        } catch (ClassCastException | IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (memberQuery != null) { memberQuery.close(); }
            if (memberResult != null) { memberResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read member
    private JSONObject getMember(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();

        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();

        // Todo: Create sql statement
        PreparedStatement memberQuery = null;

        // Todo: Sql query result
        ResultSet memberResult = null;

        try {

            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");

            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);

            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query member
            String memberId = request.getParameter("id");

            memberQuery = connection.prepareStatement("SELECT * FROM member WHERE id_card = BINARY ?;");
            memberQuery.setString(1, memberId);
            
            memberResult = memberQuery.executeQuery();

            if (!memberResult.next()) {
                throw new SQLException("Member not fond");
            }

            // Todo: return value
            String regisDate = memberResult.getString("regis_date");
            String idCard = memberResult.getString("id_card");
            String name = memberResult.getString("name");
            String surname = memberResult.getString("surname");
            String tel = memberResult.getString("tel_no");
            int point = memberResult.getInt("point");
            
            JSONObject member = new JSONObject();
            
            member.put("regisDate", regisDate);
            member.put("idCard", idCard);
            member.put("name", name);
            member.put("surname", surname);
            member.put("tel", tel);
            member.put("point", point);
            
            jsonResult.put("status", "success");
            jsonResult.put("data", member);

        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {

            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        } finally {

            if (memberQuery != null) { memberQuery.close(); }
            if (memberResult != null) { memberResult.close(); }

            connection.close();
        }

        return jsonResult;
    }

    private JSONObject getMemWithTel(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();

        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();

        // Todo: Create sql statement
        PreparedStatement memberQuery = null;

        // Todo: Sql query result
        ResultSet memberResult = null;

        try {

            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");

            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);

            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query member
            String tel = request.getParameter("tel");

            memberQuery = connection.prepareStatement("SELECT id_card, name, surname, point FROM member WHERE tel_no = BINARY ?;");
            memberQuery.setString(1, tel);
            
            memberResult = memberQuery.executeQuery();

            if (!memberResult.next()) {
                throw new SQLException("Member not fond");
            }

            // Todo: return value
            String id_card = memberResult.getString("id_card");
            String name = memberResult.getString("name");
            String surname = memberResult.getString("surname");
            int point = memberResult.getInt("point");
            
            
            jsonResult.put("status", "success");
            jsonResult.put("id", id_card);
            jsonResult.put("name", name);
            jsonResult.put("surname", surname);
            jsonResult.put("point", point);

        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {

            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        } finally {

            if (memberQuery != null) { memberQuery.close(); }
            if (memberResult != null) { memberResult.close(); }

            connection.close();
        }

        return jsonResult;
    }

    // Todo: Update member
    private JSONObject updateMember(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement updateMember = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);
            
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }

            // Todo: Update to database
            String idCard = request.getParameter("idCard");
            String name = request.getParameter("name");
            String surname = request.getParameter("surname");
            String tel = request.getParameter("tel");
            
            updateMember = connection.prepareStatement("UPDATE member SET name = ?, surname = ?, tel_no = ? WHERE id_card = BINARY ?;");

            updateMember.setString(1, name);
            updateMember.setString(2, surname);
            updateMember.setString(3, tel);
            updateMember.setString(4, idCard);
            
            if (updateMember.executeUpdate() < 1) {
                throw new SQLException("Failed to update member");
            }

            jsonResult.put("status", "success");
    
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (updateMember != null) { updateMember.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Delete member
    private JSONObject deleteMember(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement deleteMember = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Delete employee from database
            String id = request.getParameter("id");

            deleteMember = connection.prepareStatement("DELETE FROM member WHERE id_card = BINARY ?;");
            deleteMember.setString(1, id);

            if (deleteMember.executeUpdate() < 1) {
                throw new SQLException("Failed to delete member");
            } 

            jsonResult = getAllMember(request);
            
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (deleteMember != null) { deleteMember.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }
    
    // Todo: Point
    private JSONObject managePoint(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryPoint = null;
        PreparedStatement updatePoint = null;
    
        // Todo: Sql query result
        ResultSet pointResult = null;
    
        try {
    
            // Todo: Get session & parameter value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: updatePoint
            String member_id = request.getParameter("id");
            String type = request.getParameter("type");
            int amount = Integer.parseInt(request.getParameter("amount"));

            queryPoint = connection.prepareStatement("SELECT price FROM member WHERE id_card = BINARY ?");
            queryPoint.setString(1, member_id);
            pointResult = queryPoint.executeQuery();

            if (!pointResult.next()) {
                throw new SQLException("Member not found");
            }
            
            int point = pointResult.getInt("price");

            if (type.equals("A")) {
                point += amount;
            } else if (type.equals("R") && point >= amount) {
                point -= amount;
            } else {
                throw new IllegalArgumentException("มีคะแนนไม่พอ");
            }

            updatePoint = connection.prepareStatement("UPDATE member SET point = ? WHERE id_card = BINARY ?;");
            updatePoint.setInt(1, point);
            updatePoint.setString(2, member_id);

            if (updatePoint.executeUpdate() < 1) {
                throw new SQLException("Failed to update point"); 
            }

            jsonResult.put("status", "success");
            jsonResult.put("point", point);
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryPoint != null) { queryPoint.close(); }
            if (updatePoint != null) { updatePoint.close(); }
            if (pointResult != null) { pointResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    public JSONObject managePoint(String token, String userId, String type, String member_id, int amount) throws SQLException {
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryPoint = null;
        PreparedStatement updatePoint = null;
    
        // Todo: Sql query result
        ResultSet pointResult = null;
    
        try {
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, null);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Get point
            queryPoint = connection.prepareStatement("SELECT point FROM member WHERE id_card = BINARY ?");
            queryPoint.setString(1, member_id);
            pointResult = queryPoint.executeQuery();

            if (!pointResult.next()) {
                throw new SQLException("Member not found");
            }
            
            // Todo: Update point
            int point = pointResult.getInt("price");

            if (type.equals("A")) {
                point += amount;
            } else if (type.equals("R") && point >= amount) {
                point -= amount;
            } else {
                throw new IllegalArgumentException("มีคะแนนไม่พอ");
            }

            updatePoint = connection.prepareStatement("UPDATE member SET point = ? WHERE id_card = BINARY ?;");
            updatePoint.setInt(1, point);
            updatePoint.setString(2, member_id);

            if (updatePoint.executeUpdate() < 1) {
                throw new SQLException("Failed to update point"); 
            }

            jsonResult.put("status", "success");
            jsonResult.put("point", point);
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryPoint != null) { queryPoint.close(); }
            if (updatePoint != null) { updatePoint.close(); }
            if (pointResult != null) { pointResult.close(); }
    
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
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
