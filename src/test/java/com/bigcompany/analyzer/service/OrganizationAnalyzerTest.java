package com.bigcompany.analyzer.service;

import com.bigcompany.analyzer.model.Employee;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for OrganizationAnalyzer class.
 */
class OrganizationAnalyzerTest {
    
    @Test
    void testValidOrganization() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "Manager", "One", 60000, "1"));
        employees.add(new Employee("3", "Employee", "One", 40000, "2"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        
        assertNotNull(analyzer.getCEO());
        assertEquals("1", analyzer.getCEO().getId());
    }
    
    @Test
    void testNoCEO() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "Manager", "One", 60000, "2"));
        employees.add(new Employee("2", "Manager", "Two", 60000, "1"));
        
        assertThrows(IllegalStateException.class, () -> {
            new OrganizationAnalyzer(employees);
        });
    }
    
    @Test
    void testMultipleCEOs() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "CEO", "Two", 100000, null));
        
        assertThrows(IllegalStateException.class, () -> {
            new OrganizationAnalyzer(employees);
        });
    }
    
    @Test
    void testNonExistentManager() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "Employee", "One", 50000, "999"));
        
        assertThrows(IllegalStateException.class, () -> {
            new OrganizationAnalyzer(employees);
        });
    }
    
    @Test
    void testCycle() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "Manager", "One", 60000, "3"));
        employees.add(new Employee("3", "Manager", "Two", 60000, "2"));
        
        assertThrows(IllegalStateException.class, () -> {
            new OrganizationAnalyzer(employees);
        });
    }
    


    
    @Test
    void testExampleFromProblemStatement() {
        // Using the example from the problem statement
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("123", "Joe", "Doe", 60000, null));
        employees.add(new Employee("124", "Martin", "Chekov", 45000, "123"));
        employees.add(new Employee("125", "Bob", "Ronstad", 47000, "123"));
        employees.add(new Employee("300", "Alice", "Hasacat", 50000, "124"));
        employees.add(new Employee("305", "Brett", "Hardleaf", 34000, "300"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        
        assertNotNull(analyzer.getCEO());
        assertEquals("123", analyzer.getCEO().getId());
        
        // Check organizational structure
        // Joe (CEO) has 2 direct reports: Martin and Bob
        assertEquals(2, analyzer.getCEO().getDirectReports().size());
    }
}
