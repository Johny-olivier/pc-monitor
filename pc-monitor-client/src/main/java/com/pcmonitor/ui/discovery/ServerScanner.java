package com.pcmonitor.ui.discovery;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.pcmonitor.ui.models.ServerEndpoint;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Scan reseau "best effort" pour trouver les serveurs PC Monitor disponibles.
 * Base sur la commande socket existante: PING -> PONG.
 */
public final class ServerScanner {

    private static final int CONNECT_TIMEOUT_FLOOR_MS = 250;
    private static final int PING_READ_TIMEOUT_FLOOR_MS = 350;
    private static final int HOSTNAME_READ_TIMEOUT_FLOOR_MS = 900;

    private ServerScanner() {
    }

    public static List<ServerEndpoint> scanLocalNetwork(int port, int timeoutMs, int maxHosts) {
        Set<String> hosts = buildCandidateHosts(maxHosts);
        return scanHosts(hosts, port, timeoutMs);
    }

    public static ServerEndpoint probeServer(String host, int port, int timeoutMs) {
        if (host == null || host.trim().isEmpty()) return null;
        if (port <= 0 || port > 65535) return null;

        String normalizedHost = host.trim();

        try (Socket socket = new Socket()) {
            int connectTimeout = Math.max(timeoutMs, CONNECT_TIMEOUT_FLOOR_MS);
            socket.connect(new InetSocketAddress(normalizedHost, port), connectTimeout);
            socket.setSoTimeout(Math.max(timeoutMs, PING_READ_TIMEOUT_FLOOR_MS));

            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                    true
            );
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
            );

            out.println("PING");
            String pingResponse = readResponse(in);
            boolean pong = false;
            for (String line : pingResponse.split("\\R")) {
                if ("PONG".equals(line.trim())) {
                    pong = true;
                    break;
                }
            }
            if (!pong) return null;

            String machineName = "";
            try {
                socket.setSoTimeout(Math.max(timeoutMs * 3, HOSTNAME_READ_TIMEOUT_FLOOR_MS));
                out.println("GET_SYSTEM");
                String systemResponse = readResponse(in);
                machineName = parseHostname(systemResponse, normalizedHost);
            } catch (Exception ignored) {
                // rien
            }

            if (machineName.isEmpty()) {
                machineName = sanitizeMachineName(tryResolveHostName(normalizedHost), normalizedHost);
            }

            return new ServerEndpoint(normalizedHost, port, machineName);
        } catch (Exception e) {
            return null;
        }
    }

    private static Set<String> buildCandidateHosts(int maxHosts) {
        LinkedHashSet<String> hosts = new LinkedHashSet<>();
        hosts.add("127.0.0.1");
        hosts.add("localhost");

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) return hosts;

            while (interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (!nif.isUp() || nif.isLoopback()) continue;

                Enumeration<InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (!(addr instanceof Inet4Address)) continue;

                    byte[] bytes = addr.getAddress();
                    int first = bytes[0] & 0xFF;
                    int second = bytes[1] & 0xFF;
                    int third = bytes[2] & 0xFF;
                    String prefix = first + "." + second + "." + third + ".";

                    for (int i = 1; i <= 254; i++) {
                        hosts.add(prefix + i);
                        if (hosts.size() >= maxHosts) {
                            return hosts;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // en cas d'echec, on garde localhost/127.0.0.1 uniquement.
        }

        return hosts;
    }

    private static List<ServerEndpoint> scanHosts(Set<String> hosts, int port, int timeoutMs) {
        if (hosts == null || hosts.isEmpty()) return List.of();
        int threads = Math.min(64, Math.max(4, hosts.size() / 8));

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CompletionService<ServerEndpoint> completion = new ExecutorCompletionService<>(executor);

        List<Future<ServerEndpoint>> futures = new ArrayList<>();
        for (String host : hosts) {
            futures.add(completion.submit(new PingTask(host, port, timeoutMs)));
        }

        List<ServerEndpoint> found = new ArrayList<>();
        try {
            for (int i = 0; i < futures.size(); i++) {
                Future<ServerEndpoint> future = completion.take();
                try {
                    ServerEndpoint endpoint = future.get();
                    if (endpoint != null && endpoint.isValid()) {
                        found.add(endpoint);
                    }
                } catch (ExecutionException ignored) {
                    // Ignore host errors and continue scan.
                }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdownNow();
            try {
                executor.awaitTermination(300, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        Collections.sort(found, Comparator.comparing(ServerScanner::sortKey, String.CASE_INSENSITIVE_ORDER));
        return found;
    }

    private static String sortKey(ServerEndpoint endpoint) {
        if (endpoint == null) return "";
        return endpoint.getDisplayName() + "|" + endpoint.getHost() + "|" + endpoint.getPort();
    }

    private static class PingTask implements Callable<ServerEndpoint> {

        private final String host;
        private final int port;
        private final int timeoutMs;

        PingTask(String host, int port, int timeoutMs) {
            this.host = host;
            this.port = port;
            this.timeoutMs = timeoutMs;
        }

        @Override
        public ServerEndpoint call() {
            return probeServer(host, port, timeoutMs);
        }
    }

    public static boolean isPcMonitorServer(String host, int port, int timeoutMs) {
        return probeServer(host, port, timeoutMs) != null;
    }

    private static String readResponse(BufferedReader in) throws Exception {
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            if ("END_OF_RESPONSE".equals(line)) {
                break;
            }
            response.append(line).append('\n');
        }
        return response.toString().trim();
    }

    private static String parseHostname(String jsonPayload, String fallbackHost) {
        if (jsonPayload != null && !jsonPayload.isBlank() && !jsonPayload.startsWith("ERROR:")) {
            try {
                JsonObject root = JsonParser.parseString(jsonPayload).getAsJsonObject();
                if (root.has("hostname") && !root.get("hostname").isJsonNull()) {
                    String hostname = root.get("hostname").getAsString();
                    String clean = sanitizeMachineName(hostname, fallbackHost);
                    if (!clean.isEmpty()) return clean;
                }
            } catch (Exception ignored) {
                // Fallback below.
            }
        }

        return sanitizeMachineName(tryResolveHostName(fallbackHost), fallbackHost);
    }

    private static String tryResolveHostName(String host) {
        try {
            return InetAddress.getByName(host).getHostName();
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String sanitizeMachineName(String machineName, String host) {
        String value = machineName == null ? "" : machineName.trim();
        if (value.isEmpty()) return "";

        if (host != null && value.equalsIgnoreCase(host.trim())) {
            return "";
        }
        if ("localhost".equalsIgnoreCase(value) || "127.0.0.1".equals(value)) {
            return "";
        }
        return value;
    }
}
