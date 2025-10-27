package com.service;

import com.dto.ResponseBO;
import com.model.LeaveRequest;

public interface EmployeeService {

	ResponseBO<?> addLeaveRequest(LeaveRequest req);
	
	ResponseBO<?> getAllLeavesByEmpId(int emp_id);

	ResponseBO<?> getAllLeavesWithFilterByEmpId(int emp_id, boolean pending, boolean approved, boolean rejected);

	ResponseBO<?> getBalanceLeaveCountByempId(int emp_id);

	ResponseBO<?> getAllLeaveRequestCountByempId(int emp_id);

	ResponseBO<?> getPendingLeaveRequestCountByempId(int emp_id);

	ResponseBO<?> getApprovedLeaveRequestCountByempId(int emp_id);

	ResponseBO<?> getRejectedLeaveRequestCountByempId(int emp_id);

	

}
