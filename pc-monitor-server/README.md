# 🔄 Serveur Unifié PC Monitor - Système + Réseau + Processus

## ✨ Qu'est-ce qui a changé ?

Le serveur combine maintenant **TROIS** parties en une seule application :

1. **Partie Système** (votre travail) : CPU, RAM, Stockage via OSHI
2. **Partie Réseau** (collaborateur) : Interfaces, Débits via /proc/net/dev
3. **Partie Processus** : Liste, tops (CPU/RAM) et arrêt (KILL)

## 📡 Commandes Supportées

Le serveur unifié supporte **toutes** les commandes des versions système, réseau et processus :

| Commande | Source | Description | Format Réponse |
|----------|--------|-------------|----------------|
| `GET_STATS` | Originale | **TOUTES** les stats (système + réseau) | JSON complet |
| `GET_SYSTEM` | Nouveau | Seulement stats système | JSON système |
| `GET_NETWORK` | Collaborateur | Seulement stats réseau | JSON réseau |
| `GET_INTERFACES` | Collaborateur | Liste interfaces réseau | JSON array |
| `GET_PROCESSES [limit]` | Processus | Liste des processus | JSON array |
| `TOP_GREEDY [limit]` | Processus | Top gourmands (CPU+RAM) | JSON array |
| `TOP_CPU [limit]` | Processus | Top CPU | JSON array |
| `TOP_MEMORY [limit]` | Processus | Top RAM | JSON array |
| `KILL <pid>` | Processus | Arrêter un processus | JSON object |
| `PING` | Les deux | Test connexion | "PONG" |
| `HELP` | Les deux | Aide | Texte |
| `EXIT` | Les deux | Ferme connexion | "Goodbye!" |

**Aliases supportés** :
- `NETWORK` = `GET_NETWORK`
- `INTERFACES` = `GET_INTERFACES`
- `PROCESSES` = `GET_PROCESSES`
- `QUIT` = `EXIT`

## 🚀 Démarrage

```bash
cd pc-monitor-server
./run-server.sh
```

Vous devriez voir :
```
╔═══════════════════════════════════════════════════════╗
║  PC MONITOR SERVER - Système + Réseau + Processus    ║
╚═══════════════════════════════════════════════════════╝

✓ Serveur démarré sur le port: 8888
✓ En attente de connexions clients...
```

## 📊 Exemples de Réponses

### GET_STATS (Complet)

```json
{
  "timestamp": 1706889600000,
  "hostname": "PC-EXAMPLE",
  "osName": "Linux",
  "osVersion": "5.15.0",
  "cpuCores": 8,
  "cpuUsagePercent": 25.5,
  "totalMemory": 17179869184,
  "memoryUsagePercent": 50.0,
  "totalDiskSpace": 512110190592,
  "diskUsagePercent": 45.2,
  "localIpAddress": "192.168.1.100",
  "totalBytesReceived": 1234567890,
  "totalBytesSent": 987654321,
  "incomingRate": 1024.50,
  "outgoingRate": 512.25
}
```

### GET_SYSTEM (Système seulement)

```json
{
  "timestamp": 1706889600000,
  "hostname": "PC-EXAMPLE",
  "osName": "Linux",
  "cpuCores": 8,
  "cpuUsagePercent": 25.5,
  "totalMemory": 17179869184,
  "memoryUsagePercent": 50.0
  // ... autres champs système
}
```

### GET_NETWORK (Réseau seulement)

```json
{
  "timestamp": 1706889600000,
  "hostname": "PC-EXAMPLE",
  "localIpAddress": "192.168.1.100",
  "totalBytesReceived": 1234567890,
  "totalBytesSent": 987654321,
  "incomingRate": 1024.50,
  "outgoingRate": 512.25,
  "interfaces": [...]
}
```

### GET_INTERFACES

```json
["lo", "eth0", "wlan0"]
```

## 🏗️ Architecture Unifiée

```
MonitoringService
       │
       ├── SystemCollector (OSHI)
       │   ├── CPU
       │   ├── RAM
       │   └── Stockage
       │
       └── NetworkCollector (/proc/net/dev)
           ├── Interfaces
           ├── Débits
           └── Paquets

       └── ProcessCollector (OSHI)
           ├── Liste des processus
           ├── Tops (CPU/RAM/Gourmands)
           └── KILL (ProcessHandle)
```

## 📁 Structure des Fichiers

```
pc-monitor-server/
├── src/main/java/com/pcmonitor/
│   ├── ServerApplication.java         # Point d'entrée UNIFIÉ
│   ├── collectors/
│   │   ├── SystemCollector.java       # Partie système (OSHI)
│   │   └── NetworkCollector.java      # Partie réseau (NEW)
│   │   └── ProcessCollector.java      # Partie processus (NEW)
│   ├── models/
│   │   ├── SystemStats.java           # Modèle système
│   │   ├── CompleteStats.java         # Modèle UNIFIÉ (NEW)
│   │   └── network/
│   │       ├── NetworkStats.java      # Modèle réseau (NEW)
│   │       └── NetworkInterfaceInfo.java
│   │   └── process/
│   │       ├── ProcessInfo.java       # Modèle processus (NEW)
│   │       └── KillResult.java        # Résultat KILL (NEW)
│   ├── services/
│   │   └── MonitoringService.java     # Service UNIFIÉ
│   └── server/
│       └── MonitoringServer.java      # Serveur socket (mis à jour)
└── pom.xml                             # Maven (inchangé)
```

## 🔧 Améliorations Apportées

### 1. **Collecte Unifiée**
- Un seul appel `GET_STATS` retourne TOUT
- Possibilité de ne demander qu'une partie

### 2. **Format JSON Standard**
- Tout est en JSON (pas de format `|` mixte)
- Facile à parser côté client
- Compatible avec Gson

### 3. **Code Modulaire**
- `NetworkCollector` indépendant
- `SystemCollector` indépendant
- `MonitoringService` les coordonne

### 4. **Rétrocompatibilité**
- `GET_STATS` fonctionne toujours
- Nouvelles commandes additionnelles
- Pas de breaking changes

## 🧪 Test Rapide

```bash
# Terminal 1: Démarrer le serveur
./run-server.sh

# Terminal 2: Tester avec netcat
nc localhost 8888

# Dans netcat, taper:
GET_STATS     # Tout
GET_SYSTEM    # Système seulement
GET_NETWORK   # Réseau seulement
TOP_CPU 5     # Top CPU
TOP_MEMORY 5  # Top RAM
TOP_GREEDY 5  # Top gourmands
PING          # Test
EXIT          # Quitter
```

## ⚡ Prochaine Étape

Maintenant que le serveur est unifié, nous allons :
1. ✅ Mettre à jour le **client CLI** pour supporter toutes les commandes
2. ✅ Ajouter l'**interface graphique Swing** avec graphiques réseau
3. ✅ Rafraîchissement automatique temps réel

## 📝 Notes Techniques

### Calcul des Débits Réseau

Les débits (`incomingRate`, `outgoingRate`) sont calculés entre deux collectes :
```java
double seconds = (currentTime - previousTime) / 1000.0;
incomingRate = (currentBytes - previousBytes) / seconds;
```

**Important** : La première collecte aura un débit de 0.0 (normal).

### Compatibilité Linux

Le `NetworkCollector` lit `/proc/net/dev` qui est spécifique à Linux.
Sur Windows/Mac, les valeurs réseau seront à 0 ou "N/A".

Pour multi-plateforme complet, on pourrait ajouter OSHI pour le réseau aussi.

## 🎯 Résumé

- ✅ Un seul serveur pour système + réseau
- ✅ Toutes les commandes supportées
- ✅ Format JSON unifié
- ✅ Code modulaire et maintenable
- ✅ Prêt pour l'UI Swing !

---

**Le serveur unifié est prêt ! Passons au client maintenant ! 🚀**
