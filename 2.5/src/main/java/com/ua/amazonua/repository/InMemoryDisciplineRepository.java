package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryDisciplineRepository implements DisciplineRepository {
    private final Map<Long, Discipline> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override public List<Discipline> findAll() { return new ArrayList<>(storage.values()); }
    @Override public Page<Discipline> findAll(Pageable pageable) {
        return new PageImpl<>(findAll().stream().sorted(java.util.Comparator.comparing(Discipline::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, storage.size());
    }
    @Override public Page<Discipline> findByDepartment(String department, Pageable pageable) {
        List<Discipline> matches = findAll().stream()
                .filter(d -> d.getDepartment().toLowerCase().contains(department.toLowerCase())).toList();
        return new PageImpl<>(matches.stream().sorted(java.util.Comparator.comparing(Discipline::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, matches.size());
    }
    @Override public Page<Discipline> searchFullText(String query, Pageable pageable) {
        java.util.Set<String> terms = java.util.Arrays.stream(query.toLowerCase().trim().split("\\s+"))
                .collect(java.util.stream.Collectors.toSet());
        List<Discipline> matches = findAll().stream().filter(d -> {
            String text = (d.getTitle() + " " + d.getLecturer() + " " + d.getDepartment() + " " + d.getFormat()).toLowerCase();
            return terms.stream().allMatch(term -> java.util.Arrays.asList(text.split("[^\\p{L}\\p{N}]+"))
                    .contains(term));
        }).toList();
        return new PageImpl<>(matches.stream().sorted(java.util.Comparator.comparing(Discipline::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, matches.size());
    }
    @Override public List<DisciplineCatalogDto> findCatalogView() {
        return findAll().stream().map(d -> new DisciplineCatalogDto(d.getId(), d.getTitle(),
                d.getLecturer(), d.getDepartment(), d.getCredits())).toList();
    }
    @Override public long countUsingDepartmentFunction(String department) {
        return findAll().stream().filter(d -> d.getDepartment().equalsIgnoreCase(department)).count();
    }
    @Override public Optional<Discipline> findById(Long id) { return Optional.ofNullable(storage.get(id)); }
    @Override public Discipline save(Discipline discipline) {
        if (discipline.getId() == null) discipline.setId(sequence.incrementAndGet());
        storage.put(discipline.getId(), discipline);
        return discipline;
    }
    @Override public boolean deleteById(Long id) { return storage.remove(id) != null; }
}
