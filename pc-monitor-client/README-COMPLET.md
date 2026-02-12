# 🖥️ PC Monitor System - COMPLET avec Interface Graphique

Système de monitoring en temps réel avec **interface graphique Swing** et **CLI interactif**.

## 🎨 NOUVEAUTÉ: Interface Graphique

L'application dispose maintenant d'une **interface graphique moderne** avec:
- ✅ Thème sombre professionnel
- ✅ Dashboard avec 4 cartes métriques
- ✅ Graphiques temps réel (CPU, RAM)
- ✅ Page détails système
- ✅ Navigation intuitive avec sidebar
- ✅ Rafraîchissement automatique (2 secondes)

## 📁 Structure Complète

```
.
├── pc-monitor-server/          # Serveur de monitoring
│   ├── src/
│   │   └── main/java/com/pcmonitor/
│   │       ├── ServerApplication.java
│   │       ├── models/SystemStats.java
│   │       ├── collectors/SystemCollector.java (OSHI)
│   │       ├── services/MonitoringService.java
│   │       └── server/MonitoringServer.java
│   ├── pom.xml
│   ├── run-server.sh
│   └── README.md
│
├── pc-monitor-client/          # Client avec CLI + UI
│   ├── src/
│   │   └── main/java/com/pcmonitor/
│   │       ├── ClientApplication.java      # CLI
│   │       ├── UIApplication.java          # UI ✨ NOUVEAU
│   │       ├── models/SystemStats.java
│   │       ├── client/MonitoringClient.java
│   │       ├── cli/
│   │       │   └── CommandLineInterface.java
│   │       ├── ui/                         # ✨ NOUVEAU
│   │       │   ├── MainFrame.java
│   │       │   ├── DarkTheme.java
│   │       │   ├── components/
│   │       │   │   ├── SidebarPanel.java
│   │       │   │   └── MetricCard.java
│   │       │   └── panels/
│   │       │       ├── DashboardPanel.java
│   │       │       └── SystemPanel.java
│   │       └── utils/FormatUtils.java
│   ├── pom.xml (avec JFreeChart)
│   ├── run-client-cli.sh              # Lancer CLI
│   ├── run-client-ui.sh               # Lancer UI ✨ NOUVEAU
│   ├── README.md
│   └── GUIDE_UI.md                    # ✨ NOUVEAU
│
├── README.md                   # Ce fichier
├── ARCHITECTURE.md
├── INSTALLATION.md
└── VOTRE_PARTIE.md
```

## 🚀 Démarrage Ultra-Rapide

### 1. Lancer le Serveur

```bash
cd pc-monitor-server
./run-server.sh
```

### 2. Lancer le Client (CHOISIR)

#### Option A: Interface Graphique (Recommandé)

```bash
cd pc-monitor-client
./run-client-ui.sh
```

**Vous verrez:**
- Une fenêtre moderne 1400x850
- Dashboard avec graphiques en temps réel
- Navigation sidebar
- Rafraîchissement automatique

#### Option B: CLI

```bash
cd pc-monitor-client
./run-client-cli.sh
```

**Commandes CLI:**
```bash
pc-monitor> stats      # Afficher les stats
pc-monitor> auto 5     # Rafraîchir toutes les 5s
pc-monitor> exit       # Quitter
```

## 📸 Captures d'Écran

### Interface Graphique - Dashboard
![Dashboard](dashboard.png)
- 4 cartes métriques colorées (CPU, RAM, Disque, Réseau)
- Graphiques d'évolution en temps réel
- Design moderne avec thème sombre

### Interface Graphique - Système
![System](system.png)
- Informations détaillées du matériel
- Barres de progression pour chaque ressource
- Détails de configuration (RAM, Stockage)

## 🎯 Fonctionnalités Complètes

### Serveur
- [x] Collecte système multi-plateforme (OSHI)
- [x] Socket TCP multi-clients
- [x] Format JSON
- [x] Thread pool (10 clients)
- [x] Métriques: CPU, RAM, Stockage, Système

### Client CLI
- [x] Interface interactive
- [x] Commandes multiples
- [x] Rafraîchissement auto configurable
- [x] Affichage formaté avec barres ASCII
- [x] Gestion d'erreurs

### Client UI ✨ NOUVEAU
- [x] Interface graphique Swing
- [x] Thème sombre moderne
- [x] Dashboard avec 4 cartes métriques
- [x] Graphiques temps réel (JFreeChart)
- [x] Page Système détaillée
- [x] Navigation sidebar
- [x] Rafraîchissement auto (2s)
- [x] Barres de progression colorées
- [x] Gestion asynchrone (SwingWorker)

## 🛠️ Technologies

### Serveur
- Java 11+
- Maven
- OSHI 6.4.8 (collecte système)
- Gson 2.10.1 (JSON)
- Java ServerSocket

### Client
- Java 11+
- Maven
- Gson 2.10.1
- **JFreeChart 1.5.4** ✨ (graphiques)
- **Swing** ✨ (interface graphique)
- Java Socket

## 📖 Documentation

| Fichier | Description |
|---------|-------------|
| [README.md](README.md) | Vue d'ensemble (ce fichier) |
| [INSTALLATION.md](INSTALLATION.md) | Guide d'installation rapide |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Documentation technique |
| [VOTRE_PARTIE.md](VOTRE_PARTIE.md) | Guide pour la partie système |
| [pc-monitor-client/GUIDE_UI.md](pc-monitor-client/GUIDE_UI.md) | Guide détaillé de l'UI ✨ |

## 🌐 Monitoring Distant

### Sur le PC à surveiller
```bash
cd pc-monitor-server
./run-server.sh

# Trouver l'IP
ip addr show  # Linux
ipconfig      # Windows

# Ouvrir le port
sudo ufw allow 8888/tcp  # Linux
```

### Sur votre PC

**Avec l'UI:**
```bash
cd pc-monitor-client
./run-client-ui.sh
```
Puis choisir le serveur (IP/port) dans la fenêtre de sélection (scanner ou ajout manuel).

**Avec le CLI:**
```bash
cd pc-monitor-client
./run-client-cli.sh 192.168.1.100
```

## 🎨 Personnalisation de l'UI

### Changer les Couleurs

Dans `pc-monitor-client/src/main/java/com/pcmonitor/ui/DarkTheme.java`:

```java
// Couleurs des métriques
public static final Color CPU_COLOR = new Color(59, 130, 246);  // Bleu
public static final Color RAM_COLOR = new Color(34, 197, 94);   // Vert
public static final Color DISK_COLOR = new Color(249, 115, 22); // Orange
```

### Changer l'Intervalle de Rafraîchissement

Dans `pc-monitor-client/src/main/java/com/pcmonitor/ui/MainFrame.java`:

```java
startAutoRefresh(2000); // 2000ms = 2 secondes
```

### Ajouter une Métrique

1. Ajouter dans `SystemStats.java`
2. Collecter dans `SystemCollector.java`
3. Afficher dans `DashboardPanel.java` ou `SystemPanel.java`

## 🔧 Compilation

### Tout compiler en une fois

```bash
# Serveur
cd pc-monitor-server
mvn clean package

# Client (CLI + UI)
cd pc-monitor-client
mvn clean package
```

### Exécution directe

```bash
# Serveur
java -jar pc-monitor-server/target/pc-monitor-server-1.0.0-jar-with-dependencies.jar

# Client UI
java -cp pc-monitor-client/target/pc-monitor-client-1.0.0-jar-with-dependencies.jar com.pcmonitor.UIApplication

# Client CLI
java -jar pc-monitor-client/target/pc-monitor-client-1.0.0-jar-with-dependencies.jar
```

## 📊 Comparaison des Interfaces

| Critère | CLI | UI (Swing) |
|---------|-----|------------|
| **Installation** | Aucune dépendance graphique | Nécessite environnement graphique |
| **Légèreté** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **Facilité d'usage** | ⭐⭐⭐ (commandes) | ⭐⭐⭐⭐⭐ (intuitif) |
| **Graphiques temps réel** | ❌ | ✅ |
| **Visualisation** | Barres ASCII | Graphiques JFreeChart |
| **Idéal pour** | Serveurs, SSH, automation | Desktop, présentation, démonstration |
| **Ressources** | Minimales | Modérées |

## 🎓 Compétences Acquises

### Programmation Système
- ✅ Collecte d'informations système (OSHI)
- ✅ API natives multi-plateforme
- ✅ Gestion de la mémoire

### Programmation Réseau
- ✅ Sockets TCP client/serveur
- ✅ Protocole de communication
- ✅ Thread pool et concurrence

### Interface Graphique ✨
- ✅ Swing components (JFrame, JPanel, CardLayout)
- ✅ Custom painting et theming
- ✅ JFreeChart pour graphiques
- ✅ SwingWorker pour asynchrone
- ✅ Event Dispatch Thread (EDT)
- ✅ Timer pour rafraîchissement

### Architecture
- ✅ Client-serveur
- ✅ Séparation des responsabilités
- ✅ MVC pattern
- ✅ Maven multi-modules

## 🐛 Dépannage

### L'UI ne démarre pas

**Problème**: Pas d'environnement graphique
```bash
# Linux: vérifier DISPLAY
echo $DISPLAY
export DISPLAY=:0
```

**Problème**: JFreeChart manquant
```bash
# Recompiler
mvn clean package
```

### Les graphiques sont vides

- Attendre 2-3 secondes pour le premier point
- Vérifier la connexion au serveur
- Consulter les logs de la console

### Port déjà utilisé

```bash
# Changer le port
./run-server.sh 9000
./run-client-ui.sh
```
Dans l'UI, sélectionner le port `9000` puis scanner/ajouter le serveur.

## 🚀 Extensions Possibles

### Déjà Implémenté ✅
- Interface graphique moderne
- Graphiques en temps réel
- Navigation multi-pages
- Rafraîchissement automatique

### Améliorations Futures
- [ ] Multi-serveurs (surveiller plusieurs PCs)
- [ ] Alertes visuelles (seuils dépassés)
- [ ] Export CSV des données
- [ ] Historique sur 24h
- [x] Métriques réseau (débit)
- [ ] Métriques réseau avancées (latence, interfaces détaillées)
- [ ] Authentification
- [ ] Thème clair/sombre

## 👥 Répartition des Tâches

| Personne | Responsabilité | Fichiers Clés |
|----------|----------------|---------------|
| **Personne 1** | Informations Système | SystemCollector, SystemStats, SystemPanel (UI) |
| **Personne 2** | Réseau & Communication | MonitoringServer, MonitoringClient, Sockets |
| **Personne 3** | Interface & Processus | CLI, UI (MainFrame, DashboardPanel) |

## 💡 Conseils pour la Démonstration

### Avec l'UI (Recommandé pour la Présentation)

1. **Démarrer le serveur** en premier
2. **Lancer l'UI** - effet "wow" garanti
3. **Montrer le dashboard** avec les graphiques qui se remplissent
4. **Naviguer vers Système** pour montrer les détails
5. **Lancer une application lourde** (navigateur, jeu) pour voir le CPU/RAM monter

### Scénario de Présentation

```bash
# Terminal 1
cd pc-monitor-server
./run-server.sh
[Le serveur démarre et attend]

# Terminal 2
cd pc-monitor-client
./run-client-ui.sh
[Fenêtre s'ouvre, choisir le serveur, puis les graphiques démarrent]

# Pendant la présentation
- Montrer le dashboard
- Naviguer vers Système
- Lancer une app lourde
- Observer les métriques augmenter en temps réel
```

## 📄 Licence

Projet à usage éducatif - Programmation Système et Réseau

---

## 🎉 Conclusion

Ce projet démontre:
- ✅ Architecture client-serveur professionnelle
- ✅ Communication socket TCP
- ✅ Collecte système multi-plateforme
- ✅ **Interface graphique moderne** ✨
- ✅ **Graphiques temps réel** ✨
- ✅ Double interface (CLI + UI)
- ✅ Bonnes pratiques de développement

**L'interface graphique transforme ce projet technique en une application professionnelle et visuellement impressionnante!** 🚀

---

**Bon développement et bonne présentation! 🎨**
