# -*- coding: utf-8 -*-
"""
Source of truth for the mod's translations.

Run `python scripts/translations.py` to regenerate every
common/src/main/resources/assets/weatherinstruments/lang/*.json file.
Add new keys here (and as constants in text/LangKeys.java), never only in the JSON files:
the unit test LangFilesTest checks that all languages have the same keys and placeholders
as en_us.json. Glossary and full en_us/ru_ru texts: SPEC.md, section 11.
Copper stage adjectives are taken from each language's vanilla file (block.minecraft.*_copper,
*_lightning_rod), agreeing in gender with the word "barometer".
"""
import json, os

B = "block.weatherinstruments."
P = "weatherinstruments."
KEYS = [
 B + "barometer", B + "exposed_barometer", B + "weathered_barometer", B + "oxidized_barometer",
 B + "waxed_barometer", B + "waxed_exposed_barometer", B + "waxed_weathered_barometer", B + "waxed_oxidized_barometer",
 B + "storm_glass",
 "tooltip.weatherinstruments.barometer", "tooltip.weatherinstruments.barometer.range",
 P + "weather.clear", P + "weather.rain", P + "weather.storm",
 P + "jade.forecast", P + "jade.forecast_none", P + "jade.no_weather",
 P + "temp.freezing", P + "temp.cold", P + "temp.cool", P + "temp.mild", P + "temp.warm", P + "temp.hot",
 P + "time.minutes", P + "time.seconds",
 P + "command.forecast.header", P + "command.forecast.counters", P + "command.forecast.stage", P + "command.forecast.disabled",
 "block.weatherinstruments.thermometer", "tooltip.weatherinstruments.thermometer",
 "block.weatherinstruments.weather_vane", "tooltip.weatherinstruments.weather_vane",
 "block.weatherinstruments.anemometer", "tooltip.weatherinstruments.anemometer",
 "block.weatherinstruments.wind_sock", "tooltip.weatherinstruments.wind_sock",
 "block.weatherinstruments.rain_gauge", "tooltip.weatherinstruments.rain_gauge",
 "tooltip.weatherinstruments.storm_glass",
 "itemGroup.weatherinstruments.instruments",
 "weatherinstruments.jade.no_sky", "weatherinstruments.jade.wind", "weatherinstruments.jade.wind_from", "weatherinstruments.jade.wind_strength", "weatherinstruments.jade.level", "weatherinstruments.jade.contents.water", "weatherinstruments.jade.contents.snow", "weatherinstruments.jade.temperature", "weatherinstruments.jade.coming", "config.jade.plugin_weatherinstruments.instruments", "weatherinstruments.dir.n", "weatherinstruments.dir.nne", "weatherinstruments.dir.ne", "weatherinstruments.dir.ene", "weatherinstruments.dir.e", "weatherinstruments.dir.ese", "weatherinstruments.dir.se", "weatherinstruments.dir.sse", "weatherinstruments.dir.s", "weatherinstruments.dir.ssw", "weatherinstruments.dir.sw", "weatherinstruments.dir.wsw", "weatherinstruments.dir.w", "weatherinstruments.dir.wnw", "weatherinstruments.dir.nw", "weatherinstruments.dir.nnw",
 "advancements.weatherinstruments.root.title", "advancements.weatherinstruments.root.description", "advancements.weatherinstruments.wax_on.title", "advancements.weatherinstruments.wax_on.description", "advancements.weatherinstruments.rain_catcher.title", "advancements.weatherinstruments.rain_catcher.description", "advancements.weatherinstruments.weather_station.title", "advancements.weatherinstruments.weather_station.description",
]

T = {}

T["en_us"] = [
 "Barometer", "Exposed Barometer", "Weathered Barometer", "Oxidized Barometer",
 "Waxed Barometer", "Waxed Exposed Barometer", "Waxed Weathered Barometer", "Waxed Oxidized Barometer",
 "Storm Glass",
 "Shows upcoming weather changes", "Sees %s minutes ahead",
 "Clear", "Rain", "Thunderstorm",
 "%1$s in ~%2$s", "No change expected", "No weather in this dimension",
 "Freezing", "Cold", "Cool", "Mild", "Warm", "Hot",
 "%s min", "%s s",
 "Weather in %s", "Rain timer: %1$s, thunder timer: %2$s, clear timer: %3$s", "%1$s (%2$s): %3$s", "Weather cycle is disabled",
 "Thermometer", "Shows the local temperature",
 "Weather Vane", "Points into the wind",
 "Anemometer", "Spins faster in strong wind",
 "Wind Sock", "Shows wind strength",
 "Rain Gauge", "Collects rain and snow",
 "Crystals hint at the coming weather",
 "Weather Instruments",
 "No open sky above", "Wind from %1$s, strength %2$s/15", "Wind from %s", "Wind strength %s/15", "Level: %s/15", "Water", "Snow", "Temperature: %s", "Coming: %s", "Weather Instruments", "North", "North-North-East", "North-East", "East-North-East", "East", "East-South-East", "South-East", "South-South-East", "South", "South-South-West", "South-West", "West-South-West", "West", "West-North-West", "North-West", "North-North-West",
 "Weather Instruments", "Read the sky with instruments", "Copper Remembers", "Wax a barometer so its forecast never fades", "Rain Catcher", "Place a rain gauge under the open sky", "Weather Station", "Collect every weather instrument",
]

T["ru_ru"] = [
 "Барометр", "Потемневший барометр", "Состаренный барометр", "Окисленный барометр",
 "Вощёный барометр", "Вощёный потемневший барометр", "Вощёный состаренный барометр", "Вощёный окисленный барометр",
 "Штормовое стекло",
 "Показывает скорую смену погоды", "Видит на %s мин вперёд",
 "Ясно", "Дождь", "Гроза",
 "%1$s через ~%2$s", "Без изменений", "В этом измерении нет погоды",
 "Мороз", "Холодно", "Прохладно", "Умеренно", "Тепло", "Жарко",
 "%s мин", "%s с",
 "Погода в %s", "Таймер дождя: %1$s, таймер грозы: %2$s, ясная погода: %3$s", "%1$s (%2$s): %3$s", "Цикл погоды отключён",
 "Термометр", "Показывает температуру местности",
 "Флюгер", "Указывает, откуда дует ветер",
 "Анемометр", "Крутится тем быстрее, чем сильнее ветер",
 "Ветроуказатель", "Показывает силу ветра",
 "Дождемер", "Собирает дождь и снег",
 "Кристаллы подсказывают будущую погоду",
 "Weather Instruments",
 "Нет открытого неба", "Ветер с %1$s, сила %2$s/15", "Ветер с %s", "Сила ветра %s/15", "Уровень: %s/15", "Вода", "Снег", "Температура: %s", "Будет: %s", "Weather Instruments", "севера", "северо-северо-востока", "северо-востока", "востоко-северо-востока", "востока", "востоко-юго-востока", "юго-востока", "юго-юго-востока", "юга", "юго-юго-запада", "юго-запада", "западо-юго-запада", "запада", "западо-северо-запада", "северо-запада", "северо-северо-запада",
 "Weather Instruments", "Читай небо по приборам", "Медь помнит", "Покройте барометр воском, чтобы его прогноз не слабел", "Ловец дождя", "Поставьте дождемер под открытым небом", "Метеостанция", "Соберите все погодные приборы",
]

T["uk_ua"] = [
 "Барометр", "Наражений барометр", "Вивітрений барометр", "Окиснений барометр",
 "Вощений барометр", "Вощений наражений барометр", "Вощений вивітрений барометр", "Вощений окиснений барометр",
 "Штормове скло",
 "Показує швидку зміну погоди", "Бачить на %s хв уперед",
 "Ясно", "Дощ", "Гроза",
 "%1$s через ~%2$s", "Без змін", "У цьому вимірі немає погоди",
 "Мороз", "Холодно", "Прохолодно", "Помірно", "Тепло", "Спекотно",
 "%s хв", "%s с",
 "Погода в %s", "Таймер дощу: %1$s, таймер грози: %2$s, ясна погода: %3$s", "%1$s (%2$s): %3$s", "Цикл погоди вимкнено",
 "Термометр", "Показує температуру місцевості",
 "Флюгер", "Показує, звідки дме вітер",
 "Анемометр", "Крутиться тим швидше, чим сильніший вітер",
 "Вітровказ", "Показує силу вітру",
 "Дощомір", "Збирає дощ і сніг",
 "Кристали підказують майбутню погоду",
 "Weather Instruments",
 "Немає відкритого неба", "Вітер з %1$s, сила %2$s/15", "Вітер з %s", "Сила вітру %s/15", "Рівень: %s/15", "Вода", "Сніг", "Температура: %s", "Буде: %s", "Weather Instruments", "півночі", "північно-північного сходу", "північного сходу", "східно-північного сходу", "сходу", "східно-південного сходу", "південного сходу", "південно-південного сходу", "півдня", "південно-південного заходу", "південного заходу", "західно-південного заходу", "заходу", "західно-північного заходу", "північного заходу", "північно-північного заходу",
 "Weather Instruments", "Читай небо за приладами", "Мідь пам'ятає", "Покрийте барометр воском, щоб його прогноз не слабшав", "Ловець дощу", "Поставте дощомір під відкритим небом", "Метеостанція", "Зберіть усі погодні прилади",
]

T["be_by"] = [
 "Барометр", "Пацьмянелы барометр", "Выветраны барометр", "Акіслены барометр",
 "Васкаваны барометр", "Васкаваны пацьмянелы барометр", "Васкаваны выветраны барометр", "Васкаваны акіслены барометр",
 "Штормавае шкло",
 "Паказвае хуткую змену надвор'я", "Бачыць на %s хв наперад",
 "Ясна", "Дождж", "Навальніца",
 "%1$s праз ~%2$s", "Без змен", "У гэтым вымярэнні няма надвор'я",
 "Мароз", "Холадна", "Прахалодна", "Умерана", "Цёпла", "Горача",
 "%s хв", "%s с",
 "Надвор'е ў %s", "Таймер дажджу: %1$s, таймер навальніцы: %2$s, ясна: %3$s", "%1$s (%2$s): %3$s", "Цыкл надвор'я адключаны",
 "Тэрмометр", "Паказвае тэмпературу мясцовасці",
 "Флюгер", "Паказвае, адкуль дзьме вецер",
 "Анемометр", "Круціцца тым хутчэй, чым мацнейшы вецер",
 "Ветраказальнік", "Паказвае сілу ветру",
 "Дажджамер", "Збірае дождж і снег",
 "Крышталі падказваюць будучае надвор'е",
 "Weather Instruments",
 "Няма адкрытага неба", "Вецер з %1$s, сіла %2$s/15", "Вецер з %s", "Сіла ветру %s/15", "Узровень: %s/15", "Вада", "Снег", "Тэмпература: %s", "Будзе: %s", "Weather Instruments", "поўначы", "паўночна-паўночнага ўсходу", "паўночнага ўсходу", "усходне-паўночнага ўсходу", "усходу", "усходне-паўднёвага ўсходу", "паўднёвага ўсходу", "паўднёва-паўднёвага ўсходу", "поўдня", "паўднёва-паўднёвага захаду", "паўднёвага захаду", "заходне-паўднёвага захаду", "захаду", "заходне-паўночнага захаду", "паўночнага захаду", "паўночна-паўночнага захаду",
 "Weather Instruments", "Чытай неба па прыборах", "Медзь памятае", "Пакрыйце барометр воскам, каб яго прагноз не слабеў", "Лавец дажджу", "Пастаўце дажджамер пад адкрытым небам", "Метэастанцыя", "Збярыце ўсе прыборы надвор'я",
]

T["de_de"] = [
 "Barometer", "Angelaufenes Barometer", "Verwittertes Barometer", "Oxidiertes Barometer",
 "Gewachstes Barometer", "Gewachstes angelaufenes Barometer", "Gewachstes verwittertes Barometer", "Gewachstes oxidiertes Barometer",
 "Sturmglas",
 "Zeigt bevorstehende Wetterwechsel", "Sieht %s Minuten voraus",
 "Klar", "Regen", "Gewitter",
 "%1$s in ca. %2$s", "Keine Änderung erwartet", "In dieser Dimension gibt es kein Wetter",
 "Frostig", "Kalt", "Kühl", "Mild", "Warm", "Heiß",
 "%s Min.", "%s s",
 "Wetter in %s", "Regen-Timer: %1$s, Gewitter-Timer: %2$s, Klar-Timer: %3$s", "%1$s (%2$s): %3$s", "Der Wetterzyklus ist deaktiviert",
 "Thermometer", "Zeigt die örtliche Temperatur",
 "Wetterfahne", "Zeigt, woher der Wind weht",
 "Anemometer", "Dreht sich schneller, je stärker der Wind",
 "Windsack", "Zeigt die Windstärke",
 "Regenmesser", "Sammelt Regen und Schnee",
 "Kristalle deuten das kommende Wetter an",
 "Weather Instruments",
 "Kein freier Himmel darüber", "Wind aus %1$s, Stärke %2$s/15", "Wind aus %s", "Windstärke %s/15", "Füllstand: %s/15", "Wasser", "Schnee", "Temperatur: %s", "Kommt: %s", "Weather Instruments", "Norden", "Nordnordost", "Nordosten", "Ostnordost", "Osten", "Ostsüdost", "Südosten", "Südsüdost", "Süden", "Südsüdwest", "Südwesten", "Westsüdwest", "Westen", "Westnordwest", "Nordwesten", "Nordnordwest",
 "Weather Instruments", "Lies den Himmel mit Instrumenten", "Kupfer vergisst nicht", "Wachse ein Barometer, damit seine Vorhersage nie nachlässt", "Regenfänger", "Stelle einen Regenmesser unter freiem Himmel auf", "Wetterstation", "Sammle alle Wetterinstrumente",
]

T["es_es"] = [
 "Barómetro", "Barómetro expuesto", "Barómetro degradado", "Barómetro oxidado",
 "Barómetro encerado", "Barómetro expuesto encerado", "Barómetro degradado encerado", "Barómetro oxidado encerado",
 "Vidrio de tormenta",
 "Muestra los próximos cambios del clima", "Prevé con %s minutos de antelación",
 "Despejado", "Lluvia", "Tormenta",
 "%1$s en ~%2$s", "Sin cambios previstos", "No hay clima en esta dimensión",
 "Helado", "Frío", "Fresco", "Templado", "Cálido", "Caluroso",
 "%s min", "%s s",
 "Clima en %s", "Lluvia: %1$s, tormenta: %2$s, despejado: %3$s", "%1$s (%2$s): %3$s", "El ciclo del clima está desactivado",
 "Termómetro", "Muestra la temperatura del lugar",
 "Veleta", "Señala de dónde sopla el viento",
 "Anemómetro", "Gira más rápido cuanto más fuerte es el viento",
 "Manga de viento", "Muestra la fuerza del viento",
 "Pluviómetro", "Recoge lluvia y nieve",
 "Los cristales anticipan el tiempo que viene",
 "Weather Instruments",
 "Sin cielo abierto encima", "Viento del %1$s, fuerza %2$s/15", "Viento del %s", "Fuerza del viento %s/15", "Nivel: %s/15", "Agua", "Nieve", "Temperatura: %s", "Se avecina: %s", "Weather Instruments", "norte", "nornoreste", "noreste", "estenoreste", "este", "estesureste", "sureste", "sursureste", "sur", "sursuroeste", "suroeste", "oestesuroeste", "oeste", "oestenoroeste", "noroeste", "nornoroeste",
 "Weather Instruments", "Lee el cielo con instrumentos", "El cobre recuerda", "Encera un barómetro para que su pronóstico nunca se debilite", "Atrapalluvias", "Coloca un pluviómetro a cielo abierto", "Estación meteorológica", "Consigue todos los instrumentos meteorológicos",
]

T["fr_fr"] = [
 "Baromètre", "Baromètre exposé", "Baromètre érodé", "Baromètre oxydé",
 "Baromètre ciré", "Baromètre exposé ciré", "Baromètre érodé ciré", "Baromètre oxydé ciré",
 "Verre tempête",
 "Indique les prochains changements de météo", "Prévoit %s minutes à l'avance",
 "Dégagé", "Pluie", "Orage",
 "%1$s dans ~%2$s", "Aucun changement prévu", "Pas de météo dans cette dimension",
 "Glacial", "Froid", "Frais", "Doux", "Chaud", "Torride",
 "%s min", "%s s",
 "Météo dans %s", "Pluie : %1$s, orage : %2$s, beau temps : %3$s", "%1$s (%2$s) : %3$s", "Le cycle météo est désactivé",
 "Thermomètre", "Indique la température locale",
 "Girouette", "Indique d'où vient le vent",
 "Anémomètre", "Tourne plus vite quand le vent forcit",
 "Manche à air", "Indique la force du vent",
 "Pluviomètre", "Recueille la pluie et la neige",
 "Les cristaux annoncent le temps à venir",
 "Weather Instruments",
 "Pas de ciel ouvert au-dessus", "Vent : %1$s, force %2$s/15", "Vent : %s", "Force du vent %s/15", "Niveau : %s/15", "Eau", "Neige", "Température : %s", "À venir : %s", "Weather Instruments", "nord", "nord-nord-est", "nord-est", "est-nord-est", "est", "est-sud-est", "sud-est", "sud-sud-est", "sud", "sud-sud-ouest", "sud-ouest", "ouest-sud-ouest", "ouest", "ouest-nord-ouest", "nord-ouest", "nord-nord-ouest",
 "Weather Instruments", "Lis le ciel avec des instruments", "Le cuivre se souvient", "Cire un baromètre pour que ses prévisions ne faiblissent jamais", "Attrape-pluie", "Place un pluviomètre à ciel ouvert", "Station météo", "Rassemble tous les instruments météorologiques",
]

T["it_it"] = [
 "Barometro", "Barometro esposto", "Barometro corroso", "Barometro ossidato",
 "Barometro cerato", "Barometro esposto cerato", "Barometro corroso cerato", "Barometro ossidato cerato",
 "Vetro della tempesta",
 "Mostra i prossimi cambi di meteo", "Prevede con %s minuti di anticipo",
 "Sereno", "Pioggia", "Temporale",
 "%1$s tra ~%2$s", "Nessun cambiamento previsto", "In questa dimensione non c'è meteo",
 "Gelido", "Freddo", "Fresco", "Mite", "Caldo", "Torrido",
 "%s min", "%s s",
 "Meteo in %s", "Pioggia: %1$s, temporale: %2$s, sereno: %3$s", "%1$s (%2$s): %3$s", "Il ciclo meteorologico è disattivato",
 "Termometro", "Mostra la temperatura locale",
 "Banderuola", "Indica da dove soffia il vento",
 "Anemometro", "Gira più veloce con il vento forte",
 "Manica a vento", "Mostra la forza del vento",
 "Pluviometro", "Raccoglie pioggia e neve",
 "I cristalli annunciano il tempo in arrivo",
 "Weather Instruments",
 "Nessun cielo aperto sopra", "Vento da %1$s, forza %2$s/15", "Vento da %s", "Forza del vento %s/15", "Livello: %s/15", "Acqua", "Neve", "Temperatura: %s", "In arrivo: %s", "Weather Instruments", "nord", "nord-nordest", "nordest", "est-nordest", "est", "est-sudest", "sudest", "sud-sudest", "sud", "sud-sudovest", "sudovest", "ovest-sudovest", "ovest", "ovest-nordovest", "nordovest", "nord-nordovest",
 "Weather Instruments", "Leggi il cielo con gli strumenti", "Il rame ricorda", "Incera un barometro perché le sue previsioni non si affievoliscano mai", "Acchiappapioggia", "Piazza un pluviometro a cielo aperto", "Stazione meteorologica", "Raccogli tutti gli strumenti meteorologici",
]

T["pl_pl"] = [
 "Barometr", "Zwietrzały barometr", "Zaśniedziały barometr", "Utleniony barometr",
 "Woskowany barometr", "Woskowany zwietrzały barometr", "Woskowany zaśniedziały barometr", "Woskowany utleniony barometr",
 "Szkło burzowe",
 "Pokazuje nadchodzące zmiany pogody", "Widzi %s min naprzód",
 "Bezchmurnie", "Deszcz", "Burza",
 "%1$s za ~%2$s", "Bez zmian", "W tym wymiarze nie ma pogody",
 "Mróz", "Zimno", "Chłodno", "Umiarkowanie", "Ciepło", "Gorąco",
 "%s min", "%s s",
 "Pogoda w %s", "Deszcz: %1$s, burza: %2$s, bezchmurnie: %3$s", "%1$s (%2$s): %3$s", "Cykl pogody jest wyłączony",
 "Termometr", "Pokazuje temperaturę otoczenia",
 "Wiatrowskaz", "Wskazuje, skąd wieje wiatr",
 "Anemometr", "Kręci się tym szybciej, im silniejszy wiatr",
 "Rękaw wiatrowy", "Pokazuje siłę wiatru",
 "Deszczomierz", "Zbiera deszcz i śnieg",
 "Kryształy zapowiadają nadchodzącą pogodę",
 "Weather Instruments",
 "Brak otwartego nieba", "Wiatr %1$s, siła %2$s/15", "Wiatr %s", "Siła wiatru %s/15", "Poziom: %s/15", "Woda", "Śnieg", "Temperatura: %s", "Nadchodzi: %s", "Weather Instruments", "północny", "północno-północno-wschodni", "północno-wschodni", "wschodnio-północno-wschodni", "wschodni", "wschodnio-południowo-wschodni", "południowo-wschodni", "południowo-południowo-wschodni", "południowy", "południowo-południowo-zachodni", "południowo-zachodni", "zachodnio-południowo-zachodni", "zachodni", "zachodnio-północno-zachodni", "północno-zachodni", "północno-północno-zachodni",
 "Weather Instruments", "Czytaj niebo z przyrządów", "Miedź pamięta", "Pokryj barometr woskiem, aby jego prognoza nigdy nie słabła", "Łapacz deszczu", "Postaw deszczomierz pod gołym niebem", "Stacja meteorologiczna", "Zbierz wszystkie przyrządy pogodowe",
]

T["pt_br"] = [
 "Barômetro", "Barômetro Exposto", "Barômetro Desgastado", "Barômetro Oxidado",
 "Barômetro Encerado", "Barômetro Exposto Encerado", "Barômetro Desgastado Encerado", "Barômetro Oxidado Encerado",
 "Vidro de Tempestade",
 "Mostra as próximas mudanças de clima", "Prevê com %s minutos de antecedência",
 "Limpo", "Chuva", "Tempestade",
 "%1$s em ~%2$s", "Sem mudanças previstas", "Não há clima nesta dimensão",
 "Congelante", "Frio", "Fresco", "Ameno", "Quente", "Escaldante",
 "%s min", "%s s",
 "Clima em %s", "Chuva: %1$s, tempestade: %2$s, céu limpo: %3$s", "%1$s (%2$s): %3$s", "O ciclo do clima está desativado",
 "Termômetro", "Mostra a temperatura local",
 "Cata-vento", "Aponta de onde vem o vento",
 "Anemômetro", "Gira mais rápido com vento forte",
 "Biruta", "Mostra a força do vento",
 "Pluviômetro", "Coleta chuva e neve",
 "Os cristais indicam o tempo que vem",
 "Weather Instruments",
 "Sem céu aberto acima", "Vento do %1$s, força %2$s/15", "Vento do %s", "Força do vento %s/15", "Nível: %s/15", "Água", "Neve", "Temperatura: %s", "Vem aí: %s", "Weather Instruments", "norte", "nor-nordeste", "nordeste", "lés-nordeste", "leste", "lés-sudeste", "sudeste", "su-sudeste", "sul", "su-sudoeste", "sudoeste", "oés-sudoeste", "oeste", "oés-noroeste", "noroeste", "nor-noroeste",
 "Weather Instruments", "Leia o céu com instrumentos", "O cobre se lembra", "Encere um barômetro para que sua previsão nunca enfraqueça", "Pega-chuva", "Coloque um pluviômetro a céu aberto", "Estação meteorológica", "Colete todos os instrumentos meteorológicos",
]

T["tr_tr"] = [
 "Barometre", "Açıkta Kalmış Barometre", "Yıpranmış Barometre", "Oksitlenmiş Barometre",
 "Cilalı Barometre", "Cilalı Açıkta Kalmış Barometre", "Cilalı Yıpranmış Barometre", "Cilalı Oksitlenmiş Barometre",
 "Fırtına Camı",
 "Yaklaşan hava değişimlerini gösterir", "%s dakika ilerisini görür",
 "Açık", "Yağmur", "Fırtına",
 "~%2$s sonra %1$s", "Değişiklik beklenmiyor", "Bu boyutta hava durumu yok",
 "Dondurucu", "Soğuk", "Serin", "Ilık", "Sıcak", "Kavurucu",
 "%s dk", "%s sn",
 "%s hava durumu", "Yağmur: %1$s, fırtına: %2$s, açık hava: %3$s", "%1$s (%2$s): %3$s", "Hava döngüsü devre dışı",
 "Termometre", "Bulunduğu yerin sıcaklığını gösterir",
 "Rüzgâr Gülü", "Rüzgârın nereden estiğini gösterir",
 "Anemometre", "Rüzgâr güçlendikçe daha hızlı döner",
 "Rüzgâr Tulumu", "Rüzgârın gücünü gösterir",
 "Yağmur Ölçer", "Yağmur ve kar toplar",
 "Kristaller gelecek havayı haber verir",
 "Weather Instruments",
 "Üstünde açık gökyüzü yok", "Rüzgâr %1$s yönünden, güç %2$s/15", "Rüzgâr %s yönünden", "Rüzgâr gücü %s/15", "Seviye: %s/15", "Su", "Kar", "Sıcaklık: %s", "Yaklaşan: %s", "Weather Instruments", "Kuzey", "Kuzey-Kuzeydoğu", "Kuzeydoğu", "Doğu-Kuzeydoğu", "Doğu", "Doğu-Güneydoğu", "Güneydoğu", "Güney-Güneydoğu", "Güney", "Güney-Güneybatı", "Güneybatı", "Batı-Güneybatı", "Batı", "Batı-Kuzeybatı", "Kuzeybatı", "Kuzey-Kuzeybatı",
 "Weather Instruments", "Gökyüzünü aletlerle oku", "Bakır Unutmaz", "Bir barometreyi balmumuyla kapla, tahmini hiç zayıflamasın", "Yağmur Avcısı", "Açık gökyüzü altına bir yağmur ölçer yerleştir", "Hava İstasyonu", "Tüm hava durumu aletlerini topla",
]

T["ja_jp"] = [
 "気圧計", "風化した気圧計", "錆びた気圧計", "酸化した気圧計",
 "錆止めされた気圧計", "錆止めされた風化した気圧計", "錆止めされた錆びた気圧計", "錆止めされた酸化した気圧計",
 "ストームグラス",
 "天候の変化を事前に示す", "%s分先まで予測する",
 "晴れ", "雨", "雷雨",
 "約%2$s後に%1$s", "変化なし", "このディメンションには天候がありません",
 "極寒", "寒い", "涼しい", "穏やか", "暖かい", "暑い",
 "%s分", "%s秒",
 "%sの天候", "雨: %1$s、雷: %2$s、晴れ: %3$s", "%1$s（%2$s）: %3$s", "天候サイクルは無効です",
 "温度計", "その場所の気温を示す",
 "風見", "風が吹いてくる方角を示す",
 "風速計", "風が強いほど速く回る",
 "吹き流し", "風の強さを示す",
 "雨量計", "雨や雪をためる",
 "結晶がこれからの天気を知らせる",
 "Weather Instruments",
 "上空が開けていない", "風向 %1$s、風力 %2$s/15", "風向 %s", "風力 %s/15", "水位: %s/15", "水", "雪", "気温: %s", "これから: %s", "Weather Instruments", "北", "北北東", "北東", "東北東", "東", "東南東", "南東", "南南東", "南", "南南西", "南西", "西南西", "西", "西北西", "北西", "北北西",
 "Weather Instruments", "計器で空を読む", "銅は覚えている", "気圧計に蝋を塗って、予報が衰えないようにする", "雨を捕まえる者", "空の下に雨量計を置く", "気象観測所", "すべての気象計器を集める",
]

T["ko_kr"] = [
 "기압계", "약간 녹슨 기압계", "녹슨 기압계", "산화된 기압계",
 "밀랍칠한 기압계", "밀랍칠한 약간 녹슨 기압계", "밀랍칠한 녹슨 기압계", "밀랍칠한 산화된 기압계",
 "스톰 글라스",
 "다가오는 날씨 변화를 보여 줍니다", "%s분 앞까지 내다봅니다",
 "맑음", "비", "뇌우",
 "약 %2$s 후 %1$s", "변화 없음", "이 차원에는 날씨가 없습니다",
 "혹한", "추움", "쌀쌀함", "온화함", "따뜻함", "더움",
 "%s분", "%s초",
 "%s의 날씨", "비: %1$s, 뇌우: %2$s, 맑음: %3$s", "%1$s (%2$s): %3$s", "날씨 주기가 비활성화되어 있습니다",
 "온도계", "주변 온도를 보여 줍니다",
 "풍향계", "바람이 불어오는 방향을 가리킵니다",
 "풍속계", "바람이 셀수록 빠르게 돕니다",
 "바람자루", "바람의 세기를 보여 줍니다",
 "우량계", "비와 눈을 모읍니다",
 "결정이 다가올 날씨를 알려 줍니다",
 "Weather Instruments",
 "위가 하늘로 트여 있지 않음", "%1$s풍, 세기 %2$s/15", "%s풍", "바람 세기 %s/15", "수위: %s/15", "물", "눈", "기온: %s", "다가오는 날씨: %s", "Weather Instruments", "북", "북북동", "북동", "동북동", "동", "동남동", "남동", "남남동", "남", "남남서", "남서", "서남서", "서", "서북서", "북서", "북북서",
 "Weather Instruments", "계기로 하늘을 읽어라", "구리는 기억한다", "기압계에 밀랍을 칠해 예보가 약해지지 않게 하세요", "비 잡이", "탁 트인 하늘 아래 우량계를 설치하세요", "기상 관측소", "모든 기상 계기를 모으세요",
]

T["zh_cn"] = [
 "气压计", "斑驳的气压计", "锈蚀的气压计", "氧化的气压计",
 "涂蜡的气压计", "涂蜡的斑驳气压计", "涂蜡的锈蚀气压计", "涂蜡的氧化气压计",
 "风暴瓶",
 "显示即将到来的天气变化", "可预知%s分钟后的天气",
 "晴", "雨", "雷暴",
 "约%2$s后%1$s", "预计无变化", "此维度没有天气",
 "严寒", "寒冷", "凉爽", "温和", "温暖", "炎热",
 "%s分钟", "%s秒",
 "%s的天气", "降雨：%1$s，雷暴：%2$s，晴天：%3$s", "%1$s（%2$s）：%3$s", "天气循环已禁用",
 "温度计", "显示当地温度",
 "风向标", "指示风吹来的方向",
 "风速计", "风越大转得越快",
 "风向袋", "显示风力大小",
 "雨量计", "收集雨水和雪",
 "晶体预示即将到来的天气",
 "Weather Instruments",
 "上方没有露天", "%1$s风，风力 %2$s/15", "%s风", "风力 %s/15", "水位：%s/15", "水", "雪", "气温：%s", "即将：%s", "Weather Instruments", "北", "北东北", "东北", "东东北", "东", "东东南", "东南", "南东南", "南", "南西南", "西南", "西西南", "西", "西西北", "西北", "北西北",
 "Weather Instruments", "用仪器解读天空", "铜会记住", "给气压计涂蜡，让它的预报永不衰退", "捕雨者", "在露天处放置雨量计", "气象站", "收集所有气象仪器",
]

T["zh_tw"] = [
 "氣壓計", "斑駁的氣壓計", "風化的氣壓計", "氧化的氣壓計",
 "上蠟的氣壓計", "上蠟的斑駁氣壓計", "上蠟的風化氣壓計", "上蠟的氧化氣壓計",
 "風暴瓶",
 "顯示即將到來的天氣變化", "可預知%s分鐘後的天氣",
 "晴", "雨", "雷雨",
 "約%2$s後%1$s", "預計無變化", "此維度沒有天氣",
 "嚴寒", "寒冷", "涼爽", "溫和", "溫暖", "炎熱",
 "%s分鐘", "%s秒",
 "%s的天氣", "降雨：%1$s，雷雨：%2$s，晴天：%3$s", "%1$s（%2$s）：%3$s", "天氣循環已停用",
 "溫度計", "顯示當地溫度",
 "風向標", "指示風吹來的方向",
 "風速計", "風越大轉得越快",
 "風向袋", "顯示風力大小",
 "雨量計", "收集雨水和雪",
 "晶體預示即將到來的天氣",
 "Weather Instruments",
 "上方沒有露天", "%1$s風，風力 %2$s/15", "%s風", "風力 %s/15", "水位：%s/15", "水", "雪", "氣溫：%s", "即將：%s", "Weather Instruments", "北", "北東北", "東北", "東東北", "東", "東東南", "東南", "南東南", "南", "南西南", "西南", "西西南", "西", "西西北", "西北", "北西北",
 "Weather Instruments", "用儀器解讀天空", "銅會記住", "替氣壓計上蠟，讓它的預報永不衰退", "捕雨者", "在露天處放置雨量計", "氣象站", "收集所有氣象儀器",
]

def main():
    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "..", "common", "src", "main", "resources", "assets", "weatherinstruments", "lang")
    os.makedirs(out, exist_ok=True)
    for lang, values in T.items():
        assert len(values) == len(KEYS), f"{lang}: {len(values)} values for {len(KEYS)} keys"
        for k, v, e in zip(KEYS, values, T["en_us"]):
            for ph in ("%s", "%1$s", "%2$s", "%3$s"):
                assert v.count(ph) == e.count(ph), f"{lang} {k}: placeholder {ph} differs"
        with open(os.path.join(out, lang + ".json"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(dict(zip(KEYS, values)), f, ensure_ascii=False, indent=2)
            f.write("\n")
    print(f"Wrote {len(T)} language files with {len(KEYS)} keys each to {os.path.normpath(out)}")

if __name__ == "__main__":
    main()
