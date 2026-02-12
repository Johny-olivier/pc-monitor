package com.pcmonitor.models;

import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.network.NetworkInterfaceInfo;
import com.pcmonitor.models.system.PartitionInfo;
import com.pcmonitor.models.system.SystemStats;

import java.util.List;

/**
 * Modèle unifié combinant les statistiques système et réseau
 */
public class CompleteStats {
    
    private long timestamp;
    
    // Informations système (de SystemStats)
    private String hostname;
    private String osName;
    private String osVersion;
    private String osArch;
    
    // CPU
    private int cpuCores;
    private double cpuUsagePercent;
    private String cpuModel;
    
    // RAM
    private long totalMemory;
    private long freeMemory;
    private long usedMemory;
    private double memoryUsagePercent;
    
    // Stockage
    private long totalDiskSpace;
    private long freeDiskSpace;
    private long usedDiskSpace;
    private double diskUsagePercent;
    private List<PartitionInfo> partitions;
    
    // Système
    private long uptime;
    private int processCount;
    
    // Réseau (de NetworkStats)
    private String localIpAddress;
    private long totalBytesReceived;
    private long totalBytesSent;
    private long totalPacketsReceived;
    private long totalPacketsSent;
    private double incomingRate;      // bytes/sec
    private double outgoingRate;      // bytes/sec
    private List<NetworkInterfaceInfo> interfaces;
    
    public CompleteStats() {
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * Constructeur à partir de SystemStats et NetworkStats
     */
    public CompleteStats(SystemStats systemStats, NetworkStats networkStats) {
        this.timestamp = System.currentTimeMillis();
        
        // Copier les données système
        if (systemStats != null) {
            this.hostname = systemStats.getHostname();
            this.osName = systemStats.getOsName();
            this.osVersion = systemStats.getOsVersion();
            this.osArch = systemStats.getOsArch();
            this.cpuCores = systemStats.getCpuCores();
            this.cpuUsagePercent = systemStats.getCpuUsagePercent();
            this.cpuModel = systemStats.getCpuModel();
            this.totalMemory = systemStats.getTotalMemory();
            this.freeMemory = systemStats.getFreeMemory();
            this.usedMemory = systemStats.getUsedMemory();
            this.memoryUsagePercent = systemStats.getMemoryUsagePercent();
            this.totalDiskSpace = systemStats.getTotalDiskSpace();
            this.freeDiskSpace = systemStats.getFreeDiskSpace();
            this.usedDiskSpace = systemStats.getUsedDiskSpace();
            this.diskUsagePercent = systemStats.getDiskUsagePercent();
            this.partitions = systemStats.getPartitions();
            this.uptime = systemStats.getUptime();
            this.processCount = systemStats.getProcessCount();
        }
        
        // Copier les données réseau
        if (networkStats != null) {
            this.localIpAddress = networkStats.getLocalIpAddress();
            this.totalBytesReceived = networkStats.getTotalBytesReceived();
            this.totalBytesSent = networkStats.getTotalBytesSent();
            this.totalPacketsReceived = networkStats.getTotalPacketsReceived();
            this.totalPacketsSent = networkStats.getTotalPacketsSent();
            this.incomingRate = networkStats.getIncomingRate();
            this.outgoingRate = networkStats.getOutgoingRate();
            this.interfaces = networkStats.getInterfaces();
        }
    }
    
    // Getters et Setters
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    public String getHostname() { return hostname; }
    public void setHostname(String hostname) { this.hostname = hostname; }
    
    public String getOsName() { return osName; }
    public void setOsName(String osName) { this.osName = osName; }
    
    public String getOsVersion() { return osVersion; }
    public void setOsVersion(String osVersion) { this.osVersion = osVersion; }
    
    public String getOsArch() { return osArch; }
    public void setOsArch(String osArch) { this.osArch = osArch; }
    
    public int getCpuCores() { return cpuCores; }
    public void setCpuCores(int cpuCores) { this.cpuCores = cpuCores; }
    
    public double getCpuUsagePercent() { return cpuUsagePercent; }
    public void setCpuUsagePercent(double cpuUsagePercent) { this.cpuUsagePercent = cpuUsagePercent; }
    
    public String getCpuModel() { return cpuModel; }
    public void setCpuModel(String cpuModel) { this.cpuModel = cpuModel; }
    
    public long getTotalMemory() { return totalMemory; }
    public void setTotalMemory(long totalMemory) { this.totalMemory = totalMemory; }
    
    public long getFreeMemory() { return freeMemory; }
    public void setFreeMemory(long freeMemory) { this.freeMemory = freeMemory; }
    
    public long getUsedMemory() { return usedMemory; }
    public void setUsedMemory(long usedMemory) { this.usedMemory = usedMemory; }
    
    public double getMemoryUsagePercent() { return memoryUsagePercent; }
    public void setMemoryUsagePercent(double memoryUsagePercent) { this.memoryUsagePercent = memoryUsagePercent; }
    
    public long getTotalDiskSpace() { return totalDiskSpace; }
    public void setTotalDiskSpace(long totalDiskSpace) { this.totalDiskSpace = totalDiskSpace; }
    
    public long getFreeDiskSpace() { return freeDiskSpace; }
    public void setFreeDiskSpace(long freeDiskSpace) { this.freeDiskSpace = freeDiskSpace; }
    
    public long getUsedDiskSpace() { return usedDiskSpace; }
    public void setUsedDiskSpace(long usedDiskSpace) { this.usedDiskSpace = usedDiskSpace; }
    
    public double getDiskUsagePercent() { return diskUsagePercent; }
    public void setDiskUsagePercent(double diskUsagePercent) { this.diskUsagePercent = diskUsagePercent; }

    public List<PartitionInfo> getPartitions() { return partitions; }
    public void setPartitions(List<PartitionInfo> partitions) { this.partitions = partitions; }
    
    public long getUptime() { return uptime; }
    public void setUptime(long uptime) { this.uptime = uptime; }
    
    public int getProcessCount() { return processCount; }
    public void setProcessCount(int processCount) { this.processCount = processCount; }
    
    public String getLocalIpAddress() { return localIpAddress; }
    public void setLocalIpAddress(String localIpAddress) { this.localIpAddress = localIpAddress; }
    
    public long getTotalBytesReceived() { return totalBytesReceived; }
    public void setTotalBytesReceived(long totalBytesReceived) { this.totalBytesReceived = totalBytesReceived; }
    
    public long getTotalBytesSent() { return totalBytesSent; }
    public void setTotalBytesSent(long totalBytesSent) { this.totalBytesSent = totalBytesSent; }
    
    public long getTotalPacketsReceived() { return totalPacketsReceived; }
    public void setTotalPacketsReceived(long totalPacketsReceived) { this.totalPacketsReceived = totalPacketsReceived; }
    
    public long getTotalPacketsSent() { return totalPacketsSent; }
    public void setTotalPacketsSent(long totalPacketsSent) { this.totalPacketsSent = totalPacketsSent; }
    
    public double getIncomingRate() { return incomingRate; }
    public void setIncomingRate(double incomingRate) { this.incomingRate = incomingRate; }
    
    public double getOutgoingRate() { return outgoingRate; }
    public void setOutgoingRate(double outgoingRate) { this.outgoingRate = outgoingRate; }

    public List<NetworkInterfaceInfo> getInterfaces() { return interfaces; }
    public void setInterfaces(List<NetworkInterfaceInfo> interfaces) { this.interfaces = interfaces; }
}
