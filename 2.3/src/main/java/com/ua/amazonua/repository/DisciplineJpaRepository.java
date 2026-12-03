package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DisciplineJpaRepository extends JpaRepository<Discipline, Long> {
    org.springframework.data.domain.Page<Discipline> findByDepartmentContainingIgnoreCase(
            String department, org.springframework.data.domain.Pageable pageable);

    @Query(value = "select id, title, lecturer, department, credits from discipline_catalog_view order by id",
            nativeQuery = true)
    List<CatalogProjection> findCatalogView();

    @Query(value = "select count_disciplines_by_department(:department)", nativeQuery = true)
    long countUsingDepartmentFunction(@Param("department") String department);

    interface CatalogProjection {
        Long getId();
        String getTitle();
        String getLecturer();
        String getDepartment();
        Integer getCredits();
    }
}
