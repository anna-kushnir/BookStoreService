package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookItemDTO {

    @NotBlank(message = "{book.name.notBlank}")
    private String bookName;

    @NotNull(message = "{book.quantity.notNull}")
    @Min(value = 1, message = "{book.quantity.min}")
    private Integer quantity;
}
