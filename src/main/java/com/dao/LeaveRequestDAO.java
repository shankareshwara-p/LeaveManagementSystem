package com.dao;

import java.sql.SQLException;
import java.util.List;

import com.dto.LeaveDetailDTO;
import com.model.Employee;
import com.model.LeaveRequest;

public interface LeaveRequestDAO {
	int addLeaveRequest(LeaveRequest req) throws SQLException;

	List<LeaveDetailDTO> getLeaveRequestByManagerID(int manager_id) throws SQLException;
	
	List<LeaveRequest> getLeaveRequestByEmpID(int emp_id)throws SQLException;

	List<LeaveRequest> getLeaveRequestWithFilterByEmpID(int emp_id, boolean pending, boolean approved, boolean rejected) throws SQLException;

	boolean updateStatus(int leaveId, String status, String description, int managerId, int days);

	int getLeaveRequestCountByManagerID(int manager_id) throws SQLException;

	int getPendingLeaveRequestCountByManagerID(int manager_id) throws SQLException;

	int getApprovedLeaveRequestCountByManagerID(int manager_id) throws SQLException;

	int getRejectedLeaveRequestCountByManagerID(int manager_id) throws SQLException;

	int getLeaveRequestCountByEmpID(int emp_id) throws SQLException;

	int getPendingLeaveRequestCountByEmpID(int emp_id) throws SQLException;

	int getApprovedLeaveRequestCountByEmpID(int emp_id) throws SQLException;

	int getRejectedLeaveRequestCountByEmpID(int emp_id) throws SQLException;

	List<LeaveRequest> getLeaveRequestWithFilterByManagerID(int manager_id, boolean pending, boolean approved,
			boolean rejected) throws SQLException;

	
}
