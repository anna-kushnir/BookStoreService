package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("'john.doe@email.com' == authentication.name")
    public String getAllEmployees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employees/all_employees";
    }

    @GetMapping("/add")
    @PreAuthorize("'john.doe@email.com' == authentication.name")
    public String addEmployeeForm(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        return "employees/add_employee";
    }

    @PostMapping("/add")
    @PreAuthorize("'john.doe@email.com' == authentication.name")
    public String processAddEmployee(@ModelAttribute("employee") EmployeeDTO employeeDTO) {
        try {
            employeeService.addEmployee(employeeDTO);
            return "redirect:/employees";
        } catch (AlreadyExistException e) {
            return "redirect:/employees/add?alreadyExists";
        } catch (Exception e) {
            return "redirect:/employees/add?error";
        }
    }

    @PostMapping("/{email}/delete")
    @PreAuthorize("'john.doe@email.com' == authentication.name")
    public String deleteEmployee(@PathVariable String email) {
        if (email.equals("john.doe@email.com")) {
            return "redirect:/employees?denied";
        }
        employeeService.deleteEmployeeByEmail(email);
        return "redirect:/employees";
    }

    @GetMapping("/{email}")
    @PreAuthorize("#email == authentication.name")
    public String getEmployeeByEmail(@PathVariable String email, Model model) {
        model.addAttribute("employee", employeeService.getEmployeeByEmail(email));
        return "employees/employee_profile";
    }

    @PostMapping("/{email}/edit")
    @PreAuthorize("#email == authentication.name")
    public String processEditEmployee(@PathVariable String email,
                                    @ModelAttribute("employee") EmployeeDTO employeeDTO) {
        employeeService.updateEmployeeByEmail(email, employeeDTO);
        return "redirect:/employees/" + email;
    }
}
