package com.service;

import com.dto.ResponseBO;

public interface ManagerService {

	ResponseBO<?> getAllLeavesByManagerId(int manager_id);

	ResponseBO<?> getAllEmployeesByManagerId(int manager_id);

	ResponseBO<?> updateLeaveStatus(int leaveId, String status, String employeeEmail, String description, int managerId, int days);

	ResponseBO<?> getAllEmployeesCountByManagerId(int manager_id);

	ResponseBO<?> getAllLeaveRequestCountByManagerId(int manager_id);

	ResponseBO<?> getPendingLeaveRequestCountByManagerId(int manager_id);

	ResponseBO<?> getApprovedLeaveRequestCountByManagerId(int manager_id);

	ResponseBO<?> getRejectedLeaveRequestCountByManagerId(int manager_id);

	ResponseBO<?> getAllLeavesWithFilterByManagerId(int manager_id, boolean pending, boolean approved,
			boolean rejected);

	
	
}
