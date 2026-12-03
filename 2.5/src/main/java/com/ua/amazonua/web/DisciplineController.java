package com.ua.amazonua.web;

import com.ua.amazonua.service.DisciplineService;
import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import com.ua.amazonua.web.dto.DisciplineCatalogDto;
import com.ua.amazonua.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/disciplines")
public class DisciplineController {
    private final DisciplineService service;
    public DisciplineController(DisciplineService service) { this.service = service; }

    @GetMapping public List<DisciplineCardDto> list(@RequestParam(required = false) String department) {
        return service.findAll(department);
    }
    @GetMapping("/page") public PageDto<DisciplineCardDto> page(
            @RequestParam(required = false) String department, Pageable pageable) {
        return service.findPage(department, pageable);
    }
    @GetMapping("/search") public PageDto<DisciplineCardDto> search(
            @RequestParam String q, Pageable pageable) {
        return service.search(q, pageable);
    }
    @GetMapping("/insights/catalog") public List<DisciplineCatalogDto> catalog() {
        return service.findCatalogView();
    }
    @GetMapping("/insights/count") public long countByDepartment(@RequestParam String department) {
        return service.countByDepartment(department);
    }
    @GetMapping("/{id}") public DisciplineDetailDto getOne(@PathVariable Long id) { return service.findById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DisciplineDetailDto create(@Valid @RequestBody DisciplineRequest request) { return service.create(request); }
    @PutMapping("/{id}")
    public DisciplineDetailDto update(@PathVariable Long id, @Valid @RequestBody DisciplineRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
