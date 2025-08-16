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
import java.text.ParseException;
import java.util.NoSuchElementException;
import netscape.javascript.JSObject;

import util.Auth;
import util.ConnectDB;

/**
 *
 * @author supan
 */
@WebServlet(name = "order", urlPatterns = {"/orderService"})
public class order extends HttpServlet {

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
                case "createOrder":
                    jsonResult = createOrder(request);
                    break;

                case "getOrderLog":
                    jsonResult = getOrderLog(request);
                    break;

                case "getDashboard":
                    jsonResult = getDashboard(request);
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

    // Todo: Create Order
    private JSONObject createOrder(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement insertOrder = null;
        PreparedStatement insertDetail = null;
        PreparedStatement queryPoint = null;
        PreparedStatement updatePoint = null;

        // Todo: Sql query result
        ResultSet orderResult = null;
        ResultSet pointResult = null;

        try {
            connection.setAutoCommit(false);
    
            // Todo: Get session value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = {};
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Insert Order
            JSONObject paymentData = new JSONObject(request.getParameter("paymentData"));
            
            double og_price = paymentData.getDouble("total");
            String memberId = paymentData.getString("memberId");
            int discount = paymentData.getInt("discount");
            
            insertOrder = connection.prepareStatement("INSERT INTO orders(emp_id, og_price, discount, member_id) VALUES(?, ?, ?, ?);", PreparedStatement.RETURN_GENERATED_KEYS);
            insertOrder.setString(1, userId);
            insertOrder.setDouble(2, og_price);
            insertOrder.setInt(3, discount);

            if (!memberId.equals("-")) {
                insertOrder.setString(4, memberId);
                
                // Todo: add & remove point
                int total_price = paymentData.getInt("sum");
                int usePoint = paymentData.getInt("usePoint");
                
                queryPoint = connection.prepareStatement("SELECT point FROM member WHERE id_card = BINARY ?");
                queryPoint.setString(1, memberId);
                pointResult = queryPoint.executeQuery();

                if (!pointResult.next()) {
                    throw new SQLException("Member not found");
                } else {
                    int point = pointResult.getInt("point");
                    
                    if (point < usePoint) {
                        throw new IllegalArgumentException("ไม่สารถใช้คะเป็นส่วนลดได้ เนื่องจากมีคะแนนไม่พอ");
                    }

                    point -= usePoint;
                    point += (total_price / 10) * 3;

                    updatePoint = connection.prepareStatement("UPDATE member SET point = ? WHERE id_card = BINARY ?;");
                    updatePoint.setInt(1, point);
                    updatePoint.setString(2, memberId);
    
                    if (updatePoint.executeUpdate() < 1) {
                        throw new SQLException("Failed to update point"); 
                    }
                }
                
            } else {
                insertOrder.setNull(4, java.sql.Types.VARCHAR);
            }

            if (insertOrder.executeUpdate() < 0) {
                throw new SQLException("Failed to insert order");
            }
            
            orderResult = insertOrder.getGeneratedKeys();

            if (!orderResult.next()) {
                throw new SQLException("Failed to insert order");
            }

            int orderNum = orderResult.getInt(1);

            // Todo: Insert Detail
            JSONArray orders = new JSONArray(request.getParameter("orders"));

            for (int i = 0; i < orders.length(); i++) {
                JSONObject menu = orders.getJSONObject(i);
                
                String id = menu.getString("id");
                String option = menu.getString("option");
                String quantity = menu.getString("quantity");
                String note = menu.getString("note");
                
                String sql = "INSERT INTO order_detail(order_num, menu_id, menu_option, quantity, note) VALUES(?, ?, ?, ?, ?);";

                insertDetail = connection.prepareStatement(sql);
                insertDetail.setInt(1, orderNum);
                insertDetail.setString(2, id);
                insertDetail.setString(3, option);
                insertDetail.setString(4, quantity);
                insertDetail.setString(5, note);

                if (insertDetail.executeUpdate() < 1) {
                    throw new SQLException("Failed to insert menu option.");
                }
            }

            jsonResult.put("status", "success");
            jsonResult.put("orderNumber", orderNum);
            connection.commit();
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | ParseException | NoSuchElementException e) {
    
            connection.rollback();

            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (insertOrder != null) { insertOrder.close(); }
            if (insertDetail != null) { insertDetail.close(); }
            if (queryPoint != null) { queryPoint.close(); }
            if (updatePoint != null) { updatePoint.close(); }
            if (orderResult != null) { orderResult.close(); }
            if (pointResult != null) { pointResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }
    
    private JSONObject getOrderLog(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryOrder = null;
    
        // Todo: Sql query result
        ResultSet orderResult = null;
    
        try {
    
            // Todo: Get session & parameter value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String userRole = (String) session.getAttribute("role");
            String userName = (String) session.getAttribute("name");
            String timestamp = (String) session.getAttribute("timestamp");
            String[] roles = { "เจ้าของร้าน" };
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: Query order from database
            String sql = "SELECT number, date, emp_id, emp.name, emp.surname, menu.name as menuName, " +
                "menu_option, quantity, price, (price * quantity) as totalPrice " +
                "FROM orders " + 
                "JOIN order_detail AS detail ON orders.number = detail.order_num " +
                "JOIN menu ON menu.id = detail.menu_id " +
                "JOIN menu_option AS opt ON menu.id = opt.menu_id AND detail.menu_option = opt.name " +
                "JOIN employees AS emp ON emp_id = emp.id;";

            queryOrder = connection.prepareStatement(sql);
            orderResult = queryOrder.executeQuery();
            
            JSONArray orders = new JSONArray();

            while (orderResult.next()) {
                int orderNum = orderResult.getInt("number");
                String date = orderResult.getString("date");
                String empId = orderResult.getString("emp_id");
                String empName = orderResult.getString("name");
                String empSurname = orderResult.getString("surname");
                String menuName = orderResult.getString("menuName");
                String menuOption = orderResult.getString("menu_option");
                String quantity = orderResult.getString("quantity");
                String price = orderResult.getString("price");
                String totalPrice = orderResult.getString("totalPrice");

                JSONObject order = new JSONObject();
                
                order.put("orderNum", orderNum);
                order.put("date", date);
                order.put("empId", empId);
                order.put("empName", empName);
                order.put("empSurname", empSurname);
                order.put("menuName", menuName);
                order.put("menuOption", menuOption);
                order.put("quantity", quantity);
                order.put("price", price);
                order.put("totalPrice", totalPrice);

                orders.put(order);
            }

            jsonResult.put("status", "success");
            jsonResult.put("data", orders);
            jsonResult.put("name", userName);
            jsonResult.put("role", userRole);
            jsonResult.put("timestamp", timestamp);
    
        } catch (IllegalArgumentException | NullPointerException | SQLException | NoSuchElementException e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryOrder != null) { queryOrder.close(); }
            if (orderResult != null) { orderResult.close(); }
    
            connection.close();
        }
    
        return jsonResult;
    }

    private JSONObject getDashboard(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        JSONObject jsonResult = new JSONObject();
    
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
    
        // Todo: Create sql statement
        PreparedStatement queryIncome = null;
        PreparedStatement queryCustomer = null;
    
        // Todo: Sql query result
        ResultSet incomeResult = null;
        ResultSet customerResult = null;
    
        try {
    
            // Todo: Get session & parameter value
            String token = (String) session.getAttribute("token");
            String userId = (String) session.getAttribute("emp_id");
            String[] roles = { "เจ้าของร้าน" };
    
            // Todo: Check Authentication
            JSONObject AuthResult = Auth.checkAuth(token, userId, roles);
    
            if (!AuthResult.getString("status").equals("success")) {
                throw new IllegalArgumentException(AuthResult.getString("message"));
            }
            
            // Todo: get data
            String startDate = request.getParameter("startDate");
            String endDate = request.getParameter("endDate");
            
            // Todo: รายได้
            JSONArray incomes = new JSONArray();
            String incomeSql = "SELECT DATE(`date`) as order_date, SUM(og_price - discount) as income " + 
                "FROM orders WHERE `date` >= ? and `date` <= ? " +
                "GROUP BY DATE(`date`) ORDER BY order_date;";

            queryIncome = connection.prepareStatement(incomeSql);
            queryIncome.setString(1, startDate);
            queryIncome.setString(2, endDate);
            incomeResult = queryIncome.executeQuery();

            while (incomeResult.next()) {
                JSONObject data = new JSONObject();
                String date = incomeResult.getString("order_date");
                String income = incomeResult.getString("income");

                data.put("date", date);
                data.put("income", income);
                incomes.put(data);
            }

            // Todo: ประเภทสมาชิก
            JSONArray customers = new JSONArray();
            String customerSql = "SELECT DATE(`date`) AS order_date, " + 
                "COUNT(CASE WHEN member_id IS NOT NULL THEN 1 END) AS isMember, " +
                "COUNT(CASE WHEN member_id IS NULL THEN 1 END) AS notMember " +
                "FROM orders WHERE `date` >= ? AND `date` <= ? " +
                "GROUP BY DATE(`date`) ORDER BY order_date;";
            
            queryCustomer = connection.prepareStatement(customerSql);
            queryCustomer.setString(1, startDate);
            queryCustomer.setString(2, endDate);
            customerResult = queryCustomer.executeQuery();

            while (customerResult.next()) {
                JSONObject data = new JSONObject();
                String date = customerResult.getString("order_date");
                String isMember = customerResult.getString("isMember");
                String notMember = customerResult.getString("notMember");

                data.put("date", date);
                data.put("isMember", isMember);
                data.put("notMember", notMember);
                customers.put(data);
            }

            // Todo: return value
            jsonResult.put("status", "success");
            jsonResult.put("income", incomes);
            jsonResult.put("customers", customers);

    
        } catch (Exception e) {
    
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());
    
        } finally {
    
            if (queryIncome != null) { queryIncome.close(); }
            if (queryCustomer != null) { queryCustomer.close(); }
            if (incomeResult != null) { incomeResult.close(); }
            if (customerResult != null) { customerResult.close(); }
    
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
