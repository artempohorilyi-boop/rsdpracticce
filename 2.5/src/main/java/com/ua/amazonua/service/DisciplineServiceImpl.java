package com.ua.amazonua.service;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.exception.DisciplineNotFoundException;
import com.ua.amazonua.repository.DisciplineRepository;
import com.ua.amazonua.service.mapper.DisciplineMapper;
import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import com.ua.amazonua.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
    @Override public PageDto<DisciplineCardDto> findPage(String department, Pageable pageable) {
        Page<Discipline> page = department == null || department.isBlank()
                ? repository.findAll(pageable)
                : repository.findByDepartment(department.trim(), pageable);
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
    @Override public PageDto<DisciplineCardDto> search(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return new PageDto<>(List.of(), pageable.getPageNumber(), pageable.getPageSize(), 0, 0);
        }
        Pageable relevancePage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());
        Page<Discipline> page = repository.searchFullText(query.trim(), relevancePage);
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
    @Override public List<DisciplineCatalogDto> findCatalogView() { return repository.findCatalogView(); }
    @Override public long countByDepartment(String department) {
        return repository.countUsingDepartmentFunction(department);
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
