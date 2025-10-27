package com.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

	private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=SQLTraining";
	private static final String USERNAME = "myuser";
	private static final String PASSWORD = "mypassword";
	public static final String SHEMA = "[O_LMS]";
	public static final String STUDENT_TABLE = "[student]";
	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
		return DriverManager.getConnection(URL, USERNAME, PASSWORD);
	}
}
