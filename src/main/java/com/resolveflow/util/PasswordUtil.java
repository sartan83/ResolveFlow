package com.resolveflow.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Generate a secure hash for a password
	public static boolean checkPassword(
	        String password, String hashedPassword) {

	    if (password == null || hashedPassword == null) {
	        return false;
	    }

	    try {
	        return BCrypt.checkpw(password, hashedPassword);
	    } catch (IllegalArgumentException e) {
	        return false;
	    }
	
    }
}