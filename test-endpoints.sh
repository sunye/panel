#!/bin/bash

# Script pour tester les endpoints de l'API Panel

BASE_URL="http://localhost:8082/api"

echo "=== TEST DES ENDPOINTS PANEL ==="
echo ""

# 1. Test de connexion pour obtenir un JWT token
echo "1. Connexion (obtenir JWT token)"
echo "POST $BASE_URL/users/login"
read -p "Username: " USERNAME
read -sp "Password: " PASSWORD
echo ""

LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/users/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$USERNAME\",\"password\":\"$PASSWORD\"}")

echo "Response: $LOGIN_RESPONSE"
echo ""

# Extraire le token (ajuster selon votre structure de réponse)
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo "❌ Impossible d'obtenir le token. Vérifiez vos identifiants."
    exit 1
fi

echo "✅ Token obtenu: ${TOKEN:0:50}..."
echo ""

# 2. Test: Créer une évaluation avec groupes
echo "2. Créer une évaluation avec groupes"
echo "POST $BASE_URL/labEvaluations/with-groups"
echo ""

cat > /tmp/evaluation_request.json << 'EOF'
{
  "name": "TP Docker et CI/CD",
  "startDate": "2025-01-15",
  "endDate": "2025-02-15",
  "teachingUnitCode": "X22720",
  "groupSize": 3,
  "groupCreationMode": "RANDOM"
}
EOF

echo "Payload:"
cat /tmp/evaluation_request.json
echo ""

EVAL_RESPONSE=$(curl -s -X POST "$BASE_URL/labEvaluations/with-groups" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @/tmp/evaluation_request.json)

echo "Response:"
echo "$EVAL_RESPONSE" | jq '.' 2>/dev/null || echo "$EVAL_RESPONSE"
echo ""

# Extraire l'ID de l'évaluation
EVAL_ID=$(echo $EVAL_RESPONSE | grep -o '"evaluationId":[0-9]*' | cut -d':' -f2)

if [ ! -z "$EVAL_ID" ]; then
    echo "✅ Évaluation créée avec ID: $EVAL_ID"
    echo ""
    
    # 3. Test: Récupérer les détails de l'évaluation
    echo "3. Récupérer les détails de l'évaluation"
    echo "GET $BASE_URL/labEvaluations/$EVAL_ID"
    
    curl -s -X GET "$BASE_URL/labEvaluations/$EVAL_ID" \
      -H "Authorization: Bearer $TOKEN" | jq '.' 2>/dev/null
    echo ""
    
    # 4. Test: Renommer l'évaluation
    echo "4. Renommer l'évaluation"
    echo "PUT $BASE_URL/labEvaluations/$EVAL_ID?newName=TP%20Docker%20Modifié"
    
    curl -s -X PUT "$BASE_URL/labEvaluations/$EVAL_ID?newName=TP%20Docker%20Modifié" \
      -H "Authorization: Bearer $TOKEN"
    echo ""
    echo ""
fi

# 5. Test: Lister les teaching units
echo "5. Lister les unités d'enseignement"
echo "GET $BASE_URL/teachingUnits"

curl -s -X GET "$BASE_URL/teachingUnits" \
  -H "Authorization: Bearer $TOKEN" | jq '.' 2>/dev/null
echo ""

# 6. Test: Lister les utilisateurs
echo "6. Lister les utilisateurs"
echo "GET $BASE_URL/users"

curl -s -X GET "$BASE_URL/users" \
  -H "Authorization: Bearer $TOKEN" | jq '.' 2>/dev/null
echo ""

echo "=== TESTS TERMINÉS ==="
