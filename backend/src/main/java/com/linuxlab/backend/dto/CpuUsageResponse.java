package com.linuxlab.backend.dto;

public class CpuUsageResponse {

    private double cpuUsage;

    public CpuUsageResponse(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }
}
