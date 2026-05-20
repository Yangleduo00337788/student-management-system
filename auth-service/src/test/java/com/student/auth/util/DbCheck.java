package com.student.auth.util;

import java.sql.*;

public class DbCheck {
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_ai_system?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8",
            "root", "root");
        Statement st = conn.createStatement();
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
        System.out.println("=== Tables ===");
        while (tables.next()) {
            System.out.println(tables.getString("TABLE_NAME"));
        }
        
        // Check roles
        try {
            ResultSet rs = st.executeQuery("SELECT * FROM sys_role");
            System.out.println("\n=== Roles ===");
            while (rs.next()) {
                System.out.println(rs.getLong("id") + " | " + rs.getString("role_name") + " | " + rs.getString("role_code"));
            }
        } catch (Exception e) { System.out.println("sys_role: " + e.getMessage()); }
        
        // Check user_role
        try {
            ResultSet rs = st.executeQuery("SELECT * FROM sys_user_role");
            System.out.println("\n=== User Roles ===");
            while (rs.next()) {
                System.out.println(rs.getLong("user_id") + " | role_id=" + rs.getLong("role_id"));
            }
        } catch (Exception e) { System.out.println("sys_user_role: " + e.getMessage()); }
        
        // Check permissions
        try {
            ResultSet rs = st.executeQuery("SELECT * FROM sys_permission");
            System.out.println("\n=== Permissions ===");
            while (rs.next()) {
                System.out.println(rs.getLong("id") + " | " + rs.getString("permission_name") + " | " + rs.getString("permission"));
            }
        } catch (Exception e) { System.out.println("sys_permission: " + e.getMessage()); }
        
        conn.close();
    }
}
