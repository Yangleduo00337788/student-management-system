package com.student.auth.util;

import java.sql.*;

public class SchemaCheck {
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_ai_system?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8",
            "root", "root");
        DatabaseMetaData meta = conn.getMetaData();
        
        String[] tables = {"sys_user_role", "sys_role", "sys_menu", "sys_user"};
        for (String t : tables) {
            System.out.println("\n=== " + t + " ===");
            ResultSet cols = meta.getColumns(null, null, t, null);
            while (cols.next()) {
                System.out.println(cols.getString("COLUMN_NAME") + " (" + cols.getString("TYPE_NAME") + ")");
            }
        }
        conn.close();
    }
}
