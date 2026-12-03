package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Discipline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class DisciplineJpaRepositoryDataJpaTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("amazonua")
            .withUsername("amazonua")
            .withPassword("amazonua");

    @Autowired private DisciplineJpaRepository repository;
    @Autowired private org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
        repository.flush();
    }

    @Test
    void searchFindsWholeWordsRanksRelevantResultsAndCombinesTerms() {
        entityManager.persist(discipline("Quantum physics", "IT"));
        entityManager.persist(discipline("Quantum quantum physics", "IT"));
        entityManager.persist(discipline("Quantum algorithms", "CS"));
        entityManager.persist(discipline("Quantumized physics", "IT"));
        entityManager.flush();

        Page<Discipline> oneWord = repository.searchFullText("quantum", PageRequest.of(0, 10));
        assertThat(oneWord.getTotalElements()).isEqualTo(3);
        assertThat(oneWord.getContent()).extracting(Discipline::getTitle)
                .containsExactly("Quantum quantum physics", "Quantum physics", "Quantum algorithms");
        assertThat(oneWord.getContent()).extracting(Discipline::getTitle).doesNotContain("Quantumized physics");

        Page<Discipline> twoWords = repository.searchFullText("quantum physics", PageRequest.of(0, 10));
        assertThat(twoWords.getTotalElements()).isEqualTo(2);
        assertThat(twoWords.getContent()).extracting(Discipline::getTitle)
                .contains("Quantum quantum physics", "Quantum physics");
    }

    @Test
    void pageReturnsRequestedSizeMetadataAndSort() {
        for (int i = 24; i >= 0; i--) {
            entityManager.persist(discipline("Subject %02d".formatted(i), "Paging"));
        }
        entityManager.flush();

        Page<Discipline> first = repository.findAll(PageRequest.of(0, 10, Sort.by("title").ascending()));
        Page<Discipline> second = repository.findAll(PageRequest.of(1, 10, Sort.by("title").ascending()));

        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(first.getContent().getFirst().getTitle()).isEqualTo("Subject 00");
        assertThat(second.getContent()).hasSize(10);
        assertThat(second.getContent().getFirst().getTitle()).isEqualTo("Subject 10");
    }

    @Test
    void derivedFilterFindsDepartmentIgnoringCase() {
        entityManager.persist(discipline("Network systems", "Information Technology"));
        entityManager.persist(discipline("Linear algebra", "Mathematics"));
        entityManager.flush();

        List<Discipline> results = repository.findByDepartmentContainingIgnoreCase(
                "information", PageRequest.of(0, 10)).getContent();

        assertThat(results).extracting(Discipline::getTitle).containsExactly("Network systems");
    }

    private Discipline discipline(String title, String department) {
        return new Discipline(null, title, "Test Lecturer", 2, 4, department, "lectures");
    }
}
