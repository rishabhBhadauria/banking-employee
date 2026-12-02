package com.banking.employee_management_service.dto.request;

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
public class EmployeeRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String department;
    @NotNull @Positive @Digits(integer = 10, fraction = 2)
    private BigDecimal salary;

    @NotNull(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;
}
