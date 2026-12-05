package com.linuxlab.backend.dto;

public class OsMemoryResponse {

    private String operatingSystem;
    private long pageSize;
    private long freePages;
    private long activePages;
    private long inactivePages;
    private long wiredPages;
    private long compressedPages;

    public OsMemoryResponse(
            String operatingSystem,
            long pageSize,
            long freePages,
            long activePages,
            long inactivePages,
            long wiredPages,
            long compressedPages) {

        this.operatingSystem = operatingSystem;
        this.pageSize = pageSize;
        this.freePages = freePages;
        this.activePages = activePages;
        this.inactivePages = inactivePages;
        this.wiredPages = wiredPages;
        this.compressedPages = compressedPages;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public long getPageSize() {
        return pageSize;
    }

    public long getFreePages() {
        return freePages;
    }

    public long getActivePages() {
        return activePages;
    }

    public long getInactivePages() {
        return inactivePages;
    }

    public long getWiredPages() {
        return wiredPages;
    }

    public long getCompressedPages() {
        return compressedPages;
    }
}