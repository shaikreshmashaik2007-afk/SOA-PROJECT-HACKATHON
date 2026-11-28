package com.edupulse.resultservice.service;

import com.edupulse.resultservice.entity.Result;

import java.util.List;

public interface ResultService {

    Result addResult(Result result);

    List<Result> getAllResults();

    Result getResultById(Long id);

    List<Result> getResultsByStudentId(Long studentId);

    List<Result> getResultsBySubject(String subject);

    Result updateResult(Long id, Result result);

    void deleteResult(Long id);
}
