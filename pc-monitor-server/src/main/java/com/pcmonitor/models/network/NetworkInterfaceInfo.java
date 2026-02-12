package com.pcmonitor.models.network;

/**
 * Modèle de données pour une interface réseau individuelle
 * Représente les statistiques d'une interface réseau (eth0, wlan0, lo, etc.)
 */
public class NetworkInterfaceInfo {
    
    private String name;
    
    // Statistiques de réception
    private long bytesReceived;
    private long packetsReceived;
    private long errorsReceived;
    private long dropsReceived;
    
    // Statistiques de transmission
    private long bytesSent;
    private long packetsSent;
    private long errorsSent;
    private long dropsSent;
    
    public NetworkInterfaceInfo() {
    }
    
    public NetworkInterfaceInfo(String name) {
        this.name = name;
    }
    
    // Getters et Setters
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public long getBytesReceived() {
        return bytesReceived;
    }
    
    public void setBytesReceived(long bytesReceived) {
        this.bytesReceived = bytesReceived;
    }
    
    public long getPacketsReceived() {
        return packetsReceived;
    }
    
    public void setPacketsReceived(long packetsReceived) {
        this.packetsReceived = packetsReceived;
    }
    
    public long getErrorsReceived() {
        return errorsReceived;
    }
    
    public void setErrorsReceived(long errorsReceived) {
        this.errorsReceived = errorsReceived;
    }
    
    public long getDropsReceived() {
        return dropsReceived;
    }
    
    public void setDropsReceived(long dropsReceived) {
        this.dropsReceived = dropsReceived;
    }
    
    public long getBytesSent() {
        return bytesSent;
    }
    
    public void setBytesSent(long bytesSent) {
        this.bytesSent = bytesSent;
    }
    
    public long getPacketsSent() {
        return packetsSent;
    }
    
    public void setPacketsSent(long packetsSent) {
        this.packetsSent = packetsSent;
    }
    
    public long getErrorsSent() {
        return errorsSent;
    }
    
    public void setErrorsSent(long errorsSent) {
        this.errorsSent = errorsSent;
    }
    
    public long getDropsSent() {
        return dropsSent;
    }
    
    public void setDropsSent(long dropsSent) {
        this.dropsSent = dropsSent;
    }
    
    @Override
    public String toString() {
        return "NetworkInterfaceInfo{" +
                "name='" + name + '\'' +
                ", bytesReceived=" + bytesReceived +
                ", bytesSent=" + bytesSent +
                ", packetsReceived=" + packetsReceived +
                ", packetsSent=" + packetsSent +
                '}';
    }
}