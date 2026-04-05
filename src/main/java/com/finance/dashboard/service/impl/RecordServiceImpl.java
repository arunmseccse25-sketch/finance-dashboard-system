package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.RecordDTO;
import com.finance.dashboard.enums.RecordType;
import com.finance.dashboard.exception.ResourceNotFoundException;
import com.finance.dashboard.model.Category;
import com.finance.dashboard.model.FinancialRecord;
import com.finance.dashboard.model.User;
import com.finance.dashboard.repository.CategoryRepository;
import com.finance.dashboard.repository.RecordRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordServiceImpl implements RecordService {

    private final RecordRepository recordRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public RecordDTO createRecord(RecordDTO recordDTO) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(recordDTO.getAmount());
        record.setType(recordDTO.getType());
        record.setDate(recordDTO.getDate());
        record.setDescription(recordDTO.getDescription());

        User user = userRepository.findById(recordDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        record.setUser(user);

        Category category = categoryRepository.findById(recordDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        record.setCategory(category);

        FinancialRecord savedRecord = recordRepository.save(record);
        return mapToDTO(savedRecord);
    }

    @Override
    public RecordDTO getRecordById(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));
        return mapToDTO(record);
    }

    @Override
    public List<RecordDTO> getRecordsByUser(Long userId) {
        return recordRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RecordDTO> getRecordsByUserAndFilters(Long userId, LocalDate startDate, LocalDate endDate, RecordType type, Long categoryId) {
        List<FinancialRecord> records;

        if (startDate != null && endDate != null) {
            records = recordRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
        } else if (type != null) {
            records = recordRepository.findByUserIdAndType(userId, type);
        } else if (categoryId != null) {
            records = recordRepository.findByUserIdAndCategoryId(userId, categoryId);
        } else {
            records = recordRepository.findByUserId(userId);
        }

        return records.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RecordDTO updateRecord(Long id, RecordDTO recordDTO) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));

        record.setAmount(recordDTO.getAmount());
        record.setType(recordDTO.getType());
        record.setDate(recordDTO.getDate());
        record.setDescription(recordDTO.getDescription());

        if (recordDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(recordDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            record.setCategory(category);
        }

        FinancialRecord updatedRecord = recordRepository.save(record);
        return mapToDTO(updatedRecord);
    }

    @Override
    public void deleteRecord(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Record not found");
        }
        recordRepository.deleteById(id);
    }

    private RecordDTO mapToDTO(FinancialRecord record) {
        RecordDTO dto = new RecordDTO();
        dto.setId(record.getId());
        dto.setAmount(record.getAmount());
        dto.setType(record.getType());
        dto.setCategoryId(record.getCategory().getId());
        dto.setCategoryName(record.getCategory().getName());
        dto.setDate(record.getDate());
        dto.setDescription(record.getDescription());
        dto.setUserId(record.getUser().getId());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }
}