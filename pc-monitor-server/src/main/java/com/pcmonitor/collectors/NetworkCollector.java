package com.pcmonitor.collectors;

import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.network.NetworkInterfaceInfo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * Collecteur de statistiques réseau Linux
 * Lecture du fichier /proc/net/dev pour les statistiques réseau temps réel
 */
public class NetworkCollector {
    
    private static final String NETWORK_STATS_FILE = "/proc/net/dev";
    private NetworkStats previousStats;
    private long previousTimestamp;
    
    public NetworkCollector() {
        this.previousStats = null;
        this.previousTimestamp = System.currentTimeMillis();
    }
    
    /**
     * Collecte les statistiques réseau actuelles
     */
    public NetworkStats collectNetworkStats() {
        try {
            NetworkStats currentStats = new NetworkStats();
            currentStats.setTimestamp(System.currentTimeMillis());
            
            // Lecture du fichier /proc/net/dev
            List<NetworkInterfaceInfo> interfaces = parseNetworkInterfaces();
            currentStats.setInterfaces(interfaces);
            
            // Calcul des totaux
            long totalBytesReceived = 0;
            long totalBytesSent = 0;
            long totalPacketsReceived = 0;
            long totalPacketsSent = 0;
            
            for (NetworkInterfaceInfo ni : interfaces) {
                totalBytesReceived += ni.getBytesReceived();
                totalBytesSent += ni.getBytesSent();
                totalPacketsReceived += ni.getPacketsReceived();
                totalPacketsSent += ni.getPacketsSent();
            }
            
            currentStats.setTotalBytesReceived(totalBytesReceived);
            currentStats.setTotalBytesSent(totalBytesSent);
            currentStats.setTotalPacketsReceived(totalPacketsReceived);
            currentStats.setTotalPacketsSent(totalPacketsSent);
            
            // Calcul des débits si on a des stats précédentes
            if (previousStats != null) {
                long timeDelta = currentStats.getTimestamp() - previousTimestamp;
                if (timeDelta > 0) {
                    double seconds = timeDelta / 1000.0;
                    
                    long bytesDelta = totalBytesReceived - previousStats.getTotalBytesReceived();
                    currentStats.setIncomingRate(bytesDelta / seconds);
                    
                    bytesDelta = totalBytesSent - previousStats.getTotalBytesSent();
                    currentStats.setOutgoingRate(bytesDelta / seconds);
                }
            }
            
            // Collecte de l'IP locale
            try {
                InetAddress localHost = InetAddress.getLocalHost();
                currentStats.setLocalIpAddress(localHost.getHostAddress());
                currentStats.setHostname(localHost.getHostName());
            } catch (Exception e) {
                currentStats.setLocalIpAddress("N/A");
                currentStats.setHostname("N/A");
            }
            
            // Sauvegarde pour le prochain calcul
            previousStats = currentStats;
            previousTimestamp = currentStats.getTimestamp();
            
            return currentStats;
            
        } catch (IOException e) {
            System.err.println("Erreur lors de la collecte réseau: " + e.getMessage());
            return new NetworkStats(); // Retourner des stats vides en cas d'erreur
        }
    }
    
    /**
     * Parse le fichier /proc/net/dev pour extraire les interfaces réseau
     */
    private List<NetworkInterfaceInfo> parseNetworkInterfaces() throws IOException {
        List<NetworkInterfaceInfo> interfaces = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(NETWORK_STATS_FILE))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // Ignorer les deux premières lignes (en-têtes)
                if (lineNumber <= 2) {
                    continue;
                }
                
                // Parser la ligne
                NetworkInterfaceInfo ni = parseInterfaceLine(line);
                if (ni != null) {
                    interfaces.add(ni);
                }
            }
        }
        
        return interfaces;
    }
    
    /**
     * Parse une ligne du fichier /proc/net/dev
     * Format: "eth0: 123456 1000 0 0 0 0 0 0 654321 800 0 0 0 0 0 0"
     */
    private NetworkInterfaceInfo parseInterfaceLine(String line) {
        try {
            // Séparer nom et statistiques
            String[] parts = line.trim().split(":");
            if (parts.length != 2) {
                return null;
            }
            
            String interfaceName = parts[0].trim();
            String[] stats = parts[1].trim().split("\\s+");
            
            if (stats.length < 16) {
                return null;
            }
            
            // Créer l'objet NetworkInterfaceInfo
            NetworkInterfaceInfo ni = new NetworkInterfaceInfo();
            ni.setName(interfaceName);
            
            // Statistiques de réception (colonnes 0-7)
            ni.setBytesReceived(Long.parseLong(stats[0]));
            ni.setPacketsReceived(Long.parseLong(stats[1]));
            ni.setErrorsReceived(Long.parseLong(stats[2]));
            ni.setDropsReceived(Long.parseLong(stats[3]));
            
            // Statistiques de transmission (colonnes 8-15)
            ni.setBytesSent(Long.parseLong(stats[8]));
            ni.setPacketsSent(Long.parseLong(stats[9]));
            ni.setErrorsSent(Long.parseLong(stats[10]));
            ni.setDropsSent(Long.parseLong(stats[11]));
            
            return ni;
            
        } catch (Exception e) {
            // Ignorer les lignes invalides
            return null;
        }
    }
    
    /**
     * Récupère la liste des interfaces réseau disponibles
     */
    public List<String> getAvailableInterfaces() {
        List<String> interfaceNames = new ArrayList<>();
        
        try {
            List<NetworkInterfaceInfo> interfaces = parseNetworkInterfaces();
            for (NetworkInterfaceInfo ni : interfaces) {
                interfaceNames.add(ni.getName());
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des interfaces: " + e.getMessage());
        }
        
        return interfaceNames;
    }
}