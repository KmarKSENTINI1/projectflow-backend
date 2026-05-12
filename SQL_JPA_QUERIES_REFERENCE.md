# 📊 Dashboard Bug Fix - SQL & JPA Queries Reference

## Summary of Queries

### Query 1: Count Active Projects (Global)

**Problem**: Need to count **distinct projects** where at least one affectation is currently active.

**SQL (Native)**:
```sql
SELECT COUNT(DISTINCT a.project_id) 
FROM affectations a 
WHERE a.start_date <= CURDATE() 
  AND a.end_date >= CURDATE();
```

**Spring Data JPA (JPQL)**:
```java
@Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
       "WHERE a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
long countActiveProjects();
```

**Use Case**: Admin dashboard - display number of currently active projects

**Performance**: O(n) on affectations table with index on (start_date, end_date, project_id)

---

### Query 2: Count Completed Projects (Global)

**Problem**: Need to count **distinct projects** where all affectations have ended.

**SQL (Native)**:
```sql
SELECT COUNT(DISTINCT a.project_id) 
FROM affectations a 
WHERE a.end_date < CURDATE();
```

**Spring Data JPA (JPQL)**:
```java
@Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
       "WHERE a.endDate < CURRENT_DATE")
long countCompletedProjects();
```

**Use Case**: Admin dashboard - display number of completed projects

**Why `DISTINCT`?**: A project can have multiple affectations (multiple employees). Without DISTINCT, we'd count the same project multiple times.

**Example**:
```
Affectations:
- Project 1, Employee 1, end_date=2026-03-31 (COMPLETED)
- Project 1, Employee 2, end_date=2026-03-31 (COMPLETED)  ← Same project!

Result:
- Without DISTINCT: 2
- With DISTINCT: 1  ✅ CORRECT
```

---

### Query 3: Count Active Projects for Specific Employee

**Problem**: Need to count **distinct active projects** assigned to a specific employee.

**SQL (Native)**:
```sql
SELECT COUNT(DISTINCT a.project_id) 
FROM affectations a 
WHERE a.employee_id = ? 
  AND a.start_date <= CURDATE() 
  AND a.end_date >= CURDATE();
```

**Spring Data JPA (JPQL)**:
```java
@Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
       "WHERE a.employee.id = :employeeId " +
       "AND a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
long countActiveProjectsForEmployee(@Param("employeeId") Long employeeId);
```

**Use Case**: Employee dashboard - show count of active project assignments

**Note**: An employee might be assigned to the same project multiple times (e.g., different date ranges), so DISTINCT is still needed.

---

### Query 4: Fetch Active Project Entities for Employee

**Problem**: Need to retrieve the **actual Project objects** (not just count) for an employee's active assignments.

**SQL (Native)**:
```sql
SELECT DISTINCT p.* 
FROM projects p 
INNER JOIN affectations a ON p.id = a.project_id 
WHERE a.employee_id = ? 
  AND a.start_date <= CURDATE() 
  AND a.end_date >= CURDATE();
```

**Spring Data JPA (JPQL)**:
```java
@Query("SELECT DISTINCT a.project FROM Affectation a " +
       "WHERE a.employee.id = :employeeId " +
       "AND a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
List<Project> findActiveProjectsByEmployeeId(@Param("employeeId") Long employeeId);
```

**Use Case**: Employee dashboard - list all active projects with details

**Performance Consideration**: Use `DISTINCT` to avoid duplicates (though ERM deduplicates at entity level)

---

## Query Analysis & Performance

### Date Filtering Strategy

**Current Date Logic**:
- MySQL/H2: `CURDATE()` returns today's date (00:00:00)
- JPQL: `CURRENT_DATE` 
- Java: `LocalDate.now()`

**Equivalence**:
```
start_date <= TODAY     = Affectation has started
end_date >= TODAY       = Affectation hasn't ended yet
start_date <= TODAY AND end_date >= TODAY = Affectation is ACTIVE NOW
```

### Optimization Recommendations

1. **Add Database Index**:
```sql
CREATE INDEX idx_affectation_dates ON affectations(start_date, end_date);
CREATE INDEX idx_affectation_project ON affectations(project_id);
CREATE INDEX idx_affectation_employee ON affectations(employee_id);
```

2. **Use DISTINCT at DB Level** (not in application):
```java
// ✅ GOOD - DB handles deduplication
SELECT COUNT(DISTINCT a.project.id) ...

// ❌ WRONG - App would handle duplicates (inefficient)
SELECT a.project.id ...  // then dedupe in Java
```

3. **Use JPQL over Native SQL** (for portability):
- More testable
- Handles entity mapping automatically
- Dialect-agnostic

---

## Test Data Scenarios

### Scenario A: No Completed Projects
```sql
INSERT INTO affectations (employee_id, project_id, start_date, end_date) VALUES
(1, 1, '2026-04-20', '2026-05-30'),  -- ACTIVE
(2, 2, '2026-04-15', '2026-06-15');  -- ACTIVE

-- Query Result:
SELECT COUNT(DISTINCT project_id) FROM affectations 
WHERE end_date < CURDATE();  -- Result: 0 ✅
```

### Scenario B: One Completed Project
```sql
INSERT INTO affectations (employee_id, project_id, start_date, end_date) VALUES
(1, 1, '2026-01-01', '2026-03-31'),  -- COMPLETED
(2, 2, '2026-04-15', '2026-06-15');  -- ACTIVE

-- Query Result:
SELECT COUNT(DISTINCT project_id) FROM affectations 
WHERE end_date < CURDATE();  -- Result: 1 ✅
```

### Scenario C: Same Project with Multiple Affectations
```sql
INSERT INTO affectations (employee_id, project_id, start_date, end_date) VALUES
(1, 1, '2026-01-01', '2026-03-31'),  -- COMPLETED
(2, 1, '2026-01-01', '2026-03-31');  -- COMPLETED (same project)

-- Without DISTINCT: 2 (WRONG)
SELECT COUNT(project_id) FROM affectations WHERE end_date < CURDATE();

-- With DISTINCT: 1 (CORRECT) ✅
SELECT COUNT(DISTINCT project_id) FROM affectations WHERE end_date < CURDATE();
```

---

## Before vs After

### BEFORE (Buggy Code)
```java
long completedProjects = Math.min(totalProjects / 3, 1); // ❌ Always returns 1
```
**Problems**: Arbitrary calculation, no date logic, always wrong

### AFTER (Fixed Code)
```java
long completedProjects = affectationRepository.countCompletedProjects();
// Executes: SELECT COUNT(DISTINCT project_id) FROM affectations WHERE end_date < TODAY
```
**Benefits**: 
- ✅ Real calculation based on actual dates
- ✅ Correct even if 0, 1, or N projects completed
- ✅ Centralized in repository (DRY principle)
- ✅ Testable and maintainable

---

## Implementation Checklist

- [x] Create count methods in Repository
- [x] Use COUNT(DISTINCT project_id) in queries
- [x] Filter by dates (start_date, end_date)
- [x] Handle employee-specific queries
- [x] Add logging for debugging
- [x] Write comprehensive tests
- [x] Validate with real data
- [x] Add SQL equivalents to documentation

---

## Related Files

- [AffectationRepository.java](../backend/src/main/java/com/projectflow/manager/repository/AffectationRepository.java)
- [DashboardServiceImpl.java](../backend/src/main/java/com/projectflow/manager/service/dashboard/DashboardServiceImpl.java)
- [DashboardServiceImplTest.java](../backend/src/test/java/com/projectflow/manager/service/dashboard/DashboardServiceImplTest.java)
