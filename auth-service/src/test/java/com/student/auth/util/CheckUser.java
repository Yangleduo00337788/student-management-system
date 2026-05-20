package com.student.auth.util;

import java.sql.*;

public class CheckUser {
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_ai_system?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8",
            "root", "root");
        
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT id, username, password, real_name, status, user_type FROM sys_user WHERE username='admin'");
        if (rs.next()) {
            System.out.println("ID: " + rs.getLong("id"));
            System.out.println("Username: " + rs.getString("username"));
            System.out.println("Password: " + rs.getString("password"));
            System.out.println("RealName: " + rs.getString("real_name"));
            System.out.println("Status: " + rs.getInt("status"));
            System.out.println("UserType: " + rs.getInt("user_type"));
        } else {
            System.out.println("User 'admin' not found in database!");
        }
        rs.close();
        
        rs = st.executeQuery("SELECT COUNT(*) FROM sys_user");
        rs.next();
        System.out.println("Total users: " + rs.getInt(1));
        rs.close();
        
        conn.close();
    }
}
