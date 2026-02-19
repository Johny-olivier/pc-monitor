package com.pcmonitor.ui.models;

import java.util.Objects;

/**
 * Endpoint d'un serveur PC Monitor.
 */
public class ServerEndpoint {

    private final String host;
    private final int port;
    private final String machineName;

    public ServerEndpoint(String host, int port) {
        this(host, port, null);
    }

    public ServerEndpoint(String host, int port, String machineName) {
        this.host = host == null ? "" : host.trim();
        this.port = port;
        this.machineName = machineName == null ? "" : machineName.trim();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getMachineName() {
        return machineName;
    }

    public String getDisplayName() {
        return machineName.isEmpty() ? host : machineName;
    }

    public boolean isValid() {
        return !host.isEmpty() && port > 0 && port <= 65535;
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServerEndpoint)) return false;
        ServerEndpoint that = (ServerEndpoint) o;
        return port == that.port && host.equalsIgnoreCase(that.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(host.toLowerCase(), port);
    }
}
