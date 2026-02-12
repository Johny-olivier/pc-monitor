package com.pcmonitor.collectors;

import com.pcmonitor.models.system.PartitionInfo;
import com.pcmonitor.models.system.SystemStats;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HWPartition;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Collecteur d'informations système utilisant OSHI
 */
public class SystemCollector {
    
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hardware;
    private final OperatingSystem os;
    private long[] prevTicks;

    public SystemCollector() {
        this.systemInfo = new SystemInfo();
        this.hardware = systemInfo.getHardware();
        this.os = systemInfo.getOperatingSystem();
        this.prevTicks = new long[CentralProcessor.TickType.values().length];
    }

    /**
     * Collecte toutes les statistiques système
     */
    public SystemStats collect() {
        SystemStats stats = new SystemStats();
        
        // Informations OS
        collectOSInfo(stats);
        
        // Informations RAM
        collectMemoryInfo(stats);
        
        // Informations stockage
        collectDiskInfo(stats);
        
        // Informations CPU
        collectCPUInfo(stats);
        
        // Informations système
        collectSystemInfo(stats);
        
        return stats;
    }

    /**
     * Collecte les informations sur le système d'exploitation
     */
    private void collectOSInfo(SystemStats stats) {
        stats.setHostname(os.getNetworkParams().getHostName());
        stats.setOsName(os.getFamily());
        stats.setOsVersion(os.getVersionInfo().getVersion());
        stats.setOsArch(System.getProperty("os.arch"));
    }

    /**
     * Collecte les informations sur la mémoire RAM
     */
    private void collectMemoryInfo(SystemStats stats) {
        GlobalMemory memory = hardware.getMemory();
        
        long total = memory.getTotal();
        long available = memory.getAvailable();
        long used = total - available;
        
        stats.setTotalMemory(total);
        stats.setFreeMemory(available);
        stats.setUsedMemory(used);
        stats.setMemoryUsagePercent((used * 100.0) / total);
    }

    /**
     * Collecte les informations sur le stockage
     */
    private void collectDiskInfo(SystemStats stats) {
        FileSystem fileSystem = os.getFileSystem();
        List<OSFileStore> fileStores = fileSystem.getFileStores();
        List<HWDiskStore> diskStores = hardware.getDiskStores();
        
        List<PartitionInfo> partitions = new ArrayList<>();
        long totalFileSystemSpace = 0;
        long freeFileSystemSpace = 0;
        
        for (OSFileStore fs : fileStores) {
            if (fs == null || !isRelevantFileStore(fs)) {
                continue;
            }

            long total = fs.getTotalSpace();
            long free = fs.getUsableSpace();
            if (total <= 0) continue;
            free = Math.max(0, Math.min(free, total));
            long used = total - free;

            PartitionInfo info = new PartitionInfo();
            info.setName(fs.getName());
            info.setMount(fs.getMount());
            info.setLabel(fs.getLabel());
            info.setFileSystem(fs.getType());
            info.setDescription(fs.getDescription());
            info.setDiskType(detectDiskType(fs, diskStores));
            info.setTotalBytes(total);
            info.setFreeBytes(free);
            info.setUsedBytes(used);
            info.setUsagePercent(total > 0 ? (used * 100.0) / total : 0.0);
            partitions.add(info);
            
            totalFileSystemSpace += total;
            freeFileSystemSpace += free;
        }

        stats.setPartitions(partitions);

        long physicalDiskSpace = 0;
        for (HWDiskStore disk : diskStores) {
            long size = disk.getSize();
            if (size <= 0) continue;

            String name = disk.getName() != null ? disk.getName().toLowerCase() : "";
            String model = disk.getModel() != null ? disk.getModel().toLowerCase() : "";

            // Éviter de compter certains pseudo-disques (Linux: loop, zram, ram)
            if (name.startsWith("/dev/loop") || name.startsWith("loop") ||
                    name.startsWith("/dev/zram") || name.startsWith("zram") ||
                    name.startsWith("/dev/ram") || name.startsWith("ram") ||
                    model.contains("loop") || model.contains("zram")) {
                continue;
            }

            physicalDiskSpace += size;
        }

        // totalDiskSpace = max(espaces des partitions montées, capacité physique détectée)
        long totalSpace = Math.max(totalFileSystemSpace, physicalDiskSpace);
        long freeSpace = Math.min(freeFileSystemSpace, totalSpace);
        long usedSpace = totalSpace - freeSpace;
        
        stats.setTotalDiskSpace(totalSpace);
        stats.setFreeDiskSpace(freeSpace);
        stats.setUsedDiskSpace(usedSpace);
        
        if (totalSpace > 0) {
            stats.setDiskUsagePercent((usedSpace * 100.0) / totalSpace);
        }
    }

    private static boolean isRelevantFileStore(OSFileStore store) {
        if (store == null) return false;

        String type = safeLower(store.getType());
        String mount = safeLower(store.getMount());
        String desc = safeLower(store.getDescription());

        if (mount.isBlank()) return false;

        // Exclure les pseudo FS / montages non pertinents
        if (type.equals("tmpfs") || type.equals("devtmpfs") || type.equals("overlay") || type.equals("squashfs") ||
                type.equals("proc") || type.equals("sysfs") || type.equals("cgroup") || type.equals("cgroup2") ||
                type.equals("mqueue") || type.equals("devpts") || type.equals("tracefs") || type.equals("debugfs") ||
                type.equals("securityfs") || type.equals("pstore") || type.equals("bpf")) {
            return false;
        }

        if (mount.startsWith("/proc") || mount.startsWith("/sys") || mount.startsWith("/run")) {
            return false;
        }

        // Éviter les points de montage de conteneurs (optionnel)
        if (mount.startsWith("/var/lib/docker")) {
            return false;
        }

        // Certains OS indiquent des FS "pseudo" via description/options
        return !desc.contains("pseudo");
    }

    private static String detectDiskType(OSFileStore store, List<HWDiskStore> diskStores) {
        HWDiskStore disk = findDiskStoreForFileStore(store, diskStores);
        if (disk != null) {
            String name = safeLower(disk.getName());
            String model = safeLower(disk.getModel());
            if (name.contains("nvme") || model.contains("nvme")) {
                return "NVMe";
            }
            if (model.contains("ssd") || name.contains("ssd")) {
                return "SSD";
            }
            if (model.contains("hdd") || model.contains("hard disk") || name.contains("hdd")) {
                return "HDD";
            }
            if (name.contains("mmcblk") || model.contains("mmc")) {
                return "eMMC";
            }
            if (name.contains("/dev/vd") || model.contains("virtio")) {
                return "VirtIO";
            }
        }

        String hint = safeLower(store.getName()) + " " + safeLower(store.getVolume());
        if (hint.contains("nvme")) {
            return "NVMe";
        }
        return "Disk";
    }

    private static HWDiskStore findDiskStoreForFileStore(OSFileStore store, List<HWDiskStore> diskStores) {
        if (store == null || diskStores == null || diskStores.isEmpty()) return null;

        String storeMount = normalizeMount(store.getMount());
        String storeName = safeLower(store.getName());
        String storeVolume = safeLower(store.getVolume());

        for (HWDiskStore disk : diskStores) {
            if (disk == null) continue;
            List<HWPartition> parts = disk.getPartitions();
            if (parts == null || parts.isEmpty()) continue;

            for (HWPartition part : parts) {
                if (part == null) continue;

                String partMount = normalizeMount(part.getMountPoint());
                if (!storeMount.isBlank() && storeMount.equals(partMount)) {
                    return disk;
                }

                String id = safeLower(part.getIdentification());
                String partName = safeLower(part.getName());
                if (!storeName.isBlank() && (id.contains(storeName) || partName.contains(storeName))) {
                    return disk;
                }
                if (!storeVolume.isBlank() && (id.contains(storeVolume) || partName.contains(storeVolume))) {
                    return disk;
                }
            }
        }
        return null;
    }

    private static String normalizeMount(String mount) {
        if (mount == null) return "";
        String s = mount.trim();
        if (s.isEmpty()) return "";
        if (s.length() > 1) {
            while (s.endsWith("/") || s.endsWith("\\")) {
                s = s.substring(0, s.length() - 1);
            }
        }
        return s.toLowerCase(Locale.ROOT);
    }

    private static String safeLower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Collecte les informations sur le CPU
     */
    private void collectCPUInfo(SystemStats stats) {
        CentralProcessor processor = hardware.getProcessor();
        
        stats.setCpuCores(processor.getLogicalProcessorCount());
        stats.setCpuModel(processor.getProcessorIdentifier().getName());
        
        // Calcul du pourcentage d'utilisation CPU
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        stats.setCpuUsagePercent(cpuLoad);
        
        // Sauvegarde pour le prochain calcul
        prevTicks = processor.getSystemCpuLoadTicks();
    }

    /**
     * Collecte les informations générales du système
     */
    private void collectSystemInfo(SystemStats stats) {
        stats.setUptime(os.getSystemUptime());
        stats.setProcessCount(os.getProcessCount());
    }
}
