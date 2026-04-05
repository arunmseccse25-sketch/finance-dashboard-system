package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.DashboardDTO;
import com.finance.dashboard.dto.RecordDTO;
import com.finance.dashboard.enums.RecordType;
import com.finance.dashboard.model.FinancialRecord;
import com.finance.dashboard.repository.RecordRepository;
import com.finance.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final RecordRepository recordRepository;

    @Override
    public DashboardDTO getDashboardData(Long userId) {
        DashboardDTO dashboard = new DashboardDTO();

        // Total income
        BigDecimal totalIncome = recordRepository.sumAmountByUserIdAndType(userId, RecordType.INCOME);
        dashboard.setTotalIncome(totalIncome != null ? totalIncome : BigDecimal.ZERO);

        // Total expense
        BigDecimal totalExpense = recordRepository.sumAmountByUserIdAndType(userId, RecordType.EXPENSE);
        dashboard.setTotalExpense(totalExpense != null ? totalExpense : BigDecimal.ZERO);

        // Net balance
        dashboard.setNetBalance(dashboard.getTotalIncome().subtract(dashboard.getTotalExpense()));

        // Category-wise totals
        List<Object[]> categorySums = recordRepository.findAll().stream()
                .filter(r -> r.getUser().getId().equals(userId))
                .collect(Collectors.groupingBy(
                        r -> r.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, FinancialRecord::getAmount, BigDecimal::add)))
                .entrySet().stream()
                .map(e -> new Object[] { e.getKey(), e.getValue() })
                .collect(Collectors.toList());

        Map<String, BigDecimal> categoryTotals = categorySums.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (BigDecimal) arr[1]));
        dashboard.setCategoryTotals(categoryTotals);

        // Recent transactions
        Pageable pageable = PageRequest.of(0, 10);
        List<RecordDTO> recentTransactions = recordRepository.findRecentByUserId(userId, pageable).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        dashboard.setRecentTransactions(recentTransactions);

        return dashboard;
    }

    private RecordDTO mapToDTO(com.finance.dashboard.model.FinancialRecord record) {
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