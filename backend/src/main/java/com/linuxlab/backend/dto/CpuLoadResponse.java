package com.linuxlab.backend.dto;

public class CpuLoadResponse {

    private double systemLoadAverage;
    private int availableProcessors;

    public CpuLoadResponse(
            double systemLoadAverage,
            int availableProcessors) {

        this.systemLoadAverage = systemLoadAverage;
        this.availableProcessors = availableProcessors;
    }

    public double getSystemLoadAverage() {
        return systemLoadAverage;
    }

    public int getAvailableProcessors() {
        return availableProcessors;
    }
}
