# Настройка подключения к базе данных

## Способы задания данных для подключения:

### Способ 1: Файл application.properties (рекомендуется)

Отредактируйте файл `src/main/resources/application.properties`:

```properties
db.host=pg
db.port=5432
db.name=studs
db.username=ваш_username
db.password=ваш_пароль
```

### Способ 2: Переменные окружения

Установите переменные окружения перед запуском:

**Linux/Mac:**
```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

**Windows:**
```cmd
set DB_USERNAME=your_username
set DB_PASSWORD=your_password
```

### Способ 3: JVM параметры (для запуска в IDEA)

1. **Run → Edit Configurations...**
2. Выберите конфигурацию Tomcat
3. На вкладке **Server** → **VM options**:
```
-Ddb.username=your_username -Ddb.password=your_password
```

### Способ 4: Прямое редактирование DataSourceConfig.java

Можно напрямую указать в `DataSourceConfig.java`:

```java
dataSource.setUrl("jdbc:postgresql://pg:5432/studs");
dataSource.setUsername("your_username");
dataSource.setPassword("your_password");
```

## Приоритет чтения параметров:

1. **JVM параметры** (`-Ddb.username=...`)
2. **Переменные окружения** (`DB_USERNAME`, `DB_PASSWORD`)
3. **application.properties** (если используете @Value)
4. **Системное имя пользователя** (по умолчанию)

## Текущие настройки:

- **Host**: `pg`
- **Port**: `5432`
- **Database**: `studs`
- **Username**: из переменных окружения или системное имя
- **Password**: из переменных окружения или системное имя

## Рекомендация:

Используйте **Способ 3 (JVM параметры в IDEA)** для разработки - это самый удобный и безопасный способ.


