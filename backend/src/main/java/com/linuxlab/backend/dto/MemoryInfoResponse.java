package com.linuxlab.backend.dto;

public class MemoryInfoResponse {

    private long totalMemory;
    private long freeMemory;
    private long usedMemory;

    public MemoryInfoResponse(
            long totalMemory,
            long freeMemory,
            long usedMemory) {

        this.totalMemory = totalMemory;
        this.freeMemory = freeMemory;
        this.usedMemory = usedMemory;
    }

    public long getTotalMemory() {
        return totalMemory;
    }

    public long getFreeMemory() {
        return freeMemory;
    }

    public long getUsedMemory() {
        return usedMemory;
    }
}
