package com.servlet;

import java.io.IOException;
import java.sql.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dto.ResponseBO;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.model.Department;
import com.model.LeaveType;
import com.model.User;
import com.service.AdminService;
import com.service.AdminServiceImpl;
import com.util.JsonUtil;

public class AdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	AdminService adminService;

	Gson gson;

	@Override
	public void init() {
		adminService = new AdminServiceImpl(getServletContext());
		gson = new Gson();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String action = request.getParameter("action");
		ResponseBO<?> res = null;

		switch (action) {
		case "getMyEmployees":
			res = adminService.getAllEmployees();
			break;
		case "getDepartments":
			System.out.println("hello");
			res = adminService.getAllDepartments();
			break;
		case "getManagersByDept":
			int deptId = Integer.parseInt(request.getParameter("deptId"));
			res = adminService.getManagersByDept(deptId);
			System.out.println(res);
			break;
		case "getEmployeeById":
			 int emp_id = Integer.parseInt(request.getParameter("id"));
			 System.out.println(emp_id);
			 res = adminService.getEmployeeById(emp_id);
			break;

		}

		JsonUtil.sendJson(response, res);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getParameter("action");
		System.out.println(request.getParameter("action"));

		ResponseBO<?> res = null;

		switch (action) {
		case "addUser":

			User user = new User();
			user.setName(request.getParameter("name"));
			user.setEmail(request.getParameter("email"));
			user.setPhone(request.getParameter("phone"));

			String dobStr = request.getParameter("dob"); // yyyy-MM-dd
			user.setDob(Date.valueOf(dobStr)); // convert to java.sql.Date

			user.setGender(request.getParameter("gender"));
			user.setAddress(request.getParameter("address"));
			user.setCity(request.getParameter("city"));
			user.setCountry(request.getParameter("country"));
			user.setPassword(request.getParameter("password"));
			user.setRole(request.getParameter("role"));

			String deptIdStr = request.getParameter("departmentId");
			if (deptIdStr != null && !deptIdStr.isEmpty()) {
				user.setDepartmentId(Integer.parseInt(deptIdStr));
			}

			String mgrIdStr = request.getParameter("managerId");
			if (mgrIdStr != null && !mgrIdStr.isEmpty()) {
				user.setManagerId(Integer.parseInt(mgrIdStr));
			}
			int adminId = Integer.parseInt(request.getParameter("adminId"));

			res = adminService.addUser(user , adminId , request.getParameter("password"));
//            response.getWriter().write(success ? "SUCCESS" : "FAILURE");

			break;
		case "addLeaveType":
			System.out.println(request.getParameter("action"));

			System.out.println(request.getParameter("name"));
			LeaveType leaveType = new LeaveType();
			leaveType.setName(request.getParameter("name"));
			leaveType.setDescription(request.getParameter("description"));
			adminId = Integer.parseInt(request.getParameter("adminId"));

			System.out.println(leaveType);
			res = adminService.addLeaveType(leaveType , adminId);
			break;
		case "addDepartment":
			System.out.println(request.getParameter("action") + "hh");

			System.out.println(request.getParameter("name"));
			Department department = new Department();
			department.setName(request.getParameter("name"));
			department.setCode(request.getParameter("code"));
			System.out.println(department);
			adminId = Integer.parseInt(request.getParameter("adminId"));

			res = adminService.addDepartment(department  , adminId);
			break;
		}

		JsonUtil.sendJson(response, res);
	}

	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String action = request.getParameter("action");

		ResponseBO<?> res = null;
		switch (action) {
		case "deleteLeaveType":

			String idStr = request.getParameter("id");
			

			String adminIdStr = request.getParameter("adminId");
			

			if (idStr == null || idStr.isEmpty()) {
				res = new ResponseBO(false, "Missing leave type ID", null, response.SC_BAD_REQUEST);
			} else {

				int id = Integer.parseInt(idStr);
				int adminId = Integer.parseInt(adminIdStr);
				res = adminService.deleteLeaveType(id ,adminId );

			}
			break;
		 case "deleteDepartment":

	            idStr = request.getParameter("id");
				 adminIdStr = request.getParameter("adminId");


	            if (idStr == null || idStr.isEmpty()) {
	                res = new ResponseBO<>(false, "Missing department ID", null, HttpServletResponse.SC_BAD_REQUEST);
	            } else {
	                try {
	                    int id = Integer.parseInt(idStr);
	                    int adminId = Integer.parseInt(adminIdStr);
	                    res = adminService.deleteDepartment(id ,adminId );
	                } catch (NumberFormatException e) {
	                    res = new ResponseBO<>(false, "Invalid department ID", null, HttpServletResponse.SC_BAD_REQUEST);
	                }
	            }
	            break;
		 case "deleteUser":

	            idStr = request.getParameter("id");
				 adminIdStr = request.getParameter("adminId");

				 System.out.println(idStr + " "+ adminIdStr);
	            if (idStr == null || idStr.isEmpty()) {
	                res = new ResponseBO<>(false, "Missing department ID", null, HttpServletResponse.SC_BAD_REQUEST);
	            } else {
	                try {
	                    int id = Integer.parseInt(idStr);
	                    int adminId = Integer.parseInt(adminIdStr);
	                    res = adminService.deleteUser(id ,adminId );
	                } catch (NumberFormatException e) {
	                    res = new ResponseBO<>(false, "Invalid department ID", null, HttpServletResponse.SC_BAD_REQUEST);
	                }
	            }
	            break;
		}

		JsonUtil.sendJson(response, res);
	}

	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response)
	        throws ServletException, IOException {

	    // Step 1: Read JSON body
	    String jsonString = JsonUtil.readJsonBody(request);
	    JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);

	    // Step 2: Extract action
	    String action = jsonObject.get("action").getAsString();
	    System.out.println(action + " PUT called");

	    ResponseBO<?> res = null;

	    switch (action) {

	        case "updateLeaveType": {
	            try {
	                LeaveType leaveType = new LeaveType();
	                leaveType.setId(jsonObject.get("id").getAsInt());
	                leaveType.setName(jsonObject.get("name").getAsString());
	                leaveType.setDescription(jsonObject.has("description") ? jsonObject.get("description").getAsString() : null);

	                int adminId = jsonObject.get("adminId").getAsInt();

	                res = adminService.updateLeaveType(leaveType, adminId);
	            } catch (Exception e) {
	                e.printStackTrace();
	                res = new ResponseBO<>(false, "Invalid data for Leave Type: " + e.getMessage(),
	                        null, HttpServletResponse.SC_BAD_REQUEST);
	            }
	            break;
	        }

	        case "updateDepartment": {
	            try {
	                Department dept = new Department();
	                dept.setId(jsonObject.get("id").getAsInt());
	                dept.setName(jsonObject.get("name").getAsString());
	                dept.setCode(jsonObject.get("code").getAsString());

	                int adminId = jsonObject.get("adminId").getAsInt();

	                res = adminService.updateDepartment(dept, adminId);
	            } catch (Exception e) {
	                e.printStackTrace();
	                res = new ResponseBO<>(false, "Invalid data for Department: " + e.getMessage(),
	                        null, HttpServletResponse.SC_BAD_REQUEST);
	            }
	            break;
	        }

	        case "updateUser": {
	            try {
	                User userToUpdate = new User();

	                userToUpdate.setId(jsonObject.get("id").getAsInt());
	                userToUpdate.setName(jsonObject.get("name").getAsString());
	                userToUpdate.setEmail(jsonObject.get("email").getAsString());
	                userToUpdate.setRole(jsonObject.get("role").getAsString());
	                if (jsonObject.has("phone") && !jsonObject.get("phone").isJsonNull()) {
	                    userToUpdate.setPhone(jsonObject.get("phone").getAsString());
	                }

	                if (jsonObject.has("address") && !jsonObject.get("address").isJsonNull()) {
	                    userToUpdate.setAddress(jsonObject.get("address").getAsString());
	                }

	                if (jsonObject.has("city") && !jsonObject.get("city").isJsonNull()) {
	                    userToUpdate.setCity(jsonObject.get("city").getAsString());
	                }

	                if (jsonObject.has("country") && !jsonObject.get("country").isJsonNull()) {
	                    userToUpdate.setCountry(jsonObject.get("country").getAsString());
	                }

	                if (jsonObject.has("gender") && !jsonObject.get("gender").isJsonNull()) {
	                    userToUpdate.setGender(jsonObject.get("gender").getAsString());
	                }

	                if (jsonObject.has("dob") && !jsonObject.get("dob").isJsonNull()) {
	                    String dobStr = jsonObject.get("dob").getAsString();
	                    if (!dobStr.isEmpty()) { // Optional: skip empty strings
	                        userToUpdate.setDob(Date.valueOf(dobStr));
	                    }
	                }

	                if (jsonObject.has("departmentId") && !jsonObject.get("departmentId").isJsonNull()) {
	                    userToUpdate.setDepartmentId(jsonObject.get("departmentId").getAsInt());
	                }

	                if (jsonObject.has("managerId") && !jsonObject.get("managerId").isJsonNull()) {
	                    userToUpdate.setManagerId(jsonObject.get("managerId").getAsInt());
	                }

	                int adminIdUpd = jsonObject.get("adminId").getAsInt();

	                res = adminService.updateUser(userToUpdate, adminIdUpd);
	            } catch (Exception e) {
	                e.printStackTrace();
	                res = new ResponseBO<>(false, "Invalid data for User Update: " + e.getMessage(),
	                        null, HttpServletResponse.SC_BAD_REQUEST);
	            }
	            break;
	        }

	        default:
	            res = new ResponseBO<>(false, "Unknown action: " + action,
	                    null, HttpServletResponse.SC_BAD_REQUEST);
	            break;
	    }

	    JsonUtil.sendJson(response, res);
	}

}
