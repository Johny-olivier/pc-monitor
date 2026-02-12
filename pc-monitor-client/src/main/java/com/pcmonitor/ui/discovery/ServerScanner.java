package com.pcmonitor.ui.discovery;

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
 * Scan réseau "best effort" pour trouver les serveurs PC Monitor disponibles.
 * Basé sur la commande socket existante: PING -> PONG.
 */
public final class ServerScanner {

    private ServerScanner() {
    }

    public static List<ServerEndpoint> scanLocalNetwork(int port, int timeoutMs, int maxHosts) {
        Set<String> hosts = buildCandidateHosts(maxHosts);
        return scanHosts(hosts, port, timeoutMs);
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

                    byte[] b = addr.getAddress();
                    int a = b[0] & 0xFF;
                    int c = b[1] & 0xFF;
                    int d = b[2] & 0xFF;
                    String prefix = a + "." + c + "." + d + ".";

                    for (int i = 1; i <= 254; i++) {
                        hosts.add(prefix + i);
                        if (hosts.size() >= maxHosts) {
                            return hosts;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Best-effort: si échec, on garde localhost uniquement.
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
                Future<ServerEndpoint> f = completion.take();
                try {
                    ServerEndpoint ep = f.get();
                    if (ep != null && ep.isValid()) {
                        found.add(ep);
                    }
                } catch (ExecutionException ignored) {
                    // ignore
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

        Collections.sort(found, (a, b) -> a.toString().compareToIgnoreCase(b.toString()));
        return found;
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
            if (isPcMonitorServer(host, port, timeoutMs)) {
                return new ServerEndpoint(host, port);
            }
            return null;
        }
    }

    public static boolean isPcMonitorServer(String host, int port, int timeoutMs) {
        if (host == null || host.trim().isEmpty()) return false;
        if (port <= 0 || port > 65535) return false;

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.trim(), port), timeoutMs);
            socket.setSoTimeout(timeoutMs);

            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            out.println("PING");

            boolean pong = false;
            String line;
            while ((line = in.readLine()) != null) {
                if ("PONG".equals(line)) pong = true;
                if ("END_OF_RESPONSE".equals(line)) break;
            }
            return pong;
        } catch (Exception e) {
            return false;
        }
    }
}

