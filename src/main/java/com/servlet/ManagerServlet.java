package com.servlet;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dto.ResponseBO;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.service.ManagerService;
import com.service.ManagerServiceImpl;
import com.util.JsonUtil;


public class ManagerServlet extends HttpServlet {
	
       ManagerService managerService;
       Gson gson;
       @Override
       public void init() {
           managerService = new ManagerServiceImpl(getServletContext());
           gson = new Gson();
       }
  
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String action = request.getParameter("action");
		ResponseBO<?> res = null;
		
		switch(action) {
		case "getLeaveRequests" :
			int manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getAllLeavesByManagerId(manager_id);
			break;
		case "getEmpLeaveRqWithFilterByManagerId":
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			boolean pending =Boolean.parseBoolean(request.getParameter("pending") == null ? "false" : request.getParameter("pending"));
			boolean approved =Boolean.parseBoolean(request.getParameter("approved") == null ? "false" : request.getParameter("approved"));
			boolean rejected =Boolean.parseBoolean(request.getParameter("rejected") == null ? "false" : request.getParameter("rejected"));
			System.out.println(manager_id);
			System.out.println(request.getParameter("approved"));
			res = managerService.getAllLeavesWithFilterByManagerId(manager_id , pending , approved , rejected);
			break;
		case "approveRequest":
		case "rejectRequest":
			String leaveIdStr = request.getParameter("leaveId");
			int leaveId = Integer.parseInt(leaveIdStr);
			String employeeEmail = request.getParameter("employeeEmail");
			String description = request.getParameter("description");
			int managerId = Integer.parseInt(request.getParameter("managerId"));
			int days = Integer.parseInt(request.getParameter("totalDays"));
			res = managerService.updateLeaveStatus(leaveId, action.equals("approveRequest") ? "Approved" : "Rejected" , employeeEmail , description , managerId , days);
			break;
		case "getMyEmployees":
			 manager_id = Integer.parseInt(request.getParameter("manager_id"));
			 res = managerService.getAllEmployeesByManagerId(manager_id);
			break;
		case "fetchEmpLeavesByManager":
			 manager_id = Integer.parseInt(request.getParameter("manager_id"));
			 res = managerService.getAllLeavesByManagerId(manager_id);
			break;
		case "getMyEmployeesCount":
			
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getAllEmployeesCountByManagerId(manager_id);
			
			break;	
		case "getLeaveRequestCount":
			
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getAllLeaveRequestCountByManagerId(manager_id);
			
			break;	
		case "getPendingLeaveCount":
			
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getPendingLeaveRequestCountByManagerId(manager_id);
			
			break;
		case "getApprovedLeaveCount":
			
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getApprovedLeaveRequestCountByManagerId(manager_id);
			
			break;
		case "getRejectedLeaveCount":
			
			manager_id = Integer.parseInt(request.getParameter("manager_id"));
			res = managerService.getRejectedLeaveRequestCountByManagerId(manager_id);
			
			break;
		}
		
		JsonUtil.sendJson(response, res);

	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		doGet(request, response);
	}

	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String jsonString = JsonUtil.readJsonBody(request);
		JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);
		String action = jsonObject.get("action").getAsString();
		
		ResponseBO<?> res = null;
		
		switch(action) {
		case "approveRequest":
		case "rejectRequest":
			String leaveIdStr = jsonObject.get("leaveId").getAsString();
			int leaveId = Integer.parseInt(leaveIdStr);
			String employeeEmail = jsonObject.get("employeeEmail").getAsString();
			String description = jsonObject.get("description").getAsString();
			int managerId = Integer.parseInt(jsonObject.get("managerId").getAsString());
			int days = Integer.parseInt(jsonObject.get("totalDays").getAsString());
			res = managerService.updateLeaveStatus(leaveId, action.equals("approveRequest") ? "Approved" : "Rejected" , employeeEmail , description , managerId , days);
			break;
		
		}
		
		JsonUtil.sendJson(response, res);
	}
	
	

}
