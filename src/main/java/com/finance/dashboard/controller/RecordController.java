package com.finance.dashboard.controller;

import com.finance.dashboard.dto.RecordDTO;
import com.finance.dashboard.enums.RecordType;
import com.finance.dashboard.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<RecordDTO> createRecord(@Valid @RequestBody RecordDTO recordDTO, Authentication authentication) {
        // Assuming userId is set from auth, but for simplicity, it's in DTO
        RecordDTO createdRecord = recordService.createRecord(recordDTO);
        return ResponseEntity.ok(createdRecord);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST') or hasRole('VIEWER')")
    public ResponseEntity<RecordDTO> getRecordById(@PathVariable Long id) {
        RecordDTO record = recordService.getRecordById(id);
        return ResponseEntity.ok(record);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST') or hasRole('VIEWER')")
    public ResponseEntity<List<RecordDTO>> getRecords(
            @RequestParam Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) Long categoryId) {
        List<RecordDTO> records = recordService.getRecordsByUserAndFilters(userId, startDate, endDate, type, categoryId);
        return ResponseEntity.ok(records);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<RecordDTO> updateRecord(@PathVariable Long id, @Valid @RequestBody RecordDTO recordDTO) {
        RecordDTO updatedRecord = recordService.updateRecord(id, recordDTO);
        return ResponseEntity.ok(updatedRecord);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}