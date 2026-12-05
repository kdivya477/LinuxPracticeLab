
package com.linuxlab.backend.controller;

import com.linuxlab.backend.dto.UbuntuMetricsResponse;
import com.linuxlab.backend.service.ubuntu.UbuntuMonitoringService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ubuntu")
public class UbuntuMonitoringController {

    private final UbuntuMonitoringService ubuntuMonitoringService;

    public UbuntuMonitoringController(
            UbuntuMonitoringService ubuntuMonitoringService) {
        this.ubuntuMonitoringService = ubuntuMonitoringService;
    }

    @GetMapping("/metrics")
    public UbuntuMetricsResponse getUbuntuMetrics() {
        return ubuntuMonitoringService.getMetrics();
    }
}

