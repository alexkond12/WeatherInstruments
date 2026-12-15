# Weather Instruments: инструкция для Claude Code

## Что это за проект
Мод Minecraft Java «Weather Instruments» (Погодные приборы): медные погодные приборы, которые читают ванильную погоду и выдают сигнал компаратору. Полное ТЗ: `SPEC.md`. Визуальный эталон, одобренный автором: `docs/concept/weather-instruments-concept.html`.

Автор: alexkond12. Общение с автором на русском. Код, идентификаторы, комментарии в коде и сообщения коммитов на английском.

## Перед началом работы
1. Прочитай `SPEC.md` целиком, затем исходник концепт-борда (объект `MODELS`).
2. Скелет сборки бери из репозитория автора `alexkond12/VillageCensus` (ветка `main`), как описано в `SPEC.md`, раздел 2.2. Если доступа к нему нет, попроси автора склонировать его рядом.
3. Составь план текущего этапа (раздел 15 ТЗ) и покажи автору перед большими изменениями.

## Правила
- Игровая логика только в `common/`. Модули `fabric/`, `neoforge/`, `forge/` регистрируют контент и пробрасывают события.
- Чистая логика (`weather/`, `redstone/`) не зависит от классов Minecraft и покрыта unit-тестами.
- Любой видимый текст через ключ перевода: константа в `text/LangKeys.java`, значения во всех 15 языках через `scripts/translations.py`.
- Данные JSON в `common/` должны быть валидны на всех версиях ветки (тест `DataFilesTest`).
  Исключение: критерии достижений с условием `location` (в 26.1/26.2 список с ключом `condition`, в 26.3 один объект с ключом `type`). Такие файлы `gen_data.py` пишет в `common/src/overlay/<формат>/`, сборка берёт папку из `data_overlay` в `versions/<mc>.properties`.
- Не угадывай API Minecraft и загрузчиков: проверяй имена в исходниках нужной версии. Список мест с пометкой [ПРОВЕРИТЬ] в разделе 17 ТЗ.
- Стекло: соблюдай правила из раздела 7.3 ТЗ (иначе мерцание и пропадающие рамки).
- Не добавляй своих сетевых пакетов: синхронизация только через данные блочных сущностей (ТЗ, 3.2).
- Не добавляй зависимостей, кроме мягких: Jade (Fabric, NeoForge), WTHIT (Forge 26.1.2 и 26.2, для Forge нет Jade) и Mod Menu (Fabric, кнопка экрана настроек). Строки подсказок общие: `compat/InstrumentInfo.java`. Экран клиентских настроек общий: `client/screen/ClientConfigScreen.java` (на NeoForge и Forge он открывается встроенной кнопкой «Config»).
- Если требование ТЗ невозможно выполнить на какой-то версии, остановись и опиши автору варианты.

## Команды
```
./gradlew :common:test                                  # unit-тесты
./gradlew build                                         # все загрузчики для цели по умолчанию
./gradlew build -Pmc_target=26.1.2                      # конкретная версия
./gradlew buildAllTargets                               # все цели в ./dist
./gradlew :fabric:runClient -Pmc_target=26.3 -Pwi_loaders=fabric
python scripts/translations.py                          # пересобрать lang/*.json
python scripts/gen_textures.py                          # иконки предметов и текстуры из символьных карт концепта
python scripts/mod_icon.py                              # иконка мода (в игре 128 px и для площадок 512 px)
python scripts/gen_models.py                            # blockstates и модели из геометрии концепта
python scripts/gen_data.py                              # рецепты, теги, таблицы добычи
python scripts/gen_test_structure.py                    # площадка 7x7x7 для GameTest
# игровые автотесты (ТЗ 14.3-14.4; имена задач проверены на 26.1.2, 26.2, 26.3):
./gradlew :fabric:runGameTest -Pmc_target=26.3 -Pwi_loaders=fabric           # серверные GameTest
./gradlew :neoforge:runGameTestServer -Pmc_target=26.3 -Pwi_loaders=neoforge
./gradlew :forge:runGameTestServer -Pmc_target=26.3 -Pwi_loaders=forge       # запускает runGametestGameTestServer
./gradlew :fabric:runClientGameTest -Pmc_target=26.3 -Pwi_loaders=fabric     # клиент со скриншотами
```
Скриншоты клиентских тестов: `fabric/build/run/clientGameTest/screenshots/`.

## Как устроены игровые автотесты
- Сценарии: `common/src/gametest/java/.../gametest/WIGameTests.java` (функции) и данные `common/src/gametest/resources/data/weatherinstruments/` (`test_instance/*.json`, `test_environment/**`, площадка `structure/empty7.nbt`).
- В каждом загрузчике набор исходников `gametest` с маленьким отдельным модом `weatherinstruments_gametest`, который только регистрирует функции в реестре `minecraft:test_function`. В релизный jar ничего из этого не попадает.
- Погода общая на весь сервер: у каждого теста, который её меняет, своё окружение в `test_environment/weather/`; игра выполняет окружения по очереди, а тесты одного окружения одновременно.
- Тестовый сервер по умолчанию выключает цикл погоды; тест, которому он нужен, включает правило `minecraft:advance_weather` в своём окружении.

## Тестирование в игре
- Ты сам запускаешь серверные GameTest и клиентские тесты Fabric, читаешь логи и открываешь скриншоты (ТЗ 14.3-14.4). Не отдавай этап автору, пока автотесты не зелёные.
- Скриншоты сравнивай с концепт-бордом и прикладывай к отчёту автору самые важные (новые приборы, изменённый внешний вид).
- Окно игры глазами ты не видишь: всё, что нельзя проверить тестами и скриншотами (плавность анимаций, удобство установки), явно перечисли автору для ручной проверки.


## Ветки
- `main`: 26.1.2, 26.2, 26.3 × Fabric / NeoForge / Forge.
- `mc/1.21.1`: NeoForge, Fabric. `mc/1.20.1`: Forge, Fabric. Создаются на этапах M5 и M6.

## После каждого этапа
Unit-тесты и игровые автотесты зелёные, `./gradlew build` проходит, скриншоты сняты и сверены с концептом. Коммит, затем короткий отчёт автору: что сделано, что проверено, что осталось, вопросы.
