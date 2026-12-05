package com.linuxlab.backend.dto;

public class CpuInfoResponse {

    private int availableProcessors;
    private String architecture;
    private String operatingSystem;

    public CpuInfoResponse(
            int availableProcessors,
            String architecture,
            String operatingSystem) {

        this.availableProcessors = availableProcessors;
        this.architecture = architecture;
        this.operatingSystem = operatingSystem;
    }

    public int getAvailableProcessors() {
        return availableProcessors;
    }

    public String getArchitecture() {
        return architecture;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }
}
