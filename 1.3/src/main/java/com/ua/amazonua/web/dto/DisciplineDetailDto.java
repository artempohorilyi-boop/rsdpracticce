package com.ua.amazonua.web.dto;

public record DisciplineDetailDto(Long id, String title, String lecturer, int semester,
                                  int credits, String department, String format) { }
