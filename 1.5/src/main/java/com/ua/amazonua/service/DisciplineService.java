package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import java.util.List;

public interface DisciplineService {
    List<DisciplineCardDto> findAll(String department);
    DisciplineDetailDto findById(Long id);
    DisciplineDetailDto create(DisciplineRequest request);
    DisciplineDetailDto update(Long id, DisciplineRequest request);
    void delete(Long id);
}
