package com.finance.dashboard.service;

import com.finance.dashboard.dto.DashboardDTO;

public interface DashboardService {
    DashboardDTO getDashboardData(Long userId);
}