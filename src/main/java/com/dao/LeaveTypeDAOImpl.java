package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.model.LeaveType;
import com.util.DatabaseConnection;

public class LeaveTypeDAOImpl implements LeaveTypeDAO{

	public List<LeaveType> getAllLeaveTypes() throws SQLException {
		
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<LeaveType> leaveTypes= new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "select id , name , description from [O_LMS].[M_S_leave_type] where is_deleted = 0";
			st = conn.prepareStatement(query);
			rs = st.executeQuery();
			
			while(rs.next()) {
				LeaveType leavetype = new LeaveType(rs.getInt("id") , rs.getString("name") , rs.getString("description"));
				leaveTypes.add(leavetype);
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
		return leaveTypes;
	}

	@Override
	public boolean insertLeaveType(LeaveType leaveType , int creatorId) throws SQLException {
		
		Connection conn = null;
		PreparedStatement st = null;
		
		 try {

			 	conn = DatabaseConnection.getConnection();
				String query = "INSERT INTO [O_LMS].[M_S_leave_type] (name, description , created_by) VALUES (?, ? , ?)";
				st = conn.prepareStatement(query);
		
	            st.setString(1, leaveType.getName());
	            st.setString(2, leaveType.getDescription());
	            st.setInt(3, creatorId);

	            int rows = st.executeUpdate();

	            return rows > 0;
	        }
		 catch(SQLException e) {
//			 if (conn != null) conn.rollback();
	         // Check if it's a UNIQUE constraint violation (duplicate email)
	            if (e.getMessage().contains("UNIQUE") || e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
	            	System.out.println("wwww");
	                throw new SQLException("leave type already exists.");
	            } else {
	            	System.out.println("ggg");
	                throw e;
	            }
			}
			finally {
				conn.close();
				st.close();
				
			}
		 
	}

	@Override
	public boolean deleteLeaveType(int id , int updatorId) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		
		 try {
			
			 	conn = DatabaseConnection.getConnection();
			 	String query = "UPDATE [O_LMS].[M_S_leave_type] SET is_deleted = 1 , updated_by = ? , updated_at = GETUTCDATE() WHERE id = ?";
				st = conn.prepareStatement(query);
		
				st.setInt(1, updatorId);
	            st.setInt(2, id);

	          
	            int rows = st.executeUpdate();

	            return rows > 0;
	        }
		 catch(SQLException e) {
             throw new SQLException("Error deleting leave type" + e.getMessage());

			}
			finally {
				conn.close();
				st.close();
				
			}
		 
	}
	
	@Override
	public boolean updateLeaveType(LeaveType leaveType, int updatorId) throws SQLException {
	    Connection conn = null;
	    PreparedStatement st = null;
	    try {
	        conn = DatabaseConnection.getConnection();
	        String query = "UPDATE O_LMS.M_S_leave_type SET name = ?, description = ?, updated_by = ?, updated_at = GETUTCDATE() WHERE id = ? AND is_deleted = 0";
	        st = conn.prepareStatement(query);
	        st.setString(1, leaveType.getName());
	        st.setString(2, leaveType.getDescription());
	        st.setInt(3, updatorId);
	        st.setInt(4, leaveType.getId());

	        return st.executeUpdate() > 0;
	    } 
	    catch(SQLException e) {
            throw new SQLException("Error updating leave type" + e.getMessage());

			}
	    finally {
	        if (st != null) st.close();
	        if (conn != null) conn.close();
	    }
	}

	
	
}
