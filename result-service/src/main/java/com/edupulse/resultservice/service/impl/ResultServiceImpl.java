package com.edupulse.resultservice.service.impl;

import com.edupulse.resultservice.entity.Result;
import com.edupulse.resultservice.exception.ResourceNotFoundException;
import com.edupulse.resultservice.repository.ResultRepository;
import com.edupulse.resultservice.service.ResultService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResultServiceImpl implements ResultService {

    private final ResultRepository resultRepository;

    public ResultServiceImpl(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    @Override
    public Result addResult(Result result) {
        return resultRepository.save(result);
    }

    @Override
    public List<Result> getAllResults() {
        return resultRepository.findAll();
    }

    @Override
    public Result getResultById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic result record not found with id: " + id));
    }

    @Override
    public List<Result> getResultsByStudentId(Long studentId) {
        return resultRepository.findByStudentId(studentId);
    }

    @Override
    public List<Result> getResultsBySubject(String subject) {
        return resultRepository.findBySubject(subject);
    }

    @Override
    public Result updateResult(Long id, Result resultDetails) {
        Result existing = getResultById(id);
        existing.setStudentId(resultDetails.getStudentId());
        existing.setSubject(resultDetails.getSubject());
        existing.setMarks(resultDetails.getMarks());
        return resultRepository.save(existing);
    }

    @Override
    public void deleteResult(Long id) {
        Result existing = getResultById(id);
        resultRepository.delete(existing);
    }
}
