# REST API

Все ресурсы доступны под `http://localhost:8080/api`. Интерактивная Swagger UI документация: `http://localhost:8080/swagger-ui.html`; OpenAPI JSON: `http://localhost:8080/v3/api-docs`. Тела — JSON; идентификаторы и роли передаются в запросе, потому что учебная версия не подключает аутентификацию. Не публикуйте приложение в открытом доступе.

Пагинация для списков: `?page=0&size=20`; допустимо `size` 1–100. Ответ: `{ "content": [], "totalElements": 0, "page": 0, "size": 20 }`. Создание возвращает 201, чтение/изменение — 200, удаление — 204. Ошибки: 400 (ввод), 403 (роль/владелец), 404 (не найдено), 409 (дубликат или защищённая история). Ответ ошибки: `{ "code": "...", "message": "...", "fieldErrors": {} }`.

## Пользователи и справочники

| Метод | Путь | Тело / результат |
|---|---|---|
| POST, GET | `/users`, `/users/{id}` | `{ "name": "Аня", "email": "anya@example.org", "role": "STUDENT" }` |
| PUT, DELETE | `/users/{id}` | PUT принимает те же поля; роль существующего пользователя неизменяема |
| GET, PUT, DELETE | `/users/{id}/profile` | `{ "bio": "Java", "avatarUrl": null }` |
| POST, GET | `/categories`, `/categories/{id}` | `{ "name": "Программирование" }` |
| PUT, DELETE | `/categories/{id}` | Тело как при создании |
| POST, GET | `/tags`, `/tags/{id}` | `{ "name": "Hibernate" }` |
| PUT, DELETE | `/tags/{id}` | Тело как при создании; общий тег нельзя удалить, пока он используется |

## Курсы и материалы

| Метод | Путь | Результат |
|---|---|---|
| POST, GET | `/courses` | Тело создания приведено ниже; GET — страница курсов |
| GET, PUT, DELETE | `/courses/{id}` | GET возвращает курс с модулями и уроками; PUT требует query `teacherId` и полное тело курса |
| POST | `/courses/{id}/modules` | Создать модуль; тело `{ "teacherId": 1, "title": "JPA", "orderIndex": 0 }` |
| GET | `/courses/{id}/modules` | Страница модулей курса |
| GET, PUT, DELETE | `/modules/{id}` | PUT требует `teacherId` в теле; GET возвращает модуль без уроков |
| POST | `/modules/{id}/lessons` | Создать урок: `{ "teacherId": 1, "title": "Entity", "content": "...", "videoUrl": null, "orderIndex": 0 }` |
| GET | `/modules/{id}/lessons` | Страница уроков модуля |
| GET, PUT, DELETE | `/lessons/{id}` | PUT принимает все поля урока, включая `teacherId` |
| POST, GET | `/lessons/{id}/assignments` | Создать задание или получить страницу заданий урока |

Пример создания курса:

```json
{
  "title": "Основы JPA",
  "description": "Курс по ORM",
  "teacherId": 1,
  "categoryId": 1,
  "tagIds": [1]
}
```

Курс возвращает `{ "id", "title", "description", "teacherId", "categoryId", "modules", "tags" }`. Каждый модуль содержит список уроков; теги не включают служебные поля.

## Запись на курс

| Метод | Путь | Тело / результат |
|---|---|---|
| POST | `/courses/{id}/enrollments` | `{ "studentId": 2 }`; повторная запись — 409 |
| DELETE | `/courses/{id}/enrollments/{studentId}` | Отписать студента; ранее созданная история сохраняется |
| GET | `/courses/{id}/students` | Страница студентов |
| GET | `/users/{id}/courses` | Страница курсов студента |

## Домашние работы

Создать задание: `POST /lessons/{id}/assignments` с телом:

```json
{
  "teacherId": 1,
  "title": "Связи JPA",
  "description": "Создать модель курса и модуля",
  "dueDate": "2026-12-20T23:59:00Z",
  "maxScore": 10
}
```

`GET /lessons/{id}/assignments?page=0&size=20` возвращает страницу. Для задания доступны `GET /assignments/{id}`, `PUT /assignments/{id}` (тело как при создании), `DELETE /assignments/{id}?teacherId=1`.

| Метод | Путь | Тело / результат |
|---|---|---|
| POST | `/assignments/{id}/submissions` | `{ "studentId": 2, "content": "Моё решение" }`; только одна сдача, не позднее дедлайна |
| PATCH | `/submissions/{id}/grade` | `{ "teacherId": 1, "score": 8, "feedback": "Хорошо" }` |
| GET | `/submissions/{id}` | Сведения о решении и оценке |
| GET | `/assignments/{id}/submissions` | Страница решений преподавателю |
| GET | `/users/{id}/submissions` | Страница работ студента |

## Тестирование знаний

Создать Quiz: `POST /modules/{id}/quiz`.

```json
{
  "teacherId": 1,
  "title": "JPA",
  "questions": [
    {
      "text": "Что отображает ORM?",
      "options": [
        { "text": "Объекты и таблицы", "correct": true },
        { "text": "HTTP и DNS", "correct": false }
      ]
    }
  ]
}
```

Доступны `GET /modules/{id}/quiz`, `GET /quizzes/{id}`, `PUT /quizzes/{id}` и `DELETE /quizzes/{id}?teacherId=1`. Полный PUT заменяет вопросы; порядок вопросов задаётся порядком в JSON и возвращается как `orderIndex`. Каждый вариант должен иметь минимум два выбора и ровно один правильный. При наличии результата изменение и удаление Quiz запрещено.

Вопросы также доступны как самостоятельный подресурс: `GET /quizzes/{id}/questions?page=0&size=20`, `POST /quizzes/{id}/questions?teacherId=1`, `GET /questions/{id}`, `PUT /questions/{id}?teacherId=1`, `DELETE /questions/{id}?teacherId=1`. Тело POST/PUT вопроса: `{ "text": "Что такое ORM?", "options": [{ "text": "Связь объектов с таблицами", "correct": true }, { "text": "Сетевой протокол", "correct": false }] }`. PUT сохраняет ID вопроса и заменяет его варианты. `GET /questions/{id}/options?page=0&size=20` возвращает страницу вариантов без флага правильности. Все изменения блокируются после первого результата теста.

| Метод | Путь | Тело / результат |
|---|---|---|
| POST | `/quizzes/{id}/submissions` | `{ "studentId": 2, "answers": { "<questionId>": "<optionId>" } }`; сервер считает балл |
| GET | `/quizzes/{id}/submissions` | Страница результатов Quiz |
| GET | `/users/{id}/quiz-results` | Страница результатов студента |

Непереданный ответ даёт 0; ID вопроса/варианта из другого теста вернёт 400. DTO Quiz намеренно не раскрывает, какой вариант правильный. Результат хранит счёт и число вопросов, но не выбранные ответы.

## Отзывы и расписание

| Метод | Путь | Тело / результат |
|---|---|---|
| POST | `/courses/{id}/reviews` | `{ "studentId": 2, "rating": 5, "comment": "Отлично" }`; студент должен быть записан |
| GET | `/courses/{id}/reviews` | Страница отзывов |
| GET, PUT, DELETE | `/reviews/{id}` | PUT передаёт `studentId`, `rating`, `comment`; удалить/изменить может автор |
| POST | `/lessons/{id}/sessions` | `{ "teacherId": 1, "startsAt": "2026-12-20T12:00:00Z", "endsAt": "2026-12-20T13:00:00Z", "meetingUrl": null }` |
| GET | `/lessons/{id}/sessions` | Страница расписания |
| GET, PUT, DELETE | `/sessions/{id}` | PUT принимает те же поля; интервал должен иметь конец после начала |

Для DELETE отзыва нужен `?studentId=...`; для DELETE занятия — `?teacherId=...`.
