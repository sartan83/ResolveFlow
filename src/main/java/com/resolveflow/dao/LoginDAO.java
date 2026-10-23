
package com.resolveflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.resolveflow.model.UserBean;
import com.resolveflow.util.DBConnection;

public class LoginDAO {

    public UserBean getUserByEmail(String email) {

        UserBean user = null;

        String sql = "SELECT USER_ID, NAME, EMAIL, "
                + "PASSWORD_HASH, ROLE "
                + "FROM USERS WHERE EMAIL = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    user = new UserBean();

                    user.setUserId(rs.getInt("USER_ID"));
                    user.setName(rs.getString("NAME"));
                    user.setEmail(rs.getString("EMAIL"));
                    user.setPasswordHash(
                            rs.getString("PASSWORD_HASH"));
                    user.setRole(rs.getString("ROLE"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }
}
