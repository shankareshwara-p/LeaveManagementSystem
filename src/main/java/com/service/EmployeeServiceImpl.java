package com.service;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutorService;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletResponse;

import com.dao.EmployeeDAO;
import com.dao.EmployeeDAOImpl;
import com.dao.LeaveRequestDAO;
import com.dao.LeaveRequestDAOImpl;
import com.dto.ResponseBO;
import com.model.LeaveRequest;

public class EmployeeServiceImpl implements EmployeeService{
	
	LeaveRequestDAO leaveRequestDAO;
	EmployeeDAO employeeDAO;
	public EmployeeServiceImpl() {
		 leaveRequestDAO = new LeaveRequestDAOImpl();
		 employeeDAO = new EmployeeDAOImpl();
	     
	 }
	public ResponseBO<?> addLeaveRequest(LeaveRequest req){
		
		
		ResponseBO<?> response = null;
		try {
			int count = leaveRequestDAO.addLeaveRequest(req);
			if(count > 0) {
				response = new ResponseBO(true, "added successfully", null , HttpServletResponse.SC_CREATED);
			}
			else {
				response = new ResponseBO(false , "sorry request can't add to database" ,null ,  HttpServletResponse.SC_BAD_REQUEST );
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return response;
		
	}
	@Override
	public ResponseBO<?> getAllLeavesByEmpId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "Sorry no leave history found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<LeaveRequest> leaveTypes = leaveRequestDAO.getLeaveRequestByEmpID(emp_id);
			
			if(!leaveTypes.isEmpty()) {
				 res = new ResponseBO(true , "All leave history fetched" , leaveTypes , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;

	}
	
	@Override
	public ResponseBO<?> getAllLeavesWithFilterByEmpId(int emp_id, boolean pending, boolean approved, boolean rejected){
		
		ResponseBO<?> res =  new ResponseBO(false , "Sorry no leave history found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<LeaveRequest> leaveTypes = leaveRequestDAO.getLeaveRequestWithFilterByEmpID(emp_id , pending , approved , rejected);
			
			
				 res = new ResponseBO(true , "All leave history fetched" , leaveTypes , HttpServletResponse.SC_OK);	
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getBalanceLeaveCountByempId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = employeeDAO.getBalanceLeaveCountByEmpID(emp_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "all leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getAllLeaveRequestCountByempId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getLeaveRequestCountByEmpID(emp_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "all leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getPendingLeaveRequestCountByempId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no pending leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getPendingLeaveRequestCountByEmpID(emp_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "pending leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getApprovedLeaveRequestCountByempId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no approved leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getApprovedLeaveRequestCountByEmpID(emp_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "approved leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getRejectedLeaveRequestCountByempId(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no approved leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getRejectedLeaveRequestCountByEmpID(emp_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "approved leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}
	
}
