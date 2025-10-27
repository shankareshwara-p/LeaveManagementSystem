package com.dao;

import java.sql.SQLException;
import java.util.List;

import com.model.Department;

public interface DepartmentDAO {

	List<Department> findAll() throws SQLException;

	boolean insertDepartment(Department department, int creatorId) throws SQLException;

	boolean deleteDepartment(int id , int updatorId) throws SQLException;

	boolean updateDepartment(Department department, int updatorId) throws SQLException;

}
