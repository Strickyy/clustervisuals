# Cluster Visuals

Minecraft 1.21.11, Fabric, Java 21. Right Shift открывает меню.

## Сборка
GitHub собирает сам: вкладка **Actions** → последний запуск → **cluster-visuals** внизу страницы.
Там же тест запускает настоящую игру (**smoke-test**: логи и скриншоты).

Локально: `python3 tools/make_mappings.py build-mappings.jar && gradle build`.

Имена в исходниках — intermediary (`class_310`), они восстановлены из jar версии 0.2.0.
