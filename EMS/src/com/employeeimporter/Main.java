package com.employeeimporter;

import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Map to group employees by Department
        Map<String, List<Employee>> departmentMap = new HashMap<>();
        File errorLog = new File("error_log.txt");

        System.out.println("Reading employee records...");

        try (BufferedReader reader = new BufferedReader(new FileReader("employees.csv"));
             BufferedWriter errorWriter = new BufferedWriter(new FileWriter(errorLog))) {

            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    
                    // Validation: Must have 4 parts [cite: 231]
                    if (parts.length != 4) {
                        throw new Exception("Invalid entry length");
                    }

                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String dept = parts[2].trim();
                    double salary = Double.parseDouble(parts[3].trim());

                    Employee emp = new Employee(id, name, dept, salary);
                    
                    // Add to map, creating list if it doesn't exist [cite: 237]
                    departmentMap.computeIfAbsent(dept, k -> new ArrayList<>()).add(emp);

                } catch (Exception e) {
                    // Log bad lines to error_log.txt [cite: 239]
                    errorWriter.write(line + " -> Error: " + e.getMessage());
                    errorWriter.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Create and start threads [cite: 244-249]
        List<Thread> threads = new ArrayList<>();
        for (List<Employee> list : departmentMap.values()) {
            DepartmentInserter t = new DepartmentInserter(list);
            t.start();
            threads.add(t);
        }

        // Wait for all threads to complete [cite: 250]
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Data processing completed. Check error_log.txt for invalid entries.");
    }
}