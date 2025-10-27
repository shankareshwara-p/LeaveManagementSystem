package com.dao;

import java.sql.SQLException;
import java.util.List;

import com.model.Employee;
import com.model.LeaveRequest;

public interface EmployeeDAO {

	List<Employee> findByManagerId(int manager_id)  throws SQLException;

	List<Employee> findAll() throws SQLException;

	int getCountByManagerId(int manager_id) throws SQLException;

	int getBalanceLeaveCountByEmpID(int emp_id) throws SQLException;

	
 
}
