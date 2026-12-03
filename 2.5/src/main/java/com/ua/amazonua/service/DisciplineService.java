package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import com.ua.amazonua.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface DisciplineService {
    List<DisciplineCardDto> findAll(String department);
    PageDto<DisciplineCardDto> findPage(String department, Pageable pageable);
    PageDto<DisciplineCardDto> search(String query, Pageable pageable);
    List<DisciplineCatalogDto> findCatalogView();
    long countByDepartment(String department);
    DisciplineDetailDto findById(Long id);
    DisciplineDetailDto create(DisciplineRequest request);
    DisciplineDetailDto update(Long id, DisciplineRequest request);
    void delete(Long id);
}
