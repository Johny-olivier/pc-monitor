# 🎨 Guide de l'Interface Graphique - PC Monitor UI

## Vue d'ensemble

L'interface graphique PC Monitor UI offre une expérience visuelle moderne pour surveiller les performances système en temps réel. Elle est conçue avec un thème sombre inspiré des designs web modernes.

## 🚀 Démarrage Rapide

```bash
cd pc-monitor-client
./run-client-ui.sh
```

Au démarrage, une fenêtre de **sélection/scanner de serveurs** s'affiche (choix IP/port depuis l'UI).

## 📐 Architecture de l'Interface

```
┌────────────────────────────────────────────────────┐
│  MainFrame (1400x850)                              │
│  ┌────────────┬────────────────────────────────┐   │
│  │  Sidebar   │   Content Area (CardLayout)    │   │
│  │  (240px)   │                                 │   │
│  │            │   ┌─────────────────────────┐   │   │
│  │  🏠 Logo   │   │  Dashboard Panel        │   │   │
│  │            │   │  - 4 Metric Cards       │   │   │
│  │  Navigation│   │  - CPU Chart            │   │   │
│  │  📊 Dash   │   │  - RAM Chart            │   │   │
│  │  💻 Sys    │   └─────────────────────────┘   │   │
│  │  📡 Net    │              OU                 │   │
│  │            │   ┌─────────────────────────┐   │   │
│  │  ● Connecté│   │  System Panel           │   │   │
│  └────────────┘   │  - System Info          │   │   │
│                   │  - Resource Details     │   │   │
│                   └─────────────────────────┘   │   │
│                                 OU              │   │
│                   ┌─────────────────────────┐   │   │
│                   │  Network Panel          │   │   │
│                   │  - Rates + Totals       │   │   │
│                   │  - Interfaces table     │   │   │
│                   └─────────────────────────┘   │   │
└────────────────────────────────────────────────────┘
```

## 🎯 Composants Principaux

### 1. Sidebar (Barre Latérale)

**Emplacement:** Gauche de la fenêtre  
**Largeur:** 240px  
**Couleur:** Bleu foncé (#1E293B)

**Contenu:**
- Logo et titre "PC Monitor"
- Boutons de navigation:
  - 📊 Tableau de bord
  - 💻 Système
  - 📡 Réseau
  - ⚙️ Processus
- Indicateur de statut: ● Connecté (vert)

**Interaction:**
- Cliquer sur un bouton change la vue dans la zone de contenu
- Le bouton actif a un fond bleu clair et une bordure bleue à gauche

### 2. Dashboard Panel

**Vue par défaut au démarrage**

#### Cartes Métriques (en haut)
Disposition: 4 cartes en grille (1 ligne, 4 colonnes)

1. **Carte CPU** (Bleu)
   - Icône: 🔧
   - Valeur: Pourcentage d'utilisation (ex: 25.3%)
   - Sous-texte: Nombre de cœurs
   - Barre de progression bleue

2. **Carte RAM** (Vert)
   - Icône: 🧠
   - Valeur: Mémoire utilisée (ex: 12.5 Go)
   - Sous-texte: Total (ex: / 32 Go)
   - Barre de progression verte

3. **Carte Disque** (Orange)
   - Icône: 💾
   - Valeur: Espace utilisé (ex: 440 Go)
   - Sous-texte: Total (ex: / 1000 Go)
   - Barre de progression orange

4. **Carte Réseau** (Cyan)
   - Icône: 📡
   - Valeur: Débit (ex: ↓ 47.9)
   - Sous-texte: Vitesse (ex: ↑ 30.3 MB/s)
   - Affiche les débits entrant/sortant renvoyés par le serveur

#### Graphiques (en bas)

1. **Graphique d'Utilisation CPU**
   - Type: Ligne temporelle
   - Axe X: Temps (dernières 60 secondes)
   - Axe Y: Pourcentage (0-100%)
   - Couleur: Bleu (#3B82F6)
   - Épaisseur de ligne: 2.5px
   - Fond: Bleu foncé avec grille

2. **Graphique d'Utilisation RAM**
   - Type: Ligne temporelle
   - Axe X: Temps (dernières 60 secondes)
   - Axe Y: Pourcentage (0-100%)
   - Couleur: Vert (#22C55E)
   - Même style que CPU

**Rafraîchissement:**
- Toutes les 2 secondes
- Les graphiques affichent max 60 points (1 minute)
- Les anciens points sont automatiquement supprimés

### 3. System Panel

**Accessible via le bouton "💻 Système" dans la sidebar**

#### Section Informations Système (en haut)
3 cartes en grille:

1. **Système d'exploitation**
   - Icône: 💻
   - Exemple: "Windows 11 Pro"

2. **Nom de la machine**
   - Icône: 🖥️
   - Exemple: "DESKTOP-PC"

3. **Processeur**
   - Icône: ⚙️
   - Exemple: "Intel Core i7-12700K"
   - Sous-texte: Nombre de cœurs

#### Section Utilisation des Ressources (en bas)

**Titre:** 🔧 Utilisation des ressources

1. **Carte CPU**
   - Titre avec pourcentage (ex: "40.1%")
   - Barre de progression bleue
   - Pas de détails supplémentaires

2. **Carte Mémoire RAM**
   - Titre avec pourcentage (ex: "12.53%")
   - Barre de progression verte
   - Détails en grille 3x2:
     - RAM totale: 32 Go
     - RAM utilisée: 12.53 Go
     - RAM disponible: 19.47 Go

3. **Carte Stockage**
   - Titre avec pourcentage (ex: "439.89 Go / 0.98 To")
   - Barre de progression orange
   - Détails en grille 3x2:
     - Capacité totale: 0.98 To
     - Espace utilisé: 439.89 Go
     - Espace libre: 560.11 Go

### 4. Network Panel

**Accessible via le bouton "📡 Réseau" dans la sidebar**

#### Section Résumé (en haut)
- Hostname
- IP locale
- Débits entrant / sortant
- Totaux reçu / envoyé

#### Graphique Débits
- Courbes temps réel entrant / sortant
- Historique limité à 60 points

#### Table Interfaces
- Liste des interfaces et compteurs RX/TX

## 🎨 Thème de Couleurs

### Couleurs de Fond
- **Background principal:** #0F172A (Bleu très foncé)
- **Sidebar:** #1E293B (Bleu foncé)
- **Cartes:** #1E293B (Bleu foncé)
- **Bordures:** #334155 (Gris-bleu)

### Couleurs de Texte
- **Texte principal:** #F1F5F9 (Blanc cassé)
- **Texte secondaire:** #94A3B8 (Gris clair)
- **Accent:** #60A5FA (Bleu clair)

### Couleurs des Métriques
- **CPU:** #3B82F6 (Bleu)
- **RAM:** #22C55E (Vert)
- **Disque:** #F97316 (Orange)
- **Réseau (Download):** #22C55E (Vert)
- **Réseau (Upload):** #F97316 (Orange)

### Couleurs d'État
- **Succès/Connecté:** #22C55E (Vert)
- **Erreur:** #EF4444 (Rouge)

## 🔄 Flux de Données

```
1. L'application démarre
         ↓
2. Affiche une boîte de dialogue "Connexion en cours..."
         ↓
3. Tente de se connecter au serveur (en arrière-plan)
         ↓
4. Si succès:
   - Ferme la boîte de dialogue
   - Affiche un message de succès
   - Démarre le rafraîchissement automatique (2s)
   - Affiche le dashboard
         ↓
5. Toutes les 2 secondes:
   - Envoie "GET_STATS" au serveur
   - Reçoit le JSON
   - Désérialise en CompleteStats
   - Met à jour toutes les vues:
     * Dashboard: cartes + graphiques
     * System: informations + barres
         ↓
6. L'utilisateur peut naviguer entre Dashboard et Système
         ↓
7. À la fermeture:
   - Arrête le timer
   - Envoie "EXIT" au serveur
   - Ferme la connexion
   - Quitte l'application
```

## ⚙️ Technologies Utilisées

### Swing Components
- **JFrame**: Fenêtre principale
- **JPanel**: Conteneurs pour chaque section
- **CardLayout**: Navigation entre Dashboard et Système
- **JLabel**: Textes et valeurs
- **JProgressBar**: Barres de progression
- **Timer**: Rafraîchissement automatique
- **SwingWorker**: Tâches en arrière-plan

### JFreeChart
- **TimeSeries**: Données temporelles
- **TimeSeriesCollection**: Collection de séries
- **XYPlot**: Zone de traçage
- **XYLineAndShapeRenderer**: Rendu des lignes

### Personnalisation
- **Graphics2D**: Dessin personnalisé
- **RenderingHints**: Anti-aliasing
- **Custom painting**: Coins arrondis, bordures colorées

## 🎯 Fonctionnalités Avancées

### Rafraîchissement Automatique
```java
Timer updateTimer = new Timer(2000, e -> updateData());
updateTimer.start();
```
- Intervalle: 2000ms (2 secondes)
- Met à jour Dashboard et System en même temps
- Utilise SwingWorker pour éviter le blocage de l'UI

### Gestion Asynchrone
```java
SwingWorker<CompleteStats, Void> worker = new SwingWorker<>() {
    @Override
    protected CompleteStats doInBackground() {
        return client.getCompleteStats(); // I/O réseau
    }
    
    @Override
    protected void done() {
        CompleteStats stats = get();
        updateUI(stats); // Mise à jour UI dans EDT
    }
};
```

### Graphiques Limités
- Maximum 60 points de données
- Quand MAX atteint, supprime le plus ancien
- Évite la saturation mémoire

## 🐛 Gestion d'Erreurs

### Connexion Échouée
- Affiche un message d'erreur clair
- Indique l'adresse du serveur
- Ferme l'application (pas de mode dégradé)

### Erreur de Récupération de Stats
- Log dans la console
- Conserve les anciennes valeurs affichées
- Continue de réessayer toutes les 2s

### Parsing JSON Échoué
- Log de l'erreur
- Ignore cette mise à jour
- Réessaye à la prochaine itération

## 💡 Conseils d'Utilisation

### Pour Tester
1. Démarrer le serveur: `cd pc-monitor-server && ./run-server.sh`
2. Démarrer l'UI: `cd pc-monitor-client && ./run-client-ui.sh`
3. Observer les graphiques se remplir en temps réel

### Pour Surveiller un PC Distant
Utiliser le **scanner** dans la fenêtre de sélection, ou cliquer sur **Ajouter** pour saisir IP/port manuellement.

## 🔧 Personnalisation

### Changer l'Intervalle de Rafraîchissement
Dans `MainFrame.java`, ligne ~85:
```java
startAutoRefresh(2000); // 2000ms = 2 secondes
```

### Changer les Couleurs
Dans `DarkTheme.java`:
```java
public static final Color CPU_COLOR = new Color(59, 130, 246);
```

### Ajouter une Nouvelle Métrique
1. Ajouter la métrique dans `SystemStats`
2. Mettre à jour `SystemCollector` (serveur)
3. Ajouter une carte dans `DashboardPanel` ou `SystemPanel`
4. Mettre à jour la méthode `updateStats()`

## 🎓 Points Pédagogiques

### Swing Best Practices
- ✅ Toute modification UI dans Event Dispatch Thread (EDT)
- ✅ I/O réseau dans SwingWorker (pas dans EDT)
- ✅ Timer pour tâches périodiques
- ✅ CardLayout pour navigation

### Architecture MVC
- **Model**: CompleteStats (stats complètes)
- **View**: DashboardPanel, SystemPanel
- **Controller**: MainFrame, MonitoringClient

### Performance
- ✅ Limitation du nombre de points dans les graphiques
- ✅ Tâches asynchrones
- ✅ Pas de blocage de l'UI

## 📊 Comparaison CLI vs UI

| Aspect | CLI | UI |
|--------|-----|-----|
| **Facilité d'utilisation** | Nécessite commandes | Intuitif, visuel |
| **Graphiques temps réel** | Non | Oui (JFreeChart) |
| **Ressources** | Très légères | Modérées |
| **Accès distant** | SSH friendly | Nécessite X11/RDP |
| **Idéal pour** | Serveurs, automation | Desktop, présentation |

## 🚀 Améliorations Possibles

1. **Multi-serveurs**: Surveiller plusieurs PC simultanément
2. **Alertes**: Notifications si seuil dépassé
3. **Export**: Sauvegarder les données en CSV
4. **Thèmes**: Clair/Sombre/Personnalisé
5. **Personnalisation**: Drag & drop des cartes
6. **Historique**: Voir les stats des heures/jours précédents

---

**Profitez de l'interface graphique moderne de PC Monitor! 🎨**
