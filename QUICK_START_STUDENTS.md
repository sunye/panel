# 🚀 Guide de Démarrage Rapide - Gestion des Étudiants

## Prérequis
- Java 17+ installé
- Maven installé
- Backend Quarkus démarré

## Démarrage Rapide

### 1. Démarrer le Backend

```bash
cd panel-backend
./mvnw clean compile quarkus:dev
```

Attendez que le message suivant apparaisse :
```
Listening on: http://localhost:8080
```

### 2. Tester Rapidement avec le Script

Dans un nouveau terminal :

```bash
cd /home/yazan/Téléchargements/panel
./test-teaching-unit-students.sh
```

### 3. Ou Tester Manuellement

#### Étape 1 : Créer une unité d'enseignement

```bash
curl -X POST http://localhost:8080/api/teachingUnits/create \
  -H "Content-Type: application/json" \
  -d '{
    "code": "INFO101",
    "name": "Introduction à la Programmation"
  }'
```

**Réponse attendue :** `200 OK` ou `409 CONFLICT` (si existe déjà)

#### Étape 2 : Ajouter 3 étudiants

```bash
curl -X POST http://localhost:8080/api/teachingUnits/INFO101/students/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {
      "username": "alice.martin",
      "firstname": "Alice",
      "lastname": "Martin",
      "number": "2024001",
      "password": "alice123"
    },
    {
      "username": "bob.durand",
      "firstname": "Bob",
      "lastname": "Durand",
      "number": "2024002",
      "password": "bob123"
    },
    {
      "username": "charlie.bernard",
      "firstname": "Charlie",
      "lastname": "Bernard",
      "number": "2024003",
      "password": "charlie123"
    }
  ]'
```

**Réponse attendue :**
```json
{
  "message": "Students added successfully",
  "count": 3
}
```

#### Étape 3 : Voir la liste des étudiants

```bash
curl -X GET http://localhost:8080/api/teachingUnits/INFO101/students | jq
```

**Réponse attendue :**
```json
[
  {
    "username": "alice.martin",
    "firstname": "Alice",
    "lastname": "Martin",
    "number": "2024001"
  },
  {
    "username": "bob.durand",
    "firstname": "Bob",
    "lastname": "Durand",
    "number": "2024002"
  },
  {
    "username": "charlie.bernard",
    "firstname": "Charlie",
    "lastname": "Bernard",
    "number": "2024003"
  }
]
```

#### Étape 4 : Retirer un étudiant

```bash
curl -X DELETE http://localhost:8080/api/teachingUnits/INFO101/students/charlie.bernard
```

**Réponse attendue :**
```json
{
  "message": "Student removed successfully"
}
```

#### Étape 5 : Vérifier que l'étudiant a été retiré

```bash
curl -X GET http://localhost:8080/api/teachingUnits/INFO101/students | jq
```

Charlie ne devrait plus apparaître dans la liste !

---

## 🎯 Cas d'Usage : Import depuis un Fichier

### Créer un fichier JSON avec vos étudiants

Créez `students.json` :
```json
[
  {
    "username": "etudiant1",
    "firstname": "Jean",
    "lastname": "Dupont",
    "number": "2024101",
    "password": "temp123"
  },
  {
    "username": "etudiant2",
    "firstname": "Marie",
    "lastname": "Durand",
    "number": "2024102",
    "password": "temp123"
  }
]
```

### Importer les étudiants

```bash
curl -X POST http://localhost:8080/api/teachingUnits/INFO101/students/bulk \
  -H "Content-Type: application/json" \
  -d @students.json
```

---

## 📊 Vérification avec le Navigateur

Vous pouvez aussi utiliser votre navigateur ou Postman :

- **Voir toutes les unités :** http://localhost:8080/api/teachingUnits/
- **Voir les étudiants :** http://localhost:8080/api/teachingUnits/INFO101/students

---

## ❓ Dépannage

### Le backend ne démarre pas
```bash
# Vérifier si le port 8080 est déjà utilisé
lsof -i :8080

# Nettoyer et recompiler
cd panel-backend
./mvnw clean package
./mvnw quarkus:dev
```

### Les endpoints ne répondent pas
```bash
# Vérifier que le backend est bien démarré
curl http://localhost:8080/q/health

# Vérifier les logs
tail -f panel-backend/backend.log
```

### Erreur 404 - Teaching unit not found
```bash
# Lister toutes les unités d'enseignement disponibles
curl http://localhost:8080/api/teachingUnits/

# Créer l'unité si elle n'existe pas
curl -X POST http://localhost:8080/api/teachingUnits/create \
  -H "Content-Type: application/json" \
  -d '{"code": "VOTRE_CODE", "name": "Nom de l\'unité"}'
```

---

## 📚 Documentation Complète

Pour plus de détails, consultez :
- **API Documentation :** `TEACHING_UNIT_STUDENTS_API.md`
- **Résumé Technique :** `STUDENT_MANAGEMENT_SUMMARY.md`

---

## ✅ Checklist de Vérification

- [ ] Le backend démarre sans erreur
- [ ] Je peux créer une unité d'enseignement
- [ ] Je peux ajouter des étudiants en masse
- [ ] Je peux voir la liste des étudiants
- [ ] Je peux retirer un étudiant
- [ ] Les données sont persistées (si je redémarre le backend, les données sont toujours là)

---

## 🎉 Vous êtes prêt !

Vous pouvez maintenant :
1. Créer des unités d'enseignement
2. Ajouter des étudiants (individuellement ou en masse)
3. Consulter les listes d'étudiants
4. Gérer les inscriptions

Bon développement ! 🚀
