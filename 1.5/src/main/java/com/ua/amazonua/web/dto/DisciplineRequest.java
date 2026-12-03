package com.ua.amazonua.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record DisciplineRequest(
        @NotBlank(message = "Назва дисципліни не може бути порожньою") String title,
        @NotBlank(message = "Вкажіть викладача") String lecturer,
        @Positive(message = "Семестр має бути додатним") int semester,
        @Positive(message = "Кількість кредитів має бути додатною") int credits,
        @NotBlank(message = "Вкажіть кафедру") String department,
        @NotBlank(message = "Вкажіть формат навчання") String format
) { }
