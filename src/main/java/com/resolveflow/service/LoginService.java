package com.resolveflow.service;

import com.resolveflow.dao.LoginDAO;
import com.resolveflow.model.UserBean;

public class LoginService {

    private LoginDAO loginDAO = new LoginDAO();

    public UserBean login(String email, String password) {

        if (email == null || password == null) {
            return null;
        }

        UserBean user = loginDAO.getUserByEmail(email.trim());

        if (user != null &&
            password.equals(user.getPasswordHash())) {
            return user;
        }

        return null;
    }
}