package com.locationvoitures.service;

import com.locationvoitures.dao.UserDAO;
import com.locationvoitures.model.User;
import com.locationvoitures.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

   
    public User login(String email, String password) {
    if (email == null || email.isBlank() || password == null || password.isBlank()) {
        return null;
    }

    User user = userDAO.findByEmail(email.trim().toLowerCase());

    if (user == null) {
        return null;
    }

    if (!BCrypt.checkpw(password, user.getPassword())) {
        return null;
    }

    SessionManager.getInstance().setUser(user);
    return user;
}

    public boolean register(String fullName, String email, String phone, String password) {
        if (fullName == null || fullName.isBlank() ||
            email == null || email.isBlank() ||
            password == null || password.isBlank()) {
            return false;
        }

        if (userDAO.findByEmail(email.trim().toLowerCase()) != null) {
            return false;
        }

        User newUser = new User();
        newUser.setFullName(fullName.trim());
        newUser.setEmail(email.trim().toLowerCase());
        newUser.setPhone(phone != null ? phone.trim() : "");
        newUser.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        newUser.setRole("CLIENT");

        return userDAO.save(newUser);
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }
}