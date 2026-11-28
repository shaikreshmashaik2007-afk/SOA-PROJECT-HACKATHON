package com.edupulse.attendanceservice.controller;

import com.edupulse.attendanceservice.client.StudentClient;
import com.edupulse.attendanceservice.entity.Attendance;
import com.edupulse.attendanceservice.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentClient studentClient;

    public AttendanceController(
            AttendanceService attendanceService,
            StudentClient studentClient) {

        this.attendanceService = attendanceService;
        this.studentClient = studentClient;
    }

    // POST /attendance - Record attendance
    @PostMapping
    public ResponseEntity<Attendance> recordAttendance(
            @Valid @RequestBody Attendance attendance) {

        Attendance saved = attendanceService.recordAttendance(attendance);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // GET /attendance - Get all attendance records
    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance(
            @RequestParam(required = false) LocalDate date) {

        if (date != null) {
            return ResponseEntity.ok(
                    attendanceService.getAttendanceByDate(date));
        }

        return ResponseEntity.ok(
                attendanceService.getAllAttendance());
    }

    // GET /attendance/{id} - Get attendance record by ID
    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(
            @PathVariable Long id) {

        Attendance record = attendanceService.getAttendanceById(id);
        return ResponseEntity.ok(record);
    }

    // GET /attendance/student/{studentId}
    // Get attendance records for a specific student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudentId(
            @PathVariable Long studentId) {

        List<Attendance> records =
                attendanceService.getAttendanceByStudentId(studentId);

        return ResponseEntity.ok(records);
    }

    // GET /attendance/student-details/{studentId}
    // Communicate with Student Service through Eureka + LoadBalancer
    @GetMapping("/student-details/{studentId}")
    public ResponseEntity<String> getStudentDetails(
            @PathVariable Long studentId) {

        String student =
                studentClient.getStudentById(studentId);

        return ResponseEntity.ok(student);
    }

    // PUT /attendance/{id} - Update attendance record
    @PutMapping("/{id}")
    public ResponseEntity<Attendance> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody Attendance attendance) {

        Attendance updated =
                attendanceService.updateAttendance(id, attendance);

        return ResponseEntity.ok(updated);
    }

    // DELETE /attendance/{id} - Delete attendance record
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAttendance(
            @PathVariable Long id) {

        attendanceService.deleteAttendance(id);

        Map<String, Object> response = new HashMap<>();

        response.put("deleted", true);
        response.put(
                "message",
                "Attendance record deleted successfully with id: " + id
        );

        return ResponseEntity.ok(response);
    }
}