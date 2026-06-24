package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    @NotBlank(message = "{book.name.notBlank}")
    @Size(min = 4, max = 30, message = "{book.name.size}")
    private String name;

    @NotBlank(message = "{book.genre.notBlank}")
    @Size(min = 5, max = 20, message = "{book.genre.size}")
    private String genre;

    @NotNull(message = "{book.ageGroup.notBlank}")
    private AgeGroup ageGroup;

    @NotNull(message = "{book.price.notNull}")
    @DecimalMin(value = "0.0", message = "{book.price.min}")
    private BigDecimal price;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "{book.publicationDate.notBlank}")
    @PastOrPresent(message = "{book.publicationDate.pastOrPresent}")
    private LocalDate publicationDate;

    @NotBlank(message = "{book.author.notBlank}")
    @Size(min = 4, max = 30, message = "{book.author.size}")
    private String author;

    @NotNull(message = "{book.pages.notNull}")
    @Min(value = 1, message = "{book.pages.min}")
    private Integer pages;

    @Size(max = 1000, message = "{book.characteristics.size}")
    private String characteristics;

    @Size(max = 2000, message = "{book.description.size}")
    private String description;

    @NotNull(message = "{book.language.notBlank}")
    private Language language;
}
