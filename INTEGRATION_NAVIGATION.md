# Guide d'Intégration du Composant Create-Project dans la Navigation

## Ajout du Lien dans la Navigation Principale

Pour permettre aux utilisateurs d'accéder facilement au nouveau composant de création de projet, vous devez ajouter un lien dans la navigation de votre application.

### Option 1 : Ajouter dans le Header/Navbar

Si vous avez un composant de navigation (navbar), ajoutez un élément de menu :

```html
<!-- Dans votre navbar.component.html ou app.component.html -->
<nav class="navbar">
  <ul class="nav">
    <!-- Autres liens existants -->
    
    <!-- Nouveau lien pour créer un projet -->
    <li class="nav-item" *ngIf="userRole === 'TEACHER' || userRole === 'ADMIN'">
      <a class="nav-link" routerLink="/create-project" routerLinkActive="active">
        <i class="bi bi-plus-circle-fill me-2"></i>
        Créer un Projet
      </a>
    </li>
  </ul>
</nav>
```

### Option 2 : Ajouter dans la Page d'Accueil (Home)

Vous pouvez ajouter un bouton d'action dans `home.component.html` :

```html
<!-- Après le bouton "Créer une nouvelle UE" -->
<button 
  *ngIf="userRole === 'TEACHER' || userRole === 'ADMIN'"
  routerLink="/create-project" 
  type="button" 
  class="btn btn-primary d-flex align-items-center mb-3 ms-2">
  <i class="bi bi-folder-plus me-2"></i> 
  Créer un nouveau projet
</button>
```

### Option 3 : Ajouter dans Teaching Units Management

Dans `teaching-units-management.component.html`, ajoutez un bouton pour créer un projet après avoir sélectionné un module :

```html
<!-- Dans teaching-units-management.component.html -->
<div class="action-buttons mb-3">
  <button 
    routerLink="/create-project" 
    class="btn btn-success">
    <i class="bi bi-plus-circle me-2"></i>
    Créer un Projet de Développement
  </button>
</div>
```

## Exemple d'Intégration Complète dans Home Component

Ajoutez ce code après le bouton "Créer une nouvelle UE" :

```html
<!-- home.component.html -->
<!-- Après la section de création d'UE -->

<div class="action-section mb-4">
  <h5 class="mb-3">Actions rapides pour les enseignants</h5>
  <div class="d-flex gap-2 flex-wrap">
    <button 
      *ngIf="!isButtonCreateTeachingUnitActive" 
      (click)="toggleActive()" 
      type="button" 
      class="btn btn-success d-flex align-items-center">
      <i class="bi bi-plus-circle me-2"></i> 
      Créer une nouvelle UE
    </button>
    
    <button 
      *ngIf="userRole === 'TEACHER' || userRole === 'ADMIN'"
      routerLink="/create-project" 
      type="button" 
      class="btn btn-primary d-flex align-items-center">
      <i class="bi bi-folder-plus me-2"></i> 
      Créer un Projet
    </button>
  </div>
</div>
```

## Vérification du Rôle Utilisateur

Assurez-vous d'avoir la logique pour vérifier le rôle de l'utilisateur dans votre composant :

```typescript
// home.component.ts
export class HomeComponent {
  userRole: string = '';

  ngOnInit() {
    // Récupérer le rôle depuis le service d'authentification
    this.userRole = this.authService.getUserRole(); // ou depuis JWT
  }
}
```

## Style CSS Recommandé

Ajoutez ces styles pour une meilleure apparence :

```css
/* home.component.css */
.action-section {
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 1.5rem;
}

.action-section h5 {
  color: #333;
  font-weight: 600;
  margin-bottom: 1rem;
}

.action-section .btn {
  padding: 0.75rem 1.5rem;
  font-weight: 500;
  transition: all 0.2s ease;
}

.action-section .btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}
```

## Test de l'Intégration

Après avoir ajouté le lien, testez :

1. ✅ Le lien apparaît uniquement pour les enseignants/admins
2. ✅ Le routage fonctionne correctement vers `/create-project`
3. ✅ Le composant se charge sans erreurs
4. ✅ Les styles s'appliquent correctement

## URL d'Accès Direct

Une fois intégré, les utilisateurs peuvent accéder au composant via :
- Navigation : Clic sur le bouton/lien dans l'interface
- URL directe : `http://localhost:4200/create-project`

## Recommandation Finale

Pour une meilleure expérience utilisateur, ajoutez le lien à **plusieurs endroits** :

1. **Navigation principale** : Pour un accès permanent
2. **Page d'accueil** : Pour un accès rapide aux actions courantes
3. **Liste des modules** : Pour créer un projet dans le contexte d'un module

Cela permet aux enseignants d'accéder facilement à la fonctionnalité peu importe où ils se trouvent dans l'application.
