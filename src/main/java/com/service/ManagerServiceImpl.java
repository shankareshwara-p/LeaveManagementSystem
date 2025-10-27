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
import com.dto.LeaveDetailDTO;
import com.dto.ResponseBO;
import com.model.Employee;
import com.model.LeaveRequest;

public class ManagerServiceImpl implements ManagerService{
	
	private LeaveRequestDAO leaveRequestDAO;
	private EmployeeDAO employeeDAO;
	private EmailService emailService;
	private ExecutorService executorService;
	
	 public ManagerServiceImpl(ServletContext context) {
		 leaveRequestDAO = new LeaveRequestDAOImpl();
		 employeeDAO = new EmployeeDAOImpl();
	     emailService = new EmailServiceImpl();
	     executorService = (ExecutorService) context.getAttribute("executorService");
	 }
	
	@Override
	public ResponseBO<?> getAllLeavesByManagerId(int manager_id) {
		
		ResponseBO<?> res =  new ResponseBO(false , "no leaves Requests" , null  , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<LeaveDetailDTO> leaveDetails = leaveRequestDAO.getLeaveRequestByManagerID(manager_id);
		
			
				 res = new ResponseBO(true , "leave Requests fetched" , leaveDetails , HttpServletResponse.SC_OK);	
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}
	
	

	@Override
	public ResponseBO<?> getAllLeavesWithFilterByManagerId(int manager_id, boolean pending, boolean approved,
			boolean rejected) {
		ResponseBO<?> res =  new ResponseBO(false , "Sorry no leave history found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<LeaveRequest> leaveTypes = leaveRequestDAO.getLeaveRequestWithFilterByManagerID(manager_id , pending , approved , rejected);
			
			
				 res = new ResponseBO(true , "All leave history fetched" , leaveTypes , HttpServletResponse.SC_OK);	
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getAllEmployeesByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no employees found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<Employee> employees = employeeDAO.findByManagerId(manager_id);
			
			if(!employees.isEmpty()) {
				 res = new ResponseBO(true , "all employees fetched" , employees , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
		
	}

	@Override
	public ResponseBO<?>updateLeaveStatus(int leaveId, String status, String employeeEmail, String description, int managerId , int days){
		
		 boolean isUpdated = leaveRequestDAO.updateStatus(leaveId, status , description , managerId , days);
		 ResponseBO<?> responseBo;
	        if (isUpdated) {
	            
	           

//	            executorService.submit(() -> {
//	                try {
//	                    String subject = "Leave Request " + status;
//	                    String body = "Your leave request (ID: " + leaveId + ") has been " + status.toLowerCase() + ".";
//	                    emailService.sendEmail(employeeEmail, subject, body);
//	                } catch (Exception e) {
//	                    e.printStackTrace();
//	                }
//	            });
	        	
	        	
	            responseBo = new ResponseBO(isUpdated, ("Leave request " + status.toLowerCase() + " successfully!") , null , HttpServletResponse.SC_BAD_REQUEST );
	            
	        } else {
	        	responseBo = new ResponseBO(isUpdated, "Failed to update leave request!" , null , HttpServletResponse.SC_CREATED);
	           
	        }
	        return responseBo;
	}

	@Override
	public ResponseBO<?> getAllEmployeesCountByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no employees found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int employeesCount = employeeDAO.getCountByManagerId(manager_id);
			
			if(employeesCount > 0) {
				 res = new ResponseBO(true , "all employees count fetched" , employeesCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getAllLeaveRequestCountByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getLeaveRequestCountByManagerID(manager_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "all leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getPendingLeaveRequestCountByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no pending leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getPendingLeaveRequestCountByManagerID(manager_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "pending leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getApprovedLeaveRequestCountByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no approved leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getApprovedLeaveRequestCountByManagerID(manager_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "approved leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getRejectedLeaveRequestCountByManagerId(int manager_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no approved leaves Requests" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			int leaveCount = leaveRequestDAO.getRejectedLeaveRequestCountByManagerID(manager_id);
		
			if(leaveCount > 0) {
				 res = new ResponseBO(true , "approved leave Requests count fetched" , leaveCount , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}


	

}
