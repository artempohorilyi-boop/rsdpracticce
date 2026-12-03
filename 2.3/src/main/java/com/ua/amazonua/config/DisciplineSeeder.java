package com.ua.amazonua.config;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.repository.DisciplineRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("inmemory")
public class DisciplineSeeder implements ApplicationRunner {
    private final DisciplineRepository repository;
    public DisciplineSeeder(DisciplineRepository repository) { this.repository = repository; }
    @Override public void run(ApplicationArguments args) {
        repository.save(new Discipline(null, "Алгоритми та структури даних", "Олена Коваль", 2, 5, "Комп'ютерних наук", "лекції та лабораторні"));
        repository.save(new Discipline(null, "Бази даних", "Андрій Мельник", 3, 4, "Комп'ютерних наук", "лекції та практичні"));
        repository.save(new Discipline(null, "Комп'ютерні мережі", "Ірина Шевченко", 4, 5, "Інформаційних технологій", "лекції та лабораторні"));
        repository.save(new Discipline(null, "Розробка застосунків на Spring Boot", "Сергій Литвин", 5, 4, "Інформаційних технологій", "практичні"));
        repository.save(new Discipline(null, "Дискретна математика", "Марія Бондар", 1, 3, "Математики", "лекції та практичні"));
    }
}
