# Миграции базы данных

## Автоматическая инициализация

При первом запуске приложения автоматически выполняется проверка и создание необходимых таблиц.

### Что проверяется:

1. **Доступность сервера БД** - проверяется подключение к PostgreSQL
2. **Существование базы данных** - проверяется наличие БД `studs` (или указанной в `application.properties`)
3. **Существование таблиц** - проверяется наличие таблиц `products` и `organizations`
4. **Создание отсутствующих таблиц** - автоматически создаются недостающие таблицы

### Логи при запуске:

При успешной инициализации вы увидите:

```
=== Database Initialization ===
Database name: studs
Database host: localhost
✓ Database 'studs' exists.
Required tables: [products, organizations]
Existing tables: [products, organizations]
✓ All required tables exist. Database is ready.
================================
```

Если таблицы отсутствуют:

```
=== Database Initialization ===
Database name: studs
Database host: localhost
✓ Database 'studs' exists.
Required tables: [products, organizations]
Existing tables: []
Missing tables: [products, organizations]
Creating missing tables...
Using Hibernate DDL generation to create tables...
✓ Tables creation command executed successfully.
Tables after creation: [products, organizations]
✓ Database initialization completed successfully!
✓ All tables created and ready to use.
================================
```

## Ручная миграция (опционально)

Если нужно выполнить миграцию вручную, используйте SQL скрипт:

```bash
psql -h localhost -U ваш_пользователь -d studs -f src/main/resources/db/migration/V1__init_database.sql
```

Или через psql интерактивно:

```sql
\i src/main/resources/db/migration/V1__init_database.sql
```

## Структура миграций

- `V1__init_database.sql` - начальная миграция, создает все необходимые таблицы и последовательности

## Примечания

- Миграции выполняются автоматически через Hibernate DDL generation
- Таблицы создаются только если они отсутствуют (режим `update`)
- Существующие данные не удаляются при повторном запуске

