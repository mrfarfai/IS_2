package ru.is.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
@PropertySource(value = "classpath:application.properties", ignoreResourceNotFound = true)
public class DataSourceConfig {
    
    @Value("${db.host:pg}")
    private String dbHost;
    
    @Value("${db.port:5432}")
    private String dbPort;
    
    @Value("${db.name:studs}")
    private String dbName;
    
    @Value("${db.username:#{null}}")
    private String dbUsername;
    
    @Value("${db.password:#{null}}")
    private String dbPassword;
    
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        
        // Формируем URL из конфигурации
        String url = String.format("jdbc:postgresql://%s:%s/%s", dbHost, dbPort, dbName);
        dataSource.setUrl(url);
        
        // Приоритет: 1) JVM параметры, 2) переменные окружения, 3) application.properties, 4) системное имя пользователя
        String username = System.getProperty("db.username");
        if (username == null) {
            username = System.getenv("DB_USERNAME");
        }
        if (username == null) {
            username = dbUsername;
        }
        if (username == null) {
            username = System.getProperty("user.name");
        }
        
        String password = System.getProperty("db.password");
        if (password == null) {
            password = System.getenv("DB_PASSWORD");
        }
        if (password == null) {
            password = dbPassword;
        }
        if (password == null) {
            password = System.getProperty("user.name");
        }
        
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        
        // Логируем параметры подключения (без пароля)
        System.out.println("=== Database Configuration ===");
        System.out.println("URL: " + url);
        System.out.println("Username: " + username);
        System.out.println("Password: " + (password != null ? "***" : "null"));
        System.out.println("Host from config: " + dbHost);
        System.out.println("Port from config: " + dbPort);
        System.out.println("Database from config: " + dbName);
        System.out.println("===============================");
        
        return dataSource;
    }
}

