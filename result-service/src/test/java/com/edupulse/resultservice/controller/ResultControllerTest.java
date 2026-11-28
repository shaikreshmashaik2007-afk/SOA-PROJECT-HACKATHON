package com.edupulse.resultservice.controller;

import com.edupulse.resultservice.entity.Result;
import com.edupulse.resultservice.service.ResultService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResultController.class)
class ResultControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockitoBean ResultService resultService;

    @Test
    void createsResult() throws Exception {
        Result result = new Result(1L, 42L, "Mathematics", 91.5);
        when(resultService.addResult(any(Result.class))).thenReturn(result);
        mockMvc.perform(post("/results").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(result)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.resultId").value(1))
                .andExpect(jsonPath("$.marks").value(91.5));
    }

    @Test
    void rejectsInvalidResult() throws Exception {
        mockMvc.perform(post("/results").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":null,\"subject\":\"\",\"marks\":130}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void filtersResultsByStudent() throws Exception {
        when(resultService.getResultsByStudentId(42L)).thenReturn(List.of(new Result(1L, 42L, "Math", 91.5)));
        mockMvc.perform(get("/results/student/42")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(42));
    }
}
