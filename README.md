
# BoardGame Shop

## Описание на проекта
Курсова работа по Основи на програмирането.
Информационна система за управление на магазин за настолни игри.

## Използвани технологии
- Java JDK 21
- Java Swing
- JDBC 12.6.5
- Microsoft SQL Server
- SQL Server Management Studio
- Visual Studio Code

## Функционалности
- Извеждане на настолни игри
- Добавяне на нови записи
- Редактиране на записи
- Изтриване на записи
- Търсене по заглавие и категория
- Валидиране на входните данни
- Управление на цени и наличности

## Инструкции за стартиране

1. Инсталирайте Java JDK 21 и SQL Server.
2. Изпълнете sql/BoardGameShop.sql в SSMS.
3. Активирайте TCP/IP на порт 1433.
4. Изтеглете Microsoft JDBC Driver 12.6.5.
5. Поставете следните файлове в папката lib:
   - mssql-jdbc-12.6.5.jre11.jar
   - mssql-jdbc_auth-12.6.5.x64.dll
6. Настройте database.properties според локалния SQL Server.
   Проектът използва Windows Authentication.
7. Отворете проекта във Visual Studio Code.
8. Изпълнете следните команди в PowerShell:

```powershell
javac --release 21 -encoding UTF-8 -d out src/BoardGameShop.java
java "-Djava.library.path=$PWD\lib" -cp "out;lib/*" BoardGameShop
```

## База данни
- Име: BoardGameShop
- Таблица: BoardGames
- Операции: SELECT, INSERT, UPDATE, DELETE

## Автор
Кирил Цветомиров Тодоров
Факултетен номер: 24180038
УНСС
