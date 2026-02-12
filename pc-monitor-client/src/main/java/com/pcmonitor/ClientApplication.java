package com.pcmonitor;

import com.pcmonitor.cli.CommandLineInterface;
import com.pcmonitor.client.MonitoringClient;

/**
 * Point d'entrée de l'application client
 */
public class ClientApplication {
    
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8888;
        
        // Analyse des arguments de ligne de commande
        if (args.length >= 1) {
            host = args[0];
        }
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Port invalide, utilisation du port par défaut: 8888");
            }
        }
        
        // Création du client et de l'interface CLI
        MonitoringClient client = new MonitoringClient(host, port);
        CommandLineInterface cli = new CommandLineInterface(client);
        
        // Démarrage de l'interface
        cli.start();
    }
}