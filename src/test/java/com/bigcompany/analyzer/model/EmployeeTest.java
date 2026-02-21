package com.bigcompany.analyzer.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Employee class.
 */
class EmployeeTest {
    
    @Test
    void testEmployeeCreation() {
        Employee employee = new Employee("123", "John", "Doe", 50000, "456");
        
        assertEquals("123", employee.getId());
        assertEquals("John", employee.getFirstName());
        assertEquals("Doe", employee.getLastName());
        assertEquals("John Doe", employee.getFullName());
        assertEquals(50000, employee.getSalary());
        assertEquals("456", employee.getManagerId());
        assertFalse(employee.isCEO());
        assertFalse(employee.isManager());
    }
    
    @Test
    void testCEOIdentification() {
        Employee ceo1 = new Employee("1", "CEO", "One", 100000, null);
        Employee ceo2 = new Employee("2", "CEO", "Two", 100000, "");
        Employee manager = new Employee("3", "Manager", "One", 80000, "1");
        
        assertTrue(ceo1.isCEO());
        assertTrue(ceo2.isCEO());
        assertFalse(manager.isCEO());
    }
    
    @Test
    void testManagerIdentification() {
        Employee manager = new Employee("1", "Manager", "One", 80000, null);
        Employee employee = new Employee("2", "Employee", "One", 50000, "1");
        
        manager.addDirectReport(employee);
        
        assertTrue(manager.isManager());
        assertFalse(employee.isManager());
        assertEquals(1, manager.getDirectReports().size());
        assertEquals(0, employee.getDirectReports().size());
    }
    
    @Test
    void testAverageSubordinateSalary() {
        Employee manager = new Employee("1", "Manager", "One", 80000, null);
        Employee emp1 = new Employee("2", "Emp", "One", 40000, "1");
        Employee emp2 = new Employee("3", "Emp", "Two", 50000, "1");
        Employee emp3 = new Employee("4", "Emp", "Three", 60000, "1");
        
        manager.addDirectReport(emp1);
        manager.addDirectReport(emp2);
        manager.addDirectReport(emp3);
        
        double expected = (40000 + 50000 + 60000) / 3.0;
        assertEquals(expected, manager.getAverageSubordinateSalary(), 0.01);
    }
    
    @Test
    void testAverageSubordinateSalaryNoReports() {
        Employee employee = new Employee("1", "Employee", "One", 50000, null);
        assertEquals(0.0, employee.getAverageSubordinateSalary());
    }
    
    @Test
    void testManagersToCEO() {
        Employee ceo = new Employee("1", "CEO", "One", 100000, null);
        Employee manager1 = new Employee("2", "Manager", "One", 80000, "1");
        Employee manager2 = new Employee("3", "Manager", "Two", 70000, "2");
        Employee employee = new Employee("4", "Employee", "One", 50000, "3");
        
        manager1.setManager(ceo);
        manager2.setManager(manager1);
        employee.setManager(manager2);
        
        assertEquals(0, ceo.getManagersToCEO());
        assertEquals(1, manager1.getManagersToCEO());
        assertEquals(2, manager2.getManagersToCEO());
        assertEquals(3, employee.getManagersToCEO());
    }
    
    @Test
    void testEquality() {
        Employee emp1 = new Employee("123", "John", "Doe", 50000, "456");
        Employee emp2 = new Employee("123", "Jane", "Smith", 60000, "789");
        Employee emp3 = new Employee("456", "John", "Doe", 50000, "456");
        
        assertEquals(emp1, emp2); // Same ID
        assertNotEquals(emp1, emp3); // Different ID
    }
}
