package com.bigcompany.analyzer.service;

import com.bigcompany.analyzer.model.Employee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyzes organizational structure and identifies issues.
 */
public class OrganizationAnalyzer {
    
    private static final double MIN_SALARY_INCREASE = 0.20; // 20%
    private static final double MAX_SALARY_INCREASE = 0.50; // 50%
    private static final int MAX_REPORTING_LEVELS = 4;
    
    private final List<Employee> employees;
    private final Map<String, Employee> employeeMap;
    private Employee ceo;
    
    public OrganizationAnalyzer(List<Employee> employees) {
        this.employees = new ArrayList<>(employees);
        this.employeeMap = new HashMap<>();
        buildOrganizationStructure();
    }
    
    /**
     * Builds the organizational hierarchy by linking employees to their managers.
     * @throws IllegalStateException if organizational structure is invalid
     */
    private void buildOrganizationStructure() {
        // First pass: build employee map
        for (Employee employee : employees) {
            employeeMap.put(employee.getId(), employee);
        }
        
        // Second pass: link employees to managers
        int ceoCount = 0;
        for (Employee employee : employees) {
            if (employee.isCEO()) {
                ceo = employee;
                ceoCount++;
            } else {
                Employee manager = employeeMap.get(employee.getManagerId());
                if (manager == null) {
                    throw new IllegalStateException(
                        "Employee " + employee.getId() + " (" + employee.getFullName() + 
                        ") has non-existent manager ID: " + employee.getManagerId());
                }
                employee.setManager(manager);
                manager.addDirectReport(employee);
            }
        }
        
        if (ceoCount == 0) {
            throw new IllegalStateException("No CEO found (employee with no manager)");
        }
        if (ceoCount > 1) {
            throw new IllegalStateException("Multiple CEOs found: " + ceoCount);
        }
        
        // Check for cycles
        detectCycles();
    }
    
    /**
     * Detects cycles in the reporting structure.
     */
    private void detectCycles() {
        for (Employee employee : employees) {
            if (!employee.isCEO()) {
                Map<String, Boolean> visited = new HashMap<>();
                Employee current = employee;
                while (current != null) {
                    if (visited.containsKey(current.getId())) {
                        throw new IllegalStateException(
                            "Cycle detected in reporting structure for employee: " + 
                            employee.getId() + " (" + employee.getFullName() + ")");
                    }
                    visited.put(current.getId(), true);
                    current = current.getManager();
                }
            }
        }
    }
    
    /**
     * Analyzes the organization and prints findings to console.
     */
    public void analyze() {
        System.out.println("Organization Analysis Report");
        System.out.println("============================\n");
        
        analyzeManagerSalaries();
        analyzeReportingLines();
    }
    
    /**
     * Analyzes manager salaries and identifies those earning too little or too much.
     */
    private void analyzeManagerSalaries() {
        List<SalaryIssue> underpaidManagers = new ArrayList<>();
        List<SalaryIssue> overpaidManagers = new ArrayList<>();
        
        for (Employee employee : employees) {
            if (employee.isManager()) {
                double avgSubordinateSalary = employee.getAverageSubordinateSalary();
                double minSalary = avgSubordinateSalary * (1 + MIN_SALARY_INCREASE);
                double maxSalary = avgSubordinateSalary * (1 + MAX_SALARY_INCREASE);
                
                if (employee.getSalary() < minSalary) {
                    double difference = minSalary - employee.getSalary();
                    underpaidManagers.add(new SalaryIssue(employee, difference, avgSubordinateSalary));
                } else if (employee.getSalary() > maxSalary) {
                    double difference = employee.getSalary() - maxSalary;
                    overpaidManagers.add(new SalaryIssue(employee, difference, avgSubordinateSalary));
                }
            }
        }
        
        printUnderpaidManagers(underpaidManagers);
        printOverpaidManagers(overpaidManagers);
    }
    
    private void printUnderpaidManagers(List<SalaryIssue> issues) {
        System.out.println("Managers earning less than they should:");
        System.out.println("----------------------------------------");
        if (issues.isEmpty()) {
            System.out.println("None found.");
        } else {
            for (SalaryIssue issue : issues) {
                System.out.printf("%s %s (ID: %s) earns %.2f less than they should%n",
                    issue.employee.getFirstName(),
                    issue.employee.getLastName(),
                    issue.employee.getId(),
                    issue.difference);
                System.out.printf("  Current salary: %.2f%n", issue.employee.getSalary());
                System.out.printf("  Subordinate average: %.2f%n", issue.avgSubordinateSalary);
                System.out.printf("  Minimum expected: %.2f (avg + 20%%)%n%n", 
                    issue.avgSubordinateSalary * 1.20);
            }
        }
        System.out.println();
    }
    
    private void printOverpaidManagers(List<SalaryIssue> issues) {
        System.out.println("Managers earning more than they should:");
        System.out.println("----------------------------------------");
        if (issues.isEmpty()) {
            System.out.println("None found.");
        } else {
            for (SalaryIssue issue : issues) {
                System.out.printf("%s %s (ID: %s) earns %.2f more than they should%n",
                    issue.employee.getFirstName(),
                    issue.employee.getLastName(),
                    issue.employee.getId(),
                    issue.difference);
                System.out.printf("  Current salary: %.2f%n", issue.employee.getSalary());
                System.out.printf("  Subordinate average: %.2f%n", issue.avgSubordinateSalary);
                System.out.printf("  Maximum expected: %.2f (avg + 50%%)%n%n", 
                    issue.avgSubordinateSalary * 1.50);
            }
        }
        System.out.println();
    }
    
    /**
     * Analyzes reporting lines and identifies employees with too many reporting levels.
     */
    private void analyzeReportingLines() {
        List<ReportingLineIssue> longReportingLines = new ArrayList<>();
        
        for (Employee employee : employees) {
            if (!employee.isCEO()) {
                int managersToCEO = employee.getManagersToCEO();
                if (managersToCEO > MAX_REPORTING_LEVELS) {
                    int excess = managersToCEO - MAX_REPORTING_LEVELS;
                    longReportingLines.add(new ReportingLineIssue(employee, managersToCEO, excess));
                }
            }
        }
        
        System.out.println("Employees with reporting lines that are too long:");
        System.out.println("-------------------------------------------------");
        if (longReportingLines.isEmpty()) {
            System.out.println("None found.");
        } else {
            for (ReportingLineIssue issue : longReportingLines) {
                System.out.printf("%s %s (ID: %s) has %d managers to CEO, which is %d too many%n",
                    issue.employee.getFirstName(),
                    issue.employee.getLastName(),
                    issue.employee.getId(),
                    issue.managersToCEO,
                    issue.excess);
            }
        }
        System.out.println();
    }
    
    /**
     * Gets the list of managers who are underpaid.
     * Used for testing purposes.
     */
    public List<Employee> getUnderpaidManagers() {
        List<Employee> result = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.isManager()) {
                double avgSubordinateSalary = employee.getAverageSubordinateSalary();
                double minSalary = avgSubordinateSalary * (1 + MIN_SALARY_INCREASE);
                if (employee.getSalary() < minSalary) {
                    result.add(employee);
                }
            }
        }
        return result;
    }
    
    /**
     * Gets the list of managers who are overpaid.
     * Used for testing purposes.
     */
    public List<Employee> getOverpaidManagers() {
        List<Employee> result = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.isManager()) {
                double avgSubordinateSalary = employee.getAverageSubordinateSalary();
                double maxSalary = avgSubordinateSalary * (1 + MAX_SALARY_INCREASE);
                if (employee.getSalary() > maxSalary) {
                    result.add(employee);
                }
            }
        }
        return result;
    }
    
    /**
     * Gets the list of employees with too long reporting lines.
     * Used for testing purposes.
     */
    public List<Employee> getEmployeesWithLongReportingLines() {
        List<Employee> result = new ArrayList<>();
        for (Employee employee : employees) {
            if (!employee.isCEO() && employee.getManagersToCEO() > MAX_REPORTING_LEVELS) {
                result.add(employee);
            }
        }
        return result;
    }
    
    public Employee getCEO() {
        return ceo;
    }
    
    /**
     * Helper class to hold salary issue information.
     */
    private static class SalaryIssue {
        final Employee employee;
        final double difference;
        final double avgSubordinateSalary;
        
        SalaryIssue(Employee employee, double difference, double avgSubordinateSalary) {
            this.employee = employee;
            this.difference = difference;
            this.avgSubordinateSalary = avgSubordinateSalary;
        }
    }
    
    /**
     * Helper class to hold reporting line issue information.
     */
    private static class ReportingLineIssue {
        final Employee employee;
        final int managersToCEO;
        final int excess;
        
        ReportingLineIssue(Employee employee, int managersToCEO, int excess) {
            this.employee = employee;
            this.managersToCEO = managersToCEO;
            this.excess = excess;
        }
    }
}
