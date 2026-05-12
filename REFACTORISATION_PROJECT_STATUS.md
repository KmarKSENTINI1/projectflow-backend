# 🚀 REFACTORISATION RECOMMANDÉE : Ajouter un champ `status` à Project

## Contexte

Actuellement, le statut d'un **projet** est déterminé **indirectement** via les dates des affectations :
- **ACTIVE** = au moins une affectation avec `start_date <= today AND end_date >= today`
- **COMPLETED** = au moins une affectation avec `end_date < today`

## ❌ PROBLÈMES DE L'APPROCHE ACTUELLE

1. **Dépendance aux affectations** : Un projet n'a PAS de statut intrinsèque
2. **Logique métier éparpillée** : Calcul des dates dans les requêtes SQL/JPQL
3. **Performance** : Chaque requête doit scanner la table `affectations`
4. **Ambiguïté** : Qu'est-ce qu'un projet sans affectations ? Aucun statut clair
5. **Évolution difficile** : Ajouter des statuts comme `ON_HOLD`, `PAUSED`, `CANCELLED` nécessite des migrations
6. **Incohérence possible** : Un projet peut avoir des affectations à des statuts conflictuels

---

## ✅ SOLUTION RECOMMANDÉE : Ajouter un champ `status` à Project

### Étape 1: Créer une énumération `ProjectStatus`

```java
package com.projectflow.manager.entity;

public enum ProjectStatus {
    PENDING("En attente"),
    ACTIVE("Actif"),
    ON_HOLD("En pause"),
    COMPLETED("Terminé"),
    CANCELLED("Annulé");

    private final String displayName;

    ProjectStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

### Étape 2: Modifier l'entité `Project`

```java
@Entity
@Table(name = "projects")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    // ✅ NOUVEAU CHAMP
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status = ProjectStatus.PENDING;

    // ✅ OPTIONNEL : Ajouter des dates pour une meilleure traçabilité
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Étape 3: Migration de base de données

```sql
-- Ajouter les colonnes
ALTER TABLE projects ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
ALTER TABLE projects ADD COLUMN created_at TIMESTAMP;
ALTER TABLE projects ADD COLUMN updated_at TIMESTAMP;

-- Dériver les statuts existants à partir des affectations
UPDATE projects p SET status = 'ACTIVE' 
WHERE EXISTS (
    SELECT 1 FROM affectations a 
    WHERE a.project_id = p.id 
    AND a.start_date <= CURDATE() 
    AND a.end_date >= CURDATE()
);

UPDATE projects p SET status = 'COMPLETED' 
WHERE EXISTS (
    SELECT 1 FROM affectations a 
    WHERE a.project_id = p.id 
    AND a.end_date < CURDATE()
) AND status = 'PENDING';

UPDATE projects p SET created_at = NOW(), updated_at = NOW() WHERE created_at IS NULL;
```

### Étape 4: Simplifier les requêtes Repository

```java
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    // ✅ BEAUCOUP PLUS SIMPLE
    long countByStatus(ProjectStatus status);
    
    List<Project> findByStatus(ProjectStatus status);
    
    @Query("SELECT p FROM Project p WHERE p.status = :status")
    Page<Project> findByStatusPaginated(@Param("status") ProjectStatus status, Pageable pageable);
}
```

### Étape 5: Simplifier le Service

```java
@Override
@Transactional(readOnly = true)
public AdminDashboardDTO getAdminDashboard() {
    logger.debug("[AdminDashboard] Computing dashboard metrics...");
    
    long totalEmployees = employeeRepository.count();
    long totalProjects = projectRepository.count();
    
    // ✅ ULTRA SIMPLE ET LISIBLE
    long activeProjects = projectRepository.countByStatus(ProjectStatus.ACTIVE);
    long completedProjects = projectRepository.countByStatus(ProjectStatus.COMPLETED);
    
    logger.debug("[AdminDashboard] totalEmployees={}, totalProjects={}, activeProjects={}, completedProjects={}", 
                 totalEmployees, totalProjects, activeProjects, completedProjects);
    
    // ... reste du code
}
```

---

## 🎯 BÉNÉFICES

| Aspect | Avant | Après |
|--------|-------|-------|
| **Clarté** | Dépend des affectations | Propriété du projet |
| **Performance** | Scan table `affectations` | Simple lookup sur `status` |
| **Maintenance** | Logique métier complexe | Énumération simple |
| **Extensibilité** | Difficile d'ajouter PENDING, CANCELLED | Trivial (ajouter à l'enum) |
| **Requête DB** | `COUNT(DISTINCT project_id)` | `COUNT(status = 'ACTIVE')` |
| **Cohérence** | Peut y avoir des inconsistances | Donnée de référence unique |

---

## 📋 PLAN D'IMPLÉMENTATION

### Phase 1: Préparation (0 risque)
1. Créer l'énumération `ProjectStatus`
2. Ajouter le champ `status` à `Project` (avec migration)
3. Appliquer la migration DB

### Phase 2: Transition (low risque)
1. Garder les anciennes méthodes de calcul par affectation
2. Mettre à jour les nouvelles méthodes pour utiliser `status`
3. Tester les deux en parallèle

### Phase 3: Finalisation
1. Supprimer les anciennes méthodes
2. Documenter le nouveau comportement

---

## 🧪 Tests pour la refactorisation

```java
@Test
void testProjectStatusSimplification() {
    // Avant
    long activeProjects = affectationRepository.countActiveProjects(); // Complexe
    
    // Après
    long activeProjects = projectRepository.countByStatus(ProjectStatus.ACTIVE); // Simple
    
    assertThat(activeProjects).isEqualTo(expectedValue);
}
```

---

## ⚙️ Mise à jour des DTOs (optionnel mais recommandé)

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private ProjectStatus status;  // ✅ NOUVEAU
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

## 🎬 CONCLUSION

L'ajout d'un champ `status` :
- **Clarifie** la modélisation des données
- **Simplifie** les requêtes SQL
- **Améliore** les performances
- **Facilite** l'évolution future
- **Réduit** la complexité du code métier

**Recommandation** : Implémenter cette refactorisation dans le prochain sprint (effort minimal, gain énorme).
