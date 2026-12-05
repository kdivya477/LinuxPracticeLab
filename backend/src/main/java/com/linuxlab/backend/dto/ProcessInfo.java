package com.linuxlab.backend.dto;

public class ProcessInfo {

    private long pid;
    private String name;
    private String state;
    private String user;
    private String command;
    private double cpuUsage;
    private double memoryUsage;

    public ProcessInfo(long pid, String name, String state, String user,
                       String command, double cpuUsage, double memoryUsage) {
        this.pid = pid;
        this.name = name;
        this.state = state;
        this.user = user;
        this.command = command;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
    }

    public long getPid() {
        return pid;
    }

    public String getName() {
        return name;
    }

    public String getState() {
        return state;
    }

    public String getUser() {
        return user;
    }

    public String getCommand() {
        return command;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public double getMemoryUsage() {
        return memoryUsage;
    }
}
