package com.bigcompany.analyzer.service;

import com.bigcompany.analyzer.model.Employee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for EmployeeCSVReader class.
 */
class EmployeeCSVReaderTest {
    
    @TempDir
    Path tempDir;
    
    @Test
    void testReadValidCSV() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123,Joe,Doe,60000,
            124,Martin,Chekov,45000,123
            125,Bob,Ronstad,47000,123
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        List<Employee> employees = reader.readEmployees(csvFile.toString());
        
        assertEquals(3, employees.size());
        
        Employee ceo = employees.get(0);
        assertEquals("123", ceo.getId());
        assertEquals("Joe", ceo.getFirstName());
        assertEquals("Doe", ceo.getLastName());
        assertEquals(60000, ceo.getSalary());
        assertNull(ceo.getManagerId());
        
        Employee emp1 = employees.get(1);
        assertEquals("124", emp1.getId());
        assertEquals("Martin", emp1.getFirstName());
        assertEquals("Chekov", emp1.getLastName());
        assertEquals(45000, emp1.getSalary());
        assertEquals("123", emp1.getManagerId());
    }
    
    @Test
    void testReadCSVWithExtraWhitespace() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123 , Joe , Doe , 60000 , 
            124, Martin, Chekov, 45000, 123
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        List<Employee> employees = reader.readEmployees(csvFile.toString());
        
        assertEquals(2, employees.size());
        assertEquals("123", employees.get(0).getId());
        assertEquals("Joe", employees.get(0).getFirstName());
    }
    
    @Test
    void testReadCSVWithEmptyLines() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123,Joe,Doe,60000,
            
            124,Martin,Chekov,45000,123
            
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        List<Employee> employees = reader.readEmployees(csvFile.toString());
        
        assertEquals(2, employees.size());
    }
    
    @Test
    void testEmptyFile() throws IOException {
        Path csvFile = tempDir.resolve("empty.csv");
        Files.writeString(csvFile, "");
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readEmployees(csvFile.toString());
        });
    }
    
    @Test
    void testInvalidNumberOfColumns() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123,Joe,Doe,60000
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readEmployees(csvFile.toString());
        });
    }
    
    @Test
    void testInvalidSalary() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123,Joe,Doe,invalid,
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readEmployees(csvFile.toString());
        });
    }
    
    @Test
    void testNegativeSalary() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            123,Joe,Doe,-1000,
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readEmployees(csvFile.toString());
        });
    }
    
    @Test
    void testEmptyRequiredFields() throws IOException {
        String csvContent = """
            Id,firstName,lastName,salary,managerId
            ,Joe,Doe,60000,
            """;
        
        Path csvFile = tempDir.resolve("employees.csv");
        Files.writeString(csvFile, csvContent);
        
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readEmployees(csvFile.toString());
        });
    }
    
    @Test
    void testFileNotFound() {
        EmployeeCSVReader reader = new EmployeeCSVReader();
        assertThrows(RuntimeException.class, () -> {
            reader.readEmployees("nonexistent.csv");
        });
    }
}
