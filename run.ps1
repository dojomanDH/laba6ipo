# Скрипт запуска веб-приложения СТО Reports
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Запуск веб-приложения СТО Reports" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Проверка наличия Java
try {
    $javaVersion = java -version 2>&1
    Write-Host "Java найдена" -ForegroundColor Green
} catch {
    Write-Host "ОШИБКА: Java не установлена!" -ForegroundColor Red
    Write-Host "Установите Java 11 или выше" -ForegroundColor Yellow
    Read-Host "Нажмите Enter для выхода"
    exit 1
}

# Проверка наличия Maven
$mvnExists = Get-Command mvn -ErrorAction SilentlyContinue

if ($mvnExists) {
    Write-Host "Maven найден, запускаю веб-приложение..." -ForegroundColor Green
    Write-Host ""
    Write-Host "Приложение будет доступно по адресу: http://localhost:8080" -ForegroundColor Cyan
    Write-Host "Для остановки нажмите Ctrl+C" -ForegroundColor Yellow
    Write-Host ""
    mvn spring-boot:run
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "Приложение успешно остановлено!" -ForegroundColor Green
    }
} else {
    Write-Host "Maven не найден в системе." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "РЕКОМЕНДУЕМЫЙ СПОСОБ: Запуск через IDE" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "IntelliJ IDEA:" -ForegroundColor White
    Write-Host "  1. File -> Open -> выберите папку проекта" -ForegroundColor Gray
    Write-Host "  2. Дождитесь автоматической загрузки зависимостей Maven" -ForegroundColor Gray
    Write-Host "  3. Найдите файл: src\main\java\com\sto\StoReportsApplication.java" -ForegroundColor Gray
    Write-Host "  4. Правый клик -> Run 'StoReportsApplication'" -ForegroundColor Gray
    Write-Host "     или нажмите Shift+F10" -ForegroundColor Gray
    Write-Host ""
    Write-Host "Eclipse:" -ForegroundColor White
    Write-Host "  1. File -> Import -> Existing Maven Projects" -ForegroundColor Gray
    Write-Host "  2. Выберите папку проекта" -ForegroundColor Gray
    Write-Host "  3. Правый клик на StoReportsApplication.java -> Run As -> Spring Boot App" -ForegroundColor Gray
    Write-Host ""
    Write-Host "VS Code:" -ForegroundColor White
    Write-Host "  1. Откройте папку проекта" -ForegroundColor Gray
    Write-Host "  2. Установите расширение 'Extension Pack for Java'" -ForegroundColor Gray
    Write-Host "  3. Откройте StoReportsApplication.java и нажмите F5" -ForegroundColor Gray
    Write-Host ""
    Write-Host "АЛЬТЕРНАТИВА: Установка Maven" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  1. Скачайте: https://maven.apache.org/download.cgi" -ForegroundColor Gray
    Write-Host "  2. Распакуйте архив" -ForegroundColor Gray
    Write-Host "  3. Добавьте папку bin в переменную PATH" -ForegroundColor Gray
    Write-Host "  4. Перезапустите терминал и запустите: mvn spring-boot:run" -ForegroundColor Gray
    Write-Host ""
    Write-Host "После запуска откройте в браузере: http://localhost:8080" -ForegroundColor Green
    Write-Host ""
}

Read-Host "Нажмите Enter для выхода"
