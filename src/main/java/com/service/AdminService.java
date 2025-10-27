package com.service;

import com.dto.ResponseBO;
import com.model.Department;
import com.model.LeaveType;
import com.model.User;

public interface AdminService {

	ResponseBO<?> getAllEmployees();

	ResponseBO<?> getAllDepartments();

	ResponseBO<?> getManagersByDept(int deptId);

	ResponseBO<?> addUser(User user , int adminId, String password);

	ResponseBO<?> addLeaveType(LeaveType leaveType, int adminId);

	ResponseBO<?> addDepartment(Department department, int adminId);

	ResponseBO<?> deleteLeaveType(int id ,    int adminId);

	ResponseBO<?> deleteDepartment(int id ,      int adminId);

	ResponseBO<?> deleteUser(int id, int adminId);

	ResponseBO<?> getEmployeeById(int emp_id);

	ResponseBO<?> updateDepartment(Department department, int adminId);

	ResponseBO<?> updateLeaveType(LeaveType leaveType, int adminId);

	ResponseBO<?> updateUser(User userToUpdate, int adminIdUpd);
}
