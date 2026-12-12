# TP 5 — Spring et Hibernate dans une Architecture Microservices

Microservice `microservice-product` : Spring Context + Spring ORM + Hibernate, DAO générique, transactions déclaratives et couche service.

**Cours** : Architecture Microservices : Conception, Déploiement et Orchestration
**Lab** : https://mliaedu.toubkalit.com/student/courses/7/labs/154

---

## Objectifs

- Configurer une source de données avec Spring.
- Mapper une entité JPA/Hibernate (`Product`).
- Mettre en place le pattern DAO générique `<T>`.
- Gérer les transactions de façon déclarative avec `@Transactional`.
- Séparer les couches : entité → DAO → service → contexte Spring.

---

## Prérequis

- JDK 11 ou supérieur
- Maven
- IDE Java
- MySQL opérationnel

---

## Structure du projet

```
microservice-product/
├── pom.xml
└── src
    ├── main
    │   ├── java/com/microservice/product/
    │   │   ├── entity/Product.java
    │   │   ├── dao/
    │   │   │   ├── IDao.java
    │   │   │   └── ProductDaoImpl.java     (+ requêtes HQL)
    │   │   ├── service/
    │   │   │   ├── ProductService.java
    │   │   │   └── ProductServiceImpl.java
    │   │   ├── config/
    │   │   │   ├── HibernateConfig.java    (DataSource + SessionFactory)
    │   │   │   ├── TransactionConfig.java  (@EnableTransactionManagement)
    │   │   │   └── AppConfig.java          (@ComponentScan)
    │   │   ├── TestHibernate.java
    │   │   └── MainApp.java
    │   └── resources/application.properties
    └── test/java/com/microservice/product/service/
        └── ProductServiceTest.java
```

---

## Étapes

### 1. Dépendances Maven

```xml
<properties>
    <spring.version>5.3.20</spring.version>
    <hibernate.version>5.6.9.Final</hibernate.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>${spring.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-orm</artifactId>
        <version>${spring.version}</version>
    </dependency>
    <dependency>
        <groupId>org.hibernate</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>${hibernate.version}</version>
    </dependency>
</dependencies>
```

Ajouts nécessaires par rapport au TP : `spring-jdbc` (pour `DriverManagerDataSource`), le connecteur
`mysql-connector-java` et les dépendances JUnit 5 + moteur.

### 2. `application.properties`

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/product_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
jdbc.username=root
jdbc.password=root

hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
hibernate.show_sql=true
hibernate.hbm2ddl.auto=update
```

### 3. Entité `Product`

```java
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double price;
    // ...
}
```

### 4. Interface DAO générique

```java
public interface IDao<T> {
    void save(T entity);
    void update(T entity);
    void delete(T entity);
    T findById(Long id);
    List<T> findAll();
}
```

### 5. Implémentation `ProductDaoImpl`

```java
@Repository
public class ProductDaoImpl implements IDao<Product> {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(Product product) {
        sessionFactory.getCurrentSession().save(product);
    }

    @Override
    public void update(Product product) {
        // merge() plutôt que update() : voir "Points d'attention" ci-dessous
        sessionFactory.getCurrentSession().merge(product);
    }

    @Override
    public List<Product> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product", Product.class)
                .list();
    }
}
```

Requêtes HQL ajoutées :

```java
public List<Product> findExpensiveProducts(double minPrice) {
    return sessionFactory.getCurrentSession()
            .createQuery("FROM Product p WHERE p.price > :minPrice ORDER BY p.price DESC", Product.class)
            .setParameter("minPrice", minPrice)
            .list();
}
```

### 6. Configuration Spring + Hibernate

```java
@Configuration
@PropertySource("classpath:application.properties")
public class HibernateConfig {

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName(env.getProperty("jdbc.driver"));
        ds.setUrl(env.getProperty("jdbc.url"));
        ds.setUsername(env.getProperty("jdbc.username"));
        ds.setPassword(env.getProperty("jdbc.password"));
        return ds;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory() {
        LocalSessionFactoryBean factory = new LocalSessionFactoryBean();
        factory.setDataSource(dataSource());
        factory.setPackagesToScan("com.microservice.product.entity");
        factory.setHibernateProperties(props);
        return factory;
    }
}
```

### 7. Transactions

```java
@Configuration
@EnableTransactionManagement
public class TransactionConfig {

    @Bean
    public HibernateTransactionManager transactionManager(SessionFactory sessionFactory) {
        HibernateTransactionManager txManager = new HibernateTransactionManager();
        txManager.setSessionFactory(sessionFactory);
        return txManager;
    }
}
```

### 8. Couche service

```java
@Service
public class ProductServiceImpl implements ProductService {

    @Transactional
    @Override
    public void addProduct(Product product) {
        valider(product);   // prix négatif refusé
        productDao.save(product);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }
}
```

### 9. Contexte Spring

```java
@Configuration
@ComponentScan(basePackages = "com.microservice.product")
public class AppConfig {
}
```

---

## Résultats

### Vérification de la configuration

```text
Contexte Spring initialisé avec succès !
SessionFactory    : true
DataSource        : true
TransactionManager: true
```

### `MainApp`

```text
Produit ajouté avec succès ! Total en base : 1
Produits : [Product{id=1, name='Microservice Gateway', price=149.99}]
Produits > 100 : [Product{id=1, name='Microservice Gateway', price=149.99}]
Recherche 'gateway' : [Product{id=1, name='Microservice Gateway', price=149.99}]
```

### Tests `mvn test`

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- ProductServiceTest
```

| Test | Vérifie |
|---|---|
| `ajoutEtLectureProduit` | `save` puis `findById`, prix relu |
| `prixNegatifEstRejeteEtNonPersiste` | Validation métier + rollback effectif |
| `rechercheHqlEtFiltrePrix` | `findByNameContaining` et `findExpensiveProducts` |
| `miseAJourProduit` | `merge` sur entité détachée |

### Base MySQL `product_db`

```sql
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `price` double NOT NULL,
  PRIMARY KEY (`id`)
)
```

```text
id  name                  price
1   Microservice Gateway  149.99
```

![Tests, TestHibernate, MainApp et base MySQL](./01-tests-et-base-mysql.png)

Sorties complètes : [sorties-demo.txt](./sorties-demo.txt)

---

## Points d'attention rencontrés

1. **`@Transactional` sans proxy** : `ProductServiceImpl` doit être exposé par interface pour que le proxy JDK s'applique. Le test récupère le bean via `context.getBean(ProductService.class)`.
2. **`session.update()` et entité détachée** : passer une entité dont un autre exemplaire du même id est déjà dans la session provoque
   `NonUniqueObjectException`. `merge()` fusionne l'état et évite l'erreur.
3. **Boîte noire du TP** : `spring-jdbc`, le driver MySQL et `junit-jupiter-engine` ne figurent pas dans le `pom.xml` du lab, mais sont indispensables à l'exécution.
4. **`DriverManagerDataSource`** n'est pas un pool de connexions. En production, préférer HikariCP.
5. **`allowPublicKeyRetrieval=true`** : requis par Connector/J 8 face à un MySQL 8 configuré en `caching_sha2_password`.

---

## Exécution

```bash
mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS product_db CHARACTER SET utf8mb4;"

mvn clean test

mvn compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes;$(cat cp.txt)" com.microservice.product.TestHibernate
java -cp "target/classes;$(cat cp.txt)" com.microservice.product.MainApp
```

Windows : séparateur `;` — Linux/macOS : séparateur `:`.

---

## Ce qu'on a appris

- Structurer un microservice Maven avec des dépendances claires.
- Mutualiser le CRUD avec un DAO générique `<T>`.
- Intégrer Hibernate dans le contexte Spring (DataSource + SessionFactory).
- Gérer les transactions de façon déclarative avec `@Transactional`.

### Prochaines étapes

- Ajouter une couche REST (Spring MVC) pour exposer les produits en HTTP.
- Remplacer `DriverManagerDataSource` par un pool (HikariCP).
- Ajouter un service de découverte (Eureka) pour l'architecture microservices.
