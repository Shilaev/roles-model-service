# 🔐 ROLES MODEL SERVICE

> Микросервис предоставляет единую точку входа для аутентификации и авторизации пользователей.  
> Работает как прокси между сервисами, обеспечивая безопасность на основе ролевой модели доступа.

---

## 📋 Содержание

- [📖 Описание](#-описание) - Общее описание приложения
- [🔌 API](#-api) - Описание API приложения с примерами
- [⚙️ Конфигурационный файл .yaml](#️-конфигурационный-файл-yaml) - Правила написания и размещения
- [🚀 Использование](#-использование) - Примеры взаимодействия с микросервисом
- [▶️ Запуск](#️-запуск) - Установка и запуск приложения
- [🏗️ Архитектура](#️-архитектура)
  - [База данных](#база-данных) - Структура и схема данных
  - [Устройство микросервиса](#устройство-микросервиса) - Бизнес-логика приложения
  - [Технологии / Библиотеки](#технологии--библиотеки) - Используемые зависимости
- [🧪 Тестирование](#-тестирование) - Стратегия и подходы к тестированию

---

## 📖 Описание

### Общая схема взаимодействия с сервисом

<div style="text-align: left; width: 700px;">
  <img src="./resources/interaction_diagram.png" alt="interaction_diagram" width="700" />
  <p style="text-align: center;"><em>Диаграмма взаимодействия Frontend - Roles Model Service - Backend</em></p>
</div>

**Frontend** отправляет запросы на **Roles Model Service** через эндпоинт `/roles-model/dynamic-route/{*path}`.  
**Roles Model Service** валидирует JWT токен согласно конфигурационному файлу `.yaml` и данным в базе.  
При успешной проверке **Roles Model Service** проксирует запрос на **Backend** по адресу, указанному в конфигурационном файле.

Для использования сервиса необходимо создать конфигурационный файл в формате **YAML** и маршрутизировать запросы через этот микросервис. Он выступает посредником между любыми компонентами системы — будь то фронтенд и бэкенд, микросервисы между собой или внешние API — проверяя каждый запрос на основе правил из конфигурации перед его перенаправлением.

### Процесс аутентификации и генерации JWT

<div style="text-align: left; width: 500px;">
  <img src="./resources/authentication_diagram.png" alt="authentication_diagram" width="500" />  
  <p style="text-align: center;"><em>Диаграмма аутентификации</em></p>
</div>

#### Пошаговый процесс:

1. **Логин:** Frontend отправляет login-запрос с учетными данными на Roles Model Service
2. **Проверка:** Сервис проверяет username/password в базе данных
3. **Генерация токена:** При успешной аутентификации генерируется JWT токен с информацией о правах пользователя
4. **Получение токена:** Frontend получает JWT и должен включать его в Cookie для всех последующих запросов
5. **Валидация:** Каждый запрос проверяется на основе прав, закодированных в токене

#### Структура JWT токена

```json
{
  "sub": "24f73700-2b43-4c3a-a73d-064798e245ba",
  "username": "username",
  "privileges": [
    "1945366b-3f9b-4126-a12b-169b7dfa6312",
    "1802d7c2-caf7-4f39-a705-36e0b7fa8398"
  ],
  "namespaceNames": [
    "fool-service-namespace",
    "something-else-service-namespace"
  ],
  "createdAt": "2025-12-03T10:15:30+01:00",
  "expiresAt": "2026-12-03T10:15:30+01:00"
}
```

---

## 🔌 API

### roles-model

- **Namespace**
  - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
  - [/roles-model/update/namespace | PATCH](#-roles-modelupdatenamespace--patch) - Обновление пространства имен
  - [/roles-model/read/namespace-by-id | GET](#-roles-modelreadnamespace-by-id--get) - Получение пространства имен по id
  - [/roles-model/read/namespace-by-ids | GET](#-roles-modelreadnamespace-by-ids--get) - Получение пространств имен по списку ids
  - [/roles-model/read/namespace-by-title | GET](#-roles-modelreadnamespace-by-title--get) - Получение пространства имен по title
- **Node**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **User**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **Privilege**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **Flag**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **Situation data**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **Library data**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен
- **Authentication**
    - [/roles-model/create/namespace | POST](#-roles-modelcreatenamespace--post) - Создание пространства имен


Этот домен API предоставляет возможность управления базой данных пользователей: создание пространств имен, пользователей, привилегий, нод и других сущностей.

---

### ⚡ `/roles-model/create/namespace` | `POST`
> Создание пространства имен

| Запрос | Ответ |
|--------|-------|
| **title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" | **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" |

<br>

### ⚡ `/roles-model/update/namespace` | `PATCH`
> Обновление пространства имен

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" | **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" |

<br>

### ⚡ `/roles-model/read/namespace-by-id` | `GET`
> Получение пространства имен по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210" | **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" |

<br>

### ⚡ `/roles-model/read/namespace-by-ids` | `GET`
> Получение пространств имен по списку ids

| Запрос                                                                                           | Ответ |
|--------------------------------------------------------------------------------------------------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9b7210",<br/>"20d73396-a3a9-49e9-b812-963a7f9b7210" | **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client"<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" |

<br>

### ⚡ `/roles-model/read/namespace-by-title` | `GET`
> Получение пространства имен по title

| Запрос | Ответ |
|--------|-------|
| **title**: "roles-model-service" | **id**: "20d73396-a3a9-49e9-b812-963a7f9b7210"<br/>**title**: "roles-model-service"<br/>**description**: "тестовый неймспейс для приложения roles-model-service-client" |

<br>

---

<br>

### ⚡ `/roles-model/create/node` | `POST`
> Создание ноды

| Запрос | Ответ |
|--------|-------|
| **title**: "Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**namespace**: "20d73396-a3a9-49e9-b812-963a7f9b7210" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**path**: "/root-node" |

<br>

### ⚡ `/roles-model/read/node-by-id` | `GET`
> Получение ноды по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**path**: "/root-node" |

<br>

### ⚡ `/roles-model/read/node-by-ids` | `GET`
> Получение нод по списку ids

| Запрос | Ответ |
|--------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>"20d73396-a3a9-49e9-b812-963a7f9g2019" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**path**: "/root-node"<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9g2019"<br/>**title**: "Child node"<br/>**type**: "Item"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**path**: "/root-node/child-node" |

<br>

### ⚡ `/roles-model/read/node-by-path` | `GET`
> Получение ноды по пути

| Запрос | Ответ |
|--------|-------|
| **path**: "/root-node" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**path**: "/root-node" |

<br>

### ⚡ `/roles-model/update/node` | `PATCH`
> Обновление ноды

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Updated Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null** | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "Updated Root node"<br/>**type**: "Group"<br/>**parentId**: "20d73396-a3a9-49e9-b812-963a7f9b3512" **or null**<br/>**path**: "/updated-root-node" |

<br>

---

<br>

### ⚡ `/roles-model/create/user` | `POST`
> Создание пользователя

| Запрос | Ответ |
|--------|-------|
| **username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null<br/>**userFlags**: {"flag1-uuid": true, "flag2-uuid": false}<br/>**situationData**: ["situation1-uuid", "situation2-uuid"]<br/>**libraryData**: ["library1-uuid", "library2-uuid"]<br/>**namespaces**: ["namespace1-uuid", "namespace2-uuid"]<br/>**privileges**: ["privilege1-uuid", "privilege2-uuid"]<br/>**nodes**: ["node1-uuid", "node2-uuid"] | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null<br/>**userFlags**: {"flag1-uuid": true, "flag2-uuid": false}<br/>**situationData**: ["situation1-uuid", "situation2-uuid"]<br/>**libraryData**: ["library1-uuid", "library2-uuid"]<br/>**namespaces**: ["namespace1-uuid", "namespace2-uuid"]<br/>**privileges**: ["privilege1-uuid", "privilege2-uuid"]<br/>**nodes**: ["node1-uuid", "node2-uuid"] |

<br>

### ⚡ `/roles-model/read/user-by-id` | `GET`
> Получение пользователя по id (полная информация)

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null<br/>**userFlags**: {"flag1-uuid": true, "flag2-uuid": false}<br/>**situationData**: ["situation1-uuid", "situation2-uuid"]<br/>**libraryData**: ["library1-uuid", "library2-uuid"]<br/>**namespaces**: ["namespace1-uuid", "namespace2-uuid"]<br/>**privileges**: ["privilege1-uuid", "privilege2-uuid"]<br/>**nodes**: ["node1-uuid", "node2-uuid"] |

<br>

### ⚡ `/roles-model/read/user-only-by-id` | `GET`
> Получение базовой информации о пользователе по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null |

<br>

### ⚡ `/roles-model/read/user-only-by-username` | `GET`
> Получение базовой информации о пользователе по username

| Запрос | Ответ |
|--------|-------|
| **username**: "john_doe" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null |

<br>

### ⚡ `/roles-model/read/user-with-flag-by-id` | `GET`
> Получение пользователя с флагами по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**username**: "john_doe"<br/>**password**: "securePassword123"<br/>**isEnabled**: true<br/>**disabledReason**: null<br/>**disabledAt**: null<br/>**isBlocked**: false<br/>**blockedReason**: null<br/>**blockedAt**: null<br/>**userFlags**: {"flag1-uuid": true, "flag2-uuid": false} |

<br>

---

<br>

### ⚡ `/roles-model/create/privilege` | `POST`
> Создание привилегии

| Запрос | Ответ |
|--------|-------|
| **title**: "READ_USERS" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "READ_USERS" |

<br>

### ⚡ `/roles-model/read/privilege-by-id` | `GET`
> Получение привилегии по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "READ_USERS" |

<br>

### ⚡ `/roles-model/read/privilege-by-ids` | `GET`
> Получение привилегий по списку ids

| Запрос | Ответ |
|--------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>"20d73396-a3a9-49e9-b812-963a7f9g2019" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "READ_USERS"<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9g2019"<br/>**title**: "WRITE_USERS" |

<br>

---

<br>

### ⚡ `/roles-model/create/flag` | `POST`
> Создание флага

| Запрос | Ответ |
|--------|-------|
| **title**: "ADMIN_FLAG" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "ADMIN_FLAG" |

<br>

### ⚡ `/roles-model/read/flag-by-id` | `GET`
> Получение флага по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "ADMIN_FLAG" |

<br>

### ⚡ `/roles-model/read/flag-by-ids` | `GET`
> Получение флагов по списку ids

| Запрос | Ответ |
|--------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>"20d73396-a3a9-49e9-b812-963a7f9g2019" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "ADMIN_FLAG"<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9g2019"<br/>**title**: "USER_FLAG" |

<br>

---

<br>

### ⚡ `/roles-model/create/situation-data` | `POST`
> Создание ситуационных данных

| Запрос | Ответ |
|--------|-------|
| **title**: "User Location"<br/>**varcharValue**: "Moscow"<br/>**intValue**: 100 | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "User Location"<br/>**varcharValue**: "Moscow"<br/>**intValue**: 100 |

<br>

### ⚡ `/roles-model/read/situation-data-by-id` | `GET`
> Получение ситуационных данных по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "User Location"<br/>**varcharValue**: "Moscow"<br/>**intValue**: 100 |

<br>

### ⚡ `/roles-model/read/situation-data-by-ids` | `GET`
> Получение ситуационных данных по списку ids

| Запрос | Ответ |
|--------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>"20d73396-a3a9-49e9-b812-963a7f9g2019" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**title**: "User Location"<br/>**varcharValue**: "Moscow"<br/>**intValue**: 100<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9g2019"<br/>**title**: "User Department"<br/>**varcharValue**: "IT"<br/>**intValue**: 50 |

<br>

---

<br>

### ⚡ `/roles-model/create/library-data` | `POST`
> Создание библиотечных данных

| Запрос | Ответ |
|--------|-------|
| **data**: {"name": "User Manual", "version": "1.0", "pages": 150} | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**data**: {"name": "User Manual", "version": "1.0", "pages": 150} |

<br>

### ⚡ `/roles-model/read/library-data-by-id` | `GET`
> Получение библиотечных данных по id

| Запрос | Ответ |
|--------|-------|
| **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**data**: {"name": "User Manual", "version": "1.0", "pages": 150} |

<br>

### ⚡ `/roles-model/read/library-data-by-ids` | `GET`
> Получение библиотечных данных по списку ids

| Запрос | Ответ |
|--------|-------|
| **ids**: <br/>"20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>"20d73396-a3a9-49e9-b812-963a7f9g2019" | **id**: "20d73396-a3a9-49e9-b812-963a7f9g2018"<br/>**data**: {"name": "User Manual", "version": "1.0", "pages": 150}<br/><br/>**id**: "20d73396-a3a9-49e9-b812-963a7f9g2019"<br/>**data**: {"name": "API Guide", "version": "2.1", "sections": 25} |

<br>

---

<br>

### ⚡ `/roles-model/auth/authenticate` | `POST`
> Аутентификация пользователя

| Запрос | Ответ |
|--------|-------|
| **username**: "john_doe"<br/>**password**: "securePassword123"<br/>**namespaceName**: ["admin", "user"] | **JWT Token**: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." |

<br>

### ⚡ `/roles-model/auth/first-initialization` | `POST`
> Первичная инициализация системы

| Запрос | Ответ |
|--------|-------|
| **username**: "admin"<br/>**password**: "adminPassword123" | **Success message**: "System initialized successfully" |

<br>

### ⚡ `/roles-model/dynamic-route/{*path}` | `ALL`
> Динамическая маршрутизация (прокси)

| Запрос | Ответ |
|--------|-------|
| **path**: "api/v1/users"<br/>**request**: HTTP запрос любого типа | **Proxied response**: Ответ от целевого сервиса в виде байтового массива |

<br>

---

## Концепция Namespace

Микросервис организует данные через **namespace** — изолированные пространства имен для группировки пользователей и правил доступа.

### Принцип работы

| Компонент           | Описание                                                     | Пример                                        |
|---------------------|--------------------------------------------------------------|-----------------------------------------------|
| **Namespace**       | Логическая группа, объединяющая пользователей и конфигурацию | `ui4vs`                                       |
| **База данных**     | Пользователи и их привилегии хранятся в рамках namespace     | Таблица `users` с полем `namespace = 'ui4vs'` |
| **Конфигурация**    | YAML файл с правилами доступа для namespace                  | `ui4vs.yaml`                                  |

### Алгоритм обработки запроса

1. **Определение namespace** из JWT
2. **Загрузка конфигурации** из соответствующего YAML файла
3. **Поиск пользователя** в базе данных в рамках namespace
4. **Проверка привилегий** согласно правилам конфигурации
5. **Принятие решения** о доступе и проксировании запроса

### Пример структуры

```
Сервис: ui4vs
│
├── Конфигурация
│   └── roles-model-service/security/ui4vs.yaml
│
└── База данных
    └── Namespace: "ui4vs"
        ├── user1 → привилегии: [USER, ADMIN]
        ├── user2 → привилегии: [USER]
        └── user3 → привилегии: [VIEWER]
```

---

## ⚙️ Конфигурационный файл .yaml

Конфигурационный файл определяет правила доступа и маршрутизации запросов. Должен содержать следующую структуру:

```yaml
security:
  privilege-mapping:
  address-mapping:
```

### Размещение конфигурации

Конфигурационный файл YAML должен располагаться в директории `roles-model-service/security/`

```
roles-model-service
├── security
│   └── namespace_name.yaml  ← Ваш конфигурационный файл
└── ...
```

**⚠️ Важно:** Имя конфигурационного файла должно совпадать с `namespace`, зарегистрированным в базе.

### Пример конфигурации

```yaml
security:
  privilege-mapping:
    - path: [ "/secured-info/**" ]
      methods: [ "POST", "GET", "UPDATE", "DELETE" ]
      privileges: [ "ADMIN" ]

    - path: [ "/public-info/**" ]
      methods: [ "GET", "POST" ]
      privileges: [ "PERMIT_ALL" ]

    - path: [ "/test-api/secured-info", "/test-api/post-info" ]
      methods: [ "ALL" ]
      privileges: [ "USER", "SIA-USER" ]

  address-mapping: # source -> target
    - [ "localhost", "localhost:9090" ]
    - [ "192.168.0.1", "localhost:9090" ]
```

---

## Структура privilege-mapping

Секция `privilege-mapping` определяет правила доступа к эндпоинтам:

| Параметр         | Описание                                                                                                                                                          | Пример                            |
|------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------|
| **`path`**       | Список эндпоинтов с поддержкой [Ant path patterns](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/AntPathMatcher.html) | `["/api/**", "/users/*"]`         |
| **`methods`**    | Список разрешенных HTTP методов                                                                                                                                   | `["GET", "POST", "ALL"]`          |
| **`privileges`** | Список привилегий для доступа                                                                                                                                     | `["ADMIN", "USER", "PERMIT_ALL"]` |

### Специальные ключевые слова

| Ключевое слово   | Область применения | Описание                                         |
|------------------|--------------------|--------------------------------------------------|
| **`ALL`**        | `methods`          | Применяется ко всем HTTP методам сразу           |
| **`PERMIT_ALL`** | `privileges`       | Разрешает доступ всем пользователям без проверки |

### Примеры правил доступа

#### Администратор с чётким указанием HTTP методов

```yaml
- path: [ "/secured-info/**" ]
  methods: [ "POST", "GET", "UPDATE", "DELETE" ]
  privileges: [ "ADMIN" ]
```

Эндпоинты `/secured-info/**` с указанными HTTP методами доступны только пользователям с привилегией `ADMIN`.

#### Пользователь только с GET методом

```yaml
- path: [ "/user-pages/**" ]
  methods: [ "GET" ]
  privileges: [ "USER" ]
```

Пользователям с привилегией `USER` доступен GET запрос по путям `/user-pages/**`.

#### Несколько привилегий и все HTTP методы

```yaml
- path: [ "/secured-info/**", "/test-api/post-info" ]
  methods: [ "ALL" ]
  privileges: [ "ADMIN", "USER" ]
```

Указанные эндпоинты со всеми HTTP методами доступны пользователям с привилегиями `ADMIN` или `USER`.

#### Публичный доступ

```yaml
- path: [ "/analytics/count-online-users" ]
  methods: [ "GET" ]
  privileges: [ "PERMIT_ALL" ]
```

Эндпоинт `/analytics/count-online-users` с методом GET доступен всем пользователям.

### Важные особенности работы с путями

Пути в `path` обрабатываются с помощью [AntPathMatcher](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/AntPathMatcher.html):

| Результат         | Паттерн              | Путь                  | Пояснение                              |
|-------------------|----------------------|-----------------------|----------------------------------------|
| ✅ **Работает**    | `"/secured-info/**"` | `"/secured-info/api"` | Правильный паттерн для вложенных путей |
| ❌ **Не работает** | `"**"`               | `"/secured-info/api"` | Паттерн не учитывает начальный слеш    |
| ❌ **Не работает** | `"*"`                | `"/secured-info/api"` | Одна звездочка не покрывает слеши      |

#### Рекомендуемые паттерны

- **`"/**"`** — для всех эндпоинтов
- **`"/api/**"`** — для всех эндпоинтов, начинающихся с `/api/`
- **`"/users/*"`** — для эндпоинтов вида `/users/123` (один уровень)
- **`"/users/**"`** — для эндпоинтов вида `/users/123/profile/settings` (любая вложенность)

---

## Структура address-mapping

Секция `address-mapping` определяет маршрутизацию запросов после успешной авторизации:

**Формат:** `[ "источник", "назначение" ]`

- **Источник** — хост, с которого приходит запрос
- **Назначение** — хост и порт целевого сервиса

### Примеры маршрутизации

#### Простая маршрутизация

```yaml
address-mapping:
  - [ "localhost", "localhost:9090" ]
```

Запросы с `localhost` перенаправляются на `localhost:9090`.

#### Множественная маршрутизация

```yaml
address-mapping:
  - [ "localhost", "localhost:9090" ]
  - [ "192.168.0.1", "localhost:9090" ]
```

Запросы с разных хостов направляются на один бэкенд.

#### Сложная сетевая топология

```yaml
address-mapping:
  - [ "localhost", "192.168.2.21:9999" ]
  - [ "192.168.142.50", "192.168.2.142:3282" ]
  - [ "192.168.2.187", "192.168.2.187:2365" ]
  - [ "192.168.122.1", "192.168.2.187:3074" ]
```

Каждый источник маршрутизируется на свой специфический бэкенд.

---

## 🚀 Использование

### Первый запуск и настройка пространства имен

После первого запуска приложения необходимо выполнить следующие шаги:

1. **Создать конфигурационный файл** YAML в директории `roles-model-service/security/`
2. **Настроить правила доступа** в секции `privilege-mapping`
3. **Определить маршруты** в секции `address-mapping`
4. **Инициализировать root админа** `roles-model/auth/first-initialization`. Это действие доступно только 1 раз.  
   Этот шаг сгенерирует JWT, который позволит совершить любое действие. А так же сразу создать root-namespace, в 
   который можно будет в дальнейшем хранить root пользователи для других namespaces.  
   Рекомендуется сразу придумать сложный пароль.
5. **Создать Namespace** `roles-model/create/namespace`. title должен быть идентичен наименованию файла YAML.  
Далее заполняем базу любым удобным способом. Главное, чтобы в ней были пользователи с привилегиями.
6. **Создать Privileges** `roles-model/create/privilege`
7. **Создать User** `roles-model/create/user`

<div style="text-align: left; width: 900px;">
  <img src="./resources/first_initialization_with_service.png" alt="first_initialization_with_service" width="900" />  
  <p style="text-align: center;"><em>Первичный запуск и регистрация сервиса</em></p>
</div>

### Регистрация пространства имен

Если уже существует пользователь, у которого есть права на доступ к функциям создания `namespaces`, `users` и так 
далее, то нужно выполнить следующие шаги.

1. **Создать конфигурационный файл** YAML в директории `roles-model-service/security/`
2. **Настроить правила доступа** в секции `privilege-mapping`
3. **Определить маршруты** в секции `address-mapping`
4. **Использовать JWT** в дальнейшем для любого запрос необходимо класть `jwt` токен в requestHeader.
5. **Создать Namespace** `roles-model/create/namespace`. title должен быть идентичен наименованию файла YAML.  
   Далее заполняем базу любым удобным способом. Главное, чтобы в ней были пользователи с привилегиями.  
6. **Создать Privileges** `roles-model/create/privilege`
7. **Создать User** `roles-model/create/user`

<div style="text-align: left; width: 900px;">
  <img src="./resources/service_registration.png" alt="service_registration" width="900" />  
  <p style="text-align: center;"><em>Регистрация сервиса</em></p>
</div>

---

## ▶️ Запуск

> 🚧 *В разработке - технические детали запуска, требования к окружению, команды*

---

## 🏗️ Архитектура

### База данных

#### Группы сущностей

<div style="text-align: left; width: 700px;">
  <img src="./resources/db_entities.png" alt="db_entities" width="700" />  
  <p style="text-align: center;"><em>Сущности базы данных</em></p>
</div>

Сущности базы данных делятся на три группы:

- **Контейнерные** — хранят основную информацию и служат контейнерами для других сущностей
- **Свойственные** — содержат дополнительные свойства для фильтрации и расширения сущностей
- **Связующие** — технические сущности, реализующие связи ManyToMany

---

#### Контейнерные таблицы

<div style="text-align: left; width: 900px;">
  <img src="./resources/container_entities.png" alt="container_entities" width="900" />  
  <p style="text-align: center;"><em>Контейнерные таблицы</em></p>
</div>

Эти таблицы позволяют строить древовидные структуры проекта. На схеме справа показано, какие сущности можно хранить внутри контейнерных.

Например, **nodes** может содержать `privileges`, `nodes`, `users`.

Основной контейнер — **namespaces**. При подключении сервиса необходимо создать конфигурационный YAML файл, название которого совпадает с `namespace.title`.

```sql
id          uuid primary key,    -- Уникальный идентификатор сервиса
title       varchar(30) unique, -- Название сервиса (уникальное)
description varchar(300)        -- Описание сервиса
```

Примеры разделения namespace:
- По сервисам (например, `data-analytics-service`)
- Масштабно без привязки к сервису (например, `all-company-services`)

---

#### Структура nodes

`nodes` — сущность для построения древовидной структуры.

```sql
id        uuid primary key,                         -- Уникальный идентификатор узла
title     varchar(30) unique,                       -- Название узла (уникальное)
type      varchar(30),                              -- Тип узла
parent_id uuid references roles_model.nodes (id), -- Родительский узел
path      text                                      -- Путь к узлу (для быстрого поиска)
```

- Можно создавать ноды различных типов: `Group`, `Subgroup` и т.д.
- Для построения дерева достаточно указать `parent_id`
- Автоматически формируется `path` для быстрого поиска

<div style="text-align: left; width: 800px;">
  <img src="./resources/nodes_tree.png" alt="nodes_tree" width="800" />  
  <p style="text-align: center;"><em>Пример древовидной структуры нод</em></p>
</div>

---

#### Свойственные таблицы

Эти таблицы предназначены для привязки свойств к сущностям.

<div style="text-align: left; width: 900px;">
  <img src="./resources/properties_entities.png" alt="properties_entities" width="900" />  
  <p style="text-align: center;"><em>Свойственные таблицы</em></p>
</div>

**privileges** — атомарные права доступа, которые указываются в YAML для определения доступа к эндпоинтам.

```sql
id    uuid primary key,  -- Уникальный идентификатор привилегии
title varchar(30) unique -- Название привилегии (уникальное)
```

**flags** — свойства-флаги для фильтрации, например, `isAdmin`.

```sql
id    uuid primary key,  -- Уникальный идентификатор флага
title varchar(30) unique -- Название флага (уникальное)
```

**flag_entities** — связывает флаги с сущностями.

```sql
flag_id      uuid,       -- Идентификатор флага
entity_id    uuid,       -- Идентификатор сущности
boolean_value bool       -- Значение флага (true/false)
```

Пример привязки флага к пользователю:

```
flag_id = isAdmin.id
entity_id = simple_user.id
boolean_value = true
```

---

#### Другие таблицы

- **situation_data** — в разработке
- **library_data** — в разработке

---

#### Пример структуры данных

<div style="text-align: left; width: 700px;">
  <img src="./resources/example_struct.png" alt="example_struct" width="700" />  
  <p style="text-align: center;"><em>Пример структуры хранения данных</em></p>
</div>

- `namespace` содержит группы пользователей (`node:Group`)
- В группе есть роли (`node:Role`), которые содержат привилегии (`privileges`)
- Роли связаны с пользователями через `nodes_entities`
- Свойства можно добавлять к пользователям, ролям и другим сущностям

---

### Устройство микросервиса

> 🚧 *В разработке — описание внутренней архитектуры, компонентов и потоков данных*

---

### Технологии / Библиотеки

> 🚧 *В разработке — список используемых технологий, фреймворков и библиотек с обоснованием выбора*

---

## 🧪 Тестирование

> 🚧 *В разработке — стратегии, типы тестов и используемые инструменты*

---

## Дополнительные ресурсы

- [Spring AntPathMatcher Documentation](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/AntPathMatcher.html)
- [JWT.io - JSON Web Tokens](https://jwt.io/)
- [YAML Specification](https://yaml.org/spec/)

---

<div align="center">

**🔐 Roles Model Service** | *smk.systems*

</div>