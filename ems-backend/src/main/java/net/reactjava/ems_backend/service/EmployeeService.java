package net.reactjava.ems_backend.service;

import net.reactjava.ems_backend.dto.EmployeeDTO;

import java.util.List;

public interface EmployeeService {
 EmployeeDTO createEmployee(EmployeeDTO employeeDTO);

 EmployeeDTO getEmployeeById(Long employeeId);

 List<EmployeeDTO> getAllEmployees();

 EmployeeDTO updateEmployee(Long employeeId, EmployeeDTO updatedEmployee);

 void deleteEmployee(Long employeeId);
}
