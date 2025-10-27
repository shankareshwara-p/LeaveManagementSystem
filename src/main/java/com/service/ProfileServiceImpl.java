package com.service;

import java.sql.SQLException;

import javax.servlet.http.HttpServletResponse;

import org.mindrot.jbcrypt.BCrypt;

import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.ResponseBO;
import com.model.User;

public class ProfileServiceImpl implements ProfileService
{
	private final UserDAO userDAO;

	
	public ProfileServiceImpl() {
		userDAO = new UserDAOImpl();
	}


	public ResponseBO<?> changePassword(int userId, String currentPassword, String newPassword) {
        try {
            // Fetch user
            String password = userDAO.getPasswordById(userId);
            if (password == null) {
                return new ResponseBO<>(false, "User not found", null, 404);
            }

            // Check current password using BCrypt
            if (!BCrypt.checkpw(currentPassword, password)) {
                return new ResponseBO<>(false, "Current password is incorrect", null, 400);
            }

            // Hash new password
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());

            // Update password
            boolean updated = userDAO.updatePassword(userId, hashedPassword);
            if (updated) {
                return new ResponseBO<>(true, "Password changed successfully", null, 200);
            } else {
                return new ResponseBO<>(false, "Failed to update password", null, 500);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseBO<>(false, "Error: " + e.getMessage(), null, 500);
        }
    }


	@Override
	public ResponseBO<?> updateProdile(User user) {
		ResponseBO<?> res = new ResponseBO<>(false, "User not updated", null, HttpServletResponse.SC_FOUND);

	    try {
	        boolean updated = userDAO.updateUser(user);

	        if (updated) {
	            res = new ResponseBO<>(true, "User updated successfully", updated, HttpServletResponse.SC_OK);
	        }
	    } catch (SQLException e) {
	        res = new ResponseBO<>(false, e.getMessage(), null, HttpServletResponse.SC_BAD_REQUEST);
	        e.printStackTrace();
	    }

	    return res;
	}

}
