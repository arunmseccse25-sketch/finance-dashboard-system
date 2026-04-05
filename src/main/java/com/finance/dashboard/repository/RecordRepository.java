package com.finance.dashboard.repository;

import com.finance.dashboard.enums.RecordType;
import com.finance.dashboard.model.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecordRepository extends JpaRepository<FinancialRecord, Long> {
    List<FinancialRecord> findByUserId(Long userId);

    List<FinancialRecord> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<FinancialRecord> findByUserIdAndType(Long userId, RecordType type);

    List<FinancialRecord> findByUserIdAndCategoryId(Long userId, Long categoryId);

    @Query("SELECT SUM(r.amount) FROM FinancialRecord r WHERE r.user.id = :userId AND r.type = :type")
    BigDecimal sumAmountByUserIdAndType(@Param("userId") Long userId, @Param("type") RecordType type);

    @Query("SELECT r FROM FinancialRecord r WHERE r.user.id = :userId ORDER BY r.createdAt DESC")
    List<FinancialRecord> findRecentByUserId(@Param("userId") Long userId, org.springframework.data.domain.Pageable pageable);
}