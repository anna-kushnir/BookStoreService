package com.epam.rd.autocode.spring.project.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    @NotBlank(message = "{common.client.email.notBlank}")
    @Email(message = "{common.client.email.invalid}")
    private String clientEmail;

    @Email(message = "{common.employee.email.invalid}")
    private String employeeEmail;

    @NotNull(message = "{common.order.date.notNull}")
    private LocalDateTime orderDate;

    @NotNull(message = "{common.order.price.notNull}")
    @DecimalMin(value = "0.0", message = "{common.order.price.min}")
    private BigDecimal price;

    @NotEmpty(message = "{common.order.items.notEmpty}")
    @Valid
    private List<BookItemDTO> bookItems;
}
