package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private ModelMapper modelMapper;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;
    private final String EMAIL = "test.employee@email.com";

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmail(EMAIL);
        employee.setPassword("encodedPassword");

        employeeDTO = new EmployeeDTO();
        employeeDTO.setEmail(EMAIL);
        employeeDTO.setPassword("rawPass123!");
    }

    @Test
    void getAllEmployees_ShouldReturnPageOfEmployeeDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> employeePage = new PageImpl<>(Collections.singletonList(employee));

        when(employeeRepository.findAll(pageable)).thenReturn(employeePage);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        Page<EmployeeDTO> result = employeeService.getAllEmployees(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(EMAIL, result.getContent().get(0).getEmail());
        verify(employeeRepository, times(1)).findAll(pageable);
    }

    @Test
    void getEmployeeByEmail_Success() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.of(employee));
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.getEmployeeByEmail(EMAIL);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        verify(employeeRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void getEmployeeByEmail_ThrowsNotFoundException() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> employeeService.getEmployeeByEmail(EMAIL));
        assertEquals("Employee with email '" + EMAIL + "' not found", exception.getMessage());
        verify(employeeRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void updateEmployeeByEmail_Success() {
        EmployeeDTO updateInfo = new EmployeeDTO();
        updateInfo.setName("New Name");
        updateInfo.setPhone("+380123456789");
        updateInfo.setBirthDate(LocalDate.of(2000, 10, 20));

        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(updateInfo);

        EmployeeDTO result = employeeService.updateEmployeeByEmail(EMAIL, updateInfo);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals("+380123456789", result.getPhone());
        assertEquals(LocalDate.of(2000, 10, 20), result.getBirthDate());
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void updateEmployeeByEmail_ThrowsNotFoundException() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.updateEmployeeByEmail(EMAIL, employeeDTO));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void deleteEmployeeByEmail_Success() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployeeByEmail(EMAIL);
        verify(employeeRepository, times(1)).delete(employee);
    }

    @Test
    void deleteEmployeeByEmail_ThrowsNotFoundException() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.deleteEmployeeByEmail(EMAIL));
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void addEmployee_ThrowsAlreadyExistException_WhenEmployeeEmailExists() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.of(employee));

        assertThrows(AlreadyExistException.class, () -> employeeService.addEmployee(employeeDTO));
        verify(clientRepository, never()).findByEmail(any());
    }

    @Test
    void addEmployee_ThrowsAlreadyExistException_WhenClientEmailExists() {
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(new Client()));

        assertThrows(AlreadyExistException.class, () -> employeeService.addEmployee(employeeDTO));
    }

    @Test
    void addEmployee_Success_ShouldSaveEmployeeAndReturnDto() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(employeeDTO.getPassword())).thenReturn("encodedPassword");
        when(modelMapper.map(employeeDTO, Employee.class)).thenReturn(employee);

        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.addEmployee(employeeDTO);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        verify(employeeRepository, times(1)).save(employee);
    }
}
