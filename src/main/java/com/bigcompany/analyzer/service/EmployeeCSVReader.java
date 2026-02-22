package com.bigcompany.analyzer.service;

import com.bigcompany.analyzer.model.Employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service to read employee data from CSV file.
 */
public class EmployeeCSVReader implements Reader{
    
    /**
     * Reads employees from a CSV file.
     * Expected format: Id,firstName,lastName,salary,managerId
     * 
     * @param filePath path to CSV file
     * @return list of employees
     * @throws IllegalArgumentException if CSV format is invalid
     * @throws RuntimeException if file cannot be read
     */
    @Override
    public List<Employee> readEmployees(String filePath) {
        List<Employee> employees = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            if (line == null) {
                throw new IllegalArgumentException("CSV file is empty");
            }
            
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }
                
                try {
                    Employee employee = parseEmployee(line);
                    employees.add(employee);
                } catch (Exception e) {
                    throw new IllegalArgumentException(
                        "Error parsing line " + lineNumber + ": " + line + " - " + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + filePath, e);
        }
        
        return employees;
    }
    
    private Employee parseEmployee(String line) {
        String[] parts = line.split(",", -1); // -1 to keep trailing empty strings
        
        if (parts.length != 5) {
            throw new IllegalArgumentException(
                "Expected 5 fields, found " + parts.length);
        }
        
        String id = parts[0].trim();
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        String salaryStr = parts[3].trim();
        String managerId = parts[4].trim();
        
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty");
        }
        
        if (firstName.isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        
        if (lastName.isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        
        double salary;
        try {
            salary = Double.parseDouble(salaryStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid salary: " + salaryStr);
        }
        
        if (salary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative");
        }
        
        // managerId can be empty for CEO
        return new Employee(id, firstName, lastName, salary, 
                           managerId.isEmpty() ? null : managerId);
    }
}


