# Java Backend Projects

[![Build Status](https://github.com/Space27/JavaBackendAutumn/actions/workflows/build.yml/badge.svg)](https://github.com/Space27/JavaBackendAutumn/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit_5-25A162?logo=junit5&logoColor=white)
![Checkstyle](https://img.shields.io/badge/Code_Style-Checkstyle-blue)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

Коллекция пет-проектов и системных модулей на **Java 21**: от многопоточного рендерера фрактального пламени и
CLI-анализатора логов Nginx до JMH-бенчмарков рефлексии, собственного пула потоков и runtime-генерации байткода.

## Обзор проектов

| Проект                                                                | Описание                                                                                                            | Ключевой стек                             | Код и тесты                                                             |
|-----------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------|-------------------------------------------|-------------------------------------------------------------------------|
| **[Fractal Flame Renderer](#1-fractal-flame-renderer)**               | Многопоточный генератор фрактального пламени (1920×1080, 16 нелинейных вариаций, гамма-коррекция)                   | Concurrency, `ExecutorService`, `ImageIO` | [src](src/main/java/edu/project4) · [tests](src/test/java/edu/project4) |
| **[Nginx Log Analyzer](#2-nginx-log-analyzer)**                       | CLI-анализатор логов Nginx (файлы, glob-шаблоны и HTTP URL) с фильтрацией по датам и отчётами в Markdown / AsciiDoc | Picocli, `HttpClient`, RegEx, Stream API  | [src](src/main/java/edu/project3) · [tests](src/test/java/edu/project3) |
| **[Reflection JMH Benchmark](#3-reflection-jmh-benchmark)**           | Сравнение производительности `Direct`, `LambdaMetafactory`, `MethodHandles` и `Reflection`                          | JMH, `java.lang.invoke`, Reflection API   | [src](src/main/java/edu/project5)                                       |
| **[Maze Generator & Solver](#4-maze-generator--solver)**              | Генерация (Прим, клеточный автомат) и поиск пути (BFS, DFS) с консольной визуализацией                              | Algorithms, Graphs, JCF                   | [src](src/main/java/edu/project2) · [tests](src/test/java/edu/project2) |
| **[Console Hangman](#5-console-hangman)**                             | Интерактивная консольная игра «Виселица» с разделённой игровой логикой                                              | Java Core, Lombok, Log4j2                 | [src](src/main/java/edu/project1) · [tests](src/test/java/edu/project1) |
| **[Системные мини-проекты](#системные-и-многопоточные-мини-проекты)** | TCP-сервер, свой `ThreadPool`, `ReadWriteLock` БД, `ForkJoinPool`, кеширующий Proxy, ByteBuddy/ASM                  | NIO, Sockets, Locks, Proxy, Bytecode      | [hw6–hw11](src/main/java/edu)                                           |

---

## Быстрый старт

**Требования:** JDK 21+, Maven 3.8.8+ (либо встроенный Maven Wrapper `./mvnw`).

```bash
# Сборка, запуск тестов, JaCoCo-отчёт и проверка Checkstyle
./mvnw verify

# Только тесты
./mvnw test

# Только Checkstyle
./mvnw checkstyle:check
```

---

## Проекты

### 1. Fractal Flame Renderer

> Код: [edu.project4](src/main/java/edu/project4) · Точка входа: [Run.java](src/main/java/edu/project4/Run.java) ·
> Тесты: [project4 tests](src/test/java/edu/project4)

Генератор изображений методом [фрактального пламени](https://flam3.com/flame_draves.pdf) с поддержкой однопоточного и
многопоточного рендеринга.

**Ключевые особенности:**

- Реализовано **16 нелинейных вариаций** (`Bubble`, `Swirl`, `Heart`, `Polar`, `Sinusoidal`, `Spiral`, `Horseshoe`,
  `Eyefish`, `Handkerchief`, `Disk` и др.) и генератор аффинных цветовых преобразований.
- Параллельный рендеринг через `ExecutorService` и `ThreadLocalRandom` с поддержкой радиальной симметрии.
- Постобработка изображения: логарифмическая гамма-коррекция (`LogGammaCorrection`) и экспорт в PNG/JPEG/BMP через
  `ImageIO`.

**Стек:** Java 21, `java.util.concurrent`, `ImageIO`.

#### Примеры рендеров (1920×1080)

<img width="640" height="360" alt="Fractal Flame Example 1" src="https://github.com/user-attachments/assets/9c6888a2-c19a-4a43-94f9-3bd8c080abb6" />
<img width="640" height="360" alt="Fractal Flame Example 2" src="https://github.com/user-attachments/assets/aba36166-99f3-46d9-88f3-b93b2fdacc64" />
<img width="640" height="360" alt="Fractal Flame Example 3" src="https://github.com/user-attachments/assets/8cd5f6de-8e35-4958-ab62-7aaa63a8af05" />

---

### 2. Nginx Log Analyzer

> Код: [edu.project3](src/main/java/edu/project3) · Точка
> входа: [LogAnalyzer.java](src/main/java/edu/project3/LogAnalyzer.java) ·
> Тесты: [project3 tests](src/test/java/edu/project3)

Консольная утилита для парсинга и статистического анализа access-логов Nginx из локальных файлов и удалённых
HTTP-источников.

**Ключевые особенности:**

- Поддержка нескольких источников за один запуск (`--path` принимает локальные пути, glob-шаблоны вроде `logs/**/*.log`
  и HTTP/HTTPS URL).
- Фильтрация записей по временному окну в формате ISO-8601 (`--from`, `--to`).
- Сбор метрик: общее число запросов, средний размер ответа, топ запрашиваемых ресурсов, распределение HTTP-кодов ответа
  с описаниями, топ User-Agent и топ ресурсов с ошибкой `404`.
- Экспорт отчёта в **Markdown** или **AsciiDoc** (`--format`).

**Пример запуска:**

```bash
./mvnw compile exec:java \
  -Dexec.mainClass="edu.project3.LogAnalyzer" \
  -Dexec.args="--path src/test/resources/edu/project3/logs.log --from 2015-05-17 --to 2015-05-18 --format markdown"
```

**Пример фрагмента отчёта:**

```markdown
### Общая метрика

|        Метрика         |                                 Значение |
|:----------------------:|-----------------------------------------:|
|       Ресурс(ы)        | src/test/resources/edu/project3/logs.log |
|     Начальная дата     |                               2015-05-17 |
|     Конечная дата      |                               2015-05-18 |
|  Количество запросов   |                                      442 |
| Средний размер запроса |                                      213 |

### Коды ответа

| Код |     Имя      | Количество |
|:---:|:------------:|-----------:|
| 404 |  Not Found   |        214 |
| 304 | Not Modified |        207 |
| 200 |      OK      |         21 |
```

**Стек:** Java `HttpClient`, Picocli, RegEx, Java Time API, Stream API.

---

### 3. Reflection JMH Benchmark

> Код: [ReflectionBenchmark.java](src/main/java/edu/project5/ReflectionBenchmark.java)

Микробенчмарк на **JMH (Java Microbenchmark Harness)**, измеряющий накладные расходы четырёх способов обращения к методу
`Student#name()` в JVM:

1. Прямой вызов (`student.name()`).
2. `java.lang.invoke.LambdaMetafactory` (динамическая генерация реализации `Supplier<String>`).
3. `java.lang.invoke.MethodHandles` (`MethodHandle#invokeExact`).
4. Классическая рефлексия (`java.lang.reflect.Method#invoke`).

#### Результаты замеров (`Mode.AverageTime`, `ns/op`)

| Способ вызова       | Среднее время (ns/op) | Относительно прямого вызова |
|---------------------|----------------------:|----------------------------:|
| Прямой доступ       |                  0.52 |                       1.00× |
| `LambdaMetafactory` |                  0.77 |                       1.49× |
| `MethodHandles`     |                  3.42 |                       6.62× |
| `Method#invoke`     |                  6.18 |                      11.94× |

**Вывод:** `LambdaMetafactory` генерирует легковесный функциональный адаптер на уровне байткода, благодаря чему почти не
уступает прямому вызову (~1.5×). Неконстантный `MethodHandle` оказывается примерно в 2 раза быстрее классического
`Method#invoke`, но проигрывает `LambdaMetafactory` из-за отсутствия агрессивного инлайнинга JIT без `static final`.

**Стек:** OpenJDK JMH, Reflection API, `java.lang.invoke`.

---

### 4. Maze Generator & Solver

> Код: [edu.project2](src/main/java/edu/project2) · Точка
> входа: [MazePresenter.java](src/main/java/edu/project2/MazePresenter.java) ·
> Тесты: [project2 tests](src/test/java/edu/project2)

Интерактивный консольный генератор и решатель лабиринтов с расширяемыми интерфейсами `MazeGenerator`, `Solver` и
`Renderer`.

**Реализовано:**

- **Генераторы:** идеальный лабиринт по алгоритму Прима (`PrimGenerator`) и пещерный лабиринт на основе клеточного
  автомата (`CellularAutomata`).
- **Алгоритмы поиска пути:** поиск в ширину (`BreadthFirstSearch`, гарантирует кратчайший маршрут) и поиск в глубину
  (`DepthFirstSearch`). Многопоточная версия DFS на `ForkJoinPool` также реализована
  в [ParallelDepthFirstSearch.java](src/main/java/edu/hw9/Task3/ParallelDepthFirstSearch.java).
- **Рендеринг:** псевдографический вывод сетки и маршрута в консоль (`SimpleCharRenderer`).

**Пример визуализации маршрута:**

```text
██████████████████
██◀▶◀▶◀▶  ██    ██
██████◀▶████  ████
██    ◀▶◀▶◀▶    ██
██  ██████◀▶██  ██
██        ◀▶◀▶◀▶██
██████████████████
```

**Стек:** Графовые алгоритмы, JCF, Stream API.

---

### 5. Console Hangman

> Код: [edu.project1](src/main/java/edu/project1) · Точка
> входа: [RunGame.java](src/main/java/edu/project1/RunGame.java) · Тесты: [project1 tests](src/test/java/edu/project1)

Консольная реализация игры «Виселица» с разделением на слои: словарь (`Dictionary`), состояние и маска слова
(`WordHandler`), управление игровой сессией (`GameSession`), консольный раннер (`ConsoleHangman`) и форматирование
сообщений (`MessageManager`). Поддерживается валидация ввода, защита от повторных букв и досрочный выход по `0`.

**Стек:** Java Core, Lombok, Log4j2.

---

## Системные и многопоточные мини-проекты

Помимо пяти основных проектов, в пакетах `edu.hw6`–`edu.hw11` реализован ряд небольших задач:

| Область                | Модуль                                                                                                                                                     | Что реализовано                                                                              |
|------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|
| **I/O & Networking**   | [DiskMap.java](src/main/java/edu/hw6/DiskMap.java)                                                                                                         | Персистентная реализация `Map<String, String>` поверх файла через Java NIO                   |
| **I/O & Networking**   | [Task5.java](src/main/java/edu/hw6/Task5.java), [Task6.java](src/main/java/edu/hw6/Task6.java)                                                             | HTTP-клиент для Hacker News API и сканер занятых TCP/UDP-портов                              |
| **Concurrency**        | [RWLockPersonDatabase.java](src/main/java/edu/hw7/Task3/RWLockPersonDatabase.java)                                                                         | Потокобезопасная in-memory БД с индексами на `ReadWriteLock` vs `synchronized`               |
| **Concurrency**        | [ThreadServerSocket.java](src/main/java/edu/hw8/Task1/ThreadServerSocket.java)                                                                             | Многопоточный TCP клиент-сервер с пулом обработчиков                                         |
| **Concurrency**        | [FixedThreadPool.java](src/main/java/edu/hw8/Task2/FixedThreadPool.java)                                                                                   | Собственная реализация фиксированного пула потоков поверх `BlockingQueue`                    |
| **ForkJoinPool**       | [CountFiles.java](src/main/java/edu/hw9/Task2/CountFiles.java), [ParallelDepthFirstSearch.java](src/main/java/edu/hw9/Task3/ParallelDepthFirstSearch.java) | Параллельный обход файловой системы и многопоточный поиск пути в лабиринте (`RecursiveTask`) |
| **Concurrency**        | [StatsCollector.java](src/main/java/edu/hw9/Task1/StatsCollector.java)                                                                                     | Потокобезопасный агрегатор метрик на `ReadWriteLock` и `ExecutorService`                     |
| **Reflection & Proxy** | [RandomObjectGenerator.java](src/main/java/edu/hw10/Task1/RandomObjectGenerator.java)                                                                      | Генератор POJO/record по кастомным аннотациям `@Min`, `@Max`, `@NotNull`                     |
| **Reflection & Proxy** | [CacheProxy.java](src/main/java/edu/hw10/Task2/CacheProxy.java)                                                                                            | Кеширующий Dynamic Proxy с поддержкой персистентности результатов на диск                    |
| **Bytecode**           | [FibRealization.java](src/main/java/edu/hw11/Task3/FibRealization.java)                                                                                    | Runtime-генерация метода вычисления чисел Фибоначчи на опкодах JVM (ByteBuddy + ASM)         |

---

## Контекст и лицензия

Изначально репозиторий создавался в рамках
курса [Т-Образования по Java Backend](https://education.tbank.ru/academy/backend) и оформлен как подборка пет-проектов и
практических модулей.
