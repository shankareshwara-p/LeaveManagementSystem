package com.dao;

import java.sql.SQLException;
import java.util.List;

import com.model.LeaveType;

public interface LeaveTypeDAO {
	List<LeaveType> getAllLeaveTypes() throws SQLException;

	boolean insertLeaveType(LeaveType leaveType, int creatorId)  throws SQLException;

	boolean deleteLeaveType(int id , int updatorId)  throws SQLException;

	boolean updateLeaveType(LeaveType leaveType, int updatorId) throws SQLException;
}
