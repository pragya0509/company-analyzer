# Organization Analyzer

A Java application that analyzes company organizational structure and identifies potential improvements related to manager compensation and reporting line depth.

## Problem Statement

This application solves Code Exercise 106, which requires analyzing employee data to find:

1. **Underpaid Managers**: Managers who earn less than 20% more than the average salary of their direct subordinates
2. **Overpaid Managers**: Managers who earn more than 50% more than the average salary of their direct subordinates
3. **Long Reporting Lines**: Employees who have more than 4 managers between them and the CEO

## Requirements

- Java SE 15 or higher
- Maven 3.6 or higher

## Project Structure

```
company-analyzer/
├── pom.xml
├── README.md
├── employees.csv (sample data file)
├── employees-extended.csv (extended sample data)
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── bigcompany/
    │               └── analyzer/
    │                   ├── Application.java
    │                   ├── model/
    │                   │   └── Employee.java
    │                   └── service/
    │                       ├── EmployeeCSVReader.java
    │                       └── OrganizationAnalyzer.java
    └── test/
        └── java/
            └── com/
                └── bigcompany/
                    └── analyzer/
                        ├── model/
                        │   └── EmployeeTest.java
                        └── service/
                            ├── EmployeeCSVReaderTest.java
                            └── OrganizationAnalyzerTest.java
```

## Building the Project

To build the project, run:

```bash
mvn clean package
```

This will:
- Compile the source code
- Run all unit tests
- Create an executable JAR file in the `target/` directory

## Running the Application

After building, run the application with:

```bash
java -jar target/organization-analyzer-1.0.0.jar employees.csv
```

Or use Maven to run directly:

```bash
mvn exec:java -Dexec.mainClass="com.bigcompany.analyzer.Application" -Dexec.args="employees.csv"
```

## Running Tests

To run the test suite:

```bash
mvn test
```

To run tests with coverage report:

```bash
mvn clean test
```

## CSV File Format

The input CSV file must have the following structure:

```
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
125,Bob,Ronstad,47000,123
```

**Column Descriptions:**
- `Id`: Unique employee identifier (required)
- `firstName`: Employee's first name (required)
- `lastName`: Employee's last name (required)
- `salary`: Employee's annual salary (required, must be >= 0)
- `managerId`: ID of employee's manager (empty for CEO)

**Notes:**
- The first line must be the header row
- The CEO is identified by having an empty `managerId` field
- There must be exactly one CEO
- All manager IDs must reference existing employees
- No circular reporting structures are allowed

## Sample Data

Two sample CSV files are provided:

1. **employees.csv**: The example from the problem statement
   - 5 employees
   - Simple hierarchy demonstrating basic functionality

2. **employees-extended.csv**: Extended example
   - 20 employees
   - Multiple levels of hierarchy
   - Demonstrates various edge cases

## Design Decisions and Assumptions

### Assumptions Made

1. **Salary Threshold Calculation**:
   - "At least 20% more" is interpreted as >= 1.20 × average subordinate salary
   - "No more than 50% more" is interpreted as <= 1.50 × average subordinate salary

2. **Reporting Line Count**:
   - "More than 4 managers between them and the CEO" means > 4 managers in the chain
   - The CEO has 0 managers to CEO
   - Direct reports of CEO have 1 manager to CEO

3. **Manager Definition**:
   - A manager is any employee who has at least one direct subordinate
   - Only managers with direct reports are analyzed for salary issues

4. **Data Validation**:
   - Employee IDs must be unique
   - Exactly one CEO must exist (employee with no manager)
   - All manager references must be valid
   - Circular reporting structures are rejected
   - Negative salaries are not allowed

5. **CSV Parsing**:
   - Empty lines in the CSV file are ignored
   - Whitespace around fields is trimmed
   - The first line is always treated as a header

### Key Design Decisions

1. **Simplicity**: Used standard Java SE libraries only, no external dependencies beyond JUnit
2. **Immutability**: Employee core attributes (id, name, salary) are immutable
3. **Validation**: Comprehensive validation with clear error messages
4. **Testing**: Extensive unit tests covering normal cases and edge cases
5. **Readability**: Clean code with descriptive names and comments

## Code Quality

The code follows these principles:
- **Correctness**: Comprehensive test coverage validates all requirements
- **Simplicity**: No over-engineering, straightforward algorithms
- **Readability**: Clear naming, proper comments, logical organization
- **Cleanliness**: Consistent formatting, no code duplication

## Example Output

```
Successfully loaded 5 employees from employees.csv

Organization Analysis Report
============================

Managers earning less than they should:
----------------------------------------
None found.

Managers earning more than they should:
----------------------------------------
None found.

Employees with reporting lines that are too long:
-------------------------------------------------
None found.
```

## Error Handling

The application handles various error scenarios:
- File not found
- Invalid CSV format
- Missing required fields
- Invalid salary values
- Non-existent manager references
- Multiple CEOs
- Circular reporting structures

All errors are reported with clear, actionable messages.

## Author

This project was created as a solution to Code Exercise 106.

## License

This is a code exercise solution and is provided as-is for evaluation purposes.
