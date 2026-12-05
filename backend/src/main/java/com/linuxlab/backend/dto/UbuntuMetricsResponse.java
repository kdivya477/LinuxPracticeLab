
package com.linuxlab.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class UbuntuMetricsResponse {

    private String hostname;

    @JsonProperty("operating_system")
    private String operatingSystem;

    private String architecture;

    @JsonProperty("cpu_usage_percent")
    private double cpuUsagePercent;

    private Map<String, Object> memory;
    private Map<String, Object> disk;

    @JsonProperty("uptime_seconds")
    private double uptimeSeconds;

    private Map<String, Object> network;
    private List<Map<String, Object>> processes;

    public UbuntuMetricsResponse() {}

    public String getHostname() { return hostname; }
    public String getOperatingSystem() { return operatingSystem; }
    public String getArchitecture() { return architecture; }
    public double getCpuUsagePercent() { return cpuUsagePercent; }
    public Map<String, Object> getMemory() { return memory; }
    public Map<String, Object> getDisk() { return disk; }
    public double getUptimeSeconds() { return uptimeSeconds; }
    public Map<String, Object> getNetwork() { return network; }
    public List<Map<String, Object>> getProcesses() { return processes; }
}
