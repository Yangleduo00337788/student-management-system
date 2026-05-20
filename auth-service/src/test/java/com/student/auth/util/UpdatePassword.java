package com.student.auth.util;

import cn.dev33.satoken.secure.BCrypt;
import java.sql.*;

public class UpdatePassword {
    public static void main(String[] args) throws Exception {
        String hash = BCrypt.hashpw("admin123");
        System.out.println("Hash: " + hash);
        System.out.println("Verify: " + BCrypt.checkpw("admin123", hash));

        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_ai_system?useSSL=false&allowPublicKeyRetrieval=true",
            "root", "root");
        PreparedStatement ps = conn.prepareStatement("UPDATE sys_user SET password=? WHERE username='admin'");
        ps.setString(1, hash);
        int rows = ps.executeUpdate();
        System.out.println("Updated rows: " + rows);
        ps.close();
        conn.close();
    }
}
