package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.CpuLoadResponse;
import org.springframework.stereotype.Service;

@Service
public class CpuLoadService {

    public CpuLoadResponse getCpuLoad() {

        double systemLoadAverage =
                java.lang.management.ManagementFactory
                        .getOperatingSystemMXBean()
                        .getSystemLoadAverage();

        int availableProcessors =
                Runtime.getRuntime().availableProcessors();

        return new CpuLoadResponse(
                systemLoadAverage,
                availableProcessors
        );
    }
}
