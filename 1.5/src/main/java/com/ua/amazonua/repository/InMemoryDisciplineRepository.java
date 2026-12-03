package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryDisciplineRepository implements DisciplineRepository {
    private final Map<Long, Discipline> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override public List<Discipline> findAll() { return new ArrayList<>(storage.values()); }
    @Override public Optional<Discipline> findById(Long id) { return Optional.ofNullable(storage.get(id)); }
    @Override public Discipline save(Discipline discipline) {
        if (discipline.getId() == null) discipline.setId(sequence.incrementAndGet());
        storage.put(discipline.getId(), discipline);
        return discipline;
    }
    @Override public boolean deleteById(Long id) { return storage.remove(id) != null; }
}
