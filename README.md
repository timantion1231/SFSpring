# Hotel Booking Platform - Микросервисная система бронирования отелей

Проект представляет собой распределённое приложение для бронирования отелей на основе микросервисной архитектуры с использованием Spring Boot.

## Оглавление

    Архитектура
    Технологии
    Запуск системы
    Эндпоинты API
    Тестирование
    Базы данных
    Структура проекта


## Архитектура

Система состоит из 4 независимых микросервисов:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│                 │    │                 │    │                 │
│   API Gateway   │───▶│  Hotel Service  │    │ Booking Service │
│   (порт: 8080)  │    │   (порт: 8081)  │    │   (порт: 8082)  │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └──────────┬────────────┘                       │
                    │                                    │
           ┌─────────────────┐                           │
           │                 │                           │
           │  Eureka Server  │◀──────────────────────────┘
           │   (порт: 8761)  │
           │                 │
           └─────────────────┘
```

## Технологии

- **Java 17**
- **Spring Boot 3.5.9**
- **Spring Cloud 2025.0.1**
- **H2 Database** (in-memory)
- **Spring Data JPA**
- **Spring Cloud Gateway**
- **Eureka Service Discovery**
- **Lombok, MapStruct**

## Запуск системы

### Предварительные требования:
- Java 17 или выше
- Maven 3.8+
- Любая IDE (IntelliJ IDEA, Eclipse, VS Code) или терминал

### Порядок запуска (ОБЯЗАТЕЛЬНО соблюдать порядок):

```bash
# 1. Клонируйте репозиторий
git clone <ваш-репозиторий>
cd hotel-booking-platform

# 2. Запустите сервисы в отдельных терминалах:

# Терминал 1: Eureka Server
cd eureka-server
mvn spring-boot:run
# Проверьте: http://localhost:8761

# Терминал 2: Hotel Management Service
cd hotel-management-service
mvn spring-boot:run
# Проверьте: http://localhost:8081/health

# Терминал 3: Booking Service
cd booking-service
mvn spring-boot:run
# Проверьте: http://localhost:8082/health

# Терминал 4: API Gateway
cd api-gateway
mvn spring-boot:run
# Проверьте: http://localhost:8080/
```

### Альтернативный способ (запуск через IDE):
1. Откройте каждый проект в IDE
2. Запустите каждый `*Application.java` в указанном порядке
3. Убедитесь, что порты свободны: 8761, 8080, 8081, 8082

## Эндпоинты API

### Доступ через API Gateway (порт 8080):

#### Управление отелями (Hotel Service):
```
GET    /api/hotels                 # Получить список всех отелей
GET    /api/hotels/{id}            # Получить отель по ID
POST   /api/hotels                 # Создать новый отель
DELETE /api/hotels/{id}            # Удалить отель
```

#### Управление номерами (Hotel Service):
```
GET    /api/rooms                  # Получить все номера
GET    /api/rooms/available        # Получить доступные номера
GET    /api/rooms/recommend        # Рекомендованные номера (сортировка по times_booked)
POST   /api/rooms                  # Создать номер
POST   /api/rooms/{id}/confirm-availability  # Подтвердить доступность (внутренний)
POST   /api/rooms/{id}/release     # Освободить номер (внутренний)
```

#### Пользователи (Booking Service):
```
POST   /api/users/register         # Регистрация пользователя
POST   /api/users/auth             # Авторизация
GET    /api/users                  # Получить всех пользователей
GET    /api/users/{id}             # Получить пользователя по ID
DELETE /api/users/{id}             # Удалить пользователя
PATCH  /api/users/{id}             # Обновить данные пользователя
```

#### Бронирования (Booking Service):
```
POST   /api/bookings               # Создать бронирование
GET    /api/bookings               # История бронирований пользователя
GET    /api/bookings/{id}          # Получить бронирование по ID
DELETE /api/bookings/{id}          # Отменить бронирование
```

#### Health checks:
```
GET    /health                     # Проверка работы Gateway
GET    /                           # Домашняя страница Gateway
```

## Тестирование

### 1. Проверка работоспособности всех сервисов:

```bash
# Eureka Server
curl http://localhost:8761

# API Gateway
curl http://localhost:8080/

# Hotel Service (через Gateway)
curl http://localhost:8080/api/hotels

# Booking Service (через Gateway)
curl http://localhost:8080/api/users
```

### 2. Примеры тестовых запросов:

#### Регистрация пользователя:
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test123"
  }'
```

#### Создание отеля:
```bash
curl -X POST http://localhost:8080/api/hotels \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Hotel",
    "address": "123 Main Street, City"
  }'
```

#### Создание бронирования:
```bash
curl -X POST "http://localhost:8080/api/bookings?userId=1" \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "startDate": "2025-01-20",
    "endDate": "2025-01-25",
    "autoSelect": false
  }'
```

#### Получение рекомендованных номеров:
```bash
curl http://localhost:8080/api/rooms/recommend
```

### 3. Полный тестовый сценарий:

```bash
#!/bin/bash
# Полный тест системы

echo "1. Создание пользователя..."
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username": "demo", "password": "demo123"}'

echo -e "\n2. Просмотр отелей..."
curl http://localhost:8080/api/hotels

echo -e "\n3. Просмотр рекомендованных номеров..."
curl http://localhost:8080/api/rooms/recommend

echo -e "\n4. Создание бронирования..."
curl -X POST "http://localhost:8080/api/bookings?userId=1" \
  -H "Content-Type: application/json" \
  -d '{"roomId": 1, "startDate": "2025-01-20", "endDate": "2025-01-22"}'

echo -e "\n5. Просмотр бронирований пользователя..."
curl "http://localhost:8080/api/bookings?userId=1"
```

## Базы данных

### Hotel Service H2 Console:
- URL: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:hoteldb`
- Username: `sa`
- Password: `admin`

### Booking Service H2 Console:
- URL: http://localhost:8082/h2-console
- JDBC URL: `jdbc:h2:mem:bookingdb`
- Username: `sa`
- Password: `admin`

### Начальные данные:
При старте автоматически создаются:
- 3 тестовых отеля с номерами
- 2 пользователя: admin/admin123 и user1/user123

## Структура проекта

```
HotelPlatform/
├── api-gateway/                    # API Gateway сервис
│   ├── src/main/java/org/tima/api_gateway/
│   │   ├── ApiGatewayApplication.java
│   │   ├── config/GatewayConfig.java
│   │   └── controller/HealthController.java
│   ├── src/main/resources/application.yaml
│   └── pom.xml
├── eureka-server/                  # Сервис обнаружения
│   ├── src/main/java/org/tima/hotel_booking_eureka_server/
│   │   └── HotelBookingEurekaServerApplication.java
│   ├── src/main/resources/application.yaml
│   └── pom.xml
├── hotel-management-service/       # Сервис управления отелями
│   ├── src/main/java/org/tima/hotel_management_service/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── service/
│   │   └── HotelManagementServiceApplication.java
│   ├── src/main/resources/
│   │   ├── application.yaml
│   │   └── schema.sql
│   └── pom.xml
├── booking-service/                # Сервис бронирований
│   ├── src/main/java/org/tima/booking_service/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   ├── util/
│   │   └── BookingServiceApplication.java
│   ├── src/main/resources/
│   │   ├── application.yaml
│   │   └── schema.sql
│   └── pom.xml
└── README.md                       # Эта документация
```

## Конфигурация

### Портовая конфигурация:
- **Eureka Server**: 8761
- **API Gateway**: 8080
- **Hotel Service**: 8081
- **Booking Service**: 8082

### Настройки в application.yaml:
- Spring Boot 3.5.9
- Spring Cloud 2025.0.1
- H2 in-memory базы данных
- Eureka service discovery
- Spring Cloud Gateway routing

## Особенности реализации

### Бизнес-логика:
1. **Двухшаговая транзакция** при создании бронирования
2. **Идемпотентность** операций через requestId
3. **Компенсационные действия** при ошибках
4. **Рекомендация номеров** по принципу равномерной загрузки
5. **Временные блокировки** номеров на время подтверждения

### Безопасность:
- Временное разрешение всех запросов (для упрощения)
- Готовность к интеграции JWT (структура есть, реализация отключена)
- Разделение ролей USER/ADMIN в модели данных

## Устранение неполадок

### Распространенные проблемы:

1. **Порт уже используется**:
   ```bash
   # Windows
   netstat -ano | findstr :8080
   taskkill /PID <PID> /F
   
   # Linux/Mac
   lsof -i :8080
   kill -9 <PID>
   ```

2. **Сервисы не видят друг друга в Eureka**:
   - Убедитесь, что Eureka запущен первым
   - Проверьте имена сервисов в application.yaml
   - Проверьте конфигурацию eureka.client.service-url

3. **Ошибки при компиляции**:
   ```bash
   mvn clean compile
   # Или
   mvn clean install
   ```

4. **H2 Console не подключается**:
   - Используйте правильный JDBC URL: `jdbc:h2:mem:hoteldb`
   - Username: `sa`, Password: `admin`
   - Убедитесь, что сервис запущен
