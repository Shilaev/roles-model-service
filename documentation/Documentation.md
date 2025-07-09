# ROLES-MODEL-SERVICE

Микросервис ролевой модели, который отвечает за проверку пользовательских прав и взаимодействие с базой данных.  
Сервис предоставляет API для работы с базой данных, а также для аутентификации и авторизации пользователей.

Для использования сервиса необходимо создать конфигурационный файл в формате .yaml и отправлять запросы с фронтенда
не напрямую на бэкенд, а через этот микросервис.  
Он принимает запросы, проверяет их на основе правил из .yaml и перенаправляет на бэкенд.

---

## Содержание

- [Описание](#описание)
- [Требования](#требования)
- [Установка](#установка)
- [Запуск](#запуск)
- [Использование](#использование)
- [Архитектура](#архитектура)
    - [Use Case диаграмма](#use-case-диаграмма)
    - [ERD диаграмма](#erd-диаграмма)
- [API](#api)
- [Тестирование](#тестирование)
- [Лицензия](#лицензия)

---

## Описание

#### Общее взаимодействие

Frontend отправляет данные по адресу **Roles Model Service**.  
**Roles Model Service** проверяет `JWT` по файлу `.yaml`, а также по данным в базе.  
Если всё хорошо, **Roles Model Service** перенаправляет запрос на **Backend** по адресу,  
указанному в `.yaml` файле.

<div style="text-align: left; width: 600px;">
  <img src="./resources/interaction_diagram.png" alt="interaction_diagram" width="600" />
  <p><em>Диаграмма взаимодействия frontend-backend</em></p>
</div>

#### Аутентификация

Frontend посылает `login-запрос` на **Roles Model Service**.  
Сервис проверяет `username`/`password` с данными в базе.  
Если всё хорошо, генерируется `JWT`, который необходимо подкладывать в `Cookie` в каждом запросе.  
В нём содержится информация о доступных пользователю правах и другая необходимая информация для успешной проверки доступа.

<div style="text-align: left; width: 400px;">
  <img src="./resources/authentication_diagram.png" alt="authentication_diagram" width="400" />  
  <p><em>Диаграмма аутентификации</em></p>
</div>

---


## Требования


- Java 11+
- Spring Boot 2.7+
- Maven/Gradle
- База данных (например, PostgreSQL, MySQL и т.д.)

---

## Установка

1. Клонировать репозиторий:

   ```bash
   git clone https://github.com/username/project.git

```mermaid
graph TD
    User --> Login
    User --> Register
```

```mermaid
---
title: Order example
---
erDiagram
    CUSTOMER ||--o{ ORDER: places
    ORDER ||--|{ LINE-ITEM: contains
    CUSTOMER }|..|{ DELIVERY-ADDRESS: uses
```


