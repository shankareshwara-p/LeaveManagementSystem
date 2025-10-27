package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.dto.LeaveDetailDTO;
import com.model.LeaveRequest;
import com.util.DatabaseConnection;

public class LeaveRequestDAOImpl implements LeaveRequestDAO{

	@Override
	public int addLeaveRequest(LeaveRequest req) throws SQLException {
			
			Connection conn = null;
			PreparedStatement st = null;
			int rs = 0;
			
			
			try {
				
				conn = DatabaseConnection.getConnection();
				String query = "INSERT INTO O_LMS.M_S_Leave_Requests (emp_id, Leave_type_id, start_date, end_date, reason, created_by)\r\n"
						+ "VALUES (? , ? , ? , ? , ? , ?)";
				st = conn.prepareStatement(query);
				st.setInt(1, req.getEmp_id());
				st.setInt(2, req.getLeave_type_id());
				st.setDate(3, req.getStart_date());
				st.setDate(4, req.getEnd_date());
				st.setString(5, req.getReason());
				st.setInt(6, req.getEmp_id());
				rs = st.executeUpdate();	
			}
			catch(SQLException e) {
				e.printStackTrace();
			}
			finally {
				conn.close();
				st.close();
			}
			return rs;
		}
	
	@Override
	public List<LeaveDetailDTO> getLeaveRequestByManagerID(int manager_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<LeaveDetailDTO> leaveRequests= new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select lr.id , u.email , u.name as employee_name , u.id as employee_id ,e.balance_leave , lr.start_date , lr.end_date , lr.status ,lt.name as leave_type , lr.reason ,d.name as department_name, DATEDIFF(day, lr.start_date, lr.end_date)+1 AS total_days    from [O_LMS].[M_S_employee] e WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK)\r\n"
					+ "on e.user_id = u.id\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on e.user_id = lr.emp_id\r\n"
					+ "join O_LMS.M_S_department d WITH (NOLOCK)\r\n"
					+ "on e.department_id = d.id\r\n"
					+ "join O_LMS.M_S_leave_type lt WITH (NOLOCK)\r\n"
					+ "on lr.Leave_type_id = lt.id\r\n"
					+ "where e.manager_id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			rs = st.executeQuery();
			
			while(rs.next()) {
				LeaveDetailDTO leaveDetail = new LeaveDetailDTO(rs.getInt("id"), rs.getString("email"), rs.getString("employee_name"),rs.getInt("employee_id"), rs.getInt("balance_leave"), rs.getDate("start_date"), rs.getDate("end_date"), 
						rs.getString("status"), rs.getString("leave_type"), rs.getString("reason"), rs.getString("department_name"), rs.getInt("total_days"));
				leaveRequests.add(leaveDetail);
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveRequests;
	}
	
	@Override
	public List<LeaveRequest> getLeaveRequestByEmpID(int emp_id)throws SQLException{
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<LeaveRequest> leaveRequests= new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select lr.id , lr.start_date , lr.end_date , lr.status ,lt.name as leave_type , lr.reason , DATEDIFF(day, lr.start_date, lr.end_date)+1 AS total_days from O_LMS.M_S_Leave_Requests lr \r\n"
					+ "join O_LMS.M_S_leave_type lt\r\n"
					+ "on lr.Leave_type_id = lt.id\r\n"
					+ "where lr.emp_id = ?";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			rs = st.executeQuery();
			
			while(rs.next()) {
				LeaveRequest leaveRequest = new LeaveRequest();
				leaveRequest.setId(rs.getInt("id"));
				leaveRequest.setStart_date(rs.getDate("start_date"));
				leaveRequest.setEnd_date(rs.getDate("end_date"));
				leaveRequest.setStatus(rs.getString("status"));
				leaveRequest.setLeave_name(rs.getString("leave_type"));
				leaveRequest.setReason(rs.getString("reason"));
				leaveRequest.setTotalDays(rs.getInt("total_days"));
				leaveRequests.add(leaveRequest);
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveRequests;
		
	}

	
	@Override
	public List<LeaveRequest> getLeaveRequestWithFilterByEmpID (int emp_id, boolean pending, boolean approved, boolean rejected) throws SQLException{
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<LeaveRequest> leaveRequests= new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select lr.id , lr.start_date , lr.end_date , lr.status ,lt.name as leave_type , lr.reason , DATEDIFF(day, lr.start_date, lr.end_date)+1 AS total_days from O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_leave_type lt WITH (NOLOCK)\r\n"
					+ "on lr.Leave_type_id = lt.id\r\n"
					+ "where lr.emp_id = ? AND ( "
					+ "( ? = 0 AND ? = 0 AND ? = 0) "
					+ "OR ( "
					+ "( lr.status = 'Pending' AND ? = 1) "
					+ "OR ( lr.status = 'Approved' AND ? = 1) "
					+ "OR ( lr.status = 'Rejected' AND ? = 1) "
					+ ") "
					+ ")";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			st.setBoolean(2 , pending);
			st.setBoolean(3 , approved);
			st.setBoolean(4 , rejected);
			st.setBoolean(5 , pending);
			st.setBoolean(6 , approved);
			st.setBoolean(7 , rejected);
			rs = st.executeQuery();
			
			while(rs.next()) {
				LeaveRequest leaveRequest = new LeaveRequest();
				leaveRequest.setId(rs.getInt("id"));
				leaveRequest.setStart_date(rs.getDate("start_date"));
				leaveRequest.setEnd_date(rs.getDate("end_date"));
				leaveRequest.setStatus(rs.getString("status"));
				leaveRequest.setLeave_name(rs.getString("leave_type"));
				leaveRequest.setReason(rs.getString("reason"));
				leaveRequest.setTotalDays(rs.getInt("total_days"));
				leaveRequests.add(leaveRequest);
				
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		System.out.println(leaveRequests);
		return leaveRequests;
		
	}
	
	@Override
	public List<LeaveRequest> getLeaveRequestWithFilterByManagerID(int manager_id, boolean pending, boolean approved,
			boolean rejected) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<LeaveRequest> leaveRequests= new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select u.email , lr.id , lr.start_date , lr.end_date , lr.status ,lt.name as leave_type , lr.reason , DATEDIFF(day, lr.start_date, lr.end_date)+1 AS total_days from O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_leave_type lt WITH (NOLOCK)\r\n"
					+ "on lr.Leave_type_id = lt.id \r\n"
					+ "join O_LMS.M_S_employee e WITH (NOLOCK) \r\n"
					+ "on e.user_id = lr.emp_id \r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK) \r\n"
					+ "on e.user_id = u.id \r\n"
					+ "where e.manager_id = ? AND ( "
					+ "( ? = 0 AND ? = 0 AND ? = 0) "
					+ "OR ( "
					+ "( lr.status = 'Pending' AND ? = 1) "
					+ "OR ( lr.status = 'Approved' AND ? = 1) "
					+ "OR ( lr.status = 'Rejected' AND ? = 1) "
					+ ") "
					+ ")";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			st.setBoolean(2 , pending);
			st.setBoolean(3 , approved);
			st.setBoolean(4 , rejected);
			st.setBoolean(5 , pending);
			st.setBoolean(6 , approved);
			st.setBoolean(7 , rejected);
			rs = st.executeQuery();
			
			while(rs.next()) {
				LeaveRequest leaveRequest = new LeaveRequest();
				leaveRequest.setId(rs.getInt("id"));
				leaveRequest.setStart_date(rs.getDate("start_date"));
				leaveRequest.setEnd_date(rs.getDate("end_date"));
				leaveRequest.setStatus(rs.getString("status"));
				leaveRequest.setLeave_name(rs.getString("leave_type"));
				leaveRequest.setReason(rs.getString("reason"));
				leaveRequest.setTotalDays(rs.getInt("total_days"));
				leaveRequest.setEmail(rs.getString("email"));
				leaveRequests.add(leaveRequest);
				
				
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		System.out.println(leaveRequests);
		return leaveRequests;
		
	}

	@Override
	public boolean updateStatus(int leaveId, String status, String description, int managerId , int days) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "UPDATE  [O_LMS].[M_S_Leave_Requests] \r\n"
					+ "SET status = ? , \r\n"
					+ "description = ? , \r\n"
					+ "Updated_by = ? , \r\n"
					+ "Updated_at = GETUTCDATE() \r\n"
					+ "OUTPUT DELETED.status as oldStatus , DELETED.emp_id\r\n"
					+ "WHERE id = ? ";
			st = conn.prepareStatement(query);
			st.setString(1 , status);
			st.setString(2 , description);
			st.setInt(3 , managerId);
			st.setInt(4 , leaveId);
			rs = st.executeQuery();
			
			if(rs.next()) {
				
				String oldStatus = rs.getString("oldStatus");
				int emp_id = rs.getInt("emp_id");
				query = null;
				if(oldStatus.equals("Approved")) {
					
					query = "UPDATE [O_LMS].[M_S_employee] "
							+ "SET balance_leave = balance_leave + ? "
							+ "WHERE user_id = ?";
				}
				else{
					query = "UPDATE [O_LMS].[M_S_employee] "
							+ "SET balance_leave = balance_leave - ? "
							+ "WHERE user_id = ?";
				}
				
				if(query != null) {
					st = conn.prepareStatement(query);
					st.setInt(1 , days);
					st.setInt(2 , emp_id);
					int result = st.executeUpdate();
					
					return result > 0;
				}
				
			}
	
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			try {
				conn.close();
				st.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return false;
	}

	@Override
	public int getLeaveRequestCountByManagerID(int manager_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_S_employee] e WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK)\r\n"
					+ "on e.user_id = u.id\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on e.user_id = lr.emp_id\r\n"
					+ "where e.manager_id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getPendingLeaveRequestCountByManagerID(int manager_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_S_employee] e WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK)\r\n"
					+ "on e.user_id = u.id \r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on e.user_id = lr.emp_id AND lr.status = 'Pending' \r\n"
					+ "where e.manager_id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getApprovedLeaveRequestCountByManagerID(int manager_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_S_employee] e WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK)\r\n"
					+ "on e.user_id = u.id\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on e.user_id = lr.emp_id AND lr.status = 'Approved'\r\n"
					+ "where e.manager_id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getRejectedLeaveRequestCountByManagerID(int manager_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_S_employee] e WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_D_users u WITH (NOLOCK)\r\n"
					+ "on e.user_id = u.id\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on e.user_id = lr.emp_id AND lr.status = 'Rejected'\r\n"
					+ "where e.manager_id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , manager_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
				
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getLeaveRequestCountByEmpID(int emp_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_D_users] u WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on u.id = lr.emp_id \r\n"
					+ "where u.id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getPendingLeaveRequestCountByEmpID(int emp_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_D_users] u WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on u.id = lr.emp_id AND lr.status = 'pending'\r\n"
					+ "where u.id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getApprovedLeaveRequestCountByEmpID(int emp_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_D_users] u WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on u.id = lr.emp_id AND lr.status = 'Approved'\r\n"
					+ "where u.id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	@Override
	public int getRejectedLeaveRequestCountByEmpID(int emp_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		int leaveCount= 0;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select COUNT(1) as leaveCount from [O_LMS].[M_D_users] u WITH (NOLOCK)\r\n"
					+ "join O_LMS.M_S_Leave_Requests lr WITH (NOLOCK)\r\n"
					+ "on u.id = lr.emp_id AND lr.status = 'Rejected'\r\n"
					+ "where u.id = ? AND u.is_deleted = 0";
			st = conn.prepareStatement(query);
			st.setInt(1 , emp_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				leaveCount = rs.getInt("leaveCount");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		return leaveCount;
	}

	
}
