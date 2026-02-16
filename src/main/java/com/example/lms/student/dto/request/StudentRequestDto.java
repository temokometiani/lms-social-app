package com.example.lms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentRequestDto {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Coins is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Coins must be non-negative")
    private BigDecimal coins;

    @NotBlank(message = "Locale is required")
    @Pattern(regexp = "en|ka", message = "Locale must be 'en' or 'ka'")
    private String locale;
}
