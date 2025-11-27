# Implémentation Backend - Gestion des Évaluations avec Groupes d'Étudiants et Projets GitLab

## Vue d'ensemble

Ce document décrit l'implémentation du backend pour gérer les évaluations pratiques avec formation automatique de groupes d'étudiants et création de projets GitLab.

## Architecture Implémentée

### 1. Entités de Données (JPA)

#### StudentGroup
- **Emplacement**: `panel-backend/src/main/java/capstone/core/entity/studentgroup/StudentGroup.java`
- **Description**: Représente un groupe d'étudiants formé pour une évaluation
- **Champs principaux**:
  - `id`: Identifiant unique
  - `name`: Nom du groupe
  - `groupSize`: Taille du groupe
  - `creationMode`: Mode de création (RANDOM ou MANUAL)
  - `labEvaluation`: Relation ManyToOne vers LabEvaluation
  - `students`: Relation ManyToMany vers Student
  - `gitProject`: Relation OneToOne vers GitProject

#### GroupCreationMode (Enum)
- **Emplacement**: `panel-backend/src/main/java/capstone/core/entity/studentgroup/GroupCreationMode.java`
- **Valeurs**:
  - `RANDOM`: Formation automatique aléatoire des groupes
  - `MANUAL`: Formation manuelle des groupes par l'enseignant

#### GitLabGroup
- **Emplacement**: `panel-backend/src/main/java/capstone/core/entity/gitlab/GitLabGroup.java`
- **Description**: Représente un groupe GitLab contenant les projets
- **Champs principaux**:
  - `id`: Identifiant unique en base
  - `gitlabGroupId`: ID du groupe dans GitLab
  - `name`: Nom du groupe
  - `url`: URL web du groupe GitLab
  - `fullPath`: Chemin complet du groupe
  - `projects`: Relation OneToMany vers GitProject

#### GitProject (Modifié)
- **Emplacement**: `panel-backend/src/main/java/capstone/core/entity/labevaluation/GitProject.java`
- **Nouveaux champs ajoutés**:
  - `repositoryUrl`: URL du dépôt Git
  - `pipelineStatus`: Statut du pipeline CI/CD
  - `isFork`: Indique si c'est un fork
  - `forkedFromProjectId`: ID du projet source si fork
  - `gitLabGroup`: Relation ManyToOne vers GitLabGroup
  - `studentGroup`: Relation OneToOne vers StudentGroup

#### LabEvaluation (Modifié)
- **Emplacement**: `panel-backend/src/main/java/capstone/core/entity/labevaluation/LabEvaluation.java`
- **Nouveaux champs ajoutés**:
  - `groupCreationMode`: Mode de création des groupes
  - `groupSize`: Taille des groupes (pour mode RANDOM)
  - `referenceProject`: Relation OneToOne vers GitProject (projet à forker)
  - `studentGroups`: Relation OneToMany vers StudentGroup

### 2. Repositories (Spring Data JPA)

#### StudentGroupRepository
- **Emplacement**: `panel-backend/src/main/java/capstone/data/repository/StudentGroupRepository.java`
- **Méthodes**:
  - `findByLabEvaluationId(Long labEvaluationId)`: Trouver les groupes d'une évaluation
  - `findByName(String name)`: Trouver un groupe par nom

#### GitLabGroupRepository
- **Emplacement**: `panel-backend/src/main/java/capstone/data/repository/GitLabGroupRepository.java`
- **Méthodes**:
  - `findByGitlabGroupId(Integer gitlabGroupId)`: Trouver un groupe par son ID GitLab
  - `findByName(String name)`: Trouver un groupe par nom

### 3. DTOs (Data Transfer Objects)

#### CreateEvaluationRequest
- **Emplacement**: `panel-backend/src/main/java/capstone/controller/credentials/CreateEvaluationRequest.java`
- **Champs**:
  - `name`: Nom de l'évaluation
  - `startDate`: Date de début
  - `endDate`: Date de fin
  - `teachingUnitCode`: Code de l'UE
  - `groupSize`: Taille des groupes (pour mode RANDOM)
  - `groupCreationMode`: RANDOM ou MANUAL
  - `referenceProjectId`: ID du projet à forker (optionnel)
  - `manualGroups`: Liste des groupes manuels (si mode MANUAL)

#### ManualGroupRequest
- **Emplacement**: `panel-backend/src/main/java/capstone/controller/credentials/ManualGroupRequest.java`
- **Champs**:
  - `groupName`: Nom du groupe
  - `studentUsernames`: Liste des usernames des étudiants

#### CreateEvaluationResponse
- **Emplacement**: `panel-backend/src/main/java/capstone/controller/credentials/CreateEvaluationResponse.java`
- **Champs**:
  - `evaluationId`: ID de l'évaluation créée
  - `evaluationName`: Nom de l'évaluation
  - `gitLabGroupUrl`: URL du groupe GitLab
  - `studentGroups`: Liste des groupes créés avec leurs projets
  - `message`: Message de confirmation

#### StudentGroupDTO
- **Emplacement**: `panel-backend/src/main/java/capstone/controller/credentials/StudentGroupDTO.java`
- **Champs**:
  - `id`: ID du groupe
  - `name`: Nom du groupe
  - `groupSize`: Taille du groupe
  - `studentUsernames`: Liste des usernames
  - `gitProjectId`: ID du projet GitLab
  - `gitProjectUrl`: URL du projet

### 4. Services

#### ProjectEvaluationService
- **Interface**: `panel-backend/src/main/java/capstone/core/service/ProjectEvaluationService.java`
- **Implémentation**: `panel-backend/src/main/java/capstone/core/service/impl/ProjectEvaluationServiceImpl.java`
- **Méthode principale**: `createEvaluationWithGroups(CreateEvaluationRequest, String teacherUsername)`
- **Fonctionnalités**:
  1. Valide l'enseignant et l'UE
  2. Récupère les étudiants inscrits
  3. Crée l'entité LabEvaluation
  4. Forme les groupes d'étudiants (aléatoire ou manuel)
  5. Crée un groupe GitLab
  6. Crée les projets GitLab (fork ou nouveau)
  7. Ajoute l'enseignant comme propriétaire
  8. Ajoute les étudiants comme développeurs
  9. Retourne la réponse avec tous les détails

#### GitLabApiService
- **Interface**: `panel-backend/src/main/java/capstone/core/service/GitLabApiService.java`
- **Implémentation**: `panel-backend/src/main/java/capstone/core/service/impl/GitLabApiServiceImpl.java`
- **Méthodes**:
  - `createGroup(String groupName, String teacherToken)`: Créer un groupe GitLab
  - `createProject(String projectName, Long gitlabGroupId, String teacherToken)`: Créer un projet
  - `forkProject(Long sourceProjectId, Long targetGroupId, String forkName, String teacherToken)`: Forker un projet
  - `addMemberToProject(Long gitlabProjectId, Long gitlabUserId, Integer accessLevel, String teacherToken)`: Ajouter un membre au projet
  - `addMemberToGroup(Long gitlabGroupId, Long gitlabUserId, Integer accessLevel, String teacherToken)`: Ajouter un membre au groupe
  - `getUserIdByUsername(String username, String teacherToken)`: Récupérer l'ID GitLab d'un utilisateur
  - `getUserIdsByUsernames(List<String> usernames, String teacherToken)`: Récupérer plusieurs IDs

**Niveaux d'accès GitLab**:
- 30 = Developer
- 40 = Maintainer
- 50 = Owner

### 5. Contrôleur REST

#### LabEvaluationController (Modifié)
- **Emplacement**: `panel-backend/src/main/java/capstone/controller/LabEvaluationController.java`
- **Nouvel endpoint**: `POST /api/labEvaluations/with-groups`
- **Authentification**: Utilise `SecurityContext` pour récupérer l'enseignant authentifié
- **Consomme**: `application/json` (CreateEvaluationRequest)
- **Produit**: `application/json` (CreateEvaluationResponse)
- **Codes de statut**:
  - 201 Created: Évaluation créée avec succès
  - 400 Bad Request: Données invalides
  - 404 Not Found: Enseignant ou UE non trouvé
  - 500 Internal Server Error: Erreur lors de la création

### 6. Configuration

#### application.properties
- **Emplacement**: `panel-backend/src/main/resources/application.properties`
- **Configuration GitLab ajoutée**:
```properties
gitlab.url=http://panel_gitlab
gitlab.api.url=http://panel_gitlab/api/v4
gitlab.token=glpat-3-GFgeUNP6jAlR75nhzX4m86MQp1OjEH.01.0w1llk3v9
```

## Utilisation de l'API

### Exemple de Requête - Formation Aléatoire

```json
POST /api/labEvaluations/with-groups
Content-Type: application/json
Authorization: Bearer <JWT_TOKEN>

{
  "name": "TP Docker et CI/CD",
  "startDate": "2024-01-15",
  "endDate": "2024-02-15",
  "teachingUnitCode": "INFO123",
  "groupSize": 3,
  "groupCreationMode": "RANDOM",
  "referenceProjectId": null
}
```

### Exemple de Requête - Formation Manuelle avec Fork

```json
POST /api/labEvaluations/with-groups
Content-Type: application/json
Authorization: Bearer <JWT_TOKEN>

{
  "name": "Projet Spring Boot",
  "startDate": "2024-01-15",
  "endDate": "2024-03-15",
  "teachingUnitCode": "INFO123",
  "groupCreationMode": "MANUAL",
  "referenceProjectId": 42,
  "manualGroups": [
    {
      "groupName": "Groupe-Alpha",
      "studentUsernames": ["etudiant1", "etudiant2", "etudiant3"]
    },
    {
      "groupName": "Groupe-Beta",
      "studentUsernames": ["etudiant4", "etudiant5"]
    }
  ]
}
```

### Exemple de Réponse

```json
{
  "evaluationId": 1,
  "evaluationName": "TP Docker et CI/CD",
  "gitLabGroupUrl": "http://panel_gitlab/info123-tp-docker-et-ci-cd",
  "studentGroups": [
    {
      "id": 1,
      "name": "Group-1",
      "groupSize": 3,
      "studentUsernames": ["etudiant1", "etudiant2", "etudiant3"],
      "gitProjectId": 10,
      "gitProjectUrl": "http://panel_gitlab/info123-tp-docker-et-ci-cd/group-1.git"
    },
    {
      "id": 2,
      "name": "Group-2",
      "groupSize": 3,
      "studentUsernames": ["etudiant4", "etudiant5", "etudiant6"],
      "gitProjectId": 11,
      "gitProjectUrl": "http://panel_gitlab/info123-tp-docker-et-ci-cd/group-2.git"
    }
  ],
  "message": "Evaluation created successfully with 2 student groups"
}
```

## Flux de Traitement

1. **Réception de la requête** via le contrôleur REST
2. **Extraction de l'enseignant** depuis le contexte de sécurité JWT
3. **Validation** de l'enseignant, de l'UE et du token GitLab
4. **Récupération des étudiants** inscrits dans l'UE
5. **Création de LabEvaluation** en base de données
6. **Formation des groupes**:
   - Mode RANDOM: Mélange et répartition automatique
   - Mode MANUAL: Utilisation des groupes fournis
7. **Création du groupe GitLab** via l'API GitLab
8. **Pour chaque groupe d'étudiants**:
   - Création ou fork du projet GitLab
   - Ajout de l'enseignant comme propriétaire
   - Ajout des étudiants comme développeurs
9. **Sauvegarde** des entités en base de données
10. **Retour de la réponse** avec tous les détails

## Points d'Attention

### Prérequis
1. L'enseignant doit avoir un token GitLab configuré dans son profil (`Teacher.token`)
2. Les étudiants doivent avoir des comptes GitLab avec le même username que dans l'application
3. L'instance GitLab doit être accessible à l'URL configurée

### Erreurs Possibles
- **400 Bad Request**: 
  - Taille de groupe invalide
  - Mode MANUAL sans groupes manuels
  - Étudiant non trouvé dans l'UE
- **404 Not Found**:
  - Enseignant non trouvé
  - UE non trouvée
  - Projet de référence non trouvé
- **500 Internal Server Error**:
  - Erreur API GitLab (groupe/projet existe déjà, token invalide, etc.)
  - Utilisateur GitLab non trouvé

### Améliorations Futures Possibles
1. **Gestion des erreurs partielles**: Si un projet échoue, annuler toute l'opération (transaction)
2. **Validation asynchrone**: Créer les projets en arrière-plan avec notification
3. **Retry logic**: Réessayer en cas d'échec temporaire de l'API GitLab
4. **Cache des IDs GitLab**: Éviter de requêter l'API pour chaque étudiant
5. **Webhooks GitLab**: Mettre à jour automatiquement le statut des pipelines
6. **Support de templates**: Utiliser des templates de projets GitLab
7. **Journalisation détaillée**: Logger toutes les interactions GitLab pour debug

## Compilation et Tests

### Compilation
```bash
cd panel-backend
./mvnw clean compile
```

### Exécution en mode dev
```bash
./mvnw quarkus:dev
```

### Tests (à implémenter)
Les tests unitaires devraient couvrir:
- Formation de groupes aléatoires
- Formation de groupes manuels
- Validation des entrées
- Gestion des erreurs
- Mock des appels GitLab API

## Résumé des Fichiers Créés/Modifiés

### Nouveaux Fichiers (12)
1. `StudentGroup.java` - Entité
2. `GroupCreationMode.java` - Enum
3. `GitLabGroup.java` - Entité
4. `StudentGroupRepository.java` - Repository
5. `GitLabGroupRepository.java` - Repository
6. `CreateEvaluationRequest.java` - DTO
7. `ManualGroupRequest.java` - DTO
8. `CreateEvaluationResponse.java` - DTO
9. `StudentGroupDTO.java` - DTO
10. `ProjectEvaluationService.java` - Interface service
11. `ProjectEvaluationServiceImpl.java` - Implémentation service
12. `GitLabApiService.java` - Interface service
13. `GitLabApiServiceImpl.java` - Implémentation service

### Fichiers Modifiés (3)
1. `GitProject.java` - Ajout de 8 champs
2. `LabEvaluation.java` - Ajout de 4 champs
3. `LabEvaluationController.java` - Ajout d'un endpoint
4. `application.properties` - Ajout de gitlab.api.url

---
*Documentation générée le 2024*
