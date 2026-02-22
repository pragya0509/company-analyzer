package com.bigcompany.analyzer;

import com.bigcompany.analyzer.model.Employee;
import com.bigcompany.analyzer.service.EmployeeCSVReader;
import com.bigcompany.analyzer.service.OrganizationAnalyzer;
import com.bigcompany.analyzer.service.Reader;

import java.io.IOException;
import java.util.List;

/**
 * Main application entry point.
 * Reads employee data from CSV file and analyzes organizational structure.
 */
public class Application {
    
    public static void main(String[] args) {

        if (args.length == 0) {
            System.err.println("Usage: java -jar organization-analyzer.jar <path-to-csv-file>");
            System.err.println("Example: java -jar organization-analyzer.jar employees.csv");
            System.exit(1);
        }

        String filePath = args[0];
        
        try {
            // Read employees from CSV
            Reader reader = new EmployeeCSVReader();
            List<Employee> employees = reader.readEmployees(filePath);
            
            System.out.println("Successfully loaded " + employees.size() + " employees from " + filePath);
            System.out.println();
            
            // Analyze organization
            OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
            analyzer.analyze();
            
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error processing data: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
