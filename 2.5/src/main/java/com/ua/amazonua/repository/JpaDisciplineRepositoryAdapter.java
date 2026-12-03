package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaDisciplineRepositoryAdapter implements DisciplineRepository {
    private final DisciplineJpaRepository jpa;

    public JpaDisciplineRepositoryAdapter(DisciplineJpaRepository jpa) { this.jpa = jpa; }
    @Override public List<Discipline> findAll() { return jpa.findAll(); }
    @Override public Page<Discipline> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<Discipline> findByDepartment(String department, Pageable pageable) {
        return jpa.findByDepartmentContainingIgnoreCase(department, pageable);
    }
    @Override public Page<Discipline> searchFullText(String query, Pageable pageable) {
        return jpa.searchFullText(query, pageable);
    }
    @Override public List<DisciplineCatalogDto> findCatalogView() {
        return jpa.findCatalogView().stream().map(v -> new DisciplineCatalogDto(v.getId(), v.getTitle(),
                v.getLecturer(), v.getDepartment(), v.getCredits())).toList();
    }
    @Override public long countUsingDepartmentFunction(String department) {
        return jpa.countUsingDepartmentFunction(department);
    }
    @Override public Optional<Discipline> findById(Long id) { return jpa.findById(id); }
    @Override public Discipline save(Discipline discipline) { return jpa.save(discipline); }
    @Override public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) return false;
        jpa.deleteById(id);
        return true;
    }
}
