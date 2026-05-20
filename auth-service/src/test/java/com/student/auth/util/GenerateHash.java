package com.student.auth.util;

import cn.dev33.satoken.secure.BCrypt;

public class GenerateHash {
    public static void main(String[] args) {
        String hash = BCrypt.hashpw("admin123");
        System.out.println("Hash for admin123: " + hash);
        System.out.println("Verify: " + BCrypt.checkpw("admin123", hash));
    }
}
