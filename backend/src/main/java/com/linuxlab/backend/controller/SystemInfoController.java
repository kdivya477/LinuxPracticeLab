package com.linuxlab.backend.controller;

import com.linuxlab.backend.service.CpuLoadService;
import com.linuxlab.backend.dto.*;
import com.linuxlab.backend.service.SystemInfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.linuxlab.backend.service.CpuUsageService;
import com.linuxlab.backend.service.NetworkInfoService;
import com.linuxlab.backend.service.NetworkTrafficService;

import java.util.List;

@RestController
@RequestMapping("/api/system")
public class SystemInfoController {

    private final SystemInfoService systemInfoService;
    private final CpuLoadService cpuLoadService;
    private final CpuUsageService cpuUsageService;
    private final NetworkInfoService networkInfoService;
    private final NetworkTrafficService networkTrafficService;

    public SystemInfoController(
            SystemInfoService systemInfoService,
            CpuLoadService cpuLoadService,
            CpuUsageService cpuUsageService,
            NetworkInfoService networkInfoService,
            NetworkTrafficService networkTrafficService) {

        this.systemInfoService = systemInfoService;
        this.cpuLoadService = cpuLoadService;
        this.cpuUsageService = cpuUsageService;
        this.networkInfoService = networkInfoService;
        this.networkTrafficService = networkTrafficService;
    }

    @GetMapping("/info")
    public SystemInfoResponse getSystemInfo() {
        return new SystemInfoResponse(
                systemInfoService.getOperatingSystem(),
                systemInfoService.getOsVersion(),
                systemInfoService.getArchitecture(),
                systemInfoService.getJavaVersion(),
                systemInfoService.getAvailableProcessors()
        );
    }

    @GetMapping("/memory")
    public MemoryInfoResponse getMemory() {
        return new MemoryInfoResponse(
                systemInfoService.getTotalMemory(),
                systemInfoService.getFreeMemory(),
                systemInfoService.getUsedMemory()
        );
    }

    @GetMapping("/os-memory")
    public OsMemoryResponse getOsMemory() {
        return systemInfoService.getOsMemory();
    }

    @GetMapping("/disk")
    public DiskInfoResponse getDiskInfo() {
        return systemInfoService.getDiskInfo();
    }

    @GetMapping("/full")
    public SystemSummaryResponse getSystemSummary() {
        return systemInfoService.getSystemSummary();
    }

    @GetMapping("/uptime")
    public String getUptime() {
        return systemInfoService.getUptime();
    }

    @GetMapping("/processes")
    public List<ProcessInfoResponse> getProcesses() {
        return systemInfoService.getProcesses();
    }

    @GetMapping("/process-summary")
    public ProcessSummaryResponse getProcessSummary() {
        return systemInfoService.getProcessSummary();
    }

    @GetMapping("/cpu-load")
    public CpuLoadResponse getCpuLoad() {
        return cpuLoadService.getCpuLoad();
    }

    @GetMapping("/cpu-info")
    public CpuInfoResponse getCpuInfo() {
        return systemInfoService.getCpuInfo();
    }

    @GetMapping("/cpu-usage")
    public CpuUsageResponse getCpuUsage() {
        return cpuUsageService.getCpuUsage();
    }

    @GetMapping("/network")
    public List<NetworkInfoResponse> getNetworkInfo() {
        return networkInfoService.getNetworkInterfaces();
    }

    @GetMapping("/network-traffic")
    public List<NetworkTrafficResponse> getNetworkTraffic() {
        return networkTrafficService.getNetworkTraffic();
    }
}
