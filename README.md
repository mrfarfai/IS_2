# Система управления продуктами

Информационная система для управления объектами класса Product с использованием Spring MVC и Hibernate.

## Требования

- Java 17 или выше
- Maven 3.6+
- PostgreSQL (на сервере `pg` или локально)

## Настройка базы данных

Перед запуском убедитесь, что:
1. База данных `studs` доступна на хосте `pg` (или измените `db.host` в `application.properties`)
2. У вас есть права доступа к базе данных
3. Учетные данные в `src/main/resources/application.properties` корректны

## Способы запуска

### Способ 1: Через Maven Jetty Plugin

```bash
mvn clean jetty:run
```

Приложение будет доступно по адресу: http://localhost:8080

### Способ 2: Сборка WAR и развертывание в Tomcat

```bash
# Сборка проекта
mvn clean package

# Копирование WAR в Tomcat
cp target/product-system.war $CATALINA_HOME/webapps/ROOT.war

# Запуск Tomcat
$CATALINA_HOME/bin/startup.sh
```

## Использование

1. Откройте браузер и перейдите на http://localhost:8080
2. В главном окне отображается таблица всех продуктов
3. Используйте меню для:
   - Просмотра списка продуктов
   - Создания нового продукта
   - Управления организациями
   - Выполнения специальных операций

## API Документация

Базовый URL: `http://localhost:8080/api`

Все API endpoints возвращают JSON и поддерживают CORS.

### Продукты (Products)

#### 1. Получить список продуктов с пагинацией

**GET** `/api/products`

**Query параметры:**
- `page` (int, опционально, по умолчанию: 0) - номер страницы (начиная с 0)
- `size` (int, опционально, по умолчанию: 10) - размер страницы
- `sortField` (string, опционально) - поле для сортировки (name, price, rating, creationDate)
- `sortOrder` (string, опционально, по умолчанию: "asc") - направление сортировки ("asc" или "desc")
- `filter` (string, опционально) - фильтр по имени или номеру детали (точное совпадение)

**Пример запроса:**
```bash
GET /api/products?page=0&size=10&sortField=name&sortOrder=asc&filter=Product1
```

**Пример ответа:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Product1",
      "price": 100.50,
      "rating": 4.5,
      "unitOfMeasure": "KILOGRAMS",
      "partNumber": "PN-001",
      "creationDate": "2025-01-15",
      "manufactureCost": 50,
      "coordinates": {
        "x": 10,
        "y": 20.5
      },
      "manufacturer": {
        "id": 1,
        "name": "Manufacturer Inc",
        "annualTurnover": 1000000,
        "employeesCount": 50,
        "rating": 4.8,
        "type": "COMMERCIAL"
      },
      "owner": {
        "name": "John Doe",
        "eyeColor": "BLUE",
        "hairColor": "BLACK",
        "weight": 75.5,
        "nationality": "FRANCE",
        "location": {
          "x": 100,
          "y": 200,
          "name": "Paris"
        }
      }
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0,
  "size": 10
}
```

#### 2. Получить продукт по ID

**GET** `/api/products/{id}`

**Параметры:**
- `id` (Long, обязательный) - ID продукта

**Пример запроса:**
```bash
GET /api/products/1
```

**Пример ответа:**
```json
{
  "id": 1,
  "name": "Product1",
  "price": 100.50,
  "rating": 4.5,
  "unitOfMeasure": "KILOGRAMS",
  "partNumber": "PN-001",
  "creationDate": "2025-01-15",
  "manufactureCost": 50,
  "coordinates": {
    "x": 10,
    "y": 20.5
  },
  "manufacturer": {
    "id": 1,
    "name": "Manufacturer Inc"
  },
  "owner": {
    "name": "John Doe",
    "eyeColor": "BLUE",
    "hairColor": "BLACK",
    "weight": 75.5,
    "nationality": "FRANCE"
  }
}
```

**Коды ответа:**
- `200 OK` - продукт найден
- `404 Not Found` - продукт не найден

#### 3. Создать продукт

**POST** `/api/products`

**Content-Type:** `application/json`

**Тело запроса:**
```json
{
  "name": "New Product",
  "price": 99.99,
  "rating": 4.0,
  "unitOfMeasure": "KILOGRAMS",
  "partNumber": "PN-002",
  "manufactureCost": 40,
  "coordinates": {
    "x": 15,
    "y": 25.5
  },
  "manufacturer": {
    "id": 1
  },
  "owner": {
    "name": "Jane Doe",
    "eyeColor": "GREEN",
    "hairColor": "BROWN",
    "weight": 60.0,
    "nationality": "JAPAN",
    "location": {
      "x": 200,
      "y": 300,
      "name": "Tokyo"
    }
  }
}
```

**Обязательные поля:**
- `name` (string) - название продукта
- `price` (double) - цена (должна быть > 0)
- `rating` (double) - рейтинг (должен быть > 0)
- `unitOfMeasure` (enum) - единица измерения
- `coordinates` (object) - координаты
  - `x` (Integer) - координата X
  - `y` (double) - координата Y (должна быть > -30)
- `manufacturer` (object) - производитель
  - `id` (int) - ID существующей организации

**Опциональные поля:**
- `partNumber` (string) - номер детали
- `manufactureCost` (int) - стоимость производства
- `owner` (object) - владелец (если указан, все поля обязательны)
  - `name` (string) - имя
  - `eyeColor` (enum) - цвет глаз
  - `hairColor` (enum) - цвет волос
  - `weight` (double) - вес (должен быть > 0)
  - `nationality` (enum) - национальность
  - `location` (object) - местоположение
    - `x` (Integer) - координата X
    - `y` (Long) - координата Y
    - `name` (string, макс. 832 символа) - название места

**Пример ответа:**
```json
{
  "id": 2,
  "name": "New Product",
  "price": 99.99,
  "rating": 4.0,
  "unitOfMeasure": "KILOGRAMS",
  "partNumber": "PN-002",
  "creationDate": "2025-01-15",
  "manufactureCost": 40,
  "coordinates": {
    "x": 15,
    "y": 25.5
  },
  "manufacturer": {
    "id": 1,
    "name": "Manufacturer Inc"
  },
  "owner": {
    "name": "Jane Doe",
    "eyeColor": "GREEN",
    "hairColor": "BROWN",
    "weight": 60.0,
    "nationality": "JAPAN",
    "location": {
      "x": 200,
      "y": 300,
      "name": "Tokyo"
    }
  }
}
```

**Коды ответа:**
- `200 OK` - продукт создан
- `400 Bad Request` - ошибка валидации или бизнес-логики

#### 4. Обновить продукт

**PUT** `/api/products/{id}`

**Content-Type:** `application/json`

**Параметры:**
- `id` (Long, обязательный) - ID продукта для обновления

**Тело запроса:** аналогично созданию продукта

**Пример запроса:**
```bash
PUT /api/products/1
Content-Type: application/json

{
  "name": "Updated Product",
  "price": 150.00,
  "rating": 4.8,
  "unitOfMeasure": "LITERS",
  "coordinates": {
    "x": 20,
    "y": 30.0
  },
  "manufacturer": {
    "id": 1
  }
}
```

**Коды ответа:**
- `200 OK` - продукт обновлен
- `400 Bad Request` - ошибка валидации
- `404 Not Found` - продукт не найден

#### 5. Удалить продукт

**DELETE** `/api/products/{id}`

**Параметры:**
- `id` (Long, обязательный) - ID продукта

**Пример запроса:**
```bash
DELETE /api/products/1
```

**Коды ответа:**
- `200 OK` - продукт удален
- `400 Bad Request` - ошибка удаления

### Специальные операции с продуктами

#### 6. Получить средний рейтинг всех продуктов

**GET** `/api/products/special/average-rating`

**Пример ответа:**
```json
{
  "averageRating": 4.25
}
```

#### 7. Найти продукт с максимальным именем (по длине)

**GET** `/api/products/special/max-name`

**Пример ответа:**
```json
{
  "id": 5,
  "name": "Very Long Product Name",
  "price": 200.00,
  "rating": 4.5,
  ...
}
```

#### 8. Получить уникальные номера деталей

**GET** `/api/products/special/unique-part-numbers`

**Пример ответа:**
```json
{
  "partNumbers": ["PN-001", "PN-002", "PN-003"]
}
```

#### 9. Получить продукты по производителю

**GET** `/api/products/special/by-manufacturer/{manufacturerId}`

**Параметры:**
- `manufacturerId` (int, обязательный) - ID производителя

**Пример запроса:**
```bash
GET /api/products/special/by-manufacturer/1
```

**Пример ответа:**
```json
[
  {
    "id": 1,
    "name": "Product1",
    "manufacturer": {
      "id": 1,
      "name": "Manufacturer Inc"
    },
    ...
  }
]
```

#### 10. Получить продукты по диапазону цен

**GET** `/api/products/special/by-price-range`

**Query параметры:**
- `minPrice` (double, обязательный) - минимальная цена
- `maxPrice` (double, обязательный) - максимальная цена

**Пример запроса:**
```bash
GET /api/products/special/by-price-range?minPrice=50.0&maxPrice=200.0
```

**Пример ответа:**
```json
[
  {
    "id": 1,
    "name": "Product1",
    "price": 100.50,
    ...
  },
  {
    "id": 2,
    "name": "Product2",
    "price": 150.00,
    ...
  }
]
```

### Организации (Organizations)

#### 11. Получить список всех организаций

**GET** `/api/organizations`

**Пример ответа:**
```json
[
  {
    "id": 1,
    "name": "Manufacturer Inc",
    "annualTurnover": 1000000,
    "employeesCount": 50,
    "rating": 4.8,
    "type": "COMMERCIAL",
    "officialAddress": {
      "street": "Main St 123",
      "town": {
        "x": 100,
        "y": 200,
        "name": "City"
      }
    },
    "postalAddress": {
      "street": "Post St 456",
      "town": {
        "x": 150,
        "y": 250,
        "name": "Post City"
      }
    }
  }
]
```

#### 12. Получить организацию по ID

**GET** `/api/organizations/{id}`

**Параметры:**
- `id` (int, обязательный) - ID организации

**Пример запроса:**
```bash
GET /api/organizations/1
```

**Коды ответа:**
- `200 OK` - организация найдена
- `404 Not Found` - организация не найдена

#### 13. Создать организацию

**POST** `/api/organizations`

**Content-Type:** `application/json`

**Тело запроса:**
```json
{
  "name": "New Organization",
  "annualTurnover": 500000,
  "employeesCount": 25,
  "rating": 4.5,
  "type": "COMMERCIAL",
  "officialAddress": {
    "street": "Office St 789",
    "town": {
      "x": 300,
      "y": 400,
      "name": "Office City"
    }
  },
  "postalAddress": {
    "street": "Mail St 101",
    "town": {
      "x": 350,
      "y": 450,
      "name": "Mail City"
    }
  }
}
```

**Обязательные поля:**
- `name` (string) - название организации
- `annualTurnover` (Integer) - годовой оборот (должен быть > 0, в млн$)
- `employeesCount` (int) - количество сотрудников (должно быть > 0)
- `rating` (float) - рейтинг (должен быть > 0)
- `postalAddress` (object) - почтовый адрес (обязателен)
  - `town` (object) - город
    - `x` (Integer) - координата X
    - `y` (Long) - координата Y
    - `name` (string, макс. 832 символа) - название города
  - `street` (string, опционально) - улица

**Опциональные поля:**
- `type` (enum) - тип организации
- `officialAddress` (object) - официальный адрес (структура аналогична postalAddress)

**Пример ответа:**
```json
{
  "id": 2,
  "name": "New Organization",
  "annualTurnover": 500000,
  "employeesCount": 25,
  "rating": 4.5,
  "type": "COMMERCIAL",
  "officialAddress": {
    "street": "Office St 789",
    "town": {
      "x": 300,
      "y": 400,
      "name": "Office City"
    }
  },
  "postalAddress": {
    "street": "Mail St 101",
    "town": {
      "x": 350,
      "y": 450,
      "name": "Mail City"
    }
  }
}
```

**Коды ответа:**
- `200 OK` - организация создана
- `400 Bad Request` - ошибка валидации

#### 14. Обновить организацию

**PUT** `/api/organizations/{id}`

**Content-Type:** `application/json`

**Параметры:**
- `id` (int, обязательный) - ID организации

**Тело запроса:** аналогично созданию организации

**Коды ответа:**
- `200 OK` - организация обновлена
- `400 Bad Request` - ошибка валидации
- `404 Not Found` - организация не найдена

#### 15. Удалить организацию

**DELETE** `/api/organizations/{id}`

**Параметры:**
- `id` (int, обязательный) - ID организации

**Коды ответа:**
- `200 OK` - организация удалена
- `400 Bad Request` - ошибка удаления

### WebSocket

Система поддерживает real-time обновления через WebSocket (STOMP over SockJS).

**Endpoint:** `/ws`

**Подписки:**
- `/topic/products` - обновления продуктов (CREATE, UPDATE, DELETE)
- `/topic/organizations` - обновления организаций (CREATE, UPDATE, DELETE)

**Формат сообщений:**
```json
{
  "type": "CREATE|UPDATE|DELETE",
  "product": { ... }  // для продуктов
}
```

или

```json
{
  "type": "CREATE|UPDATE|DELETE",
  "organization": { ... }  // для организаций
}
```

**Пример подключения (JavaScript):**
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    // Подписка на обновления продуктов
    stompClient.subscribe('/topic/products', function(message) {
        const update = JSON.parse(message.body);
        console.log('Product update:', update);
    });
    
    // Подписка на обновления организаций
    stompClient.subscribe('/topic/organizations', function(message) {
        const update = JSON.parse(message.body);
        console.log('Organization update:', update);
    });
});
```

## Типы данных (Enums)

### UnitOfMeasure (Единицы измерения)
- `KILOGRAMS` - Килограммы
- `LITERS` - Литры
- `MILLILITERS` - Миллилитры
- `GRAMS` - Граммы
- `MILLIGRAMS` - Миллиграммы

### OrganizationType (Типы организаций)
- `COMMERCIAL` - Коммерческая
- `PUBLIC` - Публичная
- `TRUST` - Траст
- `PRIVATE_LIMITED_COMPANY` - ООО
- `OPEN_JOINT_STOCK_COMPANY` - ОАО

### Color (Цвета)
- `GREEN` - Зеленый
- `BLACK` - Черный
- `BLUE` - Синий
- `WHITE` - Белый
- `BROWN` - Коричневый

### Country (Страны)
- `FRANCE` - Франция
- `SOUTH_KOREA` - Южная Корея
- `JAPAN` - Япония

## Обработка ошибок

Все API endpoints возвращают ошибки в следующем формате:

```json
{
  "error": "Описание ошибки"
}
```

При ошибках валидации может быть дополнительное поле `errors`:

```json
{
  "error": "Validation failed",
  "errors": {
    "fieldName": "Сообщение об ошибке"
  },
  "details": "Дополнительные детали"
}
```

**Коды HTTP:**
- `200 OK` - успешный запрос
- `400 Bad Request` - ошибка валидации или бизнес-логики
- `404 Not Found` - ресурс не найден
- `500 Internal Server Error` - внутренняя ошибка сервера

## Функциональность

### Основные операции
- ✅ Создание продукта
- ✅ Просмотр продукта (с информацией о связанных объектах)
- ✅ Редактирование продукта
- ✅ Удаление продукта (с каскадным удалением связанных объектов)

### Фильтрация и сортировка
- Фильтрация по имени или номеру детали (точное совпадение)
- Сортировка по любому полю
- Пагинация результатов

### Специальные операции
- Рассчитать среднее значение рейтинга
- Найти продукт с максимальным именем
- Получить уникальные номера деталей
- Выбрать продукты по производителю
- Выбрать продукты по диапазону цен

### Синхронизация в реальном времени
- Изменения автоматически отображаются у всех подключенных пользователей через WebSocket

## Структура проекта

```
src/main/java/ru/is/
├── config/          # Конфигурация Spring, БД, WebSocket
├── controller/      # REST контроллеры
├── model/           # Модели данных (Product, Organization, etc.)
├── repository/      # Репозитории для работы с БД
└── service/         # Бизнес-логика

src/main/webapp/
└── index.html       # Frontend интерфейс

src/main/resources/
├── application.properties  # Настройки БД
└── META-INF/
    └── persistence.xml     # JPA конфигурация
```

## Решение проблем

### Ошибка подключения к БД
- Проверьте доступность сервера `pg`
- Убедитесь, что VPN подключен (если требуется)
- Проверьте учетные данные в `application.properties`
- Для локальной разработки измените `db.host=localhost`

### Порт 8080 занят
- Измените порт в `pom.xml` (секция jetty-maven-plugin)
- Или остановите другой процесс на порту 8080

### Ошибки компиляции
- Убедитесь, что используется Java 17+
- Выполните `mvn clean` и попробуйте снова

## Технологии

- Spring MVC 6.1.3
- Hibernate 6.4.1 (JPA провайдер)
- PostgreSQL 42.3.6
- WebSocket для real-time обновлений
- Jakarta Validation для валидации данных

