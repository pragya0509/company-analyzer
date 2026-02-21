package com.bigcompany.analyzer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents an employee in the organization.
 */
public class Employee {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final double salary;
    private final String managerId;
    
    private Employee manager;
    private List<Employee> directReports;

    public Employee(String id, String firstName, String lastName, double salary, String managerId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = managerId;
        this.directReports = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public double getSalary() {
        return salary;
    }

    public String getManagerId() {
        return managerId;
    }

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) {
        this.manager = manager;
    }

    public List<Employee> getDirectReports() {
        return directReports;
    }

    public void addDirectReport(Employee employee) {
        this.directReports.add(employee);
    }

    public boolean isCEO() {
        return managerId == null || managerId.trim().isEmpty();
    }

    public boolean isManager() {
        return !directReports.isEmpty();
    }

    /**
     * Calculates the average salary of direct subordinates.
     * @return average salary, or 0.0 if no direct reports
     */
    public double getAverageSubordinateSalary() {
        if (directReports.isEmpty()) {
            return 0.0;
        }
        return directReports.stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0);
    }

    /**
     * Counts the number of managers between this employee and the CEO.
     * @return number of managers to CEO, or 0 if this employee is CEO
     */
    public int getManagersToCEO() {
        int count = 0;
        Employee current = this.manager;
        while (current != null) {
            count++;
            current = current.getManager();
        }
        return count;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(id, employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id='" + id + '\'' +
                ", name='" + getFullName() + '\'' +
                ", salary=" + salary +
                ", managerId='" + managerId + '\'' +
                '}';
    }
}
