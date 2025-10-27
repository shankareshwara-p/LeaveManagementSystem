package com.service;

import com.dto.ResponseBO;
import com.model.User;

public interface ProfileService {

	ResponseBO<?> changePassword(int userId, String currentPassword, String newPassword);

	ResponseBO<?> updateProdile(User userToUpdate);

}
