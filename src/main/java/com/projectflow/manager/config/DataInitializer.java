package com.projectflow.manager.config;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import com.projectflow.manager.entity.Affectation;
import com.projectflow.manager.entity.Category;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.Role;
import com.projectflow.manager.repository.AffectationRepository;
import com.projectflow.manager.repository.CategoryRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.repository.ProjectRepository;

@Configuration
public class DataInitializer {

        private static final Logger log = Logger.getLogger(DataInitializer.class.getName());

    private final CategoryRepository categoryRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final AffectationRepository affectationRepository;
    private final PasswordEncoder passwordEncoder;

        public DataInitializer(CategoryRepository categoryRepository,
                                                   EmployeeRepository employeeRepository,
                                                   ProjectRepository projectRepository,
                                                   AffectationRepository affectationRepository,
                                                   PasswordEncoder passwordEncoder) {
                this.categoryRepository = categoryRepository;
                this.employeeRepository = employeeRepository;
                this.projectRepository = projectRepository;
                this.affectationRepository = affectationRepository;
                this.passwordEncoder = passwordEncoder;
        }

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            Category it = categoryRepository.findByName("IT")
                                        .orElseGet(() -> {
                                                Category category = new Category();
                                                category.setName("IT");
                                                return categoryRepository.save(category);
                                        });

            Category marketing = categoryRepository.findByName("Marketing")
                                        .orElseGet(() -> {
                                                Category category = new Category();
                                                category.setName("Marketing");
                                                return categoryRepository.save(category);
                                        });

            Employee admin = employeeRepository.findByEmail("admin@projectflow.com")
                                        .map(existing -> {
                                                existing.setName("System Admin");
                                                existing.setEmail("admin@projectflow.com");
                                                existing.setPassword(passwordEncoder.encode("Admin@123"));
                                                existing.setRole(Role.ADMIN);
                                                existing.setCategory(it);
                                                return employeeRepository.save(existing);
                                        })
                                        .orElseGet(() -> {
                                                Employee employee = new Employee();
                                                employee.setName("System Admin");
                                                employee.setEmail("admin@projectflow.com");
                                                employee.setPassword(passwordEncoder.encode("Admin@123"));
                                                employee.setRole(Role.ADMIN);
                                                employee.setCategory(it);
                                                return employeeRepository.save(employee);
                                        });

            Employee employee = employeeRepository.findByEmail("employee@projectflow.com")
                                        .map(existing -> {
                                                existing.setName("Standard Employee");
                                                existing.setEmail("employee@projectflow.com");
                                                existing.setPassword(passwordEncoder.encode("Employee@123"));
                                                existing.setRole(Role.EMPLOYEE);
                                                existing.setCategory(marketing);
                                                return employeeRepository.save(existing);
                                        })
                                        .orElseGet(() -> {
                                                Employee employeeEntity = new Employee();
                                                employeeEntity.setName("Standard Employee");
                                                employeeEntity.setEmail("employee@projectflow.com");
                                                employeeEntity.setPassword(passwordEncoder.encode("Employee@123"));
                                                employeeEntity.setRole(Role.EMPLOYEE);
                                                employeeEntity.setCategory(marketing);
                                                return employeeRepository.save(employeeEntity);
                                        });

            Project projectA = projectRepository.findAll().stream()
                    .filter(project -> "Project Alpha".equalsIgnoreCase(project.getName()))
                    .findFirst()
                                        .orElseGet(() -> {
                                                Project project = new Project();
                                                project.setName("Project Alpha");
                                                project.setDescription("Primary strategic initiative");
                                                return projectRepository.save(project);
                                        });

            projectRepository.findAll().stream()
                    .filter(project -> "Project Beta".equalsIgnoreCase(project.getName()))
                    .findFirst()
                                        .orElseGet(() -> {
                                                Project project = new Project();
                                                project.setName("Project Beta");
                                                project.setDescription("Secondary delivery track");
                                                return projectRepository.save(project);
                                        });

            if (!affectationRepository.existsByEmployeeIdAndProjectIdAndStartDate(employee.getId(), projectA.getId(), LocalDate.now())) {
                                Affectation affectation = new Affectation();
                                affectation.setEmployee(employee);
                                affectation.setProject(projectA);
                                affectation.setStartDate(LocalDate.now());
                                affectation.setEndDate(LocalDate.now().plusMonths(3));
                                affectationRepository.save(affectation);
            }

                        migrateLegacyPlainTextPasswords();

                        log.info("Data initialization completed. Default admin email: admin@projectflow.com");
        };
    }

        private void migrateLegacyPlainTextPasswords() {
                List<Employee> employees = employeeRepository.findAll();
                int migratedCount = 0;

                for (Employee employee : employees) {
                        String storedPassword = employee.getPassword();
                        if (!StringUtils.hasText(storedPassword) || isBcryptHash(storedPassword)) {
                                continue;
                        }

                        employee.setPassword(passwordEncoder.encode(storedPassword));
                        employeeRepository.save(employee);
                        migratedCount++;
                }

                if (migratedCount > 0) {
                        log.info("Migrated " + migratedCount + " legacy plaintext password(s) to BCrypt.");
                }
        }

        private boolean isBcryptHash(String value) {
                return value != null && value.matches("^\\$2[aby]\\$.{56}$");
        }
}
