@echo off
chcp 65001 >nul
echo ========================================
echo Настройка Git репозитория для проекта
echo ========================================
echo.

REM Проверка наличия Git
where git >nul 2>&1
if errorlevel 1 (
    echo ОШИБКА: Git не установлен!
    echo.
    echo Установите Git: https://git-scm.com/download/win
    echo После установки перезапустите этот скрипт
    echo.
    pause
    exit /b 1
)

echo Git найден!
echo.
echo Выполнение команд...
echo.

echo [1/8] Инициализация локального репозитория
git init
if errorlevel 1 (
    echo Ошибка при инициализации
    pause
    exit /b 1
)
echo.

echo [2/8] Добавление всех файлов
git add .
if errorlevel 1 (
    echo Ошибка при добавлении файлов
    pause
    exit /b 1
)
echo.

echo [3/8] Создание коммита в master
git commit -m "Initial commit: добавлен проект из ЛР5 и ЛР6"
if errorlevel 1 (
    echo Ошибка при создании коммита
    pause
    exit /b 1
)
echo.

echo [4/8] Подключение к удалённому репозиторию
git remote add origin https://github.com/tarkoff/lab6.git
if errorlevel 1 (
    echo ВНИМАНИЕ: Удалённый репозиторий уже добавлен или произошла ошибка
)
echo.

echo [5/8] Переименование ветки в master
git branch -M master
if errorlevel 1 (
    echo Ветка уже называется master или произошла ошибка
)
echo.

echo [6/8] Отправка на GitHub (master)
echo ВНИМАНИЕ: Вам нужно будет ввести логин и пароль GitHub
git push -u origin master
if errorlevel 1 (
    echo Ошибка при отправке. Проверьте:
    echo - Существует ли репозиторий https://github.com/tarkoff/lab6.git
    echo - Правильные ли у вас права доступа
    echo - Правильный ли логин и пароль
    pause
    exit /b 1
)
echo.

echo [7/8] Создание ветки dev
git checkout -b dev
if errorlevel 1 (
    echo Ошибка при создании ветки dev
    pause
    exit /b 1
)
echo.

echo [8/8] Отправка ветки dev на GitHub
git push -u origin dev
if errorlevel 1 (
    echo Ошибка при отправке ветки dev
    pause
    exit /b 1
)
echo.

echo ========================================
echo Готово! Репозиторий настроен
echo ========================================
echo.
echo Текущая ветка: dev
echo.
echo Для работы с README:
echo 1. Отредактируйте README.md
echo 2. Выполните:
echo    git add README.md
echo    git commit -m "Обновлён README с описанием проекта"
echo    git push origin dev
echo.
echo Для слияния dev в master:
echo    git checkout master
echo    git merge dev
echo    git push origin master
echo.
pause

