package com.edupulse.attendanceservice.controller;

import com.edupulse.attendanceservice.client.StudentClient;
import com.edupulse.attendanceservice.entity.Attendance;
import com.edupulse.attendanceservice.service.AttendanceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceService attendanceService;

    @MockitoBean
    private StudentClient studentClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRecordAttendance() throws Exception {
        Attendance attendance = new Attendance(1L, 101L, LocalDate.of(2026, 9, 21), "PRESENT");
        when(attendanceService.recordAttendance(any(Attendance.class))).thenReturn(attendance);

        mockMvc.perform(post("/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(attendance)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attendanceId").value(1))
                .andExpect(jsonPath("$.studentId").value(101))
                .andExpect(jsonPath("$.status").value("PRESENT"));
    }

    @Test
    void rejectsAttendanceWithInvalidStatus() throws Exception {
        mockMvc.perform(post("/attendance").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":101,\"date\":\"2026-09-21\",\"status\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").exists());
    }

    @Test
    void testGetAllAttendance() throws Exception {
        List<Attendance> list = Arrays.asList(
                new Attendance(1L, 101L, LocalDate.of(2026, 9, 21), "PRESENT"),
                new Attendance(2L, 102L, LocalDate.of(2026, 9, 21), "ABSENT")
        );
        when(attendanceService.getAllAttendance()).thenReturn(list);

        mockMvc.perform(get("/attendance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("PRESENT"))
                .andExpect(jsonPath("$[1].status").value("ABSENT"));
    }

    @Test
    void testGetAttendanceById() throws Exception {
        Attendance attendance = new Attendance(1L, 101L, LocalDate.of(2026, 9, 21), "PRESENT");
        when(attendanceService.getAttendanceById(1L)).thenReturn(attendance);

        mockMvc.perform(get("/attendance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attendanceId").value(1))
                .andExpect(jsonPath("$.studentId").value(101));
    }

    @Test
    void testGetAttendanceByStudentId() throws Exception {
        List<Attendance> list = Arrays.asList(
                new Attendance(1L, 101L, LocalDate.of(2026, 9, 20), "PRESENT"),
                new Attendance(2L, 101L, LocalDate.of(2026, 9, 21), "PRESENT")
        );
        when(attendanceService.getAttendanceByStudentId(101L)).thenReturn(list);

        mockMvc.perform(get("/attendance/student/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].studentId").value(101));
    }

    @Test
    void reportsUnavailableWhenStudentServiceCannotBeReached() throws Exception {
        when(studentClient.getStudentById(101L))
                .thenThrow(new ResourceAccessException("connection timed out"));

        mockMvc.perform(get("/attendance/student-details/101"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "Student service is unavailable. Please try again later."));
    }

    @Test
    void preservesNotFoundWhenStudentDoesNotExist() throws Exception {
        when(studentClient.getStudentById(404L))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/attendance/student-details/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student record was not found."));
    }

    @Test
    void testUpdateAttendance() throws Exception {
        Attendance updated = new Attendance(1L, 101L, LocalDate.of(2026, 9, 21), "LEAVE");
        when(attendanceService.updateAttendance(eq(1L), any(Attendance.class))).thenReturn(updated);

        mockMvc.perform(put("/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LEAVE"));
    }

    @Test
    void testDeleteAttendance() throws Exception {
        doNothing().when(attendanceService).deleteAttendance(1L);

        mockMvc.perform(delete("/attendance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(true));
    }
}
