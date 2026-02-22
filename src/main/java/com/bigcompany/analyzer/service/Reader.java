package com.bigcompany.analyzer.service;

import com.bigcompany.analyzer.model.Employee;

import java.io.FileNotFoundException;
import java.util.List;


// interface to allow for different reader implementations (e.g., CSV, JSON, XML)
public interface Reader {

    List<Employee> readEmployees(String filePath);
}
