package com.linuxlab.backend.dto;

public class DiskInfoResponse {

    private String path;
    private long totalSpace;
    private long freeSpace;
    private long usableSpace;

    public DiskInfoResponse(
            String path,
            long totalSpace,
            long freeSpace,
            long usableSpace) {

        this.path = path;
        this.totalSpace = totalSpace;
        this.freeSpace = freeSpace;
        this.usableSpace = usableSpace;
    }

    public String getPath() {
        return path;
    }

    public long getTotalSpace() {
        return totalSpace;
    }

    public long getFreeSpace() {
        return freeSpace;
    }

    public long getUsableSpace() {
        return usableSpace;
    }

    public double getTotalSpaceGb() {
        return totalSpace / (1024.0 * 1024 * 1024);
    }

    public double getFreeSpaceGb() {
        return freeSpace / (1024.0 * 1024 * 1024);
    }

    public double getUsableSpaceGb() {
        return usableSpace / (1024.0 * 1024 * 1024);
    }

    public double getUsedSpaceGb() {
        long usedSpace = totalSpace - freeSpace;
        return usedSpace / (1024.0 * 1024 * 1024);
    }

    public double getUsedPercentage() {

        if (totalSpace == 0) {
            return 0;
        }

        return ((double) (totalSpace - freeSpace) / totalSpace) * 100;
    }
}