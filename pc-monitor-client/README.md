# 📱 PC Monitor Client - CLI & Interface Graphique

Client de monitoring avec deux interfaces disponibles:
- **CLI**: Interface en ligne de commande interactive
- **UI**: Interface graphique moderne (Swing)

## 📋 Prérequis

- Java 11 ou supérieur
- Maven 3.6 ou supérieur
- Serveur PC Monitor démarré et accessible

## 🚀 Installation et Lancement

### Version Interface Graphique (UI) - Recommandée

```bash
cd pc-monitor-client
./run-client-ui.sh
```

Au démarrage, l'UI affiche une fenêtre de **sélection/scanner de serveurs** (choix IP/port depuis l'interface).

### Version CLI (Ligne de commande)

```bash
cd pc-monitor-client
./run-client-cli.sh [HOST] [PORT]
```

**Exemples:**
```bash
./run-client-cli.sh                    # Se connecte à localhost:8888
./run-client-cli.sh 192.168.1.100      # Se connecte à 192.168.1.100:8888
./run-client-cli.sh 192.168.1.100 9000 # Se connecte à 192.168.1.100:9000
```

### Méthode 2: Manuelle avec Maven

1. **Compiler le projet:**
```bash
mvn clean package
```

2. **Lancer le client UI:**
```bash
java -cp target/pc-monitor-client-1.0.0-jar-with-dependencies.jar com.pcmonitor.UIApplication
```

3. **Lancer le client CLI:**
```bash
java -jar target/pc-monitor-client-1.0.0-jar-with-dependencies.jar [HOST] [PORT]
```

**Exemples:**
```bash
# UI (sélection du serveur au démarrage)
java -cp target/pc-monitor-client-1.0.0-jar-with-dependencies.jar com.pcmonitor.UIApplication

# CLI
java -jar target/pc-monitor-client-1.0.0-jar-with-dependencies.jar
java -jar target/pc-monitor-client-1.0.0-jar-with-dependencies.jar 192.168.1.100 9000
```

## 🎨 Interface Graphique (UI)

### Fonctionnalités

- ✅ Interface moderne avec thème sombre
- ✅ Tableau de bord avec cartes de métriques
- ✅ Graphiques en temps réel (CPU, RAM)
- ✅ Page détails système
- ✅ Page processus (top CPU/RAM + arrêt)
- ✅ Rafraîchissement automatique (2 secondes)
- ✅ Navigation avec sidebar

### Captures d'écran

**Dashboard:**
- 4 cartes métriques (CPU, RAM, Disque, Réseau)
- Graphiques d'utilisation CPU et RAM en temps réel
- Barres de progression visuelles

**Page Système:**
- Informations matérielles (OS, Hostname, Processeur)
- Utilisation des ressources avec détails
- Barres de progression colorées

### Technologies UI

- **Swing**: Framework d'interface graphique Java
- **JFreeChart**: Bibliothèque de graphiques
- **Thème sombre personnalisé**: Design moderne inspiré des interfaces web

## 💻 Interface CLI

### Commandes Disponibles

| Commande | Description | Exemple |
|----------|-------------|---------|
| `stats`, `get` ou `all` | Afficher les statistiques complètes (système + réseau) | `stats` |
| `system` | Afficher uniquement les statistiques système | `system` |
| `network` | Afficher uniquement les statistiques réseau | `network` |
| `interfaces` | Lister les interfaces réseau disponibles | `interfaces` |
| `process ...` | Commandes processus (liste/top/kill) | `process cpu 10` |
| `auto [mode] [secondes]` | Rafraîchissement auto (modes: `stats`, `system`, `network`) | `auto network 3` |
| `stop` | Arrêter le rafraîchissement auto | `stop` |
| `ping` | Tester la connexion au serveur | `ping` |
| `serverhelp` | Afficher l'aide renvoyée par le serveur | `serverhelp` |
| `raw <cmd>` | Envoyer une commande brute au serveur | `raw GET_INTERFACES` |
| `clear` ou `cls` | Effacer l'écran | `clear` |
| `help` ou `?` | Afficher l'aide | `help` |
| `exit` ou `quit` | Quitter l'application | `exit` |

### Exemples d'utilisation

```bash
# Démarrer le client
./run-client-cli.sh

# Dans le CLI
pc-monitor> stats              # Affiche les stats une fois
pc-monitor> network            # Stats réseau uniquement
pc-monitor> interfaces         # Liste des interfaces
pc-monitor> process cpu 10     # Top 10 CPU
pc-monitor> process ram 10     # Top 10 RAM
pc-monitor> process kill 1234  # Arrêter PID 1234
pc-monitor> auto 3             # Rafraîchit toutes les 3 secondes (stats)
pc-monitor> auto network 2     # Rafraîchit toutes les 2 secondes (réseau)
pc-monitor> stop               # Arrête le rafraîchissement
pc-monitor> ping               # Teste la connexion
pc-monitor> exit               # Quitte
```

## 📊 Affichage des Statistiques

Le client affiche les informations de manière formatée avec:

### Informations Système
- Hostname
- Système d'exploitation et version
- Architecture
- Temps de fonctionnement (uptime)
- Nombre de processus
- Timestamp de la mesure

### Processeur (CPU)
- Modèle du processeur
- Nombre de cœurs
- Utilisation en pourcentage avec barre de progression

### Mémoire RAM
- Mémoire totale
- Mémoire utilisée
- Mémoire disponible
- Pourcentage d'utilisation avec barre de progression

### Stockage
- Espace total
- Espace utilisé
- Espace disponible
- Pourcentage d'utilisation avec barre de progression

### Réseau
- IP locale
- Total reçu / envoyé
- Débits entrant / sortant (bytes/sec)

### Exemple d'affichage

```
╔════════════════════════════════════════════════════════════════╗
║              STATISTIQUES SYSTÈME EN TEMPS RÉEL                ║
╚════════════════════════════════════════════════════════════════╝

┌─ INFORMATIONS SYSTÈME ─────────────────────────────────────────┐
│ Hostname      : PC-EXAMPLE                                     │
│ OS            : Windows 10 10.0                                │
│ Architecture  : amd64                                          │
│ Uptime        : 1 jour, 00:00:00                              │
│ Processus     : 245                                            │
│ Timestamp     : 02/02/2026 14:30:00                           │
└────────────────────────────────────────────────────────────────┘

┌─ PROCESSEUR (CPU) ─────────────────────────────────────────────┐
│ Modèle        : Intel Core i7-9700K                           │
│ Cœurs         : 8                                              │
│ Utilisation   : 25.50%     [███████░░░░░░░░░░░░░░░░░░░░░░░░░] │
└────────────────────────────────────────────────────────────────┘

┌─ MÉMOIRE RAM ──────────────────────────────────────────────────┐
│ Total         : 16.00 GB                                       │
│ Utilisée      : 8.00 GB                                        │
│ Disponible    : 8.00 GB                                        │
│ Utilisation   : 50.00%     [███████████████░░░░░░░░░░░░░░░░░] │
└────────────────────────────────────────────────────────────────┘

┌─ STOCKAGE ─────────────────────────────────────────────────────┐
│ Total         : 476.94 GB                                      │
│ Utilisé       : 238.47 GB                                      │
│ Disponible    : 238.47 GB                                      │
│ Utilisation   : 50.00%     [███████████████░░░░░░░░░░░░░░░░░] │
└────────────────────────────────────────────────────────────────┘
```

## 🏗️ Architecture

```
pc-monitor-client/
├── src/main/java/com/pcmonitor/
│   ├── ClientApplication.java          # Point d'entrée CLI
│   ├── UIApplication.java              # Point d'entrée UI
│   ├── models/
│   │   ├── SystemStats.java            # Stats système
│   │   ├── CompleteStats.java          # Stats complètes (système + réseau)
│   │   └── network/
│   │       ├── NetworkStats.java       # Stats réseau
│   │       └── NetworkInterfaceInfo.java
│   ├── client/
│   │   └── MonitoringClient.java       # Client socket
│   ├── cli/
│   │   └── CommandLineInterface.java   # Interface CLI
│   ├── ui/                             # Interface Swing
│   └── utils/
│       └── FormatUtils.java            # Utilitaires de formatage
├── pom.xml                              # Configuration Maven
├── run-client-cli.sh                    # Script CLI
└── run-client-ui.sh                     # Script UI
```

## 🔧 Technologies Utilisées

- **Java 11**: Langage de programmation
- **Maven**: Gestion des dépendances et build
- **Gson 2.10.1**: Désérialisation JSON
- **Java Sockets**: Communication réseau
- **BufferedReader**: Lecture de la console

## 🎨 Fonctionnalités

### ✅ Implémentées

- ✓ Connexion au serveur via socket TCP
- ✓ Affichage formaté des statistiques (système + réseau)
- ✓ Rafraîchissement automatique configurable
- ✓ Interface CLI interactive
- ✓ Barres de progression visuelles
- ✓ Formatage intelligent des tailles (B, KB, MB, GB)
- ✓ Test de connexion (ping)
- ✓ Gestion d'erreurs robuste

### 🚧 Possibles améliorations futures

- Historique des mesures
- Export des données en CSV
- Graphiques ASCII
- Comparaison de plusieurs serveurs
- Alertes sur seuils

## 🐛 Dépannage

### Impossible de se connecter au serveur

**Vérifications:**
```bash
# 1. Le serveur est-il démarré?
# Vérifier dans un autre terminal

# 2. Le port est-il correct?
netstat -ano | grep 8888

# 3. Firewall bloque-t-il la connexion?
# Autoriser Java dans le pare-feu

# 4. L'adresse IP est-elle correcte?
ping 192.168.1.100
```

### Affichage corrompu

**Solution:**
```bash
# Effacer l'écran
pc-monitor> clear

# Ou redémarrer le client
```

### Maven n'est pas trouvé

**Installation:**
```bash
# Linux
sudo apt install maven

# macOS
brew install maven

# Windows
# Télécharger depuis https://maven.apache.org
```

## 📝 Exemples de scénarios

### Monitoring simple

```bash
# Démarrer le client
./run-client-cli.sh

# Afficher les stats
pc-monitor> stats
```

### Monitoring en temps réel

```bash
# Démarrer le client
./run-client-cli.sh

# Activer le rafraîchissement auto toutes les 2 secondes
pc-monitor> auto 2

# Laisser tourner...
# Pour arrêter: pc-monitor> stop
```

### Monitoring d'un serveur distant

```bash
# Se connecter à un PC distant
./run-client-cli.sh 192.168.1.50 8888

# Tester la connexion
pc-monitor> ping

# Afficher les stats
pc-monitor> stats
```

## 🔐 Sécurité

⚠️ **Attention**: Pas d'authentification dans cette version
- Toute connexion au serveur est acceptée
- Utiliser uniquement sur un réseau de confiance
- Ne pas exposer sur Internet sans sécurisation

## 👥 Auteurs

Projet développé dans le cadre du cours de Programmation Système et Réseau.

## 📄 Licence

Ce projet est à usage éducatif.

## 🆘 Support

En cas de problème:
1. Vérifier que le serveur est démarré
2. Vérifier la connectivité réseau
3. Consulter les logs d'erreur
4. Vérifier la version de Java (min. 11)
