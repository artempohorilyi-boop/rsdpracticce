package com.ua.amazonua.service;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.exception.DisciplineNotFoundException;
import com.ua.amazonua.repository.DisciplineRepository;
import com.ua.amazonua.service.mapper.DisciplineMapper;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DisciplineServiceImplTest {
    private final DisciplineRepository repository = mock(DisciplineRepository.class);
    private final DisciplineMapper mapper = mock(DisciplineMapper.class);
    private final DisciplineService service = new DisciplineServiceImpl(repository, mapper);

    @Test
    void findById_returnsDetails() {
        Discipline discipline = new Discipline(7L, "Бази даних", "Іван Петренко", 3, 4, "Комп'ютерних наук", "лекції");
        DisciplineDetailDto dto = new DisciplineDetailDto(7L, "Бази даних", "Іван Петренко", 3, 4, "Комп'ютерних наук", "лекції");
        when(repository.findById(7L)).thenReturn(Optional.of(discipline));
        when(mapper.toDetail(discipline)).thenReturn(dto);

        assertThat(service.findById(7L)).isEqualTo(dto);
        verify(mapper).toDetail(discipline);
    }

    @Test
    void findById_throwsWhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L)).isInstanceOf(DisciplineNotFoundException.class);
        verifyNoInteractions(mapper);
    }

    @Test
    void create_savesAndReturnsAssignedId() {
        DisciplineRequest request = new DisciplineRequest("Бази даних", "Іван Петренко", 3, 4, "Комп'ютерних наук", "лекції");
        Discipline unsaved = new Discipline(null, request.title(), request.lecturer(), request.semester(), request.credits(), request.department(), request.format());
        Discipline saved = new Discipline(12L, request.title(), request.lecturer(), request.semester(), request.credits(), request.department(), request.format());
        DisciplineDetailDto dto = new DisciplineDetailDto(12L, request.title(), request.lecturer(), request.semester(), request.credits(), request.department(), request.format());
        when(mapper.toDomain(request)).thenReturn(unsaved);
        when(repository.save(unsaved)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(dto);

        DisciplineDetailDto result = service.create(request);
        assertThat(result).isEqualTo(dto);
        assertThat(result.id()).isEqualTo(12L);
        verify(repository).save(unsaved);
    }
}
