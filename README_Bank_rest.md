# Bank Cards Management System

REST API для управления банковскими картами и переводами на Spring Boot.

## Быстрый запуск

### Вариант 1: Docker (рекомендуется)
```bash
# Скачайте код, затем:
./start-docker.sh
```

### Вариант 2: Вручную
```bash
mvn clean package
docker-compose up --build
```

Приложение будет доступно по адресу: http://localhost:8080

## Основные возможности

- **Аутентификация** - JWT токены
- **Пользователи** - роли USER и ADMIN
- **Карты** - создание, блокировка, просмотр
- **Переводы** - между картами пользователя
- **Документация** - Swagger UI
- **Контейнеризация** - Docker готов к использованию

## Начало работы

### 1. Получение токена доступа
```bash
POST /auth/login
{
  "username": "admin", 
  "password": "password"
}
```

### 2. Использование токена в запросах
```
Authorization: Bearer ваш_токен_здесь
```

## Права доступа

### Пользователь (USER)
- Просмотр своих карт (`/api/cards/my`)
- Переводы между картами (`/api/transfers`)
- Блокировка карт
- Просмотр истории операций

### Администратор (ADMIN)
- Все возможности USER
- Управление пользователями (`/api/admin/users`)
- Управление всеми картами (`/api/admin/cards`)
- Просмотр всех переводов

## Ссылки после запуска

- **Главная страница**: http://localhost:8080
- **Swagger документация**: http://localhost:8080/swagger-ui.html
- **OpenAPI спецификация**: http://localhost:8080/v3/api-docs
- **Health check**: http://localhost:8080/actuator/health

## Конфигурация

Основные настройки в `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bank_rest
    username: bankuser
    password: bankpassword
```

## Команды Docker

```bash
# Просмотр логов приложения
docker-compose logs -f app

# Остановка всех сервисов
docker-compose down

# Перезапуск приложения
docker-compose restart app
```

## Для разработчиков

```bash
# Запуск с H2 базой данных (режим разработки)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Запуск тестов
mvn test

# Статический анализ кода
mvn spotbugs:check
```

## Технологии

- Java 21
- Spring Boot 3.3.2
- Spring Security + JWT
- PostgreSQL
- Docker
- Maven
- Swagger/OpenAPI 3

## Поиск проблем

1. Убедитесь, что Docker запущен
2. Проверьте логи: `docker-compose logs -f app`
3. Убедитесь, что порты 8080 и 5432 не заняты
4. Проверьте настройки базы данных

---


```

## Файл start-docker.sh
```bash
#!/bin/bash
echo "Запуск Bank Cards System..."
mvn clean package -DskipTests
docker-compose down
docker-compose up --build -d
echo "Готово! Приложение доступно по адресу: http://localhost:8080"
echo "Swagger документация: http://localhost:8080/swagger-ui.html"
```

## Файл start-docker.bat (Windows)
```batch
@echo off
echo Запуск Bank Cards System...
call mvn clean package -DskipTests
docker-compose down
docker-compose up --build -d
echo Готово! Приложение доступно по адресу: http://localhost:8080
echo Swagger документация: http://localhost:8080/swagger-ui.html
pause
```