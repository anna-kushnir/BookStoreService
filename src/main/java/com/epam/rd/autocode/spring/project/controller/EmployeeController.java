package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String getAllEmployees(@RequestParam(defaultValue = "0") int page,
                                  Model model) {
        Pageable pageable = PageRequest.of(page, 3);
        Page<EmployeeDTO> employeePage = employeeService.getAllEmployees(pageable);
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeePage.getTotalPages());
        return "employees/all_employees";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addEmployeeForm(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        return "employees/add_employee";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String processAddEmployee(@Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                                     BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employees/add_employee";
        }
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
    @PreAuthorize("hasRole('ADMIN')")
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
                                    @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                                      BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employees/employee_profile";
        }
        employeeService.updateEmployeeByEmail(email, employeeDTO);
        return "redirect:/employees/" + email;
    }
}
