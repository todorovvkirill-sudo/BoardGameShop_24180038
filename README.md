# BoardGame Shop

## Описание на проекта

Курсова работа по Основи на програмирането.
Информационна система за управление на магазин за настолни игри.

## Използвани технологии

- Java JDK 21 (64-bit)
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

1. Изтеглете проекта от GitHub чрез Code → Download ZIP.
2. Разархивирайте проекта.
3. Инсталирайте Java JDK 21 (64-bit), SQL Server и SSMS.
4. Изпълнете sql/BoardGameShop.sql в SSMS.
5. Активирайте TCP/IP на порт 1433 и рестартирайте SQL Server.
6. Необходимите JDBC библиотеки са в папката lib:
   - mssql-jdbc-12.6.5.jre11.jar
   - mssql-jdbc_auth-12.6.5.x64.dll
7. Настройте database.properties според локалния SQL Server.
   Проектът използва Windows Authentication.
   Windows потребителят трябва да има достъп до базата данни.
8. Отворете проекта във Visual Studio Code.
9. Изпълнете следните команди в PowerShell от основната папка на проекта:

```powershell
javac --release 21 -encoding UTF-8 -d out src/BoardGameShop.java
java "-Djava.library.path=$PWD\lib" -cp "out;lib/*" BoardGameShop
```

## База данни

- Име: BoardGameShop
- Таблица: BoardGames
- Операции: SELECT, INSERT, UPDATE, DELETE

## Автор
- Имена: Кирил Цветомиров Тодоров
- Факултетен номер: 24180038
- Група: 1971
- Специалност: Бизнес информатика и комуникации
- Университет: УНСС
- Специалност: Бизнес информатика и комуникации

- Кирил Цветомиров Тодоров
- Факултетен номер: 24180038
- УНСС
