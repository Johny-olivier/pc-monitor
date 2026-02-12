package com.pcmonitor.collectors;

import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;
import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Collecteur d'informations sur les processus (via OSHI).
 */
public class ProcessCollector {

    private final OperatingSystem os;
    private final GlobalMemory memory;

    public ProcessCollector() {
        SystemInfo systemInfo = new SystemInfo();
        this.os = systemInfo.getOperatingSystem();
        this.memory = systemInfo.getHardware().getMemory();
    }

    public List<ProcessInfo> getAllProcesses(int limit) {
        List<OSProcess> processes = os.getProcesses();
        List<ProcessInfo> infos = processes.stream()
                .map(this::toProcessInfo)
                .sorted(Comparator.comparingInt(ProcessInfo::getPid))
                .collect(Collectors.toList());

        if (limit > 0 && infos.size() > limit) {
            return infos.subList(0, limit);
        }
        return infos;
    }

    public List<ProcessInfo> getTopGreedyProcesses(int limit) {
        return getAllProcesses(0).stream()
                .sorted(Comparator.comparingDouble(ProcessInfo::getScore).reversed())
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    public List<ProcessInfo> getTopCpuProcesses(int limit) {
        return getAllProcesses(0).stream()
                .sorted(Comparator.comparingDouble(ProcessInfo::getCpuPercent).reversed())
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    public List<ProcessInfo> getTopMemoryProcesses(int limit) {
        return getAllProcesses(0).stream()
                .sorted(Comparator.comparingDouble(ProcessInfo::getMemoryPercent).reversed())
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    public KillResult killProcess(int pid) {
        if (pid <= 0) {
            return new KillResult(pid, false, "PID invalide");
        }

        Optional<ProcessHandle> handle = ProcessHandle.of(pid);
        if (!handle.isPresent()) {
            return new KillResult(pid, false, "Processus introuvable");
        }

        ProcessHandle processHandle = handle.get();
        if (!processHandle.isAlive()) {
            return new KillResult(pid, false, "Processus déjà arrêté");
        }

        // Tentative douce
        processHandle.destroy();
        boolean killed = waitExit(processHandle, 800);

        // Tentative forcée
        if (!killed) {
            processHandle.destroyForcibly();
            killed = waitExit(processHandle, 1500);
        }

        if (killed) {
            return new KillResult(pid, true, "Processus " + pid + " arrêté avec succès");
        }
        return new KillResult(pid, false, "Impossible d'arrêter le processus " + pid + " (permissions ?)");
    }

    private boolean waitExit(ProcessHandle handle, long timeoutMs) {
        try {
            handle.onExit().get(timeoutMs, TimeUnit.MILLISECONDS);
            return true;
        } catch (Exception e) {
            return !handle.isAlive();
        }
    }

    private ProcessInfo toProcessInfo(OSProcess process) {
        long totalMem = memory.getTotal();
        long rss = process.getResidentSetSize();

        int pid = process.getProcessID();
        String name = safe(process.getName());
        String user = safe(process.getUser());
        String command = safe(process.getCommandLine());

        double cpuPercent = Math.max(0.0, process.getProcessCpuLoadCumulative() * 100.0);
        long memoryKB = rss > 0 ? rss / 1024 : 0;
        double memoryPercent = totalMem > 0 ? (rss * 100.0) / totalMem : 0.0;

        String status = process.getState() != null ? process.getState().name() : "UNKNOWN";

        if (name.isEmpty() && !command.isEmpty()) {
            name = command.split("\\s+")[0];
        }

        return new ProcessInfo(pid, name, cpuPercent, memoryKB, memoryPercent, user, status, command);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}

