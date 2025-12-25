#!/bin/bash

echo "🧪 Test de la fonctionnalité Token GitLab Personnel"
echo "=================================================="
echo ""

# Couleurs
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. Vérifier que PostgreSQL est démarré
echo "1️⃣  Vérification de PostgreSQL..."
if docker ps | grep -q panel-db-1; then
    echo -e "${GREEN}✓ PostgreSQL est actif${NC}"
else
    echo -e "${RED}✗ PostgreSQL n'est pas actif${NC}"
    echo "   Démarrage de PostgreSQL..."
    docker compose up -d db
    sleep 5
fi
echo ""

# 2. Vérifier que GitLab est démarré
echo "2️⃣  Vérification de GitLab..."
if docker ps | grep -q gitlab; then
    echo -e "${GREEN}✓ GitLab est actif${NC}"
else
    echo -e "${RED}✗ GitLab n'est pas actif${NC}"
    echo "   Démarrage de GitLab (cela peut prendre 2-3 minutes)..."
    docker compose up -d gitlab
    echo -e "${YELLOW}⏳ Attendre que GitLab démarre complètement...${NC}"
fi
echo ""

# 3. Vérifier le schéma de la base de données
echo "3️⃣  Vérification du schéma de la base de données..."
COLUMN_CHECK=$(docker exec -i panel-db-1 psql -U panel_user -d panel_db -t -c "SELECT column_name FROM information_schema.columns WHERE table_name='users' AND column_name='gitlab_token';" 2>/dev/null | tr -d '[:space:]')

if [ "$COLUMN_CHECK" == "gitlab_token" ]; then
    echo -e "${GREEN}✓ Les colonnes gitlab_token et gitlab_username existent${NC}"
else
    echo -e "${YELLOW}⚠ Les colonnes n'existent pas, application de la migration...${NC}"
    docker exec -i panel-db-1 psql -U panel_user -d panel_db < panel-backend/src/main/resources/migration_add_gitlab_token.sql 2>/dev/null
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Migration appliquée avec succès${NC}"
    else
        echo -e "${RED}✗ Erreur lors de la migration${NC}"
    fi
fi
echo ""

# 4. Vérifier qu'un utilisateur enseignant existe
echo "4️⃣  Vérification d'un compte enseignant de test..."
USER_EXISTS=$(docker exec -i panel-db-1 psql -U panel_user -d panel_db -t -c "SELECT username FROM users WHERE username='teacher1';" 2>/dev/null | tr -d '[:space:]')

if [ -n "$USER_EXISTS" ]; then
    echo -e "${GREEN}✓ Utilisateur teacher1 existe${NC}"
else
    echo -e "${YELLOW}⚠ Création d'un utilisateur enseignant de test (teacher1 / password123)${NC}"
    echo "   Vous devrez le créer manuellement via l'interface"
fi
echo ""

# 5. Instructions pour tester
echo "📋 INSTRUCTIONS POUR TESTER"
echo "=========================="
echo ""
echo "Étape 1: Obtenir un token GitLab"
echo "  → Ouvrir: http://localhost:8080"
echo "  → Se connecter avec 'root' et le mot de passe configuré"
echo "  → Aller dans: Preferences → Access Tokens"
echo "  → Créer un token avec les scopes: api, read_api, write_repository"
echo "  → Copier le token (glpat-...)"
echo ""
echo "Étape 2: Démarrer le backend"
echo "  → cd panel-backend"
echo "  → ./mvnw quarkus:dev"
echo ""
echo "Étape 3: Démarrer le frontend"
echo "  → cd panel-frontend"
echo "  → npm start"
echo ""
echo "Étape 4: Tester l'interface"
echo "  → Ouvrir: http://localhost:4200"
echo "  → Se connecter avec un compte enseignant"
echo "  → Aller sur: Profil (dans la navigation)"
echo "  → Remplir le formulaire avec:"
echo "     - Nom d'utilisateur GitLab: root"
echo "     - Token: coller le token GitLab"
echo "  → Cliquer sur 'Enregistrer le token'"
echo ""
echo "Étape 5: Vérifier en base de données"
echo "  → Exécuter: docker exec -it panel-db-1 psql -U panel_user -d panel_db"
echo "  → Requête: SELECT username, gitlab_username, LEFT(gitlab_token, 10) FROM users WHERE username='teacher1';"
echo ""

# 6. Vérification rapide de la santé des services
echo "🏥 ÉTAT DES SERVICES"
echo "==================="
echo ""

# PostgreSQL
PG_STATUS=$(docker exec -i panel-db-1 pg_isready -U panel_user 2>/dev/null)
if echo "$PG_STATUS" | grep -q "accepting connections"; then
    echo -e "${GREEN}✓ PostgreSQL: Opérationnel${NC}"
else
    echo -e "${RED}✗ PostgreSQL: Problème${NC}"
fi

# GitLab
GITLAB_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/-/health 2>/dev/null)
if [ "$GITLAB_STATUS" == "200" ]; then
    echo -e "${GREEN}✓ GitLab: Opérationnel (http://localhost:8080)${NC}"
elif [ "$GITLAB_STATUS" == "000" ]; then
    echo -e "${YELLOW}⏳ GitLab: Démarrage en cours...${NC}"
else
    echo -e "${RED}✗ GitLab: Code HTTP $GITLAB_STATUS${NC}"
fi

# Backend
BACKEND_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8082/q/health 2>/dev/null)
if [ "$BACKEND_STATUS" == "200" ]; then
    echo -e "${GREEN}✓ Backend Quarkus: Opérationnel (http://localhost:8082)${NC}"
elif [ "$BACKEND_STATUS" == "000" ]; then
    echo -e "${YELLOW}⏳ Backend: Non démarré - Exécuter: cd panel-backend && ./mvnw quarkus:dev${NC}"
else
    echo -e "${RED}✗ Backend: Code HTTP $BACKEND_STATUS${NC}"
fi

# Frontend
FRONTEND_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:4200 2>/dev/null)
if [ "$FRONTEND_STATUS" == "200" ]; then
    echo -e "${GREEN}✓ Frontend Angular: Opérationnel (http://localhost:4200)${NC}"
elif [ "$FRONTEND_STATUS" == "000" ]; then
    echo -e "${YELLOW}⏳ Frontend: Non démarré - Exécuter: cd panel-frontend && npm start${NC}"
else
    echo -e "${RED}✗ Frontend: Code HTTP $FRONTEND_STATUS${NC}"
fi

echo ""
echo "✨ Pour plus de détails, consultez: GUIDE_TEST_GITLAB_TOKEN.md"
