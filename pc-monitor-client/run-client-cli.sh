#!/bin/bash

echo "╔═══════════════════════════════════════════════════════════╗"
echo "║   PC MONITOR CLIENT - Script de build et lancement       ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""

# Couleurs
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Vérification de Maven
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}✗ Maven n'est pas installé!${NC}"
    echo "  Veuillez installer Maven: sudo apt install maven"
    exit 1
fi

echo -e "${YELLOW}→ Nettoyage et compilation du projet...${NC}"
mvn clean package

if [ $? -ne 0 ]; then
    echo -e "${RED}✗ Échec de la compilation${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Compilation réussie${NC}"
echo ""

# Récupération de l'hôte et du port depuis les arguments
HOST="localhost"
PORT=8888

if [ $# -ge 1 ]; then
    HOST=$1
fi

if [ $# -ge 2 ]; then
    PORT=$2
fi

echo -e "${YELLOW}→ Connexion au serveur ${HOST}:${PORT}...${NC}"
echo ""

# Lancement du client
java -jar target/pc-monitor-client-1.0.0-jar-with-dependencies.jar $HOST $PORT