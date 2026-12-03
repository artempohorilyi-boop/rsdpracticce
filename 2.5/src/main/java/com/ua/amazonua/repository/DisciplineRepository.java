package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import java.util.List;
import java.util.Optional;

public interface DisciplineRepository {
    List<Discipline> findAll();
    Page<Discipline> findAll(Pageable pageable);
    Page<Discipline> findByDepartment(String department, Pageable pageable);
    Page<Discipline> searchFullText(String query, Pageable pageable);
    List<DisciplineCatalogDto> findCatalogView();
    long countUsingDepartmentFunction(String department);
    Optional<Discipline> findById(Long id);
    Discipline save(Discipline discipline);
    boolean deleteById(Long id);
}
