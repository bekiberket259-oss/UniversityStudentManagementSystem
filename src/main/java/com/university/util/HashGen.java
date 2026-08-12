
package com.university.util;

import org.mindrot.jbcrypt.BCrypt;
public class HashGen {
    public static void main(String[] args) {
        String hash = BCrypt.hashpw("admin123", BCrypt.gensalt(12));
        System.out.println(hash);
    }
}