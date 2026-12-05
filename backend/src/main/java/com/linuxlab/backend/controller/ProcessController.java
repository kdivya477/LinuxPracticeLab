package com.linuxlab.backend.controller;

import com.linuxlab.backend.dto.ProcessInfo;
import com.linuxlab.backend.service.ProcessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/processes")
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @GetMapping
    public ResponseEntity<List<ProcessInfo>> getProcesses() {
        return ResponseEntity.ok(processService.getProcesses());
    }

    @GetMapping("/{pid}")
    public ResponseEntity<ProcessInfo> getProcessByPid(
            @PathVariable long pid) {

        if (pid <= 0) {
            return ResponseEntity.badRequest().build();
        }

        ProcessInfo process = processService.getProcessByPid(pid);

        if (process == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(process);
    }

    @GetMapping("/top/cpu")
    public ResponseEntity<List<ProcessInfo>> getTopProcessesByCpu(
            @RequestParam(defaultValue = "5") int limit) {

        validateLimit(limit);

        return ResponseEntity.ok(
                processService.getTopProcessesByCpu(limit)
        );
    }

    @GetMapping("/top/memory")
    public ResponseEntity<List<ProcessInfo>> getTopProcessesByMemory(
            @RequestParam(defaultValue = "5") int limit) {

        validateLimit(limit);

        return ResponseEntity.ok(
                processService.getTopProcessesByMemory(limit)
        );
    }

    @GetMapping("/filter/cpu")
    public ResponseEntity<List<ProcessInfo>> getProcessesByMinCpu(
            @RequestParam(defaultValue = "0") double min) {

        validatePercentage(min, "Minimum CPU");

        return ResponseEntity.ok(
                processService.getProcessesByMinCpu(min)
        );
    }

    @GetMapping("/filter/memory")
    public ResponseEntity<List<ProcessInfo>> getProcessesByMinMemory(
            @RequestParam(defaultValue = "0") double min) {

        validatePercentage(min, "Minimum memory");

        return ResponseEntity.ok(
                processService.getProcessesByMinMemory(min)
        );
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ProcessInfo>> getProcessesByCpuAndMemory(
            @RequestParam(defaultValue = "0") double minCpu,
            @RequestParam(defaultValue = "0") double minMemory) {

        validatePercentage(minCpu, "Minimum CPU");
        validatePercentage(minMemory, "Minimum memory");

        return ResponseEntity.ok(
                processService.getProcessesByCpuAndMemory(
                        minCpu,
                        minMemory
                )
        );
    }

    @GetMapping("/sorted/cpu")
    public ResponseEntity<List<ProcessInfo>> getProcessesSortedByCpu() {
        return ResponseEntity.ok(
                processService.getProcessesSortedByCpu()
        );
    }

    @GetMapping("/sorted/memory")
    public ResponseEntity<List<ProcessInfo>> getProcessesSortedByMemory() {
        return ResponseEntity.ok(
                processService.getProcessesSortedByMemory()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProcessInfo>> searchProcesses(
            @RequestParam String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                processService.searchProcesses(keyword)
        );
    }

    private void validateLimit(int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }
    }

    private void validatePercentage(
            double value,
            String fieldName) {

        if (Double.isNaN(value)
                || Double.isInfinite(value)
                || value < 0
                || value > 100) {

            throw new IllegalArgumentException(
                    fieldName + " must be between 0 and 100"
            );
        }
    }
}
