package com.linuxlab.backend.dto;

public class ProcessSummaryResponse {

    private int totalProcesses;
    private int runningProcesses;
    private int sleepingProcesses;
    private int stoppedProcesses;
    private int zombieProcesses;
    private int otherProcesses;

    public ProcessSummaryResponse(
            int totalProcesses,
            int runningProcesses,
            int sleepingProcesses,
            int stoppedProcesses,
            int zombieProcesses,
            int otherProcesses) {

        this.totalProcesses = totalProcesses;
        this.runningProcesses = runningProcesses;
        this.sleepingProcesses = sleepingProcesses;
        this.stoppedProcesses = stoppedProcesses;
        this.zombieProcesses = zombieProcesses;
        this.otherProcesses = otherProcesses;
    }

    public int getTotalProcesses() {
        return totalProcesses;
    }

    public int getRunningProcesses() {
        return runningProcesses;
    }

    public int getSleepingProcesses() {
        return sleepingProcesses;
    }

    public int getStoppedProcesses() {
        return stoppedProcesses;
    }

    public int getZombieProcesses() {
        return zombieProcesses;
    }

    public int getOtherProcesses() {
        return otherProcesses;
    }
}