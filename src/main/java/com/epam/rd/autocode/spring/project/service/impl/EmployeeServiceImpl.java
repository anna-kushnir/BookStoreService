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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(e -> modelMapper.map(e, EmployeeDTO.class));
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
    public EmployeeDTO addEmployee(EmployeeDTO employeeDto) {
        if (employeeRepository.findByEmail(employeeDto.getEmail()).isPresent()
                || clientRepository.findByEmail(employeeDto.getEmail()).isPresent()) {
            throw new AlreadyExistException("User with email '" + employeeDto.getEmail() + "' already exists");
        }

        String encodedPassword = passwordEncoder.encode(employeeDto.getPassword());
        Employee employee = modelMapper.map(employeeDto, Employee.class);
        employee.setPassword(encodedPassword);

        return modelMapper.map(employeeRepository.save(employee), EmployeeDTO.class);
    }
}
