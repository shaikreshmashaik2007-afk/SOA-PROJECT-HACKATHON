package com.edupulse.attendanceservice.service;

import com.edupulse.attendanceservice.entity.Attendance;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    Attendance recordAttendance(Attendance attendance);

    List<Attendance> getAllAttendance();

    Attendance getAttendanceById(Long id);

    List<Attendance> getAttendanceByStudentId(Long studentId);

    List<Attendance> getAttendanceByDate(LocalDate date);

    Attendance updateAttendance(Long id, Attendance attendance);

    void deleteAttendance(Long id);
}
