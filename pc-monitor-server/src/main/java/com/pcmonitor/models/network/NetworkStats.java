package com.pcmonitor.models.network;

import java.util.List;

/**
 * Modèle de données pour les statistiques réseau globales
 * Contient les métriques réseau agrégées et détaillées
 */
public class NetworkStats {
    
    private long timestamp;
    private String localIpAddress;
    private String hostname;
    
    // Statistiques totales
    private long totalBytesReceived;
    private long totalBytesSent;
    private long totalPacketsReceived;
    private long totalPacketsSent;
    
    // Débits (bytes/sec)
    private double incomingRate;
    private double outgoingRate;
    
    // Interfaces réseau
    private List<NetworkInterfaceInfo> interfaces;
    
    public NetworkStats() {
        this.timestamp = System.currentTimeMillis();
        this.incomingRate = 0.0;
        this.outgoingRate = 0.0;
    }
    
    // Getters et Setters
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getLocalIpAddress() {
        return localIpAddress;
    }
    
    public void setLocalIpAddress(String localIpAddress) {
        this.localIpAddress = localIpAddress;
    }
    
    public String getHostname() {
        return hostname;
    }
    
    public void setHostname(String hostname) {
        this.hostname = hostname;
    }
    
    public long getTotalBytesReceived() {
        return totalBytesReceived;
    }
    
    public void setTotalBytesReceived(long totalBytesReceived) {
        this.totalBytesReceived = totalBytesReceived;
    }
    
    public long getTotalBytesSent() {
        return totalBytesSent;
    }
    
    public void setTotalBytesSent(long totalBytesSent) {
        this.totalBytesSent = totalBytesSent;
    }
    
    public long getTotalPacketsReceived() {
        return totalPacketsReceived;
    }
    
    public void setTotalPacketsReceived(long totalPacketsReceived) {
        this.totalPacketsReceived = totalPacketsReceived;
    }
    
    public long getTotalPacketsSent() {
        return totalPacketsSent;
    }
    
    public void setTotalPacketsSent(long totalPacketsSent) {
        this.totalPacketsSent = totalPacketsSent;
    }
    
    public double getIncomingRate() {
        return incomingRate;
    }
    
    public void setIncomingRate(double incomingRate) {
        this.incomingRate = incomingRate;
    }
    
    public double getOutgoingRate() {
        return outgoingRate;
    }
    
    public void setOutgoingRate(double outgoingRate) {
        this.outgoingRate = outgoingRate;
    }
    
    public List<NetworkInterfaceInfo> getInterfaces() {
        return interfaces;
    }
    
    public void setInterfaces(List<NetworkInterfaceInfo> interfaces) {
        this.interfaces = interfaces;
    }
    
    @Override
    public String toString() {
        return "NetworkStats{" +
                "timestamp=" + timestamp +
                ", localIpAddress='" + localIpAddress + '\'' +
                ", hostname='" + hostname + '\'' +
                ", totalBytesReceived=" + totalBytesReceived +
                ", totalBytesSent=" + totalBytesSent +
                ", incomingRate=" + incomingRate +
                ", outgoingRate=" + outgoingRate +
                ", interfaces=" + (interfaces != null ? interfaces.size() : 0) +
                '}';
    }
}