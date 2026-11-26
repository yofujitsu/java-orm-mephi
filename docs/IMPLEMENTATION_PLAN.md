# Учебная платформа — ORM-фреймворки для Java

> План составлен до реализации. Реализованный API и текущие инструкции находятся в [README](../README.md) и [справочнике API](API.md); расхождения со старым планом считать архивными предложениями.

План итогового проекта по дисциплине «ORM-фреймворки для Java», МИФИ / Skillfactory, 3-й семестр. Приложение должно хранить курсы и учебные материалы, записывать студентов на обучение, принимать домашние работы и проводить тестирование знаний.

> **Статус на 26.11.2026:** проект реализован. Этот документ сохраняет исходный разбор и план; фактические инструкции и API см. в [README](../README.md) и [справочнике API](API.md). Чек-лист сдачи в конце обновлён по текущему состоянию. GitHub/LMS отмечены отдельно, поскольку это внешние действия.

## Задание и критерии

Изучены все четыре раздела задания:

- [Введение](https://apps.skillfactory.ru/learning/course/course-v1:skillfactory+MIFIDEV-3sem+2026/block-v1:skillfactory+MIFIDEV-3sem+2026+type@sequential+block@b414214638ec43919d94d0421b76537d/block-v1:skillfactory+MIFIDEV-3sem+2026+type@vertical+block@c9f3a5a5539f41df8a0cfc09e75dc143).
- [Технические требования и пример модели](https://apps.skillfactory.ru/learning/course/course-v1:skillfactory+MIFIDEV-3sem+2026/block-v1:skillfactory+MIFIDEV-3sem+2026+type@sequential+block@b414214638ec43919d94d0421b76537d/block-v1:skillfactory+MIFIDEV-3sem+2026+type@vertical+block@17c60512607b4be5b64b4fab22aae194).
- [Этапы выполнения и дополнительные задания](https://apps.skillfactory.ru/learning/course/course-v1:skillfactory+MIFIDEV-3sem+2026/block-v1:skillfactory+MIFIDEV-3sem+2026+type@sequential+block@b414214638ec43919d94d0421b76537d/block-v1:skillfactory+MIFIDEV-3sem+2026+type@vertical+block@a89f5f0407054bb696ef0e8cfbfca913).
- [Сдача и критерии оценивания](https://apps.skillfactory.ru/learning/course/course-v1:skillfactory+MIFIDEV-3sem+2026/block-v1:skillfactory+MIFIDEV-3sem+2026+type@sequential+block@b414214638ec43919d94d0421b76537d/block-v1:skillfactory+MIFIDEV-3sem+2026+type@vertical+block@2e77c0312d714364a484f372840c2caf).

Для чтения может потребоваться вход в учебную платформу. На странице сдачи указан срок **30 ноября 2026 года, 23:59 МСК**; перед отправкой проверить его в LMS.

Обязательная основа: Java 17+, Spring Boot, Spring Data JPA / Hibernate, PostgreSQL, Maven или Gradle; 15–20 JPA-сущностей; связи 1:1, 1:N, M:N; ленивые коллекции; CRUD и бизнес-логика; интеграционные тесты; инструкция запуска и репозиторий с исходниками.

| Критерий | Максимум | Где закрывается в плане |
|---|---:|---|
| Модель из 15–20 сущностей и все типы связей | 6 | Этап 2 |
| Репозитории и CRUD | 5 | Этапы 2–4 |
| Курсы, модули и уроки | 4 | Этап 2 |
| Запись, отписка и списки студентов / курсов | 3 | Этап 3 |
| Домашние задания, решения и оценки | 3 | Этап 3 |
| Тесты знаний и результаты | 3 | Этап 4 |
| PostgreSQL, переменные окружения, профили dev/test | 3 | Этап 1 |
| Интеграционные CRUD-тесты | 3 | Этапы 1–4 |
| REST API | 5 | Этап 5 |
| Валидация и обработка ошибок | 3 | Этапы 2–5 |
| Демонстрационные данные | 2 | Этап 6 |
| Unit- и интеграционные тесты: ≥15 тестов или ≥50% покрытия | 3 | Этапы 1–6 |
| Архитектура и качество кода | 3 | Все этапы |
| Документация | 2 | Этап 6 |
| Автоматизация: CI/CD, Dockerfile, Compose, проверки кода | 2 | Этап 7 |
| **Всего** | **50** | |

REST API и UI в тексте задания необязательны для сдачи, но API отдельно оценивается. Поэтому предлагается сначала закончить ядро и тесты, затем API. Интерфейс, JWT, почта и аналитика — после этого, только при наличии времени. У UI нет отдельного критерия в опубликованной таблице. Итоговый балл определяет ментор.

## Предлагаемый подход

Один Spring Boot-проект, одна PostgreSQL, обычные слои `entity → repository → service → web`. Сервисы управляют транзакциями и проверяют бизнес-правила; контроллеры принимают и возвращают DTO. Отдельные интерфейсы для каждого сервиса, универсальный CRUD-фреймворк и микросервисы здесь не нужны.

Возможны два разумных объёма:

| Вариант | Что входит | Компромисс |
|---|---|---|
| Базовая сдача | Модель, репозитории, сервисы, тесты, запускаемый демосценарий | Меньше работы, проверка через тесты и демосценарий |
| **Рекомендуемый** | Базовая сдача + REST, DTO, обработка ошибок | Удобнее демонстрировать; закрывает дополнительные критерии |

Это предложение для реализации, а не утверждение о готовой функциональности.

### Стек

| Компонент | Выбор |
|---|---|
| Java | 21; в задании допускается 17+ |
| Сборка | Maven 3.9.x и Maven Wrapper в репозитории |
| Framework | Spring Boot 3.5.x; при создании `pom.xml` зафиксировать конкретный patch-релиз |
| Доступ к данным | Spring Data JPA, Hibernate из dependency management Spring Boot |
| База | PostgreSQL 17; одинаковый образ для dev и тестов |
| Проверки | JUnit Jupiter, Spring Boot Test, Testcontainers PostgreSQL |
| API | Spring Web, Bean Validation |

Выбор Java 21 и Maven совместим с [требованиями Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/system-requirements.html). В локальном окружении проверены Java **21.0.7** и Maven **3.9.9**. Наличие Docker CLI обнаружено; работа Docker Engine ещё не проверялась.

В `pom.xml` предусмотреть `spring-boot-starter-data-jpa`, `spring-boot-starter-web`, `spring-boot-starter-validation`, драйвер PostgreSQL (`runtime`), `spring-boot-starter-test` и модули Testcontainers для PostgreSQL/JUnit (`test`). Версии Hibernate, драйвера и тестовых библиотек брать из согласованного dependency management; не подбирать их независимо. Использовать `jakarta.persistence.*`.

## Модель данных: 16 сущностей

В примерном перечне задания 15 сущностей, включая `Tag`. Предлагается добавить `LessonSession` для расписания, упомянутого во введении: у урока может быть несколько запланированных занятий. Получается 16 сущностей — в пределах требуемых 15–20. Дополнительный класс расписания — проектное решение, а не отдельное требование к имени класса. `CourseReview` и `Tag` включены в модель, хотя их функциональность описана как необязательная.

У всех сущностей — генерируемый `Long id`. В таблице перечислены остальные основные поля.

| № | Сущность | Поля и ограничения | Связи |
|---:|---|---|---|
| 1 | `User` | name, уникальный email, role: STUDENT/TEACHER/ADMIN | Профиль, преподаваемые курсы, записи, решения, результаты, отзывы |
| 2 | `Profile` | bio, avatarUrl, уникальный user_id | 1:1 с User |
| 3 | `Category` | уникальное name | 1:N с Course |
| 4 | `Course` | title, description, category_id, teacher_id | N:1 с Category/User; 1:N с Module/Enrollment/CourseReview; M:N с Tag |
| 5 | `Module` | title, orderIndex; уникальность (course_id, orderIndex) | N:1 с Course; 1:N с Lesson; 1:0..1 с Quiz |
| 6 | `Lesson` | title, content, videoUrl, orderIndex | N:1 с Module; 1:N с Assignment/LessonSession |
| 7 | `Enrollment` | student_id, course_id, enrolledAt, status; уникальная пара student/course | Две N:1; самостоятельная сущность записи на курс |
| 8 | `Assignment` | title, description, dueDate, maxScore > 0 | N:1 с Lesson; 1:N с Submission |
| 9 | `Submission` | content, submittedAt, status, score, feedback; уникальная пара student/assignment | N:1 с User и Assignment |
| 10 | `Quiz` | title, уникальный module_id | 1:1 с Module; 1:N с Question/QuizSubmission |
| 11 | `Question` | text, orderIndex | N:1 с Quiz; 1:N с AnswerOption |
| 12 | `AnswerOption` | text, isCorrect | N:1 с Question |
| 13 | `QuizSubmission` | score, totalQuestions, takenAt | N:1 с Quiz и User |
| 14 | `CourseReview` | rating 1–5, comment, createdAt; уникальная пара student/course | N:1 с Course и User |
| 15 | `Tag` | уникальное name | M:N с Course через course_tag |
| 16 | `LessonSession` | startsAt, endsAt, meetingUrl; endsAt > startsAt | N:1 с Lesson |

Таблица `course_tag` самостоятельной JPA-сущностью не является и в число 16 не входит.

Для первой версии теста знаний выбрать один правильный ответ на вопрос; `Question.type` пока не нужен. Несколько попыток прохождения Quiz допустимы, каждая сохраняется отдельно. Домашняя работа, в отличие от Quiz, допускает только одно решение студента на задание — это явно требуется в этапах выполнения.

Имена SQL-таблиц задавать явно: например, `app_users`, `course_modules`, `course_reviews`. `Module` — доменный класс в пакете проекта; при конфликте с `java.lang.Module` использовать явный импорт.

```mermaid
erDiagram
    User ||--o| Profile : profile
    User ||--o{ Course : teaches
    Category ||--o{ Course : categorizes
    Course ||--o{ Module : contains
    Module ||--o{ Lesson : contains
    Lesson ||--o{ LessonSession : schedules
    User ||--o{ Enrollment : enrolls
    Course ||--o{ Enrollment : accepts
    Course }o--o{ Tag : tagged
    Lesson ||--o{ Assignment : assigns
    Assignment ||--o{ Submission : receives
    User ||--o{ Submission : submits
    Module ||--o| Quiz : checks
    Quiz ||--o{ Question : contains
    Question ||--o{ AnswerOption : offers
    Quiz ||--o{ QuizSubmission : results
    User ||--o{ QuizSubmission : takes
    Course ||--o{ CourseReview : receives
    User ||--o{ CourseReview : writes
```

## Правила реализации

- Коллекции `OneToMany` и `ManyToMany` — LAZY. Для `ManyToOne` явно задавать LAZY. Не рассчитывать, что обратная сторона `OneToOne` всегда будет ленивой без дополнительных настроек Hibernate; учебный тест строить на `Course.modules`.
- `spring.jpa.open-in-view=false`. Загружать необходимые связи в транзакционном сервисе через адресный `JOIN FETCH`, `@EntityGraph` либо отдельный запрос; DTO собирать до завершения транзакции. Не переводить всю модель в EAGER.
- Не загружать несколько вложенных `List` одним fetch join: структуру курса читать по уровням. Для списков предусмотреть пагинацию; проверить отсутствие запроса на каждый элемент (N+1).
- Владелец связи хранит FK. При добавлении дочернего объекта обновлять обе стороны двунаправленной связи. Не включать связи в `toString`, `equals` и `hashCode`.
- `CascadeType.REMOVE` допустим только для принадлежащих родителю объектов. Удаление курса не должно удалять преподавателя, категорию или общие теги. На `ManyToMany` не ставить REMOVE/ALL.
- Разрешать удаление курса вместе с его учебным содержимым только при отсутствии записей, решений, результатов и отзывов. Если история есть — отказ с понятной ошибкой. Аналогично защищать удаление уроков, заданий, тестов и пользователей с зависимыми данными. Отписка удаляет Enrollment, но сохраняет результаты обучения.
- Уникальность email, записи на курс и решения проверять в сервисе и закреплять ограничениями БД: одна проверка `exists` не защищает от одновременных запросов. Нарушение ограничения превращать в понятную ошибку конфликта.
- Создавать курс может преподаватель; задания и оценки меняет преподаватель этого курса. Записываться и сдавать работы может студент. Для решения/Quiz проверять активную запись на соответствующий курс. Проверки роли по переданному ID в учебном демо не заменяют аутентификацию.
- Оценка домашней работы находится в пределах `0..maxScore`; до проверки она `null`. Для первой версии просроченные работы отклонять; дедлайны сравнивать по `Instant` с внедрённым `Clock` для проверяемых тестов.
- `takeQuiz(studentId, quizId, Map<Long, Long> answers)` проверяет принадлежность вопросов тесту, вариантов — вопросам. Пропуск вопроса даёт 0; неизвестные/чужие ID отклоняются. Каждый вопрос имеет минимум два варианта и ровно один правильный. Балл вычисляет сервер; сохраняются число правильных ответов и общее число вопросов. В клиентские DTO не включать `isCorrect`.
- Для локального `dev` использовать `ddl-auto=update`, для отдельной тестовой БД — `create-drop`. Автоматическое изменение схемы приемлемо для учебного проекта; миграции понадобятся при работе с ценными данными.

## Планируемая структура

```text
java-orm-mephi/
├── pom.xml                       # Java 21, зависимости, Boot plugin, finalName=java-orm-mephi
├── mvnw / mvnw.cmd / .mvn/       # Maven Wrapper
├── compose.yaml                  # PostgreSQL, healthcheck и постоянный volume
├── .env.example                  # пример локальных параметров
├── .gitignore                    # .env, target/, файлы IDE
├── README.md
├── src/main/java/ru/mephi/orm/
│   ├── LearningPlatformApplication.java
│   ├── entity/                   # 15–20 JPA-сущностей и enum
│   ├── repository/               # JpaRepository и запросы
│   ├── service/                  # транзакции и бизнес-операции
│   ├── dto/                      # входные и выходные данные
│   ├── web/                      # REST-контроллеры и обработка ошибок
│   └── config/DemoDataInitializer.java
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── src/test/
    ├── java/ru/mephi/orm/         # unit- и интеграционные *Test.java
    └── resources/application-test.yml
```

Для ключевых сущностей нужны репозитории; отдельные сервисы — для связных бизнес-сценариев, а не автоматически по одному на каждую таблицу. `Dockerfile` и `.github/workflows/ci.yml` добавляются на этапе автоматизации.

## План реализации

Этапы выполняются последовательно. В каждом функциональном этапе сначала описать проверяемый сценарий тестом, затем реализовать минимальный код и запустить соответствующие тесты. Для интеграционных тестов использовать настоящую PostgreSQL через [Testcontainers](https://java.testcontainers.org/modules/databases/postgres/).

| Этап | Работа и основные файлы | Проверяемый результат |
|---|---|---|
| 1. Сборка и БД | `pom.xml`, Wrapper, `LearningPlatformApplication`, `compose.yaml`, три YAML-профиля, `.env.example`, `.gitignore`; `ApplicationContextTest` | Контекст стартует с PostgreSQL Testcontainers; dev/test изолированы; `mvn test` проходит |
| 2. Модель и контент | `entity/*`, `repository/*`, `UserService`, `CourseService`, `ScheduleService`; `SchemaTest`, `CourseServiceTest` | В метамодели 15–20 сущностей; схема и FK создаются; CRUD пользователей, категории, курса, тегов, модулей, уроков и расписания; сохранение/чтение после flush и очистки persistence context |
| 3. Записи и работы | `EnrollmentService`, `AssignmentService`; `EnrollmentServiceTest`, `AssignmentServiceTest` | Запись, отписка, оба списка, выдача/сдача/оценка работ; повторные операции и неверные роли отклоняются; история защищена от удаления |
| 4. Quiz и отзывы | `QuizService`, `CourseReviewService`; `QuizScoringTest`, `QuizServiceTest`, `CourseReviewServiceTest`, `LazyLoadingTest` | Quiz создаётся и проходится, балл вычисляется, результаты читаются; CRUD отзывов; LazyInitializationException воспроизводится и корректная загрузка проверена |
| 5. REST | `web/*Controller`, `dto/*`, `web/ApiExceptionHandler`; `ApiTest` | Основные сценарии доступны через HTTP; CRUD ключевых ресурсов; корректные статусы, валидация, DTO без циклов и утечки правильных ответов |
| 6. Сдаваемый результат | `DemoDataInitializer` под профилем demo, README с фактическими запросами/ответами; полный набор тестов | Демо запускается повторно без дублей; минимум 15 содержательных тестов; инструкция проверена из чистой копии; `mvn clean verify` проходит |
| 7. Автоматизация | `Dockerfile`, расширение Compose, `.github/workflows/ci.yml`, проверка стиля в Maven | CI запускает verify и проверку кода; Docker-образ приложения собирается и поднимается с БД; это дополнительная работа после готовности ядра |

Ключевые методы сервисов: `createCourse`, `addModule`, `addLesson`, `getCourseDetails`, `deleteCourse`; `enrollStudent`, `unenrollStudent`, `getStudentsByCourse`, `getCoursesByStudent`; `submitAssignment`, `gradeSubmission`; `takeQuiz`, `getStudentResults`. Входные сущности находить по ID внутри транзакции; наружу для чтения возвращать DTO.

Ориентир при работе до указанного дедлайна: 26 ноября — этапы 1–2; 27 ноября — этап 3; 28 ноября — этап 4 и ORM-проверки; 29 ноября — API; 30 ноября — демо, документация и запас на исправления. Это оценка, не гарантия: при нехватке времени сначала убрать этап 7 и UI, сохранив обязательные сценарии и тесты.

## Как подготовить сборку

Этот раздел — инструкция для реализации этапа 1. Перечисленные файлы ещё предстоит создать.

1. Создать Maven-проект: groupId `ru.mephi`, artifactId `java-orm-mephi`, packaging `jar`, Java 21. Подключить Spring Boot parent с фиксированной версией ветки 3.5 и зависимости из раздела «Стек».
2. Подключить `spring-boot-maven-plugin` для исполняемого JAR, установить `build.finalName=java-orm-mephi`, добавить Maven Wrapper и зафиксировать его файлы в репозитории.
3. Создать `compose.yaml` с сервисом `db`: образ `postgres:17-alpine`, порт `127.0.0.1:5432:5432`, volume `/var/lib/postgresql/data`, healthcheck через `pg_isready`. Образ и настройки должны совпадать с выбранной версией в интеграционных тестах. Описание параметров — в [документации образа PostgreSQL](https://hub.docker.com/_/postgres).
4. Передавать `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` из `.env`. Добавить `.env` в `.gitignore`; в `.env.example` хранить только учебные значения.
5. Записать общие настройки в `application.yml`, параметры локальной БД и `ddl-auto=update` — в `application-dev.yml`. Для `test` использовать `create-drop` и адрес контейнера через `@DynamicPropertySource`; он должен перекрывать локальные параметры БД.

Пример содержимого будущего `application.yml`:

```yaml
spring:
  jpa:
    open-in-view: false
```

Пример будущего `application-dev.yml`:

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update
```

Профиль `test` активировать в тестах через `@ActiveProfiles("test")`. Не направлять `create-drop` на dev-базу: он удаляет схему. Тестовые классы называть `*Test.java`, чтобы стандартный Maven Surefire запускал их без отдельной настройки Failsafe.

## Целевые команды сборки и запуска

**Выполнять после реализации перечисленных выше файлов.** Команды для PowerShell из корня проекта. Нужны JDK 21 и работающий Docker Desktop с Linux containers; первый запуск требует доступа к Maven-репозиториям и реестру образов.

```powershell
java -version
mvn -version
docker info
docker compose version
```

Подготовить локальные параметры:

```powershell
Copy-Item .env.example .env
```

Задать в `.env` значения `POSTGRES_DB=orm_learning`, `POSTGRES_USER=orm_app`, `POSTGRES_PASSWORD=<локальный пароль>`. Указать выбранный пароль вместо заполнителя. Compose читает `.env`, но отдельно запущенная JVM его автоматически не читает: для приложения установить соответствующие переменные в текущем PowerShell.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/orm_learning'
$env:DB_USER = 'orm_app'
$env:DB_PASSWORD = '<тот же локальный пароль, что в .env>'
docker compose up -d db
docker compose exec db pg_isready -U orm_app -d orm_learning
```

Проверка, сборка и запуск:

```powershell
.\mvnw.cmd clean verify
java -jar target/java-orm-mephi.jar --spring.profiles.active=dev
```

Ожидаемый результат: тесты завершились без ошибок, Maven вывел `BUILD SUCCESS`, появился JAR, приложение подключилось к PostgreSQL и запустилось на порту 8080. `verify` запускает тесты с отдельной PostgreSQL Testcontainers, поэтому Docker нужен и для сборки с тестами. Это ожидаемые результаты будущей реализации, а не выполненная проверка.

Для разработки вместо запуска JAR можно использовать [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/3.5/maven-plugin/run.html):

```powershell
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=dev'
```

Для демоданных после добавления `DemoDataInitializer`:

```powershell
java -jar target/java-orm-mephi.jar --spring.profiles.active=dev,demo
```

Остановка приложения — `Ctrl+C`; базы — `docker compose stop db`. После повторного старта БД данные должны сохраняться в volume. Команды удаления volume не требуются для обычной работы. Если порт 5432 занят, изменить опубликованный порт в Compose и `DB_URL` согласованно. Если API ещё не реализовано, отсутствие страницы на `/` не означает ошибку запуска.

В Linux/macOS использовать `./mvnw` и `export DB_URL=...`, `export DB_USER=...`, `export DB_PASSWORD=...` вместо команд PowerShell. Пока Wrapper не добавлен, установленные `mvn test` / `mvn clean verify` могут использоваться после создания `pom.xml`.

## Предлагаемый REST API

Реализованный состав маршрутов, форматы DTO, коды ответов и примеры запросов приведены в [справочнике API](API.md). Редактирование Quiz целиком заменяет список вопросов до появления первого результата; порядок вопросов соответствует их порядку в теле запроса.

| Метод и путь | Назначение |
|---|---|
| `POST /api/courses` | Создать курс с teacherId и categoryId |
| `GET /api/courses/{id}` | Получить DTO курса со структурой |
| `POST /api/courses/{id}/modules` | Добавить модуль |
| `POST /api/modules/{id}/lessons` | Добавить урок |
| `POST /api/courses/{id}/enrollments` | Записать studentId |
| `DELETE /api/courses/{id}/enrollments/{studentId}` | Отписать студента |
| `GET /api/courses/{id}/students` | Получить студентов курса |
| `GET /api/users/{id}/courses` | Получить курсы студента |
| `POST /api/lessons/{id}/assignments` | Выдать домашнее задание |
| `POST /api/assignments/{id}/submissions` | Передать studentId и текст решения |
| `PATCH /api/submissions/{id}/grade` | Передать teacherId, score и feedback |
| `GET /api/assignments/{id}/submissions` | Получить решения для проверки |
| `GET /api/users/{id}/submissions` | Получить работы студента |
| `POST /api/modules/{id}/quiz` | Создать тест модуля |
| `POST /api/quizzes/{id}/submissions` | Передать studentId и ответы, вычислить результат |
| `GET /api/users/{id}/quiz-results` | Получить результаты студента |
| `GET /api/quizzes/{id}/submissions` | Получить результаты теста для преподавателя |

Создание — HTTP 201; чтение/обновление — 200; успешное удаление — 204. Некорректный ввод — 400; запрещённая роль/операция — 403; отсутствующий объект — 404; дубликат или удаление объекта с защищённой историей — 409. Ответ ошибки формировать централизованно через `@RestControllerAdvice`, например с полями `code`, `message`, `fieldErrors`. Не возвращать SQL, стек исключения или JPA-сущности напрямую.

Без Spring Security такой API предназначен только для локальной демонстрации: переданный `studentId`/`teacherId` не удостоверяет личность. Авторизация нужна до размещения приложения в открытом доступе.

## Проверки и демонстрация

Запланировать минимум следующие 18 сценариев; бизнес-вычисления проверять unit-тестами, сохранение/ограничения — интеграционно, HTTP-контракт — через MockMvc:

1. Контекст поднимается с PostgreSQL; создаются таблицы сущностей и `course_tag`.
2. Создание пользователя и профиля, обновление и удаление профиля; повторный email отклоняется.
3. Курс с категорией, преподавателем, модулями и уроками сохраняется и перечитывается после `flush/clear`.
4. Обновление описания курса и порядка модулей сохраняется; повторная позиция отклоняется.
5. Удаление курса без истории удаляет его содержимое и строки `course_tag`, сохраняя преподавателя, категорию и теги.
6. Удаление курса/задания/пользователя с историей отклоняется без частичной потери данных.
7. Запись студента на курс, оба списка и отписка работают; результаты после отписки сохраняются.
8. Повторная запись на курс отклоняется, включая прямую вставку дубликата с проверкой ограничения БД.
9. Неверная роль и отсутствие активной записи блокируют сдачу работы.
10. Решение сохраняется один раз; повторная сдача отклоняется, ограничения student/assignment действуют в БД.
11. Проверка преподавателем своего курса сохраняет score/status/feedback; чужой преподаватель и оценка вне диапазона отклоняются.
12. Дедлайн проверяется через фиксированный Clock: до, ровно в момент и после дедлайна; принять до и включая дедлайн.
13. Quiz считает правильные, неправильные и пропущенные ответы; сохраняет результат и возвращает списки результатов.
14. Quiz отклоняет пустую структуру, некорректные наборы вариантов и ответы с чужими questionId/optionId.
15. Неинициализированная `Course.modules` вне закрытой транзакции вызывает `LazyInitializationException`; отдельный вариант с нужной загрузкой работает. Сам тест не оборачивать общей `@Transactional`, скрывающей ошибку.
16. Отзывы и расписание поддерживают CRUD; рейтинг вне 1–5 и endsAt ≤ startsAt отклоняются.
17. API возвращает ожидаемые 201/200/204/400/403/404/409, не раскрывает `isCorrect`; чтение списка курсов не порождает линейный рост SQL-запросов на связи.
18. Повторный запуск demo не создаёт дублей; сбой многошаговой сервисной операции откатывает все её изменения.

Демонстрационный набор: преподаватель, два студента, категория, теги, курс «Основы Hibernate», два модуля с уроками, профиль пользователя, занятие в расписании, запись на курс, задание и оценённая работа, Quiz с вариантами, результат и отзыв. Инициализацию выполнять только с профилем `demo`, через сервисы и с проверкой существования данных.

Демонстрационный маршрут: создать/загрузить курс → записать студента → получить материал и задание → сдать и оценить работу → пройти Quiz → получить результаты → показать обработку повторной сдачи и запрет удаления истории. До REST выполнять этот сценарий интеграционным тестом; после REST дополнить README конкретными HTTP-запросами и ответами из работающего приложения.

## Готовность к сдаче

| Пункт | Статус |
|---|---|
| 15–20 JPA-сущностей, связи 1:1, 1:N, M:N и ограничения | Готово: 16 сущностей; связи и ограничения проверяются тестами. |
| Основные CRUD-операции и бизнес-сценарии на PostgreSQL | Готово: курсы, обучение, задания, тесты, отзывы и расписание. |
| Профили dev/test, переменные окружения, отдельная тестовая БД | Готово; интеграционные тесты запускают PostgreSQL через Testcontainers. |
| Lazy Loading и корректная загрузка связанных данных | Готово: `open-in-view=false`, проверка `LazyInitializationException` и количества SQL-запросов. |
| Не менее 15 содержательных тестов, `clean verify` | Готово: последний прогон — 39 тестов, Checkstyle без нарушений. |
| Повторяемые демоданные и фактическая документация | Готово: демо проверено на повторный запуск; см. README и API.md. |
| Swagger UI / OpenAPI | Готово: `/swagger-ui.html`, `/v3/api-docs`. |
| Запуск по README из чистой копии | Готово: чистая копия прошла `clean verify`, Docker Compose, API и Swagger. Для проверки занятый порт 8080 заменён на 18080, PostgreSQL на 5434. |
| `.env`, пароли и `target/` не попадают в Git | Готово по `.gitignore`; перед публикацией проверить состав коммита. |
| Финальная публикация изменений в GitHub и проверка доступа ментора | Готово частично: ветка опубликована в [закрытом репозитории](https://github.com/yofujitsu/java-orm-mephi/tree/feat/learning-platform), GitHub Actions прошёл; доступ ментора нужно проверить в настройках репозитория. |
| Отправка GitHub-ссылки через форму LMS | Остаётся выполнить после публикации. |
