package com.ua.amazonua;

import com.ua.amazonua.domain.Discipline;
import com.ua.amazonua.repository.DisciplineJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DisciplineIntegrationTest extends AbstractPostgresIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private DisciplineJpaRepository repository;

    @BeforeEach
    void cleanDatabase() { repository.deleteAll(); }

    @Test
    void crudWorksAgainstPostgres() throws Exception {
        String request = "{\"title\":\"Тестування API\",\"lecturer\":\"Олена Коваль\",\"semester\":4,\"credits\":5,\"department\":\"Інформаційних технологій\",\"format\":\"практичні\"}";
        String created = mockMvc.perform(post("/api/disciplines").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/disciplines/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Тестування API"));
        String updated = request.replace("Тестування API", "Тестування API 2");
        mockMvc.perform(put("/api/disciplines/{id}", id).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Тестування API 2"));
        mockMvc.perform(delete("/api/disciplines/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/disciplines/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void pageReturnsMetadataAndSortsRows() throws Exception {
        for (int i = 24; i >= 0; i--) repository.save(new Discipline(null,
                "Subject %02d".formatted(i), "Lecturer", 1, 3, "IT", "lab"));

        mockMvc.perform(get("/api/disciplines/page").param("page", "0").param("size", "10")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.content[0].title").value("Subject 00"));

        mockMvc.perform(get("/api/disciplines/page").param("page", "1").param("size", "10")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Subject 10"));
    }

    @Test
    void pageCanFilterByDepartment() throws Exception {
        repository.save(new Discipline(null, "Networks", "Lecturer", 2, 4, "IT", "lab"));
        repository.save(new Discipline(null, "Algebra", "Lecturer", 2, 4, "Math", "lecture"));

        mockMvc.perform(get("/api/disciplines/page").param("department", "it").param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Networks"));
    }

    @Test
    void viewAndStoredFunctionAreExposedThroughApi() throws Exception {
        repository.save(new Discipline(null, "Networks", "Lecturer", 2, 4, "IT", "lab"));
        repository.save(new Discipline(null, "Cloud", "Lecturer", 3, 4, "IT", "lecture"));

        mockMvc.perform(get("/api/disciplines/insights/catalog"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Cloud"));
        mockMvc.perform(get("/api/disciplines/insights/count").param("department", "IT"))
                .andExpect(status().isOk()).andExpect(content().string("2"));
    }
}
