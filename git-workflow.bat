@echo off
chcp 65001 >nul
echo ========================================
echo Работа с Git репозиторием
echo ========================================
echo.
echo Выберите действие:
echo.
echo 1. Обновить README в ветке dev
echo 2. Слить dev в master
echo 3. Показать текущую ветку
echo 4. Показать статус
echo 5. Выход
echo.
set /p choice="Ваш выбор (1-5): "

if "%choice%"=="1" goto update_readme
if "%choice%"=="2" goto merge_to_master
if "%choice%"=="3" goto show_branch
if "%choice%"=="4" goto show_status
if "%choice%"=="5" goto end
goto invalid

:update_readme
echo.
echo Обновление README в ветке dev
echo.
git checkout dev
if errorlevel 1 (
    echo Ошибка: не удалось переключиться на ветку dev
    pause
    exit /b 1
)
echo.
echo Текущая ветка: dev
echo Отредактируйте README.md, затем нажмите любую клавишу...
pause >nul
echo.
git add README.md
git commit -m "Обновлён README с описанием проекта"
git push origin dev
echo.
echo README обновлён и отправлен в ветку dev
pause
goto end

:merge_to_master
echo.
echo Слияние dev в master
echo.
git checkout master
if errorlevel 1 (
    echo Ошибка: не удалось переключиться на ветку master
    pause
    exit /b 1
)
echo.
git merge dev
if errorlevel 1 (
    echo Ошибка при слиянии
    pause
    exit /b 1
)
echo.
git push origin master
if errorlevel 1 (
    echo Ошибка при отправке
    pause
    exit /b 1
)
echo.
echo Ветка dev успешно слита в master
pause
goto end

:show_branch
echo.
git branch
echo.
pause
goto end

:show_status
echo.
git status
echo.
pause
goto end

:invalid
echo.
echo Неверный выбор!
pause
goto end

:end

