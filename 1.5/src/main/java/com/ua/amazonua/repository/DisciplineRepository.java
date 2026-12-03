package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import java.util.List;
import java.util.Optional;

public interface DisciplineRepository {
    List<Discipline> findAll();
    Optional<Discipline> findById(Long id);
    Discipline save(Discipline discipline);
    boolean deleteById(Long id);
}
