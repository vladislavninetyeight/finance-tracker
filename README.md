# Finance Tracker (CLI)

Консольный сервис учёта доходов/расходов с авторизацией, категориями, бюджетами, статистикой, оповещениями и экспортом/импортом.

## Требования

- JDK 17+
- Maven 3.8+

## Запуск

```bash
mvn -q exec:java
```

Данные хранятся в каталоге `data/` (пользователи и кошельки в JSON).

## Тесты и проверка качества

```bash
mvn -B verify
```

Запускает unit/integration-тесты и Checkstyle. CI: `.github/workflows/ci.yml`.

## Команды

```
register <login> <password>
login <login> <password>
logout
exit

category add <name>
category rename <old> <new>
category list
budget set <category> <limit>
budget edit <category> <limit>

add income <sum> <category> [YYYY-MM-DD]
add expense <sum> <category> [YYYY-MM-DD]

stats [--from YYYY-MM-DD] [--to YYYY-MM-DD] [--category a,b]
balance
export json|csv <path>
import json|csv <path>
help
```

### Пример сессии

```
register alice secret
login alice secret
category add food
category add salary
budget set food 10000
add income 30000 salary
add expense 500 food
stats
stats --from 2026-11-01 --to 2026-11-30 --category food
export json report.json
logout
exit
```

## Архитектура

Слои (чистая архитектура):

- `budget.cli` — цикл команд, валидация ввода, вывод таблиц. Не знает про файлы.
- `budget.core` — entity, dto, contracts (интерфейсы gateway/usecase), usecase, доменные сервисы.
- `budget.infra.file` — JSON-хранилище пользователей и кошельков.

```
CLI -> UseCase -> Gateway (interface)
                     ^
                     |
                 FileGateway
```

ID сущностей генерируются в приложении (`UUID`). Пароли хранятся как SHA-256 + salt.
