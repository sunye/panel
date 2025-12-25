#!/bin/bash

echo "=========================================="
echo "  Démarrage RAPIDE de l'application"
echo "=========================================="
echo ""
echo "Configuration:"
echo "  - PostgreSQL: localhost:5433"
echo "  - Backend:    localhost:8082"
echo "  - Frontend:   localhost:4200"
echo "  - GitLab:     localhost:8080"
echo ""

cd /mnt/c/Users/achra/Desktop/panel

# Démarrer PostgreSQL et GitLab via Docker
echo "🚀 Démarrage de GitLab et PostgreSQL via Docker..."
docker compose up -d db gitlab
docker compose up -d db 

# Attendre que PostgreSQL soit prêt
echo "⏳ Attente de PostgreSQL..."
for i in {1..30}; do
    if docker compose exec -T db pg_isready -U panel &>/dev/null; then
        echo "PostgreSQL est prêt !"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ ERREUR: PostgreSQL n'a pas démarré après 30 secondes"
        exit 1
    fi
    sleep 1
done

echo ""
echo "⏳ Démarrage de GitLab (peut prendre 2-3 minutes)..."
echo "   GitLab sera accessible sur http://localhost:8080"
echo "   Vous pouvez continuer, GitLab démarrera en arrière-plan"
echo ""

echo "🚀 Démarrage du backend Quarkus en arrière-plan..."
cd panel-backend
./mvnw quarkus:dev -Dquarkus.http.host=0.0.0.0 -DskipTests > ../backend.log 2>&1 &
BACKEND_PID=$!
echo "   Backend PID: $BACKEND_PID"

# Attendre que le backend soit prêt
echo "⏳ Attente du backend..."
cd ..
for i in {1..60}; do
    if curl -s http://localhost:8082 > /dev/null 2>&1; then
        echo "Backend est prêt !"
        break
    fi
    if [ $i -eq 60 ]; then
        echo "❌ ERREUR: Le backend n'a pas démarré après 60 secondes"
        echo "   Consultez backend.log pour plus de détails"
        kill $BACKEND_PID 2>/dev/null
        exit 1
    fi
    sleep 2
done

echo ""
echo "⚡ Démarrage du frontend Angular (MODE RAPIDE)..."
cd panel-frontend

# Vérifier si node_modules existe
if [ ! -d "node_modules" ]; then
    echo "Installation des dépendances npm..."
    npm install
fi

echo "Lancement d'Angular avec optimisations..."
NG_PERSISTENT_BUILD_CACHE=1 NODE_OPTIONS="--max-old-space-size=4096" \
ng serve --configuration development --poll 2000