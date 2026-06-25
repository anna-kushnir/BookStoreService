package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {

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

    @NotNull(message = "{common.user.balance.notNull}")
    @DecimalMin(value = "0.0", message = "{common.user.balance.min}")
    private BigDecimal balance;
}
