package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(e -> modelMapper.map(e, EmployeeDTO.class))
                .toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        return modelMapper.map(employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email '" + email + "' not found")),
                EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {
        Employee existingEmployee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email '" + email + "' not found"));

        existingEmployee.setName(employee.getName());
        existingEmployee.setBirthDate(employee.getBirthDate());
        existingEmployee.setPhone(employee.getPhone());
        return modelMapper.map(employeeRepository.save(existingEmployee), EmployeeDTO.class);
    }

    @Override
    public void deleteEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email '" + email + "' not found"));

        employeeRepository.delete(employee);
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        if (employeeRepository.findByEmail(employee.getEmail()).isPresent()
                || clientRepository.findByEmail(employee.getEmail()).isPresent()) {
            throw new AlreadyExistException("User with email '" + employee.getEmail() + "' already exists");
        }
        return modelMapper.map(employeeRepository.save(modelMapper.map(employee, Employee.class)), EmployeeDTO.class);
    }
}
