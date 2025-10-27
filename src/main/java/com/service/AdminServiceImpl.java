package com.service;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutorService;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletResponse;

import com.dao.DepartmentDAO;
import com.dao.DepartmentDAOImpl;
import com.dao.EmployeeDAO;
import com.dao.EmployeeDAOImpl;
import com.dao.LeaveTypeDAO;
import com.dao.LeaveTypeDAOImpl;
import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.AllUserDTO;
import com.dto.ResponseBO;
import com.model.Department;
import com.model.LeaveType;
import com.model.User;

public class AdminServiceImpl implements AdminService{

//	private LeaveRequestDAO leaveRequestDAO;
	private EmployeeDAO employeeDAO;
	private DepartmentDAO departmentDAO;
	private UserDAO userDAO;
	private LeaveTypeDAO leaveTypeDAO;
	private ExecutorService executorService;
	private EmailService emailService;
	 public AdminServiceImpl(ServletContext context) {
//		 leaveRequestDAO = new LeaveRequestDAOImpl();
		 employeeDAO = new EmployeeDAOImpl();
		 departmentDAO = new DepartmentDAOImpl();
		 userDAO = new UserDAOImpl();
		 leaveTypeDAO = new LeaveTypeDAOImpl();
	     executorService = (ExecutorService) context.getAttribute("executorService");
	     emailService = new EmailServiceImpl();

	 }
	 
	@Override
	public ResponseBO<?> getAllEmployees() {
		ResponseBO<?> res =  new ResponseBO(false , "no employees found" , null , HttpServletResponse.SC_FOUND);
		try {
			List<AllUserDTO> users = userDAO.findAll();
			
			if(!users.isEmpty()) {
				 res = new ResponseBO(true , "all employees fetched" , users , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getAllDepartments() {
		ResponseBO<?> res =  new ResponseBO(false , "no department found" , null , HttpServletResponse.SC_FOUND);
		try {
			List<Department> departments = departmentDAO.findAll();
			
			if(!departments.isEmpty()) {
				 res = new ResponseBO(true , "all department fetched" , departments , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> getManagersByDept( int deptId) {
		ResponseBO<?> res =  new ResponseBO(false , "no Managers found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			List<User> managers = userDAO.findManagerByDeptId(deptId);
			
			if(!managers.isEmpty()) {
				 res = new ResponseBO(true , "managers fetched" , managers , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	@Override
	public ResponseBO<?> addUser(User user , int adminId , String password) {

	    ResponseBO<?> res = new ResponseBO<>(false, "User not created", null, HttpServletResponse.SC_FOUND);

	    try {
	        boolean inserted = userDAO.insertUser(user , adminId);

	        if(inserted) {
	            res = new ResponseBO<>(true, "User created successfully", inserted, HttpServletResponse.SC_OK);
	            
//	            executorService.submit(() -> {
//                try {
//                	String subject = "Your LeaveEase Account Has Been Created";
//                    String body = """
//                            Hello %s,
//
//                            Your account has been successfully created on *LeaveEase*.
//
//                            Here are your login details:
//                            ----------------------------------
//                            Email ID: %s
//                            Password: %s
//                            ----------------------------------
//
//                            You can log in using the following link:
//                            http://localhost:8080/LeaveManagementSystem/
//
//                            Please change your password after your first login for security purposes.
//
//                            Best regards,
//                            LeaveEase Team
//                            """.formatted(user.getName(), user.getEmail(), password);
//
//                    emailService.sendEmail(user.getEmail(), subject, body);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            });
	        }
	    } catch (SQLException e) {
	        res = new ResponseBO<>(false, e.getMessage(), null, HttpServletResponse.SC_BAD_REQUEST);
	        e.printStackTrace();
	    }
	    return res;
	}

	@Override
	public ResponseBO<?> addLeaveType(LeaveType leaveType ,int  adminId) {
		 try {
	            boolean inserted = leaveTypeDAO.insertLeaveType(leaveType , adminId);

	            if (inserted) {
	                return new ResponseBO<>(true, "Leave type added successfully!", leaveType, HttpServletResponse.SC_OK);
	            } else {
	                return new ResponseBO<>(false, "Failed to add leave type", null, HttpServletResponse.SC_BAD_REQUEST);
	            }

	        } catch (SQLException e) {
	            // Handle duplicate email or name errors gracefully
	            return new ResponseBO<>(false, e.getMessage(), null, HttpServletResponse.SC_CONFLICT);
	        } 
	}

	@Override
	public ResponseBO<?> addDepartment(Department department , int adminId) {
		 try {
	            boolean inserted = departmentDAO.insertDepartment(department , adminId);

	            if (inserted) {
	                return new ResponseBO<>(true, "department added successfully!", department, HttpServletResponse.SC_OK);
	            } else {
	                return new ResponseBO<>(false, "Failed to add department", null, HttpServletResponse.SC_BAD_REQUEST);
	            }

	        } catch (SQLException e) {
	            // Handle duplicate email or name errors gracefully
	            return new ResponseBO<>(false, e.getMessage(), null, HttpServletResponse.SC_CONFLICT);
	        } 
	}

	@Override
	public ResponseBO<?> deleteLeaveType(int id , int adminId) {
		 try {
	            boolean deleted = leaveTypeDAO.deleteLeaveType(id , adminId);
	            if (deleted) {
	                return new ResponseBO<>(true, "Leave type deleted successfully", null , HttpServletResponse.SC_OK);
	            } else {
	                return new ResponseBO(false, "Leave type not found", null , HttpServletResponse.SC_BAD_REQUEST);
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	            return new ResponseBO(false, e.getMessage(), null, HttpServletResponse.SC_NOT_FOUND);
	        }
	}

	@Override
	public ResponseBO<?> deleteDepartment(int id , int adminId) {
	    try {
	        boolean deleted = departmentDAO.deleteDepartment(id , adminId);
	        if (deleted) {
	            return new ResponseBO<>(true, "Department deleted successfully", null, HttpServletResponse.SC_OK);
	        } else {
	            return new ResponseBO<>(false, "Department not found", null, HttpServletResponse.SC_NOT_FOUND);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return new ResponseBO<>(false, "Error deleting department: " + e.getMessage(), null, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	    }
	}

	@Override
	public ResponseBO<?> deleteUser(int id, int adminId) {
		try {
	        boolean deleted = userDAO.deleteUser(id , adminId);
	        if (deleted) {
	            return new ResponseBO<>(true, "user deleted successfully", null, HttpServletResponse.SC_OK);
	        } else {
	            return new ResponseBO<>(false, "use not found", null, HttpServletResponse.SC_NOT_FOUND);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return new ResponseBO<>(false,  e.getMessage(), null, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	    }
	}

	@Override
	public ResponseBO<?> getEmployeeById(int emp_id) {
		ResponseBO<?> res =  new ResponseBO(false , "no user found" , null , HttpServletResponse.SC_NOT_FOUND);
		try {
			AllUserDTO user = userDAO.findById(emp_id);
			
			if(user != null) {
				 res = new ResponseBO(true , " user fetched" , user , HttpServletResponse.SC_OK);	
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return res;
	}

	
	@Override
	public ResponseBO<?> updateLeaveType(LeaveType leaveType, int adminId) {
	    try {
	        boolean updated = leaveTypeDAO.updateLeaveType(leaveType ,  adminId);
	        if (updated) {
	            return new ResponseBO<>(true, "Leave type updated successfully", null, HttpServletResponse.SC_OK);
	        } else {
	            return new ResponseBO<>(false, "Leave type not found", null, HttpServletResponse.SC_NOT_FOUND);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return new ResponseBO<>(false, "Error updating leave type: " + e.getMessage(), null, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	    }
	}

	@Override
	public ResponseBO<?> updateDepartment(Department department, int adminId) {
	    try {
	        boolean updated = departmentDAO.updateDepartment(department, adminId);
	        if (updated) {
	            return new ResponseBO<>(true, "Department updated successfully", null, HttpServletResponse.SC_OK);
	        } else {
	            return new ResponseBO<>(false, "Department not found", null, HttpServletResponse.SC_NOT_FOUND);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return new ResponseBO<>(false, "Error updating department: " + e.getMessage(), null, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	    }
	}

	@Override
	public ResponseBO<?> updateUser(User user, int adminId) {
	    ResponseBO<?> res = new ResponseBO<>(false, "User not updated", null, HttpServletResponse.SC_FOUND);

	    try {
	        boolean updated = userDAO.updateUser(user, adminId);

	        if (updated) {
	            res = new ResponseBO<>(true, "User updated successfully", updated, HttpServletResponse.SC_OK);
	        }
	    } catch (SQLException e) {
	        res = new ResponseBO<>(false, e.getMessage(), null, HttpServletResponse.SC_BAD_REQUEST);
	        e.printStackTrace();
	    }

	    return res;
	}


}
