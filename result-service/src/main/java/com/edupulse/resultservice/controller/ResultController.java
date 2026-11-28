package com.edupulse.resultservice.controller;

import com.edupulse.resultservice.entity.Result;
import com.edupulse.resultservice.service.ResultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    // POST /results - Add academic result
    @PostMapping
    public ResponseEntity<Result> addResult(@Valid @RequestBody Result result) {
        Result saved = resultService.addResult(result);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // GET /results - Get all results (optional query param for subject)
    @GetMapping
    public ResponseEntity<List<Result>> getAllResults(@RequestParam(required = false) String subject) {
        if (subject != null && !subject.isBlank()) {
            return ResponseEntity.ok(resultService.getResultsBySubject(subject));
        }
        return ResponseEntity.ok(resultService.getAllResults());
    }

    // GET /results/{id} - Get result by ID
    @GetMapping("/{id}")
    public ResponseEntity<Result> getResultById(@PathVariable Long id) {
        Result result = resultService.getResultById(id);
        return ResponseEntity.ok(result);
    }

    // GET /results/student/{studentId} - Get all results for a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Result>> getResultsByStudentId(@PathVariable Long studentId) {
        List<Result> results = resultService.getResultsByStudentId(studentId);
        return ResponseEntity.ok(results);
    }

    // PUT /results/{id} - Update result record
    @PutMapping("/{id}")
    public ResponseEntity<Result> updateResult(@PathVariable Long id,
                                               @Valid @RequestBody Result result) {
        Result updated = resultService.updateResult(id, result);
        return ResponseEntity.ok(updated);
    }

    // DELETE /results/{id} - Delete result record
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteResult(@PathVariable Long id) {
        resultService.deleteResult(id);
        Map<String, Object> response = new HashMap<>();
        response.put("deleted", true);
        response.put("message", "Result record deleted successfully with id: " + id);
        return ResponseEntity.ok(response);
    }
}
