
package com.resolveflow.util;

import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Oracle connection successful!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
