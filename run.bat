@echo off
chcp 65001 >nul
echo ========================================
echo Запуск веб-приложения СТО Reports
echo ========================================
echo.

REM Проверка наличия Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ОШИБКА: Java не установлена!
    echo Установите Java 11 или выше
    pause
    exit /b 1
)
echo Java найдена
echo.

REM Проверка наличия Maven
where mvn >nul 2>&1
if errorlevel 1 (
    echo Maven не найден в системе.
    echo.
    echo РЕКОМЕНДУЕМЫЙ СПОСОБ: Запуск через IDE
    echo ========================================
    echo.
    echo IntelliJ IDEA:
    echo   1. File -^> Open -^> выберите папку проекта
    echo   2. Дождитесь автоматической загрузки зависимостей Maven
    echo   3. Найдите файл: src\main\java\com\sto\StoReportsApplication.java
    echo   4. Правый клик -^> Run 'StoReportsApplication'
    echo      или нажмите Shift+F10
    echo.
    echo Eclipse:
    echo   1. File -^> Import -^> Existing Maven Projects
    echo   2. Выберите папку проекта
    echo   3. Правый клик на StoReportsApplication.java -^> Run As -^> Spring Boot App
    echo.
    echo VS Code:
    echo   1. Откройте папку проекта
    echo   2. Установите расширение 'Extension Pack for Java'
    echo   3. Откройте StoReportsApplication.java и нажмите F5
    echo.
    echo АЛЬТЕРНАТИВА: Установка Maven
    echo ========================================
    echo   1. Скачайте: https://maven.apache.org/download.cgi
    echo   2. Распакуйте архив
    echo   3. Добавьте папку bin в переменную PATH
    echo   4. Перезапустите терминал и запустите: mvn spring-boot:run
    echo.
    echo После запуска откройте в браузере: http://localhost:8080
    echo.
) else (
    echo Maven найден, запускаю веб-приложение...
    echo.
    echo Приложение будет доступно по адресу: http://localhost:8080
    echo Для остановки нажмите Ctrl+C
    echo.
    call mvn spring-boot:run
    if errorlevel 1 (
        echo.
        echo Ошибка при выполнении. Проверьте настройки Maven.
    )
)

echo.
pause
