# API de Gestion des Étudiants dans les Unités d'Enseignement

Ce document décrit les endpoints REST pour gérer les étudiants inscrits dans une unité d'enseignement.

## Endpoints Disponibles

### 1. Créer une Unité d'Enseignement

**POST** `/api/teachingUnits/create`

Crée une nouvelle unité d'enseignement.

**Request Body:**
```json
{
  "code": "X22725",
  "name": "Programmation Avancée"
}
```

**Réponse (200 OK):**
```json
{}
```

**Réponse (409 CONFLICT):** Si l'unité d'enseignement existe déjà

---

### 2. Récupérer tous les Étudiants d'une Unité

**GET** `/api/teachingUnits/{code}/students`

Récupère uniquement la liste des étudiants inscrits dans une unité d'enseignement (sans les enseignants).

**Exemple:**
```bash
GET /api/teachingUnits/X22725/students
```

**Réponse (200 OK):**
```json
[
  {
    "username": "etudiant1",
    "firstname": "Jean",
    "lastname": "Dupont",
    "number": "20210001"
  },
  {
    "username": "etudiant2",
    "firstname": "Marie",
    "lastname": "Martin",
    "number": "20210002"
  }
]
```

**Réponse (404 NOT FOUND):** Si l'unité d'enseignement n'existe pas
```json
{
  "error": "Teaching unit not found"
}
```

---

### 3. Ajouter un Étudiant à une Unité

**POST** `/api/teachingUnits/{code}/students/{username}`

Inscrit un étudiant existant à une unité d'enseignement.

**Exemple:**
```bash
POST /api/teachingUnits/X22725/students/etudiant1
```

**Réponse (200 OK):**
```json
{
  "message": "Student added successfully"
}
```

**Réponse (404 NOT FOUND):** Si l'unité d'enseignement ou l'utilisateur n'existe pas
```json
{
  "error": "Teaching unit not found"
}
```
ou
```json
{
  "error": "User not found"
}
```

---

### 4. Ajouter Plusieurs Étudiants en Masse

**POST** `/api/teachingUnits/{code}/students/bulk`

Inscrit plusieurs étudiants à une unité d'enseignement. Si un étudiant n'existe pas, il sera créé automatiquement avec un mot de passe par défaut.

**Request Body:**
```json
[
  {
    "username": "etudiant1",
    "firstname": "Jean",
    "lastname": "Dupont",
    "number": "20210001",
    "password": "defaultPassword123"
  },
  {
    "username": "etudiant2",
    "firstname": "Marie",
    "lastname": "Martin",
    "number": "20210002",
    "password": "defaultPassword123"
  },
  {
    "username": "etudiant3",
    "firstname": "Pierre",
    "lastname": "Durand",
    "number": "20210003",
    "password": "defaultPassword123"
  }
]
```

**Réponse (200 OK):**
```json
{
  "message": "Students added successfully",
  "count": 3
}
```

**Réponse (404 NOT FOUND):** Si l'unité d'enseignement n'existe pas
```json
{
  "error": "Teaching unit not found"
}
```

---

### 5. Retirer un Étudiant d'une Unité

**DELETE** `/api/teachingUnits/{code}/students/{username}`

Désinscrit un étudiant d'une unité d'enseignement.

**Exemple:**
```bash
DELETE /api/teachingUnits/X22725/students/etudiant1
```

**Réponse (200 OK):**
```json
{
  "message": "Student removed successfully"
}
```

**Réponse (404 NOT FOUND):** Si l'unité d'enseignement ou l'utilisateur n'existe pas

---

### 6. Récupérer tous les Utilisateurs (Étudiants + Enseignants)

**GET** `/api/teachingUnits/{code}/users`

Récupère tous les utilisateurs (étudiants ET enseignants) d'une unité d'enseignement.

**Exemple:**
```bash
GET /api/teachingUnits/X22725/users
```

**Réponse (200 OK):**
```json
[
  {
    "username": "prof1",
    "firstname": "Sophie",
    "lastname": "Bernard",
    "token": "abc123xyz"
  },
  {
    "username": "etudiant1",
    "firstname": "Jean",
    "lastname": "Dupont",
    "number": "20210001"
  }
]
```

---

## Exemples d'Utilisation avec curl

### Créer une unité d'enseignement
```bash
curl -X POST http://localhost:8080/api/teachingUnits/create \
  -H "Content-Type: application/json" \
  -d '{
    "code": "X22725",
    "name": "Programmation Avancée"
  }'
```

### Récupérer les étudiants d'une unité
```bash
curl -X GET http://localhost:8080/api/teachingUnits/X22725/students
```

### Ajouter un étudiant à une unité
```bash
curl -X POST http://localhost:8080/api/teachingUnits/X22725/students/etudiant1
```

### Ajouter plusieurs étudiants en masse
```bash
curl -X POST http://localhost:8080/api/teachingUnits/X22725/students/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {
      "username": "etudiant1",
      "firstname": "Jean",
      "lastname": "Dupont",
      "number": "20210001",
      "password": "pass123"
    },
    {
      "username": "etudiant2",
      "firstname": "Marie",
      "lastname": "Martin",
      "number": "20210002",
      "password": "pass123"
    }
  ]'
```

### Retirer un étudiant d'une unité
```bash
curl -X DELETE http://localhost:8080/api/teachingUnits/X22725/students/etudiant1
```

---

## Flux de Travail Typique

1. **Créer une unité d'enseignement** (si elle n'existe pas déjà)
   ```
   POST /api/teachingUnits/create
   ```

2. **Ajouter des étudiants en masse** à partir d'une liste
   ```
   POST /api/teachingUnits/{code}/students/bulk
   ```

3. **Consulter la liste des étudiants inscrits**
   ```
   GET /api/teachingUnits/{code}/students
   ```

4. **Ajouter un étudiant individuellement** si nécessaire
   ```
   POST /api/teachingUnits/{code}/students/{username}
   ```

5. **Retirer un étudiant** s'il change d'unité
   ```
   DELETE /api/teachingUnits/{code}/students/{username}
   ```

---

## Notes Importantes

- Les étudiants sont automatiquement créés lors de l'ajout en masse s'ils n'existent pas déjà
- Le mot de passe par défaut peut être défini dans le corps de la requête
- Tous les endpoints retournent du JSON
- Les codes d'erreur HTTP standard sont utilisés (200, 404, 409, etc.)
- Les logs sont générés pour chaque opération pour faciliter le débogage
