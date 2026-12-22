# Task 13 - сетевое взаимодействие в Java 21

В архив входят четыре решения:

- `TcpPingClient.java` - TCP-клиент с таймаутами и обменом UTF-8.
- `SimpleHttpFetcher.java` - HTTP GET с проверкой статуса 2xx.
- `HttpFileDownloader.java` - потоковое скачивание файла через `BodyHandlers.ofInputStream()`.
- `EndpointHealthChecker.java` - проверка URL одним переиспользуемым `HttpClient` и запись отчёта.

## Компиляция

Из этой директории выполните:

```bash
javac *.java
```

## Запуск проверки каждого задания

```bash
java TcpPingClient
java SimpleHttpFetcher
java HttpFileDownloader
java EndpointHealthChecker
```

Требуется JDK 21. Все классы находятся в пакете по умолчанию, как и шаблоны из задания.
