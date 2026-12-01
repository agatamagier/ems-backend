package net.reactjava.ems_backend.service.impl;

import lombok.AllArgsConstructor;
import net.reactjava.ems_backend.dto.EmployeeDTO;
import net.reactjava.ems_backend.entity.Employee;
import net.reactjava.ems_backend.exception.DuplicateEmailException;
import net.reactjava.ems_backend.exception.ResourceNotFoundException;
import net.reactjava.ems_backend.mapper.EmployeeMapper;
import net.reactjava.ems_backend.repository.EmployeeRepository;
import net.reactjava.ems_backend.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private EmployeeRepository employeeRepository;

    @Override
    public EmployeeDTO createEmployee (EmployeeDTO employeeDTO) {

        if (employeeRepository.existsByEmail(employeeDTO.getEmail())) {
            throw new DuplicateEmailException("Employee with given email already exists: " + employeeDTO.getEmail());
        }
        Employee employee = EmployeeMapper.mapToEmployee(employeeDTO);
        // The database assigns the id; a client-supplied one would overwrite an existing record
        employee.setId(null);
        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeMapper.mapToEmployeeDto(savedEmployee);
    }

    @Override
    public EmployeeDTO getEmployeeById(Long employeeId) {
     Employee employee = employeeRepository.findById(employeeId).orElseThrow(()->
                new ResourceNotFoundException("Employee with given id doesn't exist: " + employeeId));
    return EmployeeMapper.mapToEmployeeDto(employee);
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        return employees.stream().map((employee) -> EmployeeMapper.mapToEmployeeDto(employee)).collect(Collectors.toList());
    }

    @Override
    public EmployeeDTO updateEmployee(Long employeeId, EmployeeDTO updatedEmployee) {
     Employee employee =  employeeRepository.findById(employeeId).orElseThrow(() ->
                new ResourceNotFoundException("Employee with given id doesn't exist: " + employeeId));
     if (employeeRepository.existsByEmailAndIdNot(updatedEmployee.getEmail(), employeeId)) {
         throw new DuplicateEmailException("Employee with given email already exists: " + updatedEmployee.getEmail());
     }
     employee.setFirstName(updatedEmployee.getFirstName());
     employee.setLastName(updatedEmployee.getLastName());
     employee.setEmail(updatedEmployee.getEmail());
     Employee updatedEmployeeObj = employeeRepository.save(employee);
        return EmployeeMapper.mapToEmployeeDto(updatedEmployeeObj);
    }

    @Override
    public void deleteEmployee(Long employeeId) {
        Employee employee =  employeeRepository.findById(employeeId).orElseThrow(() ->
                new ResourceNotFoundException("Employee with given id doesn't exist: " + employeeId));
        employeeRepository.delete(employee);
    }
}
