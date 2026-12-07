# Лабораторная работа №4 по ООП: Магазин на паттернах Adapter и Proxy

Проект построен на основе лабораторных работ №1–3 (склад, заказы, доставка, акции, интерактивный режим) и добавляет подсистему логирования.

## Реализованные паттерны

**Адаптер (Adapter)** — классы `JsonFormatter`, `CsvFormatter`, `TextFormatter` в пакете `logging`. Каждый адаптирует запись о событии (`LogEvent`) к своему формату вывода — JSON, CSV или обычный текст, — реализуя общий интерфейс `ILogFormatter`. Выбор форматтера по строке вынесен в `FormatterFactory`.

**Прокси (Proxy)** — класс `LoggingProxy` в пакете `logging`. Стоит между клиентом и реальным логгером (`ConsoleLogger`, `FileLogger`, `NullLogger`) и позволяет менять логгер и формат вывода прямо во время работы программы, не трогая остальной код.

<p align="center">
  <img src="https://github.com/user-attachments/assets/9aa27ca7-c750-48cb-a975-94e00f2d2d38" alt="UML-диаграмма"/>
  <br/>
  <em>UML-диаграмма подсистемы логирования (паттерны Adapter и Proxy)</em>


## Единицы измерения

- Цена — целые рубли (`Price`), бонусы тоже в рублях.
- Вес — килограммы, дробные (`Weight`); лимиты доставки: курьер 20 кг, почта 10 кг.
- Количество — целые штуки (`Quantity`).

## Демонстрация в Main

Перед интерактивным режимом Main прогоняет четыре сценария: вывод событий магазина в консоль текстом; запись в файл `logs.json` в формате JSON; отключение логирования (`NullLogger`) и повторное включение; переключение формата на лету с CSV на текст. Файловый логгер пишет в UTF-8 и закрывается через try-with-resources (`FileLogger` реализует `AutoCloseable`).

После сценариев запускается интерактивный режим: список команд выводится на экран, команды проходят через цепочку обязанностей. Новые команды лабы — `set_logger <console|null|file <имя_файла>>` и `set_format <text|json|csv>`; `exit` — выход. Запуск: `java Main 1`–`4` — отдельный сценарий, `java Main console` — сразу интерактив, без аргумента — все сценарии и интерактив.

## Тестирование

В пакете `test` новые части лабы проверялись тестами `TestFormatters`, `TestLoggingProxy` и `TestProxy`; там же остались тесты лаб 1–3 (`TestObserver`, `TestDelivery`, `TestDiscount`, `TestShopData`, `TestFacade`, `TestMediator`, `TestCommand`, `TestChain`).

## Структура

```
src/
├── logging/     Форматтеры (Adapter) и LoggingProxy (Proxy)
├── shop/        Facade и Mediator
├── commands/
├── handlers/    Chain of Responsibility, команды set_logger и set_format
├── delivery/    Стратегии доставки и DeliveryProxy
├── discount/    Стратегии акций и скидок
├── order/       Заказ, позиции, статусы, OrderManager
├── storage/     Склад с резервами
├── model/       Товары и атрибуты
├── factory/     Фабрики товаров
├── exceptions/  Пользовательские исключения
├── test/        Тесты паттернов лаб 1–4
└── Main.java
```
