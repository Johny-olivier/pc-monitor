package com.pcmonitor;

import com.pcmonitor.server.MonitoringServer;
import com.pcmonitor.services.MonitoringService;

/**
 * Point d'entrée de l'application serveur UNIFIÉ
 * Combine système (OSHI) + réseau (/proc/net/dev)
 */
public class ServerApplication {
    
    public static void main(String[] args) {
        int port = 8888;
        
        // Permet de spécifier un port personnalisé
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Port invalide, utilisation du port par défaut: 8888");
            }
        }
        
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║  PC MONITOR SERVER - Système + Réseau (Unifié)       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();
        
        // Utilisation du service unifié
        MonitoringService unifiedService = new MonitoringService();
        MonitoringServer server = new MonitoringServer(port, unifiedService);
        
        // Gestion de l'arrêt propre du serveur
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\n→ Arrêt du serveur en cours...");
            server.stop();
        }));
        
        // Démarrage du serveur
        server.start();
    }
}