package com.employeeimporter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class DepartmentInserter extends Thread {
    private List<Employee> employees;

    public DepartmentInserter(List<Employee> employees) {
        this.employees = employees;
    }

    @Override
    public void run() {
        String sql = "INSERT INTO employees (id, name, department, salary) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (Employee e : employees) {
                stmt.setInt(1, e.id);
                stmt.setString(2, e.name);
                stmt.setString(3, e.department);
                stmt.setDouble(4, e.salary);
                stmt.executeUpdate(); // Execute insertion
            }
            System.out.println("Thread " + Thread.currentThread().getId() + 
                               " finished inserting " + employees.size() + 
                               " records for department: " + employees.get(0).department);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}