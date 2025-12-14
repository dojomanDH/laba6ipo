# Команды Git для работы с проектом

## Первоначальная настройка (выполнить один раз)

```bash
# Инициализация локального репозитория
git init

# Коммит в master
git add .
git commit -m "Initial commit: добавлен проект из ЛР5 и ЛР6"

# Подключение к удалённому репозиторию
git remote add origin https://github.com/tarkoff/lab6.git
git branch -M master
git push -u origin master

# Создание ветки dev
git checkout -b dev
git push -u origin dev
```

## Работа с README в ветке dev

```bash
# Проверка текущей ветки
git branch

# Переключение на dev (если не на ней)
git checkout dev

# Редактирование README.md (вручную в редакторе)

# Добавление изменений
git add README.md

# Создание коммита
git commit -m "Обновлён README с описанием проекта"

# Отправка в удалённый репозиторий
git push origin dev
```

## Слияние рабочей версии в master

```bash
# Переключение на master
git checkout master

# Слияние dev в master
git merge dev

# Отправка обновлённого master на GitHub
git push origin master
```

## Полезные команды

```bash
# Показать текущий статус
git status

# Показать все ветки
git branch

# Показать историю коммитов
git log --oneline

# Отменить изменения в файле (до добавления в staging)
git checkout -- filename

# Отменить добавление файла в staging
git reset HEAD filename
```

## Использование скриптов

1. **git-setup.bat** - Первоначальная настройка репозитория (выполнить один раз)
2. **git-workflow.bat** - Интерактивное меню для работы с репозиторием

