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
 "Погодные приборы",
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
 "Погодні прилади",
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
 "Прыборы надвор'я",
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
 "Wetterinstrumente",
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
 "Instrumentos meteorológicos",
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
 "Instruments météorologiques",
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
 "Strumenti meteorologici",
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
 "Przyrządy pogodowe",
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
 "Instrumentos meteorológicos",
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
 "Hava Durumu Aletleri",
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
 "気象計器",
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
 "기상 계기",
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
 "气象仪器",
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
 "氣象儀器",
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
