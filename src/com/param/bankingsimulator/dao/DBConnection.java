package com.param.bankingsimulator.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection 
{ 
	public static final String driver = "com.mysql.cj.jdbc.Driver" ;
	public static Connection conn;
	public static final String url ="jdbc:mysql://localhost:3306/banking_simulator";
	public static final String username="root";
	public static final String password="Param@1234";
	
	public static Connection getCon()
	{
		try {
			Class.forName(driver);
			conn =DriverManager.getConnection(url,username,password);
			System.out.println("Connection is Created");
			
		}catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return conn;
	}
	public static void main(String [] args) {
		getCon();
	}
}

