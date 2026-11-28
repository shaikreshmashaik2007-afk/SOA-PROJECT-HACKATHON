package com.edupulse.attendanceservice.service.impl;

import com.edupulse.attendanceservice.entity.Attendance;
import com.edupulse.attendanceservice.exception.ResourceNotFoundException;
import com.edupulse.attendanceservice.repository.AttendanceRepository;
import com.edupulse.attendanceservice.service.AttendanceService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    public Attendance recordAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    @Override
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    @Override
    public Attendance getAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with id: " + id));
    }

    @Override
    public List<Attendance> getAttendanceByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    @Override
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDate(date);
    }

    @Override
    public Attendance updateAttendance(Long id, Attendance attendanceDetails) {
        Attendance existing = getAttendanceById(id);
        existing.setStudentId(attendanceDetails.getStudentId());
        existing.setDate(attendanceDetails.getDate());
        existing.setStatus(attendanceDetails.getStatus());
        return attendanceRepository.save(existing);
    }

    @Override
    public void deleteAttendance(Long id) {
        Attendance existing = getAttendanceById(id);
        attendanceRepository.delete(existing);
    }
}
