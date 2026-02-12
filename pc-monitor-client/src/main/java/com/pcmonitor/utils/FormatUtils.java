package com.pcmonitor.utils;

import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.SystemStats;
import com.pcmonitor.models.network.NetworkInterfaceInfo;
import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Utilitaires pour le formatage des données
 */
public class FormatUtils {

    private static final long KB = 1024;
    private static final long MB = KB * 1024;
    private static final long GB = MB * 1024;
    private static final long TB = GB * 1024;

    /**
     * Formate une taille en octets vers une chaîne lisible
     */
    public static String formatBytes(long bytes) {
        if (bytes < 0) {
            return "N/A";
        } else if (bytes < KB) {
            return bytes + " B";
        } else if (bytes < MB) {
            return String.format("%.2f KB", bytes / (double) KB);
        } else if (bytes < GB) {
            return String.format("%.2f MB", bytes / (double) MB);
        } else if (bytes < TB) {
            return String.format("%.2f GB", bytes / (double) GB);
        } else {
            return String.format("%.2f TB", bytes / (double) TB);
        }
    }

    /**
     * Formate un débit en bytes/sec vers une chaîne lisible
     */
    public static String formatRate(double bytesPerSecond) {
        if (bytesPerSecond < 0) {
            return "N/A";
        }
        if (bytesPerSecond < KB) {
            return String.format("%.2f B/s", bytesPerSecond);
        } else if (bytesPerSecond < MB) {
            return String.format("%.2f KB/s", bytesPerSecond / KB);
        } else if (bytesPerSecond < GB) {
            return String.format("%.2f MB/s", bytesPerSecond / MB);
        } else if (bytesPerSecond < TB) {
            return String.format("%.2f GB/s", bytesPerSecond / GB);
        } else {
            return String.format("%.2f TB/s", bytesPerSecond / TB);
        }
    }

    /**
     * Formate un timestamp en date lisible
     */
    public static String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return sdf.format(new Date(timestamp));
    }

    /**
     * Formate une durée en secondes vers une chaîne lisible
     */
    public static String formatDuration(long seconds) {
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if (days > 0) {
            return String.format("%d jour%s, %02d:%02d:%02d", 
                days, days > 1 ? "s" : "", hours, minutes, secs);
        } else {
            return String.format("%02d:%02d:%02d", hours, minutes, secs);
        }
    }

    /**
     * Formate un pourcentage
     */
    public static String formatPercent(double percent) {
        return String.format("%.2f%%", percent);
    }

    /**
     * Crée une barre de progression visuelle
     */
    public static String createProgressBar(double percent, int width) {
        int filled = (int) ((percent / 100.0) * width);
        int empty = width - filled;

        StringBuilder bar = new StringBuilder("[");
        
        for (int i = 0; i < filled; i++) {
            bar.append("█");
        }
        for (int i = 0; i < empty; i++) {
            bar.append("░");
        }
        
        bar.append("]");
        return bar.toString();
    }

    /**
     * Affiche les statistiques système de manière formatée
     */
    public static void displaySystemStats(SystemStats stats) {
        boolean isComplete = stats instanceof CompleteStats;

        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║            STATISTIQUES " + (isComplete ? "COMPLÈTES" : "SYSTÈME") + " EN TEMPS RÉEL              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        // Informations système
        System.out.println("┌─ INFORMATIONS SYSTÈME ─────────────────────────────────────────┐");
        System.out.printf("│ Hostname      : %-47s│%n", stats.getHostname());
        System.out.printf("│ OS            : %-47s│%n", stats.getOsName() + " " + stats.getOsVersion());
        System.out.printf("│ Architecture  : %-47s│%n", stats.getOsArch());
        System.out.printf("│ Uptime        : %-47s│%n", formatDuration(stats.getUptime()));
        System.out.printf("│ Processus     : %-47d│%n", stats.getProcessCount());
        System.out.printf("│ Timestamp     : %-47s│%n", formatTimestamp(stats.getTimestamp()));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        // Informations CPU
        System.out.println("┌─ PROCESSEUR (CPU) ─────────────────────────────────────────────┐");
        System.out.printf("│ Modèle        : %-47s│%n", 
            truncate(stats.getCpuModel(), 47));
        System.out.printf("│ Cœurs         : %-47d│%n", stats.getCpuCores());
        System.out.printf("│ Utilisation   : %-10s %s %n", 
            formatPercent(stats.getCpuUsagePercent()),
            createProgressBar(stats.getCpuUsagePercent(), 30));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        // Informations RAM
        System.out.println("┌─ MÉMOIRE RAM ──────────────────────────────────────────────────┐");
        System.out.printf("│ Total         : %-47s│%n", formatBytes(stats.getTotalMemory()));
        System.out.printf("│ Utilisée      : %-47s│%n", formatBytes(stats.getUsedMemory()));
        System.out.printf("│ Disponible    : %-47s│%n", formatBytes(stats.getFreeMemory()));
        System.out.printf("│ Utilisation   : %-10s %s %n", 
            formatPercent(stats.getMemoryUsagePercent()),
            createProgressBar(stats.getMemoryUsagePercent(), 30));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        // Informations Stockage
        System.out.println("┌─ STOCKAGE ─────────────────────────────────────────────────────┐");
        System.out.printf("│ Total         : %-47s│%n", formatBytes(stats.getTotalDiskSpace()));
        System.out.printf("│ Utilisé       : %-47s│%n", formatBytes(stats.getUsedDiskSpace()));
        System.out.printf("│ Disponible    : %-47s│%n", formatBytes(stats.getFreeDiskSpace()));
        System.out.printf("│ Utilisation   : %-10s %s %n", 
            formatPercent(stats.getDiskUsagePercent()),
            createProgressBar(stats.getDiskUsagePercent(), 30));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        if (isComplete) {
            displayNetworkSection((CompleteStats) stats);
        }
    }

    public static void displayNetworkStats(NetworkStats stats) {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                STATISTIQUES RÉSEAU EN TEMPS RÉEL               ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        System.out.println("┌─ RÉSEAU GLOBAL ────────────────────────────────────────────────┐");
        System.out.printf("│ Hostname      : %-47s│%n", safe(stats.getHostname()));
        System.out.printf("│ IP Locale     : %-47s│%n", safe(stats.getLocalIpAddress()));
        System.out.printf("│ Timestamp     : %-47s│%n", formatTimestamp(stats.getTimestamp()));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        System.out.println("┌─ TRAFIC ───────────────────────────────────────────────────────┐");
        System.out.printf("│ Reçu total    : %-47s│%n", formatBytes(stats.getTotalBytesReceived()));
        System.out.printf("│ Envoyé total  : %-47s│%n", formatBytes(stats.getTotalBytesSent()));
        System.out.printf("│ Paquets reçus : %-47d│%n", stats.getTotalPacketsReceived());
        System.out.printf("│ Paquets env.  : %-47d│%n", stats.getTotalPacketsSent());
        System.out.printf("│ Débit entrant : %-47s│%n", formatRate(stats.getIncomingRate()));
        System.out.printf("│ Débit sortant : %-47s│%n", formatRate(stats.getOutgoingRate()));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");

        List<NetworkInterfaceInfo> interfaces = stats.getInterfaces();
        if (interfaces == null || interfaces.isEmpty()) {
            System.out.println("Interfaces: Aucune donnée disponible.\n");
            return;
        }

        System.out.println("┌─ INTERFACES ───────────────────────────────────────────────────┐");
        for (NetworkInterfaceInfo iface : interfaces) {
            String name = iface.getName();
            String rx = formatBytes(iface.getBytesReceived());
            String tx = formatBytes(iface.getBytesSent());
            System.out.printf("│ %-12s RX: %-14s TX: %-15s│%n", safe(name), rx, tx);
        }
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");
    }

    public static void displayInterfaces(String[] interfaces) {
        System.out.println("\n┌─ INTERFACES DISPONIBLES ────────────────────────────────────────┐");
        if (interfaces == null || interfaces.length == 0) {
            System.out.println("│ (Aucune interface)                                              │");
            System.out.println("└────────────────────────────────────────────────────────────────┘\n");
            return;
        }

        for (String iface : interfaces) {
            System.out.printf("│ • %-59s│%n", safe(iface));
        }
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");
    }

    public static void displayProcesses(ProcessInfo[] processes, String title) {
        String header = title == null || title.trim().isEmpty() ? "PROCESSUS" : "PROCESSUS - " + title.trim();

        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.printf("║ %-62s║%n", truncate(header, 62));
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        if (processes == null || processes.length == 0) {
            System.out.println("(Aucun processus)");
            return;
        }

        System.out.printf("%6s  %6s  %6s  %10s  %-10s  %-10s  %-18s  %s%n",
                "PID", "CPU%", "RAM%", "RAM", "USER", "ETAT", "NOM", "CMD");
        System.out.println("------  ------  ------  ----------  ----------  ----------  ------------------  ------------------------------");

        for (ProcessInfo p : processes) {
            if (p == null) continue;

            String name = truncate(safeBlank(p.getName()), 18);
            String user = truncate(safeBlank(p.getUser()), 10);
            String status = truncate(safeBlank(p.getStatus()), 10);
            String cmd = truncate(safeBlank(p.getCommand()), 60);
            String mem = formatBytes(Math.max(0L, p.getMemoryKB()) * 1024L);

            System.out.printf("%6d  %6.1f  %6.1f  %10s  %-10s  %-10s  %-18s  %s%n",
                    p.getPid(),
                    p.getCpuPercent(),
                    p.getMemoryPercent(),
                    mem,
                    user,
                    status,
                    name,
                    cmd
            );
        }
    }

    public static void displayKillResult(KillResult result) {
        if (result == null) {
            System.out.println("✗ Résultat: --");
            return;
        }
        if (result.isKilled()) {
            System.out.println("✓ " + safe(result.getMessage()));
        } else {
            System.out.println("✗ " + safe(result.getMessage()));
        }
    }

    private static void displayNetworkSection(CompleteStats stats) {
        System.out.println("┌─ RÉSEAU ────────────────────────────────────────────────────────┐");
        System.out.printf("│ IP Locale     : %-47s│%n", safe(stats.getLocalIpAddress()));
        System.out.printf("│ Reçu total    : %-47s│%n", formatBytes(stats.getTotalBytesReceived()));
        System.out.printf("│ Envoyé total  : %-47s│%n", formatBytes(stats.getTotalBytesSent()));
        System.out.printf("│ Paquets reçus : %-47d│%n", stats.getTotalPacketsReceived());
        System.out.printf("│ Paquets env.  : %-47d│%n", stats.getTotalPacketsSent());
        System.out.printf("│ Débit entrant : %-47s│%n", formatRate(stats.getIncomingRate()));
        System.out.printf("│ Débit sortant : %-47s│%n", formatRate(stats.getOutgoingRate()));
        System.out.println("└────────────────────────────────────────────────────────────────┘\n");
    }

    private static String safe(String value) {
        return value == null ? "--" : value;
    }

    private static String safeBlank(String value) {
        return value == null || value.isBlank() ? "--" : value;
    }

    /**
     * Tronque une chaîne à une longueur maximale
     */
    private static String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}
