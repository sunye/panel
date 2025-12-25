#!/bin/bash

# Script de test pour les endpoints de gestion des étudiants dans les unités d'enseignement
# Assurez-vous que le backend est démarré avant d'exécuter ce script

BASE_URL="http://localhost:8080/api/teachingUnits"
TEACHING_UNIT_CODE="X22725"

echo "======================================"
echo "Test des Endpoints - Unités d'Enseignement"
echo "======================================"
echo ""

# Couleurs pour l'affichage
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Fonction pour afficher les résultats
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ $2${NC}"
    else
        echo -e "${RED}✗ $2${NC}"
    fi
}

# 1. Créer une unité d'enseignement
echo -e "${YELLOW}1. Création d'une unité d'enseignement...${NC}"
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/create" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "'$TEACHING_UNIT_CODE'",
    "name": "Programmation Avancée - Test"
  }')

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ] || [ "$http_code" -eq 409 ]; then
    print_result 0 "Unité d'enseignement créée ou existante (Code: $http_code)"
else
    print_result 1 "Échec de la création (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 2. Récupérer toutes les unités d'enseignement
echo -e "${YELLOW}2. Récupération de toutes les unités d'enseignement...${NC}"
response=$(curl -s -X GET "$BASE_URL/")
echo "Réponse: $response"
print_result 0 "Liste récupérée"
echo ""

# 3. Ajouter des étudiants en masse
echo -e "${YELLOW}3. Ajout de plusieurs étudiants en masse...${NC}"
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/$TEACHING_UNIT_CODE/students/bulk" \
  -H "Content-Type: application/json" \
  -d '[
    {
      "username": "test_etudiant1",
      "firstname": "Jean",
      "lastname": "Dupont",
      "number": "TEST001",
      "password": "password123"
    },
    {
      "username": "test_etudiant2",
      "firstname": "Marie",
      "lastname": "Martin",
      "number": "TEST002",
      "password": "password123"
    },
    {
      "username": "test_etudiant3",
      "firstname": "Pierre",
      "lastname": "Durand",
      "number": "TEST003",
      "password": "password123"
    }
  ]')

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ]; then
    print_result 0 "Étudiants ajoutés en masse (Code: $http_code)"
    echo "Réponse: $body"
else
    print_result 1 "Échec de l'ajout en masse (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 4. Récupérer tous les étudiants de l'unité
echo -e "${YELLOW}4. Récupération de tous les étudiants de l'unité...${NC}"
response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/$TEACHING_UNIT_CODE/students")

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ]; then
    print_result 0 "Liste des étudiants récupérée (Code: $http_code)"
    echo "Réponse: $body"
else
    print_result 1 "Échec de la récupération (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 5. Ajouter un étudiant individuellement
echo -e "${YELLOW}5. Ajout d'un étudiant individuel (si déjà créé)...${NC}"
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/$TEACHING_UNIT_CODE/students/test_etudiant1")

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ]; then
    print_result 0 "Étudiant ajouté individuellement (Code: $http_code)"
    echo "Réponse: $body"
else
    print_result 1 "Information : L'étudiant est peut-être déjà inscrit ou n'existe pas (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 6. Récupérer tous les utilisateurs (étudiants + enseignants)
echo -e "${YELLOW}6. Récupération de tous les utilisateurs de l'unité...${NC}"
response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/$TEACHING_UNIT_CODE/users")

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ]; then
    print_result 0 "Liste de tous les utilisateurs récupérée (Code: $http_code)"
    echo "Réponse: $body"
else
    print_result 1 "Échec de la récupération (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 7. Retirer un étudiant de l'unité
echo -e "${YELLOW}7. Retrait d'un étudiant de l'unité...${NC}"
response=$(curl -s -w "\n%{http_code}" -X DELETE "$BASE_URL/$TEACHING_UNIT_CODE/students/test_etudiant3")

http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" -eq 200 ]; then
    print_result 0 "Étudiant retiré avec succès (Code: $http_code)"
    echo "Réponse: $body"
else
    print_result 1 "Échec du retrait (Code: $http_code)"
    echo "Réponse: $body"
fi
echo ""

# 8. Vérifier que l'étudiant a bien été retiré
echo -e "${YELLOW}8. Vérification après retrait...${NC}"
response=$(curl -s -X GET "$BASE_URL/$TEACHING_UNIT_CODE/students")
echo "Réponse: $response"
echo "L'étudiant 'test_etudiant3' ne devrait plus apparaître dans la liste"
echo ""

echo "======================================"
echo "Fin des tests"
echo "======================================"
