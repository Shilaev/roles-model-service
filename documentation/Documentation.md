# ROLES MODEL SERVICE

Микросервис предоставляет API для аутентификации и авторизации пользователей и для работы с базой данных.

Для использования сервиса необходимо создать конфигурационный файл в формате **.yaml** и отправлять запросы с **фронтенда**
не напрямую на **бэкенд**, а через этот **микросервис**.  
Он принимает запросы, проверяет их на основе правил из **.yaml** и перенаправляет на **бэкенд**.

---

## Содержание

- [Описание](#описание) - Общее описание приложения.
- [API](#api) - Описание api приложения с примерами.
- [Конфигурационный файл .yaml](#конфигурационный-файл-yaml) - Правила написания. Где хранить.
- [Использование](#использование) - Примеры взаимодействия с микросервисом.
- [Запуск](#запуск) - Как установить и запустить приложение. Пошаговая 
  инструкция.
- [Архитектура](#архитектура)
    - [База Данных](#база-данных) - Как устроена база данных.
    - [Устройство микросервиса](#устройство-микросервиса-) - Как устроена бизнес логика приложения.
    - [Технологии / Библиотеки](#технологии--библиотеки-) - Про зависимости.
- [Тестирование](#тестирование) - Про то как тестировать.

---

## Описание

<div style="text-align: left; width: 700px;">
  <img src="./resources/interaction_diagram.png" alt="interaction_diagram" width="700" />
  <p><em>Диаграмма взаимодействия Frontend - Roles Model Service - Backend</em></p>
</div>

**Frontend** отправляет данные по адресу **Roles Model Service**.  
**Roles Model Service** проверяет `JWT` по конфигурационному файлу `.yaml`, а также по данным в базе.  
Если всё хорошо, **Roles Model Service** перенаправляет запрос на **Backend** по адресу,  
указанному в конфигурационном `.yaml` файле.

---

## API

(описание endpoint’ов, параметры, примеры)

---

## Конфигурационный файл .yaml

Конфигурационный .yaml файл должен иметь следующую структуру:

```yaml
security:
  privilege-mapping:
  address-mapping:
```

### Пример конфигурации:

Так выглядит конфигурационный файл **.yaml**,  
который должен лежать внутри **roles-model-service** в папке `docker/security/.yaml`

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

  address-mapping: # source -> listener
    - [ "localhost:55685", "localhost:9090" ]
    - [ "localhost:4444", "localhost:3333" ]
```

<br>

### Структура privilege-mapping

Внутри `privilege-mapping` нужно указать:

- `path`: список эндпоинтов. Использовать Ant path style pattens.
- `methods`: список методов.
- `privileges`: список привилегий, которым доступно данное взаимодействие.

### Ключевые слова

- `ALL`: Если нужно указать сразу все HTTP методы, а не писать по одному (`POST`, `GET`, `UPDATE` и т.д.), можно просто
  написать `methods: ["ALL"]`.
- `PERMIT_ALL`: Если хочется разрешить доступ всем, независимо от привилегий, можно написать
  `privileges: ["PERMIT_ALL"]`.


### Примеры:

```yaml
- path: [ "/secured-info/**" ]
  methods: [ "POST", "GET", "UPDATE", "DELETE" ]
  privileges: [ "ADMIN" ]
```

Эндпоинты `/secured-info/**` с HTTP методами `POST`, `GET`, `UPDATE`, `DELETE` доступны пользователю, у которого есть
привилегия `ADMIN`.

<br>

```yaml
- path: [ "/secured-info/**", "/test-api/post-info" ]
  methods: [ "ALL" ]
  privileges: [ "ADMIN", "USER" ]
```

Эндпоинты `/secured-info/**`, `/test-api/post-info` со всеми возможными HTTP методами доступны пользователю, у
которого есть привилегия `ADMIN` или `USER`


<br> 

```yaml
- path: [ "/test-api/post-info" ]
  methods: [ "GET" ]
  privileges: [ "PERMIT_ALL" ]
```

Эндпоинт `/test-api/post-info` с HTTP методом `GET` доступны всем пользователям.


### Важные замечания

Пути, указанные в `path`, должны быть написаны с учетом работы метода `match()` класса [springframework.util.
AntPathMatcher](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/AntPathMatcher.html).  
Например, `match("/secured-info/**", "/secured-info/api")` вернет `true`

**Не** сработает идея: `path: ["**"]` или `path: ["*"]`. Кажется, что таким образом можно указать абсолютно все эндпоинты.  
Но это заблуждение, потому что `.match("*", "/secured-info/api")` вернет `false`.  
Это связано с тем, как **AntPathMatcher** обрабатывает символ `/`.  
На самом деле там должно быть так `.match("/**", "/secured-info/api")` - все эндпоинты,  
либо более специфично `.match("/**/**", "/secured-info/api")` - эндпоинты конкретно такого вида.

---

## Использование

### Первый запуск

После первого запуска приложения 

### Настройка взаимодействия Frontend --- Roles-Model-Service --- Backend

### Аутентификация. Логин. Генерация JWT 

<div style="text-align: left; width: 500px;">
  <img src="./resources/authentication_diagram.png" alt="authentication_diagram" width="500" />  
  <p><em>Диаграмма аутентификации</em></p>
</div>

**Frontend** посылает `login-запрос` на **Roles Model Service**.  
Сервис проверяет `username`/`password` с данными в базе.  
Если всё хорошо, генерируется `JWT`, который необходимо подкладывать в `Cookie` в каждом запросе.  
В нём содержится информация о доступных пользователю правах  
и другая необходимая информация для успешной проверки доступа.  
Затем сервис возвращает `JWT` в виде строки обратно **Frontend**.

---

## Запуск

(технические детали запуска, окружение, команды)

---

## Архитектура

(внутренние детали: база данных, устройство сервиса, технологии / библиотеки)

---

### База Данных

### Устройство микросервиса

### Технологии / Библиотеки
