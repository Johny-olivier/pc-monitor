# PC Monitor

## Description
PC Monitor est une application de surveillance de l'état du PC à distance. Elle permet de suivre en temps réel l'utilisation des ressources système telles que le CPU, la RAM, les disques et le réseau.

## Structure du projet
Le projet est divisé en deux parties :
- **pc-monitor-server** : Le serveur qui collecte les données du système.
- **pc-monitor-client** : Le client qui affiche les données collectées (interface graphique Swing et interface ligne de commande).

## Fonctionnalités
- Surveillance du CPU, de la RAM et de l'utilisation du disque.
- Statistiques réseau en temps réel.
- Liste des processus et possibilité d'arrêter un processus à distance.
- Découverte automatique des serveurs sur le réseau local.

## Technologies utilisées
- **Java** (JDK 17+)
- **Maven** pour la gestion des dépendances et la compilation.
- **Swing** pour l'interface graphique du client.
