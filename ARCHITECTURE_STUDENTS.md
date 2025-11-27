# Architecture - Gestion des Étudiants dans les Unités d'Enseignement

## 🏗️ Architecture Globale

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (Angular)                        │
│  - teaching-units-management component                          │
│  - Formulaires d'ajout d'étudiants                             │
│  - Listes d'étudiants                                           │
└────────────────────────┬────────────────────────────────────────┘
                         │ HTTP REST
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Backend REST API (Quarkus)                     │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │        TeachingUnitController                             │  │
│  │  - GET    /api/teachingUnits/{code}/students             │  │
│  │  - POST   /api/teachingUnits/{code}/students/{username}  │  │
│  │  - POST   /api/teachingUnits/{code}/students/bulk        │  │
│  │  - DELETE /api/teachingUnits/{code}/students/{username}  │  │
│  └─────────────────────┬────────────────────────────────────┘  │
│                        │                                         │
│  ┌─────────────────────┴────────────────────────────────────┐  │
│  │              Service Layer                                │  │
│  │  ┌─────────────────────┐  ┌──────────────────────────┐  │  │
│  │  │ TeachingUnitService │  │   UsersService           │  │  │
│  │  │ - getUsers()        │  │ - addUserToTeachingUnit()│  │  │
│  │  │ - findByCode()      │  │ - removeUser...()        │  │  │
│  │  └─────────────────────┘  │ - saveStudents...()      │  │  │
│  │                            └──────────────────────────┘  │  │
│  └─────────────────────┬────────────────────────────────────┘  │
│                        │                                         │
│  ┌─────────────────────┴────────────────────────────────────┐  │
│  │           Repository Layer (JPA)                          │  │
│  │  ┌──────────────────────┐  ┌─────────────────────────┐  │  │
│  │  │TeachingUnitRepository│  │   UsersRepository       │  │  │
│  │  └──────────────────────┘  └─────────────────────────┘  │  │
│  └─────────────────────┬────────────────────────────────────┘  │
└────────────────────────┼────────────────────────────────────────┘
                         │ JPA/Hibernate
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Database (PostgreSQL/MySQL)                    │
│                                                                   │
│  ┌──────────────┐       ┌────────────────────┐                  │
│  │TEACHING_UNIT │       │      USERS         │                  │
│  │  - code (PK) │       │  - id (PK)         │                  │
│  │  - name      │       │  - username        │                  │
│  └──────────────┘       │  - firstname       │                  │
│         │               │  - lastname        │                  │
│         │               │  - password        │                  │
│         │               │  - user_type       │                  │
│         │               │  - number (Student)│                  │
│         │               └────────────────────┘                  │
│         │                         │                              │
│         └─────────┬───────────────┘                              │
│                   │                                              │
│         ┌─────────▼─────────────────┐                           │
│         │ USER_TEACHING_UNITS       │                           │
│         │  - user_id (FK)           │                           │
│         │  - teaching_unit_code (FK)│                           │
│         └───────────────────────────┘                           │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Flux de Données

### Scénario 1 : Ajouter des Étudiants en Masse

```
1. Client (Frontend/curl)
   │
   │ POST /api/teachingUnits/INFO101/students/bulk
   │ Body: [{ username, firstname, lastname, number, password }, ...]
   │
   ▼
2. TeachingUnitController.addStudentsToTeachingUnit()
   │
   │ Validation du code de l'unité
   │
   ▼
3. UsersService.saveStudentsWithTeachingUnit()
   │
   │ Pour chaque étudiant:
   │   - Vérifier si l'utilisateur existe
   │   - Créer l'étudiant si nécessaire
   │   - Ajouter à l'unité d'enseignement
   │
   ▼
4. UsersRepository & TeachingUnitRepository
   │
   │ INSERT/UPDATE dans la base de données
   │ INSERT dans user_teaching_units
   │
   ▼
5. Réponse au Client
   { "message": "Students added successfully", "count": 3 }
```

### Scénario 2 : Récupérer la Liste des Étudiants

```
1. Client
   │
   │ GET /api/teachingUnits/INFO101/students
   │
   ▼
2. TeachingUnitController.getStudents()
   │
   ▼
3. TeachingUnitService.getUsers()
   │
   │ Récupère l'unité d'enseignement
   │ Récupère tous les utilisateurs liés
   │
   ▼
4. Filtrage dans le Controller
   │
   │ .filter(user -> user instanceof Student)
   │ Transformation en UserCredentials
   │
   ▼
5. Réponse au Client
   [
     { username, firstname, lastname, number },
     ...
   ]
```

---

## 🗂️ Structure des Entités

### TeachingUnit Entity
```java
@Entity
public class TeachingUnit {
    @Id
    private String code;
    private String name;
    
    @ManyToMany(mappedBy = "teachingUnits")
    private Collection<Users> users;
    
    @OneToMany(mappedBy = "teachingUnit")
    private Collection<LabEvaluation> labEvaluations;
}
```

### Users Entity (Abstract)
```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
public abstract class Users {
    @Id
    @GeneratedValue
    private Long id;
    private String username;
    private String firstname;
    private String lastname;
    private String password;
    
    @ManyToMany
    @JoinTable(name = "user_teaching_units")
    private Collection<TeachingUnit> teachingUnits;
}
```

### Student Entity
```java
@Entity
@DiscriminatorValue("Student")
public class Student extends Users {
    @Column(unique = true)
    private String number;
}
```

---

## 📡 Endpoints REST

### GET /api/teachingUnits/{code}/students
**Description :** Récupère uniquement les étudiants (pas les enseignants)

**Réponse :**
```json
[
  {
    "username": "alice.martin",
    "firstname": "Alice",
    "lastname": "Martin",
    "number": "2024001"
  }
]
```

### POST /api/teachingUnits/{code}/students/bulk
**Description :** Ajoute plusieurs étudiants en une seule requête

**Request Body :**
```json
[
  {
    "username": "alice.martin",
    "firstname": "Alice",
    "lastname": "Martin",
    "number": "2024001",
    "password": "alice123"
  }
]
```

### POST /api/teachingUnits/{code}/students/{username}
**Description :** Ajoute un étudiant existant à l'unité

### DELETE /api/teachingUnits/{code}/students/{username}
**Description :** Retire un étudiant de l'unité

---

## 🔐 Sécurité

### Données Sensibles Filtrées
- ❌ **Jamais retourné :** `password`, `gitlabToken`
- ✅ **Retourné pour étudiants :** `username`, `firstname`, `lastname`, `number`
- ✅ **Retourné pour enseignants :** `username`, `firstname`, `lastname`, `token`

### Validation
- Vérification de l'existence de l'unité d'enseignement
- Vérification de l'existence de l'utilisateur
- Gestion des erreurs avec codes HTTP appropriés (404, 409, etc.)

---

## 📦 Technologies Utilisées

- **Backend Framework :** Quarkus (Jakarta EE)
- **ORM :** Hibernate / JPA
- **Database :** PostgreSQL ou MySQL
- **REST :** JAX-RS (RESTEasy)
- **Dependency Injection :** CDI (Jakarta Inject)
- **Logging :** SLF4J + Logback
- **Build Tool :** Maven

---

## 🚀 Évolutions Futures

1. **Pagination**
   - Ajouter `@QueryParam("page")` et `@QueryParam("size")`
   - Retourner un objet avec `data`, `total`, `page`, `size`

2. **Recherche et Filtres**
   - GET /api/teachingUnits/{code}/students?search=martin
   - GET /api/teachingUnits/{code}/students?sortBy=lastname

3. **Export**
   - GET /api/teachingUnits/{code}/students/export?format=csv
   - GET /api/teachingUnits/{code}/students/export?format=excel

4. **Import depuis fichier**
   - POST /api/teachingUnits/{code}/students/import
   - Multipart/form-data avec fichier CSV

5. **Statistiques**
   - GET /api/teachingUnits/{code}/stats
   - Retourner nombre d'étudiants, taux de présence, etc.

---

## 🎓 Relation Many-to-Many

La relation entre `Users` et `TeachingUnit` est de type **Many-to-Many** :

- Un **étudiant** peut être inscrit à **plusieurs unités d'enseignement**
- Une **unité d'enseignement** peut avoir **plusieurs étudiants**

Cette relation est matérialisée par la table de jointure `user_teaching_units`.

**Avantages :**
- Flexibilité : un étudiant peut suivre plusieurs cours
- Pas de duplication : les données utilisateur sont stockées une seule fois
- Performance : requêtes optimisées avec JPA

---

## 📝 Notes de Développement

### Service Layer
Les nouveaux endpoints utilisent les services existants :
- `TeachingUnitService.getUsers()` - récupère tous les utilisateurs d'une unité
- `UsersService.addUserToTeachingUnit()` - ajoute un utilisateur à une unité
- `UsersService.saveStudentsWithTeachingUnit()` - crée et inscrit plusieurs étudiants

### Controller Layer
Le controller gère :
- La validation des entrées
- La transformation des entités en DTO (UserCredentials)
- Le filtrage (étudiants vs enseignants)
- La gestion des erreurs et codes HTTP

### Repository Layer
Aucune modification nécessaire - utilise les repositories existants via les services.
