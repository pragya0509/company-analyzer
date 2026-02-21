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
    void testUnderpaidManager() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        // Manager earns 50000, subordinates average 45000
        // Minimum should be 45000 * 1.20 = 54000
        employees.add(new Employee("2", "Manager", "One", 50000, "1"));
        employees.add(new Employee("3", "Employee", "One", 45000, "2"));
        employees.add(new Employee("4", "Employee", "Two", 45000, "2"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        List<Employee> underpaid = analyzer.getUnderpaidManagers();
        
        assertEquals(1, underpaid.size());
        assertEquals("2", underpaid.get(0).getId());
    }
    
    @Test
    void testOverpaidManager() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        // Manager earns 80000, subordinates average 40000
        // Maximum should be 40000 * 1.50 = 60000
        employees.add(new Employee("2", "Manager", "One", 80000, "1"));
        employees.add(new Employee("3", "Employee", "One", 40000, "2"));
        employees.add(new Employee("4", "Employee", "Two", 40000, "2"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        List<Employee> overpaid = analyzer.getOverpaidManagers();
        
        assertEquals(1, overpaid.size());
        assertEquals("2", overpaid.get(0).getId());
    }
    
    @Test
    void testManagerWithinRange() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 78000, null));
        // CEO earns 78000, subordinate (Manager) earns 60000
        // Range for CEO: 60000 * 1.20 = 72000 to 60000 * 1.50 = 90000
        // Manager earns 60000, subordinates average 46000
        // Range for Manager: 46000 * 1.20 = 55200 to 46000 * 1.50 = 69000
        employees.add(new Employee("2", "Manager", "One", 60000, "1"));
        employees.add(new Employee("3", "Employee", "One", 45000, "2"));
        employees.add(new Employee("4", "Employee", "Two", 47000, "2"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        
        assertTrue(analyzer.getUnderpaidManagers().isEmpty());
        assertTrue(analyzer.getOverpaidManagers().isEmpty());
    }
    
    @Test
    void testLongReportingLine() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "Manager", "L1", 80000, "1"));
        employees.add(new Employee("3", "Manager", "L2", 70000, "2"));
        employees.add(new Employee("4", "Manager", "L3", 65000, "3"));
        employees.add(new Employee("5", "Manager", "L4", 60000, "4"));
        // This employee has 5 managers to CEO, which exceeds the limit of 4
        employees.add(new Employee("6", "Employee", "One", 50000, "5"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        List<Employee> longLines = analyzer.getEmployeesWithLongReportingLines();
        
        assertEquals(1, longLines.size());
        assertEquals("6", longLines.get(0).getId());
        assertEquals(5, longLines.get(0).getManagersToCEO());
    }
    
    @Test
    void testAcceptableReportingLine() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "CEO", "One", 100000, null));
        employees.add(new Employee("2", "Manager", "L1", 80000, "1"));
        employees.add(new Employee("3", "Manager", "L2", 70000, "2"));
        employees.add(new Employee("4", "Manager", "L3", 65000, "3"));
        // This employee has 4 managers to CEO, which is at the limit
        employees.add(new Employee("5", "Employee", "One", 50000, "4"));
        
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);
        List<Employee> longLines = analyzer.getEmployeesWithLongReportingLines();
        
        assertTrue(longLines.isEmpty());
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
