# SOLID Principles with Spring Boot, JDBC & JPA - Profile-Based Activation

## 📚 Overview

This project demonstrates **SOLID principles** implementation in a **Spring Boot** application using **Spring Profiles** to dynamically select between **JDBC** and **JPA** data access patterns at runtime. The profile-based approach provides a clean, production-ready way to switch between implementations without code changes.

**Key Feature:** Selection between JDBC and JPA is based on **Spring Boot Profile Activation** 🎯

---

## 🎯 Project Highlights

- ✅ Spring Boot 3.4.x with Jakarta Persistence API
- ✅ **Profile-Based Bean Activation** (`@Profile` annotation)
- ✅ Dynamic selection of JDBC or JPA implementations
- ✅ Zero-code switching between data access patterns
- ✅ Dependency Injection with Loose Coupling
- ✅ Repository Pattern with Strategy Design Pattern
- ✅ Custom Exception Handling
- ✅ Clean Architecture & Separation of Concerns
- ✅ Transaction Management with `@Transactional`

---

## 🔑 Core Concept: Profile-Based Activation

### **Why Use Profiles?**

Instead of using `@Qualifier` strings or manual selection, this project uses **Spring Profiles** for elegant, configuration-driven switching:

```properties
# application.properties
spring.profiles.active=jpaRepo
# or
spring.profiles.active=jdbcRepo
```

**Benefits:**
- ✅ Environment-specific configuration (dev, test, prod)
- ✅ No code changes required to switch implementations
- ✅ Clear, declarative bean selection
- ✅ Easy testing with different profiles
- ✅ Production-ready approach

---

## 📁 Project Structure

```
src/main/java/com/pr/
├── MyDataApplication.java           ← @SpringBootApplication
│                                      @ComponentScan
│                                      @EntityScan
│
├── entity/
│   └── UserEntity.java              ← JPA Entity
│
├── exception/
│   └── UserRepositoryException.java  ← Custom Exception
│
├── mapper/
│   └── UserRowMapper.java            ← JDBC Row Mapping
│
├── repo/
│   ├── UserRepository.java           ← Repository Interface
│   ├── JDBCUserRepository.java       ← JDBC (@Profile("jdbcRepo"))
│   └── JPAUserRepository.java        ← JPA (@Profile("jpaRepo"))
│
├── service/
│   └── UserService.java              ← Business Logic (@Service)
│
└── vo/
    └── UserVO.java                   ← Value Object

src/main/resources/
├── application.properties             ← Spring Boot Configuration
├── application-jpaRepo.properties    ← Profile-specific (optional)
└── application-jdbcRepo.properties   ← Profile-specific (optional)
```

---

## 🎓 SOLID Principles Implementation

### **1. S - Single Responsibility Principle (SRP)** ✅ 9/10

**Definition:** Each class should have only one reason to change.

#### How It's Applied:

| Class | Single Responsibility |
|-------|------|
| `UserEntity` | JPA entity mapping only |
| `UserVO` | Data transfer only |
| `UserRowMapper` | JDBC row mapping only |
| `UserRepositoryException` | Exception handling only |
| `JDBCUserRepository` | JDBC data access only (activated via @Profile) |
| `JPAUserRepository` | JPA data access only (activated via @Profile) |
| `UserService` | Business logic orchestration |

#### Code Example:
```java
// ✓ Good: Each class has single responsibility
@Repository
@Profile("jdbcRepo")  // Only active when this profile is enabled
public class JDBCUserRepository implements UserRepository {
    // JDBC-specific implementation
}

@Repository
@Profile("jpaRepo")   // Only active when this profile is enabled
public class JPAUserRepository implements UserRepository {
    // JPA-specific implementation
}
```

---

### **2. O - Open/Closed Principle (OCP)** ✅ 8/10

**Definition:** Classes should be open for extension, closed for modification.

#### How It's Applied:

**Profile-Based Repository Selection:**
```java
// Repository Interface (closed for modification)
public interface UserRepository {
    void saveUser();
    List<UserVO> getUsers();
}

// Multiple implementations (open for extension)
@Repository
@Profile("jdbcRepo")
public class JDBCUserRepository implements UserRepository { }

@Repository
@Profile("jpaRepo")
public class JPAUserRepository implements UserRepository { }

// Service (depends on interface, not implementation)
@Service
public class UserService {
    private final UserRepository repo;  // Works with any profile
}
```

#### Adding New Implementation (e.g., MongoDB):
```java
@Repository
@Profile("mongoRepo")  // New profile without modifying existing code
public class MongoUserRepository implements UserRepository {
    // MongoDB implementation
}

// Update application.properties:
// spring.profiles.active=mongoRepo
```

**Benefit:** Extend functionality without modifying existing code!

---

### **3. L - Liskov Substitution Principle (LSP)** ✅ 9/10

**Definition:** Derived classes must be substitutable without breaking behavior.

#### How It's Applied:

```java
// Both implementations are seamlessly interchangeable
// The service doesn't know which profile is active
@Service
public class UserService {
    private final UserRepository repo;  // Interface abstraction
    
    // Same method works regardless of active profile
    public List<UserVO> getUsers() {
        return repo.getUsers();
    }
}

// Switch profile in application.properties without changing Java code
// spring.profiles.active=jpaRepo  → Uses JPAUserRepository
// spring.profiles.active=jdbcRepo → Uses JDBCUserRepository
```

**Benefit:** Seamless switching without violating Liskov principle.

---

### **4. I - Interface Segregation Principle (ISP)** ✅ 8/10

**Definition:** Clients should not depend on interfaces they don't use.

#### How It's Applied:

```java
// ✓ Lean, focused interface
public interface UserRepository {
    void saveUser();
    List<UserVO> getUsers();
}

// ��� Service only depends on what it needs
@Service
public class UserService {
    private final UserRepository repo;  // Only these two methods
    
    public List<UserVO> getUsers() {
        return repo.getUsers();
    }
}
```

---

### **5. D - Dependency Inversion Principle (DIP)** ✅ 9/10

**Definition:** Depend on abstractions, not concrete implementations.

#### How It's Applied:

```java
// High-level module depends on abstraction
@Service
public class UserService {
    private final UserRepository repo;  // Interface, not implementation
    
    // Spring automatically injects the active profile's bean
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
}

// Low-level modules implement the interface
@Repository
@Profile("jpaRepo")
public class JPAUserRepository implements UserRepository { }

@Repository
@Profile("jdbcRepo")
public class JDBCUserRepository implements UserRepository { }

// Spring manages which implementation to inject based on active profile
```

---

## 🔌 Profile-Based Bean Activation (Core Feature)

### **How `@Profile` Works:**

```java
// Only instantiated when "jpaRepo" profile is active
@Repository
@Profile("jpaRepo")
public class JPAUserRepository implements UserRepository {
    @PersistenceContext
    private EntityManager em;
    // JPA-specific code
}

// Only instantiated when "jdbcRepo" profile is active
@Repository
@Profile("jdbcRepo")
public class JDBCUserRepository implements UserRepository {
    private final JdbcTemplate jdbcTemplate;
    // JDBC-specific code
}
```

### **Activating Profiles:**

**Method 1: application.properties (Recommended)**
```properties
spring.profiles.active=jpaRepo
# or
spring.profiles.active=jdbcRepo
```

**Method 2: application-profile.properties**
```properties
# Create application-jpaRepo.properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Create application-jdbcRepo.properties
spring.datasource.max-idle=10
```

**Method 3: Command Line**
```bash
java -jar app.jar --spring.profiles.active=jpaRepo
# or
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=jdbcRepo"
```

**Method 4: Environment Variable**
```bash
export SPRING_PROFILES_ACTIVE=jpaRepo
```

---

## 🏗️ Architecture Diagram

```
┌──────────────────────────────────────────────┐
│  Spring Boot Application                     │
│  (Profile Activation)                        │
└──────────────┬───────────────────────────────┘
               │
         spring.profiles.active
               │
        ┌──────┴──────┐
        │             │
┌───────▼──────┐  ┌──▼──────────┐
│ Profile:     │  │ Profile:    │
│ jpaRepo      │  │ jdbcRepo    │
└───────┬──────┘  └──┬──────────┘
        │            │
┌───────▼────────────▼──────┐
│ Spring Component Scanning │
│ (@ComponentScan)          │
└───────┬────────────────────┘
        │
┌───────▼───────────────────────┐
│ Bean Instantiation            │
│ Only active profile's beans   │
│ are created                   │
└───────┬───────────────────────┘
        │
    JPAUserRepository OR JDBCUserRepository
        │
    UserService (uses active bean)
        │
    MyDataApplication
```

---

## 🔐 How Profile Selection Works

### **Application Flow:**

```
1. Spring Boot starts
   ↓
2. Reads application.properties
   → spring.profiles.active=jpaRepo
   ↓
3. Component scanning begins
   (@ComponentScan, @ComponentScan(basePackages={"com.pr"}))
   ↓
4. Evaluates @Profile annotations
   → JPAUserRepository: @Profile("jpaRepo") ✅ ACTIVE
   → JDBCUserRepository: @Profile("jdbcRepo") ❌ NOT ACTIVE
   ↓
5. Instantiates only active profile's beans
   → Creates JPAUserRepository bean
   → Skips JDBCUserRepository bean
   ↓
6. Dependency Injection
   → Injects JPAUserRepository into UserService
   ↓
7. Service ready to use with JPA implementation
```

---

## 🚀 Getting Started

### **Prerequisites**

- Java 17+
- Maven 3.8+
- PostgreSQL 12+
- Spring Boot 3.4.12

### **Installation**

1. **Clone the repository:**
```bash
git clone https://github.com/rahulshivsharan/solidPatternsSpringBootJdbcJpa02.git
cd solidPatternsSpringBootJdbcJpa02
```

2. **Setup Database:**
```sql
CREATE TABLE userstbl (
    id INTEGER PRIMARY KEY,
    username VARCHAR(100),
    password VARCHAR(100)
);

INSERT INTO userstbl VALUES 
(1, 'rahul', 'password1'),
(2, 'john', 'password2'),
(3, 'jane', 'password3');
```

3. **Update configuration** (src/main/resources/application.properties):
```properties
spring.profiles.active=jpaRepo  # or jdbcRepo

spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

4. **Build and run:**
```bash
mvn clean install
mvn spring-boot:run
```

### **Switch Between Profiles:**

To switch from JPA to JDBC:
```properties
# In application.properties, change:
spring.profiles.active=jdbcRepo
```

**That's it!** No code changes needed!

---

## 📊 Configuration Examples

### **Running with JPA (Default):**

```bash
# application.properties
spring.profiles.active=jpaRepo

# Run
mvn spring-boot:run

# Output:
# ---- Fetching user data -----
# User Id '1', User name 'rahul', user password 'password1'
# User Id '2', User name 'john', user password 'password2'
# User Id '3', User name 'jane', user password 'password3'
```

### **Running with JDBC:**

```bash
# application.properties
spring.profiles.active=jdbcRepo

# Run
mvn spring-boot:run

# Output:
# ---- Fetching user data -----
# User Id '1', User name 'rahul', user password 'password1'
# User Id '2', User name 'john', user password 'password2'
# User Id '3', User name 'jane', user password 'password3'
```

**Same output, different implementation!** This is the power of SOLID + Profiles.

---

## 💻 Code Examples

### **Profile-Based Repository Declaration:**

```java
// JDBC Implementation (Only active when profile="jdbcRepo")
@Repository
@Profile("jdbcRepo")
public class JDBCUserRepository implements UserRepository {
    
    private final JdbcTemplate jdbcTemplate;
    
    public JDBCUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    @Override
    public List<UserVO> getUsers() {
        try {
            String sql = "select id, username, password from userstbl";
            return jdbcTemplate.query(sql, new UserRowMapper());
        } catch(Exception e) {
            throw new UserRepositoryException("Failed to fetch users", e);
        }
    }
}

// JPA Implementation (Only active when profile="jpaRepo")
@Repository
@Profile("jpaRepo")
public class JPAUserRepository implements UserRepository {
    
    @PersistenceContext
    private EntityManager em;
    
    @Override
    public List<UserVO> getUsers() {
        try {
            TypedQuery<UserEntity> query = em.createQuery(
                "select u from UserEntity u", 
                UserEntity.class
            );
            List<UserEntity> userList = query.getResultList();
            
            return userList.stream()
                .map(UserVO::new)
                .collect(Collectors.toList());
        } catch(Exception e) {
            throw new UserRepositoryException("Failed to fetch users", e);
        }
    }
}
```

### **Profile-Agnostic Service:**

```java
@Service
public class UserService {
    
    private final UserRepository repo;
    
    // Spring auto-injects the active profile's bean
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
    
    @Transactional
    public List<UserVO> getUsers() {
        return repo.getUsers();  // Works with JDBC or JPA
    }
}
```

### **Profile Selection in Configuration:**

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.pr"})
@EntityScan(basePackages = {"com.pr.entity"})
public class MyDataApplication implements CommandLineRunner {
    
    private final UserService service;
    
    public MyDataApplication(UserService service) {
        this.service = service;  // Receives bean from active profile
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("---- Fetching user data -----");
        service.getUsers().forEach(System.out::println);
    }
    
    public static void main(String[] args) {
        SpringApplication.run(MyDataApplication.class, args);
    }
}
```

---

## 🎨 Design Patterns Used

| Pattern | Class/Annotation | Purpose |
|---------|---|---------|
| **Strategy** | `UserRepository` + implementations | Multiple data access strategies |
| **Dependency Injection** | Spring `@Autowired` | Loose coupling via Spring |
| **Profile Pattern** | `@Profile` | Conditional bean registration |
| **Data Transfer Object** | `UserVO` | Transfer data between layers |
| **Row Mapper** | `UserRowMapper` | JDBC result mapping |
| **Exception Wrapping** | `UserRepositoryException` | Custom exceptions |
| **Repository** | `*Repository` | Data access abstraction |
| **Service** | `UserService` | Business logic layer |

---

## ✅ SOLID Compliance Scorecard

```
┌──────────────────────────────────────────┐
│ SOLID Principles Assessment              │
├──────────────────────────────────────────┤
│ S - Single Responsibility      ████████████░░ 9/10
│ O - Open/Closed                ████████░░░░░ 8/10
│ L - Liskov Substitution        ████████████░░ 9/10
│ I - Interface Segregation      ████████░░░░░ 8/10
│ D - Dependency Inversion       ████████████░░ 9/10
├──────────────────────────────────────────┤
│ Overall SOLID Score            ████████░░░░░ 8.6/10
└──────────────────────────────────────────┘
```

---

## 🔍 Class Responsibilities Matrix

| Class | SRP | DIP | OCP | ISP | LSP |
|-------|-----|-----|-----|-----|-----|
| UserEntity | ✅ | ✅ | ✅ | ✅ | ✅ |
| UserVO | ✅ | ✅ | ✅ | ✅ | ✅ |
| UserRepository (interface) | ✅ | ✅ | ✅ | ✅ | ✅ |
| JDBCUserRepository (@Profile) | ✅ | ✅ | ✅ | ✅ | ✅ |
| JPAUserRepository (@Profile) | ✅ | ✅ | ✅ | ✅ | ✅ |
| UserRowMapper | ✅ | ✅ | ✅ | ✅ | ✅ |
| UserService | ✅ | ✅ | ✅ | ✅ | ✅ |
| UserRepositoryException | ✅ | ✅ | ✅ | ✅ | ✅ |

---

## 🧪 Testing with Different Profiles

### **Test with JPA Profile:**

```bash
mvn test -Dspring.profiles.active=jpaRepo
```

### **Test with JDBC Profile:**

```bash
mvn test -Dspring.profiles.active=jdbcRepo
```

### **Unit Test Example:**

```java
@SpringBootTest(properties = "spring.profiles.active=jpaRepo")
class UserServiceJPATest {
    
    @Autowired
    private UserService service;
    
    @Test
    void testGetUsersWithJPA() {
        List<UserVO> users = service.getUsers();
        assertNotNull(users);
        assertFalse(users.isEmpty());
    }
}

@SpringBootTest(properties = "spring.profiles.active=jdbcRepo")
class UserServiceJDBCTest {
    
    @Autowired
    private UserService service;
    
    @Test
    void testGetUsersWithJDBC() {
        List<UserVO> users = service.getUsers();
        assertNotNull(users);
        assertFalse(users.isEmpty());
    }
}
```

---

## 🚀 Advanced Features

### **Profile-Specific Properties:**

Create separate property files:

**application-jpaRepo.properties:**
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

**application-jdbcRepo.properties:**
```properties
spring.datasource.max-idle=10
spring.datasource.max-wait=10000
```

### **Multiple Active Profiles:**

```properties
spring.profiles.active=jpaRepo,audit,logging
```

### **Profile Conditions in Code:**

```java
@Component
@Profile("dev")
public class DevelopmentConfiguration {
    // Only loaded in development profile
}

@Component
@Profile("!dev")  // NOT in dev profile
public class ProductionConfiguration {
    // Only loaded in production
}
```

---

## 📚 Dependencies

```xml
<!-- Spring Boot -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <version>3.4.12</version>
</dependency>

<!-- Spring Boot JDBC -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
    <version>3.4.11</version>
</dependency>

<!-- Spring Boot JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
    <version>3.4.11</version>
</dependency>

<!-- PostgreSQL -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.9</version>
</dependency>

<!-- Logging -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
    <version>3.4.11</version>
</dependency>
```

---

## 💡 Key Takeaways

### **Why Profile-Based Selection is Better:**

1. **Zero Code Changes** - Switch implementations via configuration
2. **Environment-Specific** - Different profiles for dev, test, prod
3. **Clean Architecture** - No ugly conditionals or factories
4. **Spring Native** - Built-in Spring feature, not custom code
5. **Testability** - Easy to test different profiles independently
6. **Production-Ready** - Standard approach in enterprise Spring Boot

### **SOLID Benefits:**

- ✅ Service doesn't know about JDBC vs JPA
- ✅ Adding new implementations doesn't modify existing code
- ✅ Easy to mock for testing
- ✅ Loose coupling between layers
- ✅ Single responsibility per class
- ✅ Clear separation of concerns

---

## 🔗 Troubleshooting

### **Issue: No Matching Bean Error**

**Problem:**
```
No qualifying bean of type 'com.pr.repo.UserRepository' available
```

**Solution:**
- Ensure `spring.profiles.active` is set in application.properties
- Check profile name matches `@Profile` annotation value

### **Issue: Both Profiles Active**

**Problem:**
```
Multiple beans found for type UserRepository
```

**Solution:**
- Ensure only ONE profile is active in properties
- Use `@Primary` if intentional

### **Issue: Bean Not Found**

**Problem:**
```
Bean of type 'JPAUserRepository' not found
```

**Solution:**
- Verify active profile matches the repository's `@Profile` value
- Check `@ComponentScan` includes the repository package

---

## 📖 References

- [Spring Boot Profiles](https://spring.io/blog/2015/04/12/managing-beans-for-multiple-spring-profiles)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [JPA/Hibernate Guide](https://www.baeldung.com/the-persistence-layer-with-spring-data-jpa)

---

## 📄 License

This project is open source and available for educational purposes.

---

## 👨‍💻 Author

**Rahul Shivsharan**

---

## 🙏 Contributing

Contributions are welcome! Please feel free to:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

---

## 📞 Support

For questions or issues, please open an issue on GitHub.

---

**Last Updated:** 2026-05-23  
**SOLID Score:** 8.6/10 ✅  
**Spring Boot Version:** 3.4.12  
**Java Version:** 17+  
**Key Feature:** Profile-Based Bean Activation 🎯
