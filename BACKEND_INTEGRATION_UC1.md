# Intégration Backend - UC1 Create Project

## 📡 Vue d'ensemble de l'Intégration

Le composant frontend `CreateProjectComponent` s'intègre avec l'API backend existante pour créer des projets de développement avec formation de groupes et intégration GitLab.

## 🔗 Endpoint Backend Utilisé

### Endpoint Principal

**URL :** `POST /api/labEvaluations/with-groups`

**Controller :** `LabEvaluationController.createEvaluationWithGroups()`

**Service :** `ProjectEvaluationService.createEvaluationWithGroups()`

**Localisation Backend :**
```
panel-backend/src/main/java/capstone/controller/LabEvaluationController.java
```

## 📥 Structure de la Requête

### Request Body (JSON)

```json
{
  "name": "string",
  "startDate": "2025-11-15",
  "endDate": "2025-12-15",
  "teachingUnitCode": "string",
  "groupSize": 2,
  "groupCreationMode": "RANDOM" | "MANUAL",
  "referenceProjectId": 12345,
  "manualGroups": [
    {
      "groupName": "Groupe A",
      "studentUsernames": ["student1", "student2"]
    }
  ],
  "teacherUsername": "teacher"
}
```

### Champs de la Requête

| Champ | Type | Obligatoire | Description |
|-------|------|-------------|-------------|
| `name` | String | ✅ Oui | Titre du projet |
| `startDate` | Date | ✅ Oui | Date de début (format: YYYY-MM-DD) |
| `endDate` | Date | ✅ Oui | Date de fin (format: YYYY-MM-DD) |
| `teachingUnitCode` | String | ✅ Oui | Code du module d'enseignement |
| `groupSize` | Integer | ✅ Oui* | Taille des groupes (*seulement si mode RANDOM) |
| `groupCreationMode` | Enum | ✅ Oui | RANDOM ou MANUAL |
| `referenceProjectId` | Long | ❌ Non | ID du projet GitLab de référence (pour fork) |
| `manualGroups` | Array | ❌ Non* | Liste des groupes (*obligatoire si mode MANUAL) |
| `teacherUsername` | String | ✅ Oui | Username de l'enseignant (temporaire, sera remplacé par JWT) |

### Structure de `manualGroups`

```json
{
  "groupName": "string",
  "studentUsernames": ["string", "string", ...]
}
```

## 📤 Structure de la Réponse

### Response Success (201 Created)

```json
{
  "evaluationId": 123,
  "evaluationName": "Mon Projet",
  "teachingUnitName": "Développement Web",
  "teachingUnitCode": "DEV101",
  "groupsCreated": 5,
  "gitlabGroupId": 456,
  "gitlabGroupUrl": "https://gitlab.com/groups/dev101-projet",
  "projectsCreated": [
    {
      "groupName": "Groupe 1",
      "gitlabProjectId": 789,
      "gitlabProjectUrl": "https://gitlab.com/dev101-projet/groupe-1",
      "students": ["student1", "student2"]
    }
  ]
}
```

### Response Error (400 Bad Request)

```json
{
  "error": "Description de l'erreur"
}
```

Exemples d'erreurs :
- "Le module d'enseignement n'existe pas"
- "Le module ne contient aucun étudiant"
- "La taille des groupes est invalide"
- "Tous les étudiants doivent être assignés à un groupe"

### Response Error (404 Not Found)

```json
{
  "error": "Module d'enseignement non trouvé"
}
```

### Response Error (500 Internal Server Error)

```json
{
  "error": "Failed to create evaluation: [message]"
}
```

## 🔄 Flux de Données

### 1. Frontend → Backend

```typescript
// Dans CreateProjectComponent
const requestBody = {
  name: this.projectName,
  startDate: this.startDate,
  endDate: this.endDate,
  teachingUnitCode: this.selectedTeachingUnit,
  groupSize: this.groupSize,
  groupCreationMode: this.groupCreationMode,
  teacherUsername: 'teacher' // TODO: Remplacer par JWT
};

if (this.useReferenceProject) {
  requestBody.referenceProjectId = this.referenceProjectId;
}

if (this.groupCreationMode === 'MANUAL') {
  requestBody.manualGroups = this.manualGroups;
}

this.http.post('http://localhost:8082/api/labEvaluations/with-groups', requestBody)
```

### 2. Backend Processing

Le backend effectue les opérations suivantes :

1. **Validation des données**
   - Vérifier que le module existe
   - Vérifier que le module contient des étudiants
   - Valider les dates
   - Valider les groupes (si mode MANUAL)

2. **Création de l'évaluation**
   - Créer l'entité `LabEvaluation` en base de données
   - Associer au module d'enseignement

3. **Formation des groupes**
   - Mode RANDOM : Répartir les étudiants aléatoirement
   - Mode MANUAL : Utiliser les groupes fournis

4. **Intégration GitLab**
   - Créer un groupe GitLab pour le projet
   - Créer les projets GitLab (un par groupe d'étudiants)
   - Si `referenceProjectId` fourni : faire des forks
   - Assigner les permissions :
     - Enseignant : Owner
     - Étudiants : Developer

5. **Retour de la réponse**
   - Renvoyer les détails du projet créé
   - URLs GitLab générées

### 3. Backend → Frontend

```typescript
// Dans CreateProjectComponent
.subscribe({
  next: (response: any) => {
    this.success = true;
    this.createdProjectDetails = response;
    this.currentStep = 4; // Étape de confirmation
  },
  error: (err) => {
    this.error = err.error?.error || 'Erreur lors de la création du projet';
  }
});
```

## 🔐 Authentification

### État Actuel (Temporaire)

Le composant frontend envoie un `teacherUsername` hardcodé pour les tests.

```typescript
teacherUsername: 'teacher'
```

### Backend

Le controller essaie d'abord de récupérer l'utilisateur depuis le `SecurityContext` (JWT), puis utilise le `teacherUsername` du request body si disponible :

```java
String teacherUsername = request.getTeacherUsername();
if (teacherUsername == null && securityContext.getUserPrincipal() != null) {
    teacherUsername = securityContext.getUserPrincipal().getName();
}
```

### TODO : Implémentation JWT

Pour utiliser le JWT en production :

1. **Frontend** : Supprimer le champ `teacherUsername` du request body
2. **Backend** : Utiliser uniquement `securityContext.getUserPrincipal().getName()`

```typescript
// Frontend - À modifier
const requestBody = {
  name: this.projectName,
  // ... autres champs
  // NE PAS inclure teacherUsername - sera récupéré depuis le JWT
};
```

## 📊 Modèles de Données Backend

### CreateEvaluationRequest

```java
public class CreateEvaluationRequest {
    private String name;
    private Date startDate;
    private Date endDate;
    private String teachingUnitCode;
    private Integer groupSize;
    private GroupCreationMode groupCreationMode;
    private Long referenceProjectId;
    private List<ManualGroupRequest> manualGroups;
    private String teacherUsername;
}
```

### GroupCreationMode (Enum)

```java
public enum GroupCreationMode {
    RANDOM,
    MANUAL
}
```

### ManualGroupRequest

```java
public class ManualGroupRequest {
    private String groupName;
    private List<String> studentUsernames;
}
```

### CreateEvaluationResponse

```java
public class CreateEvaluationResponse {
    private Long evaluationId;
    private String evaluationName;
    private String teachingUnitName;
    private String teachingUnitCode;
    private Integer groupsCreated;
    private Integer gitlabGroupId;
    private String gitlabGroupUrl;
    private List<ProjectCreationInfo> projectsCreated;
}
```

## 🛠️ Services Backend Utilisés

### ProjectEvaluationService

Service principal qui orchestre la création :

```java
@ApplicationScoped
public class ProjectEvaluationService {
    CreateEvaluationResponse createEvaluationWithGroups(
        CreateEvaluationRequest request, 
        String teacherUsername
    );
}
```

### Autres Services Impliqués

- **LabEvaluationService** : Gestion des évaluations
- **TeachingUnitService** : Récupération des modules et étudiants
- **GitLabService** : Intégration avec GitLab API
- **StudentGroupService** : Gestion des groupes d'étudiants

## 🔗 Endpoints Additionnels Utilisés

Le composant utilise également ces endpoints pour charger les données :

### Récupération des Modules d'Enseignement

```
GET /api/teachingUnits/
```

**Service Frontend :** `TeachingUnitService.getAllTeachingUnits()`

### Récupération des Étudiants d'un Module

```
GET /api/teachingUnits/{code}/users
```

**Service Frontend :** `TeachingUnitService.getTeachingUnitUsers(code)`

## 🧪 Tests d'Intégration

### Test avec cURL

```bash
curl -X POST http://localhost:8082/api/labEvaluations/with-groups \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Project",
    "startDate": "2025-11-15",
    "endDate": "2025-12-15",
    "teachingUnitCode": "DEV101",
    "groupSize": 2,
    "groupCreationMode": "RANDOM",
    "teacherUsername": "teacher"
  }'
```

### Test avec Postman

1. **Méthode :** POST
2. **URL :** `http://localhost:8082/api/labEvaluations/with-groups`
3. **Headers :**
   - `Content-Type: application/json`
4. **Body (raw JSON) :**
```json
{
  "name": "Test Project",
  "startDate": "2025-11-15",
  "endDate": "2025-12-15",
  "teachingUnitCode": "DEV101",
  "groupSize": 2,
  "groupCreationMode": "RANDOM",
  "teacherUsername": "teacher"
}
```

## ⚠️ Points d'Attention

### 1. Configuration GitLab

Le backend doit avoir accès à GitLab avec :
- URL de l'instance GitLab
- Token d'accès avec permissions suffisantes
- Configuration dans `application.properties`

### 2. Gestion des Erreurs

Le frontend doit gérer plusieurs types d'erreurs :
- Erreurs de validation (400)
- Ressources non trouvées (404)
- Erreurs serveur (500)
- Erreurs GitLab

### 3. Performance

La création de multiples projets GitLab peut prendre du temps. Considérer :
- Ajout d'un indicateur de progression
- Gestion asynchrone côté backend
- Timeout approprié côté frontend

## 🔧 Configuration Backend Requise

Dans `application.properties` ou `application-docker.properties` :

```properties
# GitLab Configuration
gitlab.url=https://gitlab.com
gitlab.token=your-gitlab-token
gitlab.timeout=30000

# CORS Configuration
quarkus.http.cors=true
quarkus.http.cors.origins=http://localhost:4200
quarkus.http.cors.methods=GET,POST,PUT,DELETE,OPTIONS
quarkus.http.cors.headers=accept,authorization,content-type,x-requested-with
```

## 📝 Notes Importantes

1. **Dates :** Le frontend envoie les dates au format `YYYY-MM-DD`, compatible avec `java.sql.Date`

2. **Mode MANUAL :** Si `groupCreationMode` est `MANUAL`, le champ `manualGroups` est obligatoire et tous les étudiants du module doivent être assignés

3. **Fork :** Si `referenceProjectId` est fourni, chaque projet créé sera un fork du projet de référence

4. **Atomicité :** La création doit être atomique - si la création GitLab échoue, l'évaluation ne doit pas être créée en base

## 🚀 Améliorations Futures

1. **Webhooks GitLab :** Notifications en temps réel de la progression
2. **Queue System :** File d'attente pour les créations de projets
3. **Rollback :** Mécanisme de rollback en cas d'échec partiel
4. **Logs détaillés :** Logs de toutes les opérations GitLab
5. **Validation asynchrone :** Vérifier que le projet de référence existe avant la soumission

## 📚 Références Backend

- **Controller :** `/panel-backend/src/main/java/capstone/controller/LabEvaluationController.java`
- **Service :** `/panel-backend/src/main/java/capstone/core/service/ProjectEvaluationService.java`
- **Request DTO :** `/panel-backend/src/main/java/capstone/controller/credentials/CreateEvaluationRequest.java`
- **Documentation :** `/IMPLEMENTATION_BACKEND.md`

---

Cette intégration permet une communication fluide entre le frontend Angular et le backend Quarkus pour implémenter complètement le Use Case UC1.
