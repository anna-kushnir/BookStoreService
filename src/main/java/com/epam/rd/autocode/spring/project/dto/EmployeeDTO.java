package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {

    @NotBlank(message = "{common.user.email.notBlank}")
    @Email(message = "{common.user.email.invalid}")
    private String email;

    @NotBlank(message = "{common.user.password.notBlank}")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*+=]).{8,}$",
            message = "{common.user.password.pattern}")
    private String password;

    @NotBlank(message = "{common.user.name.notBlank}")
    @Size(min = 2, max = 50, message = "{common.user.name.size}")
    private String name;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "{common.user.phone.invalid}")
    private String phone;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "{common.user.birthDate.past}")
    private LocalDate birthDate;
}
