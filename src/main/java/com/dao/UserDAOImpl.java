package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import com.dto.AllUserDTO;
import com.model.User;
import com.util.DatabaseConnection;

public class UserDAOImpl implements UserDAO{

	public  User findByEmailAndPassword(String email, String password) throws SQLException {
		
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		User user = null;
		
		try {
			
			conn = DatabaseConnection.getConnection();
			rs = conn.createStatement().executeQuery("SELECT DB_NAME() AS current_db");
			if (rs.next()) {
				System.out.println("Connected to database: " + rs.getString("current_db"));
			}
			String query = "SELECT id , name , email , phone , dob , gender , address , city , country , role , password FROM SQLTraining.[O_LMS].[M_D_users] WHERE email = ? ";
			st = conn.prepareStatement(query);
			st.setString(1, email);
//			st.setString(2 , password);
			rs = st.executeQuery();
			
			if(rs.next()) {
				if(BCrypt.checkpw(password,rs.getString("password")))
				user = new User(rs.getInt("id") , rs.getString("name") , rs.getString("email"), rs.getString("phone") , rs.getDate("dob"),
						rs.getString("gender"), rs.getString("address"), rs.getString("city"), rs.getString("country"), rs.getString("role"));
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
		
		return user;
	}

	@Override
	public List<User> findManagerByDeptId(int deptId) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<User> managers = new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "SELECT U.id , U.name , U.email FROM [O_LMS].[M_D_users] U WITH (NOLOCK)\r\n"
					+ "join [O_LMS].[M_S_manager] M\r\n"
					+ "on U.id = M.user_id\r\n"
					+ "WHERE U.role = 'MANAGER' AND M.department_id = ? ";
			st = conn.prepareStatement(query);
			st.setInt(1, deptId);
			rs = st.executeQuery();
			
			while(rs.next()) {
				User user = new User();
				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setEmail(rs.getString("email"));
				managers.add(user);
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
		
		return managers;
	}

	
	@Override
	public List<AllUserDTO> findAll() throws SQLException{
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<AllUserDTO> users =new ArrayList<>();
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "SELECT u.id , u.name , u.email , u.phone , u.dob , u.gender , u.address , u.city , u.country , e.balance_leave , d.name as department_name, d.code , u.role FROM [O_LMS].[M_D_users] U WITH (NOLOCK)\r\n"
					+ "FULL join [O_LMS].[M_S_employee] E WITH (NOLOCK)\r\n"
					+ "on E.user_id = U.id \r\n"
					+ "FULL join [O_LMS].[M_S_manager] M WITH (NOLOCK)\r\n"
					+ "on M.user_id = U.id \r\n"
					+ "join [O_LMS].[M_S_department] D WITH (NOLOCK)\r\n"
					+ "on  D.id = E.department_id OR D.id = M.department_id\r\n"
					+ "WHERE U.is_deleted = 0 ";
			st = conn.prepareStatement(query);
			rs = st.executeQuery();
			
			while(rs.next()) {
				AllUserDTO user = new AllUserDTO();
				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setEmail(rs.getString("email"));
				user.setPhone(rs.getString("phone"));
				user.setDob(rs.getDate("dob"));
				user.setAddress(rs.getString("address"));
				user.setCity(rs.getString("city"));
				user.setCountry(rs.getString("country"));
				user.setBalance_leave(rs.getInt("balance_leave"));
				user.setDepartment_name(rs.getString("department_name"));
				user.setDepartment_code(rs.getString("code"));
				user.setRole(rs.getString("role"));
				users.add(user);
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

		return users;
	}

	@Override
	public boolean insertUser(User user , int creatorId) throws SQLException {
		Connection conn = null;
        PreparedStatement userStmt = null;
        PreparedStatement roleStmt = null;
        ResultSet rs = null;
        boolean success = false;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Transaction start

            // 1️⃣ Insert into User table
            String userQuery = "INSERT INTO O_LMS.M_D_users (name, email, phone, dob, gender, address, city, country, password, role , created_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ? , ?)";
            userStmt = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, user.getName());
            userStmt.setString(2, user.getEmail());
            userStmt.setString(3, user.getPhone());
            userStmt.setDate(4, user.getDob());
            userStmt.setString(5, user.getGender());
            userStmt.setString(6, user.getAddress());
            userStmt.setString(7, user.getCity());
            userStmt.setString(8, user.getCountry());
            userStmt.setString(9, user.getPassword());
            userStmt.setString(10, user.getRole());
            userStmt.setInt(11, creatorId);

            int affected = userStmt.executeUpdate();

            if (affected == 0) throw new SQLException("Creating user failed, no rows affected.");

            rs = userStmt.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) {
                userId = rs.getInt(1);
            } else {
                throw new SQLException("Creating user failed, no ID obtained.");
            }

            // 2️⃣ Insert into Employee or Manager table based on role
            switch (user.getRole().toUpperCase()) {
                case "EMPLOYEE":
                    String empQuery = "INSERT INTO O_LMS.M_S_employee (user_id, manager_id, department_id) VALUES (?, ?, ?)";
                    roleStmt = conn.prepareStatement(empQuery);
                    roleStmt.setInt(1, userId);
                    roleStmt.setInt(2, user.getManagerId());
                    roleStmt.setInt(3, user.getDepartmentId());
                    roleStmt.executeUpdate();
                    break;

                case "MANAGER":
                    String mgrQuery = "INSERT INTO O_LMS.M_S_manager (user_id, department_id) VALUES (?, ?)";
                    roleStmt = conn.prepareStatement(mgrQuery);
                    roleStmt.setInt(1, userId);
                    roleStmt.setInt(2, user.getDepartmentId());
                    roleStmt.executeUpdate();
                    break;

                case "ADMIN":
                    // Only user table affected
                    break;

                default:
                    throw new SQLException("Invalid role: " + user.getRole());
            }

            conn.commit();
            success = true;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
         // Check if it's a UNIQUE constraint violation (duplicate email)
            if (e.getMessage().contains("UNIQUE") || e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
            	System.out.println("wwww");
                throw new SQLException("Email already exists.");
            } else {
            	System.out.println("ggg");
                throw e;
            }
            
        } finally {
            if (rs != null) rs.close();
            if (userStmt != null) userStmt.close();
            if (roleStmt != null) roleStmt.close();
            if (conn != null) conn.close();
        }

        return success;
	}

	@Override
	public boolean deleteUser(int id, int updatorId) throws SQLException {
		 Connection conn = null;
		    PreparedStatement st = null;

		    try {
		        conn = DatabaseConnection.getConnection();
		        String query = "UPDATE O_LMS.M_D_users SET is_deleted = 1 , updated_by = ? , updated_at = GETUTCDATE() WHERE id = ?";
		        st = conn.prepareStatement(query);
		        st.setInt(1, updatorId);
		        st.setInt(2, id);

		        int rows = st.executeUpdate();
		        return rows > 0;

		    } catch (SQLException e) {
		        throw new SQLException("Error deleting user: " + e.getMessage());
		    } finally {
		        if (st != null) st.close();
		        if (conn != null) conn.close();
		    }
	}
	
	
	@Override
	public AllUserDTO findById(int user_id) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		
		try {
			
			conn = DatabaseConnection.getConnection();
			String query = "SELECT u.id , u.name , u.email , u.phone , u.dob , u.gender , u.address , u.city , u.country , e.balance_leave , d.name as department_name, d.code , u.role , d.id as department_id , e.manager_id  FROM [O_LMS].[M_D_users] U WITH (NOLOCK)\r\n"
					+ "FULL join [O_LMS].[M_S_employee] E WITH (NOLOCK)\r\n"
					+ "on E.user_id = U.id \r\n"
					+ "FULL join [O_LMS].[M_S_manager] M WITH (NOLOCK)\r\n"
					+ "on M.user_id = U.id \r\n"
					+ "join [O_LMS].[M_S_department] D WITH (NOLOCK)\r\n"
					+ "on  D.id = E.department_id OR D.id = M.department_id\r\n"
					+ "WHERE U.id = ? AND U.is_deleted = 0 ";
			st = conn.prepareStatement(query);
			st.setInt(1, user_id);
			rs = st.executeQuery();
			
			AllUserDTO user = null;
			if(rs.next()) {
				user = new AllUserDTO();
				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setEmail(rs.getString("email"));
				user.setPhone(rs.getString("phone"));
				user.setDob(rs.getDate("dob"));
				user.setAddress(rs.getString("address"));
				user.setCity(rs.getString("city"));
				user.setCountry(rs.getString("country"));
				user.setBalance_leave(rs.getInt("balance_leave"));
				user.setDepartment_name(rs.getString("department_name"));
				user.setDepartment_code(rs.getString("code"));
				user.setRole(rs.getString("role"));
				user.setDepartment_id(rs.getInt("department_id"));
				user.setManager_id(rs.getInt("manager_id"));
				
			}
			return user;
			
		}
		catch(SQLException e) {
			throw new SQLException("Internal erro");
			
		}
		finally {
			conn.close();
			st.close();
			rs.close();
		}
		

		

	}
	
	
	@Override
	public boolean updateUser(User user, int updaterId) throws SQLException {
	    Connection conn = null;
	    PreparedStatement userStmt = null;
	    PreparedStatement roleStmt = null;
	    boolean success = false;

	    try {
	        conn = DatabaseConnection.getConnection();
	        conn.setAutoCommit(false); // start transaction

	        // 1️⃣ Update main User table
	        String userQuery = "UPDATE O_LMS.M_D_users " +
	                "SET name = ?, email = ?, phone = ?, dob = ?, gender = ?, address = ?, city = ?, country = ?, role = ?, updated_by = ?, updated_at = GETDATE() " +
	                "WHERE id = ?";
	        userStmt = conn.prepareStatement(userQuery);
	        userStmt.setString(1, user.getName());
	        userStmt.setString(2, user.getEmail());
	        userStmt.setString(3, user.getPhone());
	        userStmt.setDate(4, user.getDob());
	        userStmt.setString(5, user.getGender());
	        userStmt.setString(6, user.getAddress());
	        userStmt.setString(7, user.getCity());
	        userStmt.setString(8, user.getCountry());
	        userStmt.setString(9, user.getRole());
	        userStmt.setInt(10, updaterId);
	        userStmt.setInt(11, user.getId());

	        int affected = userStmt.executeUpdate();
	        if (affected == 0) {
	            throw new SQLException("Updating user failed, no rows affected.");
	        }

	        // 2️⃣ Role-based updates
	        switch (user.getRole().toUpperCase()) {
	            case "EMPLOYEE":
	                // Update employee-specific table
	                String empQuery = "UPDATE O_LMS.M_S_employee SET manager_id = ?, department_id = ? WHERE user_id = ?";
	                roleStmt = conn.prepareStatement(empQuery);
	                roleStmt.setInt(1, user.getManagerId());
	                roleStmt.setInt(2, user.getDepartmentId());
	                roleStmt.setInt(3, user.getId());
	                roleStmt.executeUpdate();
	                break;

	            case "MANAGER":
	                // Update manager-specific table
	                String mgrQuery = "UPDATE O_LMS.M_S_manager SET department_id = ? WHERE user_id = ?";
	                roleStmt = conn.prepareStatement(mgrQuery);
	                roleStmt.setInt(1, user.getDepartmentId());
	                roleStmt.setInt(2, user.getId());
	                roleStmt.executeUpdate();
	                break;

	            case "ADMIN":
	                // Admin table may not need updates
	                break;

	            default:
	                throw new SQLException("Invalid role: " + user.getRole());
	        }

	        conn.commit();
	        success = true;

	    } catch (SQLException e) {
	        if (conn != null) conn.rollback();

	        // Handle unique email violations
	        if (e.getMessage().contains("UNIQUE") || e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
	            throw new SQLException("Email already exists.");
	        } else {
	            throw e;
	        }
	    } finally {
	        if (userStmt != null) userStmt.close();
	        if (roleStmt != null) roleStmt.close();
	        if (conn != null) conn.close();
	    }

	    return success;
	}

	@Override
	public String getPasswordById(int userId) throws SQLException {
		
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		
		try {
			
			conn = DatabaseConnection.getConnection();
			
			String query = "SELECT password FROM SQLTraining.[O_LMS].[M_D_users] WHERE id = ? ";
			st = conn.prepareStatement(query);
			st.setInt(1, userId);

			rs = st.executeQuery();
			
			if(rs.next()) {
				
				return rs.getString("password");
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
		
		return null;
	}
	
	@Override
	public boolean updatePassword(int userId, String hashedPassword) throws SQLException {
		
		Connection conn = null;
		PreparedStatement st = null;
		
		
		
		try {
			
			conn = DatabaseConnection.getConnection();
        String sql = "UPDATE [O_LMS].[M_D_users] SET password = ? , updated_by = ?, updated_at = GETDATE() WHERE id = ?";
              st = conn.prepareStatement(sql);
            st.setString(1, hashedPassword);
            st.setInt(2, userId);
            st.setInt(3, userId);
            return st.executeUpdate() > 0;
        }
		catch(SQLException e) {
            throw new SQLException("Error updating password" + e.getMessage());

			}
			finally {
				conn.close();
				st.close();
				
			}
    }

	@Override
	public boolean updateUser(User user) throws SQLException {
		Connection conn = null;
	    PreparedStatement userStmt = null;
	    PreparedStatement roleStmt = null;
	    boolean success = false;

	    try {
	        conn = DatabaseConnection.getConnection();
	        conn.setAutoCommit(false); // start transaction

	        // 1️⃣ Update main User table
	        String userQuery = "UPDATE O_LMS.M_D_users " +
	                "SET name = ?, phone = ?, dob = ?, gender = ?, address = ?, city = ?, country = ?, updated_by = ?, updated_at = GETDATE() " +
	                "WHERE id = ?";
	        userStmt = conn.prepareStatement(userQuery);
	        userStmt.setString(1, user.getName());	
	        userStmt.setString(2, user.getPhone());
	        userStmt.setDate(3, user.getDob());
	        userStmt.setString(4, user.getGender());
	        userStmt.setString(5, user.getAddress());
	        userStmt.setString(6, user.getCity());
	        userStmt.setString(7, user.getCountry());
	        userStmt.setInt(8, user.getId());
	        userStmt.setInt(9, user.getId());

	        int affected = userStmt.executeUpdate();
	        if (affected == 0) {
	            throw new SQLException("Updating user failed, no rows affected.");
	        }

	       
	        conn.commit();
	        success = true;

	    } catch (SQLException e) {
	       
	        if (e.getMessage().contains("UNIQUE") || e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
	            throw new SQLException("Email already exists.");
	        } else {
	            throw e;
	        }
	    } finally {
	        if (userStmt != null) userStmt.close();
	        if (roleStmt != null) roleStmt.close();
	        if (conn != null) conn.close();
	    }

	    return success;

	}

}
