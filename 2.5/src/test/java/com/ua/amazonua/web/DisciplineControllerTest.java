package com.ua.amazonua.web;

import com.ua.amazonua.exception.DisciplineNotFoundException;
import com.ua.amazonua.service.DisciplineService;
import com.ua.amazonua.web.dto.DisciplineCardDto;
import com.ua.amazonua.web.dto.DisciplineDetailDto;
import com.ua.amazonua.web.dto.DisciplineRequest;
import com.ua.amazonua.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DisciplineController.class)
class DisciplineControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private DisciplineService service;

    @Test
    void list_returnsCardsAndSupportsDepartmentFilter() throws Exception {
        when(service.findAll("Інформаційних технологій")).thenReturn(List.of(
                new DisciplineCardDto(1L, "Комп'ютерні мережі", "Ірина Шевченко", 4, 5)));
        mockMvc.perform(get("/api/disciplines").param("department", "Інформаційних технологій"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Комп'ютерні мережі"));
    }

    @Test
    void search_returnsPageDto() throws Exception {
        when(service.search(eq("quantum"), any())).thenReturn(new PageDto<>(
                List.of(new DisciplineCardDto(3L, "Quantum systems", "Ірина", 4, 5)),
                0, 5, 1, 1));
        mockMvc.perform(get("/api/disciplines/search").param("q", "quantum").param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Quantum systems"));
    }

    @Test
    void getOne_returnsDetails() throws Exception {
        when(service.findById(1L)).thenReturn(detail(1L));
        mockMvc.perform(get("/api/disciplines/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Бази даних"))
                .andExpect(jsonPath("$.department").value("Комп'ютерних наук"));
    }

    @Test
    void getOne_missingReturnsStructured404() throws Exception {
        when(service.findById(999L)).thenThrow(new DisciplineNotFoundException(999L));
        mockMvc.perform(get("/api/disciplines/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Дисципліну з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_validRequestReturns201() throws Exception {
        when(service.create(any(DisciplineRequest.class))).thenReturn(detail(8L));
        mockMvc.perform(post("/api/disciplines").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(8));
    }

    @Test
    void create_invalidRequestReturnsStructured400() throws Exception {
        mockMvc.perform(post("/api/disciplines").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"lecturer\":\"\",\"semester\":0,\"credits\":-1,\"department\":\"\",\"format\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray()).andExpect(jsonPath("$.details.length()").value(6));
        verifyNoInteractions(service);
    }

    @Test
    void update_validRequestReturns200() throws Exception {
        when(service.update(eq(1L), any(DisciplineRequest.class))).thenReturn(detail(1L));
        mockMvc.perform(put("/api/disciplines/1").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_missingReturns404() throws Exception {
        when(service.update(eq(999L), any(DisciplineRequest.class))).thenThrow(new DisciplineNotFoundException(999L));
        mockMvc.perform(put("/api/disciplines/999").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/disciplines/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);
    }

    @Test
    void delete_missingReturns404() throws Exception {
        doThrow(new DisciplineNotFoundException(999L)).when(service).delete(999L);
        mockMvc.perform(delete("/api/disciplines/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private DisciplineDetailDto detail(Long id) {
        return new DisciplineDetailDto(id, "Бази даних", "Іван Петренко", 3, 4, "Комп'ютерних наук", "лекції");
    }
    private String validJson() {
        return "{\"title\":\"Бази даних\",\"lecturer\":\"Іван Петренко\",\"semester\":3,\"credits\":4,\"department\":\"Комп'ютерних наук\",\"format\":\"лекції\"}";
    }
}
