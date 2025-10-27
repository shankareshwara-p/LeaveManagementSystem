package com.dao;

import java.sql.SQLException;
import java.util.List;

import com.dto.AllUserDTO;
import com.model.Employee;
import com.model.User;

public interface UserDAO {

	User findByEmailAndPassword(String email, String password) throws SQLException;

	List<User> findManagerByDeptId(int deptId) throws SQLException;

	List<AllUserDTO> findAll() throws SQLException;

	boolean insertUser(User user , int creatorId) throws SQLException;

	boolean deleteUser(int id, int updatorId) throws SQLException;
	
	AllUserDTO findById(int user_id) throws SQLException;

	boolean updateUser(User user, int adminId) throws SQLException;

	String getPasswordById(int userId) throws SQLException ;

	boolean updatePassword(int userId, String hashedPassword) throws SQLException ;

	boolean updateUser(User user) throws SQLException;

}
