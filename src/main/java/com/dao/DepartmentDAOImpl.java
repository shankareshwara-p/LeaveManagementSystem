package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.model.Department;
import com.util.DatabaseConnection;

public class DepartmentDAOImpl implements DepartmentDAO{

	@Override
	public List<Department> findAll() throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<Department> departments =new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "SELECT id , name , code  FROM [O_LMS].[M_S_department] WITH (NOLOCK) \r\n"
					+ "WHERE is_deleted = 0 ";
			st = conn.prepareStatement(query);
			rs = st.executeQuery();
			
			while(rs.next()) {
				Department department = new Department();
				department.setId(rs.getInt("id"));
				department.setName(rs.getString("name"));
				department.setCode(rs.getString("code"));
				
				departments.add(department);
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

		return departments;
	}

	@Override
	public boolean insertDepartment(Department department , int creatorId) throws SQLException {
	    
	    Connection conn = null;
	    PreparedStatement st = null;

	    try {
	        conn = DatabaseConnection.getConnection();
	        String query = "INSERT INTO [O_LMS].[M_S_department] (name, code , created_by) VALUES (?, ? , ?)";
	        st = conn.prepareStatement(query);

	        st.setString(1, department.getName());
	        st.setString(2, department.getCode());
	        st.setInt(3, creatorId);

	        int rows = st.executeUpdate();
	        return rows > 0;
	    } 
	    catch (SQLException e) {
	        // Handle UNIQUE constraint violation (duplicate name or code)
	        if (e.getMessage().contains("UNIQUE") || e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
	            // You can check which column caused the violation if SQL Server message contains it
	            String msg = e.getMessage().toLowerCase();
	            if (msg.contains("name")) {
	                throw new SQLException("Department name already exists.");
	            } else if (msg.contains("code")) {
	                throw new SQLException("Department code already exists.");
	            } else {
	                throw new SQLException("Department with same details already exists.");
	            }
	        } else {
	            throw e;
	        }
	    } 
	    finally {
	        if (st != null) st.close();
	        if (conn != null) conn.close();
	    }
	}

	
	@Override
	public boolean deleteDepartment(int id , int updatorId) throws SQLException {
	    Connection conn = null;
	    PreparedStatement st = null;

	    try {
	        conn = DatabaseConnection.getConnection();
	        String query = "UPDATE [O_LMS].[M_S_department] SET is_deleted = 1 , updated_by = ? , updated_at = GETUTCDATE() WHERE id = ?";
	        st = conn.prepareStatement(query);
	        st.setInt(1, updatorId);
	        st.setInt(2, id);

	        int rows = st.executeUpdate();
	        return rows > 0;

	    } catch (SQLException e) {
	        throw new SQLException("Error deleting department: " + e.getMessage());
	    } finally {
	        if (st != null) st.close();
	        if (conn != null) conn.close();
	    }
	}
	
	@Override
	public boolean updateDepartment(Department department, int updatorId) throws SQLException{
	    Connection conn = null;
	    PreparedStatement st = null;
	    try {
	        conn = DatabaseConnection.getConnection();
	        String query = "UPDATE O_LMS.M_S_department SET name = ?, code = ?, updated_by = ?, updated_at = GETUTCDATE() WHERE id = ? AND is_deleted = 0";
	        st = conn.prepareStatement(query);
	        st.setString(1, department.getName());
	        st.setString(2, department.getCode());
	        st.setInt(3, updatorId);
	        st.setInt(4, department.getId());
	        return st.executeUpdate() > 0;
	    } finally {
	        if (st != null) st.close();
	        if (conn != null) conn.close();
	    }
	}


}
