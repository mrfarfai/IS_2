package ru.is.config;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Компонент для автоматической проверки и создания базы данных и таблиц при запуске приложения
 */
@Component
public class DatabaseInitializer {
    
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    
    @Value("${db.name:studs}")
    private String databaseName;
    
    @Value("${db.host:localhost}")
    private String dbHost;
    
    /**
     * Проверяет наличие базы данных и таблиц, создает их, если они отсутствуют
     */
    @PostConstruct
    public void initializeDatabase() {
        try {
            System.out.println("=== Database Initialization ===");
            System.out.println("Database name: " + databaseName);
            System.out.println("Database host: " + dbHost);
            
            // Сначала проверяем доступность подключения к серверу БД
            if (!isDatabaseServerAvailable()) {
                System.err.println("⚠ Database server is not available. Skipping initialization.");
                System.err.println("   Please check your database connection settings:");
                System.err.println("   - Ensure the database server is running");
                System.err.println("   - Check host name in application.properties (currently: " + dbHost + ")");
                System.err.println("   - Verify network connectivity or VPN connection");
                System.err.println("   - If using localhost, ensure PostgreSQL is installed and running");
                return;
            }
            
            // Проверяем существование базы данных
            if (!isDatabaseExists()) {
                System.out.println("⚠ Database '" + databaseName + "' does not exist.");
                System.out.println("   Please create the database manually:");
                System.out.println("   CREATE DATABASE " + databaseName + ";");
                System.err.println("   Or connect to PostgreSQL and run the SQL command above.");
                return;
            }
            
            System.out.println("✓ Database '" + databaseName + "' exists.");
            
            // Получаем список необходимых таблиц
            Set<String> requiredTables = getRequiredTables();
            System.out.println("Required tables: " + requiredTables);
            
            // Проверяем, какие таблицы уже существуют
            Set<String> existingTables = checkExistingTables();
            System.out.println("Existing tables: " + existingTables);
            
            // Находим отсутствующие таблицы
            Set<String> missingTables = new HashSet<>(requiredTables);
            missingTables.removeAll(existingTables);
            
            if (missingTables.isEmpty()) {
                System.out.println("✓ All required tables exist. Database is ready.");
            } else {
                System.out.println("Missing tables: " + missingTables);
                System.out.println("Creating missing tables...");
                
                // Создаем отсутствующие таблицы
                createTables();
                
                // Проверяем еще раз после создания
                Set<String> tablesAfterCreation = checkExistingTables();
                System.out.println("Tables after creation: " + tablesAfterCreation);
                
                if (tablesAfterCreation.containsAll(requiredTables)) {
                    System.out.println("✓ Database initialization completed successfully!");
                    System.out.println("✓ All tables created and ready to use.");
                } else {
                    Set<String> stillMissing = new HashSet<>(requiredTables);
                    stillMissing.removeAll(tablesAfterCreation);
                    System.err.println("⚠ Warning: Some tables could not be created: " + stillMissing);
                    System.err.println("   Please check database permissions and try again.");
                }
            }
            
            System.out.println("================================");
        } catch (Exception e) {
            System.err.println("✗ Error during database initialization: " + e.getMessage());
            if (e.getCause() != null && e.getCause().getMessage() != null) {
                String causeMsg = e.getCause().getMessage();
                if (causeMsg.contains("UnknownHostException")) {
                    System.err.println("\n⚠ Database host cannot be resolved!");
                    System.err.println("   Solution 1: Add 'pg' to /etc/hosts file:");
                    System.err.println("              sudo echo 'IP_ADDRESS pg' >> /etc/hosts");
                    System.err.println("   Solution 2: Use 'localhost' in application.properties:");
                    System.err.println("              db.host=localhost");
                    System.err.println("   Solution 3: Connect to VPN if 'pg' is a remote server");
                }
            }
            e.printStackTrace();
        }
    }
    
    /**
     * Проверяет доступность сервера базы данных (подключение к postgres БД)
     */
    private boolean isDatabaseServerAvailable() {
        try {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                Connection connection = em.unwrap(Connection.class);
                boolean isValid = connection.isValid(5); // 5 секунд таймаут
                return isValid;
            } finally {
                em.close();
            }
        } catch (Exception e) {
            System.err.println("Database server connection check failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Проверяет существование базы данных
     */
    private boolean isDatabaseExists() {
        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            Connection connection = em.unwrap(Connection.class);
            
            // Проверяем, что мы подключены к нужной базе данных
            String currentDb = connection.getCatalog();
            if (currentDb != null && currentDb.equalsIgnoreCase(databaseName)) {
                return true;
            }
            
            // Альтернативный способ: проверяем через метаданные
            DatabaseMetaData metaData = connection.getMetaData();
            String url = metaData.getURL();
            if (url != null && url.contains("/" + databaseName)) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("Error checking database existence: " + e.getMessage());
            // Если не можем проверить, предполагаем что БД существует (для совместимости)
            return true;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
    
    /**
     * Возвращает список необходимых таблиц на основе JPA entities
     */
    private Set<String> getRequiredTables() {
        Set<String> tables = new HashSet<>();
        
        // Список таблиц, соответствующих нашим entities (имена из @Table)
        tables.add("products");              // Product entity
        tables.add("organizations");         // Organization entity
        
        return tables;
    }
    
    /**
     * Проверяет, какие таблицы существуют в базе данных
     */
    private Set<String> checkExistingTables() {
        Set<String> existingTables = new HashSet<>();
        
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            Connection connection = em.unwrap(Connection.class);
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Получаем список таблиц из схемы public (PostgreSQL)
            String[] types = {"TABLE"};
            ResultSet tables = metaData.getTables(null, "public", null, types);
            
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                existingTables.add(tableName.toLowerCase());
            }
            
        } catch (Exception e) {
            System.err.println("Error checking existing tables: " + e.getMessage());
        } finally {
            em.close();
        }
        
        return existingTables;
    }
    
    /**
     * Создает таблицы с помощью Hibernate DDL generation
     * Hibernate автоматически создаст таблицы при инициализации EntityManager
     * благодаря настройке hibernate.hbm2ddl.auto=update
     */
    private void createTables() {
        try {
            System.out.println("Using Hibernate DDL generation to create tables...");
            
            // Принудительно инициализируем EntityManager для триггера DDL
            // Hibernate автоматически создаст отсутствующие таблицы благодаря
            // настройке hibernate.hbm2ddl.auto=update в SpringConfig
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                // Инициализируем метамодель - это заставит Hibernate проверить и создать таблицы
                em.getMetamodel();
                
                // Выполняем простой запрос для принудительной инициализации схемы
                em.createQuery("SELECT COUNT(p) FROM Product p").getResultList();
                
                System.out.println("✓ EntityManager initialized. Hibernate should have created tables if needed.");
            } catch (Exception e) {
                // Если таблицы еще не созданы, это нормально - Hibernate создаст их при первом использовании
                System.out.println("⚠ Tables may be created on first entity access. This is normal for Hibernate.");
            } finally {
                em.close();
            }
        } catch (Exception e) {
            System.err.println("✗ Error initializing EntityManager for table creation: " + e.getMessage());
            e.printStackTrace();
            System.err.println("⚠ Hibernate will attempt to create tables automatically on first entity access.");
        }
    }
}

