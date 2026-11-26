# Учебная платформа — Java ORM

Итоговый проект по дисциплине «ORM-фреймворки для Java», МИФИ / Skillfactory. Серверное приложение управляет курсами, учебными материалами, расписанием, записями студентов, домашними работами и тестированием знаний.

**Реализовано:** 16 JPA-сущностей, PostgreSQL, CRUD, REST API с интерактивным Swagger UI, сервисные транзакции и бизнес-проверки, демоданные, unit- и интеграционные тесты, Docker и GitHub Actions. Отдельный пользовательский веб-интерфейс и аутентификация в этот проект не входят.

Исходное задание, критерии на 50 баллов и диаграмма модели находятся в [плане реализации](docs/IMPLEMENTATION_PLAN.md). Ссылки на разделы курса доступны там же. Срок сдачи в LMS: **30 ноября 2026 года, 23:59 МСК**.

## Быстрый запуск

Нужны JDK 21 и работающий Docker Desktop с Linux containers. Maven скачивается через Wrapper, PostgreSQL запускается в Docker. Порт приложения 8080 должен быть свободен; порт базы на компьютере задаётся `POSTGRES_PORT` (по умолчанию 5432).

В PowerShell из корня проекта:

```powershell
# Выполнить один раз. Если .env уже есть, не перезаписывать.
Copy-Item .env.example .env
docker info
.\mvnw.cmd -B -ntp clean verify
docker compose --profile app up -d --build
```

Для Linux/macOS скопировать `.env.example` в `.env` и выполнить `bash mvnw -B -ntp clean verify`, затем ту же команду Docker Compose.

`verify` запускает интеграционные тесты с отдельной PostgreSQL Testcontainers, собирает `target/java-orm-mephi.jar` и проверяет Checkstyle. Dockerfile использует уже собранный JAR, поэтому после изменения кода сначала повторить `clean verify`.

Проверить API:

```powershell
docker compose ps
docker compose logs app --tail 30
Invoke-RestMethod 'http://localhost:8080/api/courses'
```

Интерактивная документация доступна по адресу [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html), JSON-описание OpenAPI — `http://localhost:8080/v3/api-docs`.

Ответ списка включает `content`, `totalElements`, `page`, `size`. Демосценарий создаёт курс «Основы Hibernate». Корневой `/` не содержит HTML-страницы: приложение предоставляет JSON API под `/api`.

Остановить, сохранив данные:

```powershell
docker compose --profile app stop
```

Данные сохраняются в Docker volume `postgres_data`. Не удаляйте его, если нужна локальная база. `.env` исключён из Git. В `.env.example` только учебный пароль для локальной разработки.

## Запуск Java на хосте

Для разработки остановить контейнер приложения и оставить PostgreSQL в Docker:

```powershell
docker compose stop app
docker compose up -d db
$env:DB_URL = 'jdbc:postgresql://localhost:5432/orm_learning'
$env:DB_USER = 'orm_app'
$env:DB_PASSWORD = 'local-demo-password'
java -jar target/java-orm-mephi.jar --spring.profiles.active=dev,demo
```

Значения должны совпадать с `.env` и `POSTGRES_PORT`. Java самостоятельно `.env` не загружает. Для пустой БД запустить с профилем `dev` без `demo`. Для запуска из IDE выбрать JDK 21, главный класс `ru.mephi.orm.LearningPlatformApplication`, профиль `dev,demo` и задать три переменные `DB_*`.

| Настройка | Назначение |
|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Инициализация PostgreSQL в Compose; значения хранятся в `.env` |
| `POSTGRES_PORT` | Порт PostgreSQL на компьютере; по умолчанию 5432, если занят — выбрать, например, 5433 |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Подключение приложения; Compose выставляет их для контейнера автоматически |

Профиль `dev` использует `ddl-auto=update`, `test` — `create-drop` только для отдельного контейнера. Не подключать профиль `test` к нужной базе. По умолчанию используется `validate`.

## Демо-сценарий

Профиль `demo` атомарно добавляет преподавателя `teacher@demo.local`, двух студентов, профиль, категорию и тег, курс, два модуля, два урока, записи, задание, оценённое решение, Quiz и результат, отзыв и занятие. Дедлайн задания и время занятия отсчитываются от первого запуска на 30 дней. Идентификаторы будут в логе `Demo ready`.

Повторный запуск не дублирует данные. Он не восстанавливает удалённые вручную части демо. Используйте отдельную учебную базу и не занимайте эти адреса для других пользователей.

Пример отправки работы от второго студента (первый уже сдал её при наполнении):

```powershell
$base = 'http://localhost:8080/api'
$users = (Invoke-RestMethod "$base/users?size=100").content
$student = $users | Where-Object email -eq 'student2@demo.local'
$teacher = $users | Where-Object email -eq 'teacher@demo.local'
$course = (Invoke-RestMethod "$base/courses").content | Where-Object title -eq 'Основы Hibernate'
$details = Invoke-RestMethod "$base/courses/$($course.id)"
$lesson = $details.modules[0].lessons[0]
$assignment = (Invoke-RestMethod "$base/lessons/$($lesson.id)/assignments").content[0]
$body = @{ studentId = $student.id; content = 'Решение с OneToMany и ManyToOne' } | ConvertTo-Json
$submission = Invoke-RestMethod -Method Post "$base/assignments/$($assignment.id)/submissions" -ContentType 'application/json' -Body ([Text.Encoding]::UTF8.GetBytes($body))
$grade = @{ teacherId = $teacher.id; score = 8; feedback = 'Принято' } | ConvertTo-Json
Invoke-RestMethod -Method Patch "$base/submissions/$($submission.id)/grade" -ContentType 'application/json' -Body ([Text.Encoding]::UTF8.GetBytes($grade))
Invoke-RestMethod "$base/users/$($student.id)/submissions"
```

Повторная сдача той же работы вернёт `409 Conflict`. Список всех маршрутов и примеры запросов — в [документации API](docs/API.md).

## Стек и устройство

Java 21, Spring Boot 3.5.16, Spring Data JPA / Hibernate, PostgreSQL 17, Maven Wrapper 3.9.9, Testcontainers.

```text
src/main/java/ru/mephi/orm/
  entity/       JPA-модель и enum
  repository/   Spring Data репозитории
  service/      бизнес-правила и транзакции
  dto/          входные и выходные форматы
  web/          REST-контроллеры, пагинация, обработка ошибок
  config/       демоданные
src/main/resources/              настройки приложения
src/test/                        unit- и интеграционные тесты
config/checkstyle.xml            проверка Java-кода
.github/workflows/ci.yml          GitHub Actions
```

16 сущностей: `User`, `Profile`, `Category`, `Course`, `Tag`, `Module`, `Lesson`, `LessonSession`, `Enrollment`, `Assignment`, `Submission`, `Quiz`, `Question`, `AnswerOption`, `QuizSubmission`, `CourseReview`. Есть связи 1:1, 1:N и M:N. Запись на курс хранится отдельно, чтобы сохранять дату и статус; теги используют join-таблицу `course_tag`.

## Основные правила и ограничения

- Курс и его материалы меняет назначенный преподаватель. Записываться, сдавать работы и проходить Quiz может студент с активной записью. ID роли передаётся в учебном API явно.
- Email нормализуется в нижний регистр. Email, запись студента на курс, решение на задание и отзыв на курс уникальны в базе данных.
- Домашнюю работу можно отправить один раз, до дедлайна включительно. Оценка — `0..maxScore`; до проверки она `null`. Максимум нельзя менять после появления решений.
- В Quiz каждый вопрос имеет минимум два варианта и ровно один правильный. Балл вычисляет сервер; пропуск даёт 0, неизвестный ID отклоняется. Попытки сохраняются отдельно. Варианты ответов в DTO не раскрывают правильность.
- После результатов содержимое Quiz нельзя изменить. Удаление курса или заданий с историей обучения отклоняется; транзакция сохраняет данные, API возвращает `409`.
- Коллекции загружаются LAZY, `open-in-view=false`; сервис собирает DTO внутри транзакции. Тест показывает `LazyInitializationException` при обращении к незагруженной коллекции после завершения сессии.

**Доступ:** проект не использует Spring Security. Переданный `teacherId` или `studentId` проверяет роль, но не удостоверяет личность; чтение также не ограничено владельцем. Используйте приложение только локально, пока не добавлена аутентификация. Docker публикует порты только на localhost.

## Тесты

```powershell
.\mvnw.cmd -B -ntp clean verify
```

Нужен работающий Docker: Testcontainers запускает настоящую PostgreSQL на случайном порту. Dev-база и `.env` для тестов не нужны. Проверяются схема и связи, CRUD, роли, уникальность, дедлайны, Quiz, откат удаления при истории, Lazy Loading, число запросов при чтении курсов и вопросов, повторяемость демосценария.

Последний завершённый прогон: **39 тестов пройдены, нарушений Checkstyle нет**. Отчёты Maven создаёт в `target/surefire-reports/`. GitHub Actions повторяет `clean verify` и собирает Docker-образ при push и pull request после публикации репозитория.

Если Docker Engine недоступен, запустите Docker Desktop и дождитесь успешного `docker info`. Если порт занят, выберите свободный `POSTGRES_PORT` и согласуйте `DB_URL`. Удаление записей с результатами намеренно возвращает 409. Проект не публикует и не сдаёт работу за вас: ссылку на GitHub нужно отправить через LMS.
