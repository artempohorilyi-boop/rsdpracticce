package com.ua.amazonua.service;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.exception.DisciplineNotFoundException;
import com.ua.amazonua.repository.DisciplineRepository;
import com.ua.amazonua.service.mapper.DisciplineMapper;
import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DisciplineServiceImpl implements DisciplineService {
    private final DisciplineRepository repository;
    private final DisciplineMapper mapper;

    public DisciplineServiceImpl(DisciplineRepository repository, DisciplineMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
    @Override public List<DisciplineCardDto> findAll(String department) {
        return repository.findAll().stream()
                .filter(d -> department == null || d.getDepartment().equalsIgnoreCase(department.trim()))
                .map(mapper::toCard).toList();
    }
    @Override public DisciplineDetailDto findById(Long id) { return mapper.toDetail(require(id)); }
    @Override public DisciplineDetailDto create(DisciplineRequest request) {
        return mapper.toDetail(repository.save(mapper.toDomain(request)));
    }
    @Override public DisciplineDetailDto update(Long id, DisciplineRequest request) {
        require(id);
        Discipline updated = mapper.toDomain(request);
        updated.setId(id);
        return mapper.toDetail(repository.save(updated));
    }
    @Override public void delete(Long id) {
        if (!repository.deleteById(id)) throw new DisciplineNotFoundException(id);
    }
    private Discipline require(Long id) {
        return repository.findById(id).orElseThrow(() -> new DisciplineNotFoundException(id));
    }
}
