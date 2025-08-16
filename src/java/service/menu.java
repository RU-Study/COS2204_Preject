/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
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
import java.text.ParseException;
import java.util.Base64;
import java.util.NoSuchElementException;

import util.Auth;
import util.ConnectDB;

/**
 *
 * @author supan
 */
@WebServlet(name = "menu", urlPatterns = {"/menuService"})
public class menu extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws IOException if an I/O error occurs
     */

    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject jsonResult = new JSONObject();
        
        try {
            
            // Todo: Call function
            String func = request.getParameter("func");
            
            switch (func) {
                case "addMenu":
                    jsonResult = addMenu(request);
                    break;

                case "getAllMenu":
                    jsonResult = getAllMenu(request);
                    break;
                
                case "getMenu":
                    jsonResult = getMenu(request);
                    break;

                case "updateMenu":
                    jsonResult = updateMenu(request);
                    break;

                case "deleteMenu":
                    jsonResult = deleteMenu(request);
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

    // Todo: Convert blob to base64
    private static String convertBlobToBase64(InputStream inputStream) throws Exception {
        byte[] imageBytes;
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead = -1;
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }   
            
            imageBytes = outputStream.toByteArray();
        }

        return Base64.getEncoder().encodeToString(imageBytes);
    }

    // Todo: Create Menu
    private JSONObject addMenu(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement insertMenu = null;
        PreparedStatement queryMenu = null;
        PreparedStatement insertOption = null;

        // Todo: Sql query result
        ResultSet menuResult = null;

        try {
            connection.setAutoCommit(false);
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = { "เจ้าของร้าน" };
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: menu value
            String menuName = request.getParameter("name");
            String img = request.getParameter("img");
            JSONArray options = new JSONArray(request.getParameter("options"));

            // Todo: Insert menu to database
            insertMenu = connection.prepareStatement("INSERT INTO menu(name, image) VALUES(?, ?);");
            insertMenu.setString(1, menuName);

            if (img != null && !img.isEmpty()) {
               
                byte[] imgData = java.util.Base64.getDecoder().decode(img);
                insertMenu.setBytes(2, imgData);

            } else {
                insertMenu.setNull(2, java.sql.Types.BLOB);
            }

            if (insertMenu.executeUpdate() < 1) {
                throw new SQLException("Failed to insert menu.");
            }

            queryMenu = connection.prepareStatement("SELECT id FROM menu WHERE name = ?;");
            queryMenu.setString(1, menuName);
            menuResult = queryMenu.executeQuery();

            if (!menuResult.next()) {
                throw new SQLException("Failed to query data.");
            }

            for (int i = 0; i < options.length(); i++) {
                JSONObject option = options.getJSONObject(i);
                
                String menuId = menuResult.getString(1);
                String optionName = option.getString("name");
                String price = option.getString("price");
    
                insertOption = connection.prepareStatement("INSERT INTO menu_option(menu_id, name, price) VALUES(?, ?, ?);");
                insertOption.setString(1, menuId);
                insertOption.setString(2, optionName);
                insertOption.setString(3, price);

                if (insertOption.executeUpdate() == 0) {
                    throw new SQLException("Failed to insert menu option.");
                }
            }

            jsonResult.put("status", "success");
            connection.commit();

        } catch (Exception e) {
            connection.rollback();

            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (insertMenu != null) { insertMenu.close(); }
            if (insertOption != null) { insertOption.close(); }
            if (queryMenu != null) { queryMenu.close(); }
            if (menuResult != null) { menuResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read all menu
    private JSONObject getAllMenu(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryMenu = null;
        PreparedStatement queryOption = null;
    
        // Todo: Sql query result
        ResultSet menuResult = null;
        ResultSet optionResult = null;
    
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
            
            // Todo: Query menu from database
            queryMenu = connection.prepareStatement("SELECT * FROM menu;");
            menuResult = queryMenu.executeQuery();

            JSONArray menuJson = new JSONArray();

            while (menuResult.next()) {
                    
                int id = menuResult.getInt(1);
                String name = menuResult.getString(2);
                InputStream blob = menuResult.getBinaryStream(3);
                String img = (blob != null) ? convertBlobToBase64(blob) : null;
                
                queryOption = connection.prepareStatement("SELECT * FROM menu_option WHERE menu_id = BINARY ?;");
                queryOption.setInt(1, id);
                optionResult = queryOption.executeQuery();

                // Todo: Query menu option from database
                JSONArray options = new JSONArray();

                while (optionResult.next()) {
                    
                    String optionName = optionResult.getString(2);
                    float price = optionResult.getFloat(3);
                    
                    JSONObject option = new JSONObject();
                    option.put("name", optionName);
                    option.put("price", price);
                    
                    options.put(option);
                    
                }
                
                JSONObject menu = new JSONObject();
                
                menu.put("id", id);
                menu.put("name", name);
                menu.put("img", img);
                menu.put("options", options);
                
                menuJson.put(menu);
            }
            
            jsonResult.put("status", "success");
            jsonResult.put("data", menuJson);
            jsonResult.put("name", userName);
            jsonResult.put("role", userRole);
            jsonResult.put("timestamp", timestamp);
    
        } catch (Exception e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryMenu != null) { queryMenu.close(); }
            if (queryOption != null) { queryOption.close(); }
            if (menuResult != null) { menuResult.close(); }
            if (optionResult != null) { optionResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Read menu
    private JSONObject getMenu(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryMenu = null;
        PreparedStatement queryOption = null;
    
        // Todo: Sql query result
        ResultSet menuResult = null;
        ResultSet optionResult = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {"เจ้าของร้าน"};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query menu from database
            String menuId = request.getParameter("id");
            queryMenu = connection.prepareStatement("SELECT * FROM menu WHERE id = BINARY ?");
            queryMenu.setString(1, menuId);

            menuResult = queryMenu.executeQuery();

            if (!menuResult.next()) {
                throw new IllegalArgumentException("No items found");   
            }

            int id = menuResult.getInt(1);
            String name = menuResult.getString(2);
            InputStream blob = menuResult.getBinaryStream(3);
            String img = (blob != null) ? convertBlobToBase64(blob) : null;
            
            // Todo: Query menu option from database
            queryOption = connection.prepareStatement("SELECT * FROM menu_option WHERE menu_id = BINARY ?;");
            queryOption.setInt(1, id);
            optionResult = queryOption.executeQuery();

            JSONArray options = new JSONArray();
                        
            while (optionResult.next()) {
                
                JSONObject option = new JSONObject();
                String optionName = optionResult.getString(2);
                float price = optionResult.getFloat(3);
                
                option.put("name", optionName);
                option.put("price", price);
                options.put(option);
            }

            // Todo: Return data
            jsonResult.put("status", "success");
            jsonResult.put("id", id);
            jsonResult.put("menuName", name);
            jsonResult.put("img", img);
            jsonResult.put("options", options);
    
        } catch (Exception e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryMenu != null) { queryMenu.close(); }
            if (queryOption != null) { queryOption.close(); }
            if (menuResult != null) { menuResult.close(); }
            if (optionResult != null) { optionResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    // Todo: Update menu
    private JSONObject updateMenu(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement updateMenu = null;
        PreparedStatement updateOption = null;
    
        try {
            connection.setAutoCommit(false);

            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {"เจ้าของร้าน"};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Update menu
            String menuId = request.getParameter("id");
            String menuName = request.getParameter("name");
            String img = request.getParameter("img");

            updateMenu = connection.prepareStatement("UPDATE menu SET name = ?, image = ? WHERE id = BINARY ?;");
            updateMenu.setString(1, menuName);
            updateMenu.setString(3, menuId);

            if (img != null && !img.isEmpty()) {
               
                byte[] imgData = java.util.Base64.getDecoder().decode(img);
                updateMenu.setBytes(2, imgData);

            } else {
                updateMenu.setNull(2, java.sql.Types.BLOB);
            }

            if (updateMenu.executeUpdate() < 1) {
                throw new SQLException("Unable to update the data because the menu was not found in the database.");
            }
            
            // Todo: Update Option
            JSONArray options = new JSONArray(request.getParameter("options"));

            for (int i = 0; i < options.length(); i++) {
                JSONObject option = options.getJSONObject(i);
                
                String optionName = option.getString("name");
                String price = option.getString("price");
                String status = option.getString("status");
    
                if (status != null && !status.equals("D")) {
                    switch (status) {
                        case "N": 
                            updateOption = connection.prepareStatement("INSERT INTO menu_option(menu_id, name, price) VALUES(?, ?, ?);");
                            updateOption.setString(1, menuId);
                            updateOption.setString(2, optionName);
                            updateOption.setString(3, price);

                            if (updateOption.executeUpdate() < 1) {
                                throw new SQLException("Failed to insert new menu option.");
                            }
    
                            break;
                        
                        case "U": 
                            updateOption = connection.prepareStatement("UPDATE menu_option SET price = ? WHERE menu_id = BINARY ? AND name = BINARY ?;");
                            updateOption.setString(1, price);
                            updateOption.setString(2, menuId);
                            updateOption.setString(3, optionName);
                            
                            if (updateOption.executeUpdate() < 1) {
                                throw new SQLException("Failed to update menu option.");
                            }
    
                            break;
    
                        case "R":
                            updateOption = connection.prepareStatement("DELETE FROM menu_option WHERE menu_id = BINARY ? AND name = BINARY ?;");
                            updateOption.setString(1, menuId);
                            updateOption.setString(2, optionName);

                            if (updateOption.executeUpdate() < 1) {
                                throw new SQLException("Failed to remove menu option.");
                            }
    
                            break;
                    }
    
                }
            }

            jsonResult.put("status", "success");
            connection.commit();
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | ParseException | NoSuchElementException e) {
            
            connection.rollback();
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (updateMenu != null) { updateMenu.close(); }
            if (updateOption != null) { updateOption.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }
    
    // Todo: Delete menu
    private JSONObject deleteMenu(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement deleteMenu = null;
    
        try {
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = { "เจ้าของร้าน" };
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Delete menu from database
            String menuId = request.getParameter("id");

            deleteMenu = connection.prepareStatement("DELETE FROM menu WHERE id = BINARY ?;");
            deleteMenu.setString(1, menuId);
                
            if (deleteMenu.executeUpdate() > 0) {
                jsonResult = getAllMenu(request);
            } else {
                throw new IllegalArgumentException("No items found");
            }
    
        } catch (IllegalArgumentException | SQLException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (deleteMenu != null) { deleteMenu.close(); }
    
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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
