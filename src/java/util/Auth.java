package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.json.JSONObject;

public class Auth {
    // Todo: เข้ารหัส
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes());
            return bytesToHex(encodedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Todo: ตรวจสอบรหัสผ่าน
    public static boolean checkPassword(String password, String hashedPassword) {
        String hashedInput = hashPassword(password);
        return hashedInput.equals(hashedPassword);
    }

    // Todo: ตรวจสอบการ Login
    public static JSONObject checkAuth(String token, String empId, String[] roles) throws SQLException  {
        JSONObject jsonResult = new JSONObject();
        
        // Todo: Connect to database
        ConnectDB connectDB = new ConnectDB();
        Connection connection = connectDB.getConnection();
        
        // Todo: Create sql statement
        PreparedStatement checkAuth = null;

        try {

            // Todo: verify token and role
            String sql = "SELECT * FROM login_log WHERE token = ? AND emp_id = ? AND date_end IS NULL";

            if (roles != null && roles.length > 0) {
                sql += " AND (";
                for (int i = 0; i < roles.length; i++) {
                    sql += "role = BINARY ?";
                    if (i < roles.length - 1) {
                        sql += " OR ";
                    }
                }
                sql += ")";
            }

            checkAuth = connection.prepareStatement(sql);
            checkAuth.setString(1, token);
            checkAuth.setString(2, empId);

            if (roles != null && roles.length > 0) {
                for (int i = 0; i < roles.length; i++) {
                    checkAuth.setString(3 + i, roles[i]);
                }
            }

            if (checkAuth.executeQuery().next()) {
                jsonResult.put("status", "success");
            } else {
                throw new IllegalArgumentException("Authentication fail");
            }

        } catch (IllegalArgumentException | SQLException e) {
            
            jsonResult.put("status", "error");
            jsonResult.put("message", e.getMessage());

        } finally {

            if (checkAuth != null) {
                checkAuth.close();
            }

            connection.close();
        }

        return jsonResult;
    }
}
