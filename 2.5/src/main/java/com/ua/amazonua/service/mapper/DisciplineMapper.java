package com.ua.amazonua.service.mapper;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import org.springframework.stereotype.Component;

@Component
public class DisciplineMapper {
    public DisciplineCardDto toCard(Discipline d) {
        return new DisciplineCardDto(d.getId(), d.getTitle(), d.getLecturer(), d.getSemester(), d.getCredits());
    }
    public DisciplineDetailDto toDetail(Discipline d) {
        return new DisciplineDetailDto(d.getId(), d.getTitle(), d.getLecturer(), d.getSemester(),
                d.getCredits(), d.getDepartment(), d.getFormat());
    }
    public Discipline toDomain(DisciplineRequest r) {
        return new Discipline(null, r.title(), r.lecturer(), r.semester(), r.credits(), r.department(), r.format());
    }
}
