package com.finance.dashboard.service;

import com.finance.dashboard.dto.RecordDTO;
import com.finance.dashboard.enums.RecordType;

import java.time.LocalDate;
import java.util.List;

public interface RecordService {
    RecordDTO createRecord(RecordDTO recordDTO);
    RecordDTO getRecordById(Long id);
    List<RecordDTO> getRecordsByUser(Long userId);
    List<RecordDTO> getRecordsByUserAndFilters(Long userId, LocalDate startDate, LocalDate endDate, RecordType type, Long categoryId);
    RecordDTO updateRecord(Long id, RecordDTO recordDTO);
    void deleteRecord(Long id);
}