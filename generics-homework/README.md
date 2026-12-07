# Generics

Решение домашнего задания по теме Generics.

## Требования

- Java 17 или новее
- Maven

## Сборка

Из корня проекта выполните:

```bash
mvn clean package
```

## Запуск заданий

```bash
java -cp target/classes ru.mipt.generics.Pair
java -cp target/classes ru.mipt.generics.ArrayUtils
java -cp target/classes ru.mipt.generics.Calculator
```

## Структура

- `Pair` — обобщённая пара ключа и значения.
- `ArrayUtils` — поиск первого элемента в массиве.
- `Calculator` — арифметические операции с числами.

В проекте не используются Stream API и коллекции.
