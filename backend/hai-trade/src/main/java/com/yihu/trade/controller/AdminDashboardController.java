package com.yihu.trade.controller;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.DashboardView;
import com.yihu.trade.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {
    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public R<DashboardView> dashboard() {
        return R.ok(dashboardService.dashboard());
    }
}
