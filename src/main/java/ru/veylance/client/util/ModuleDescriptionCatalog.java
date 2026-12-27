package ru.veylance.client.util;

import java.util.Map;
import java.util.Map.Entry;

public final class ModuleDescriptionCatalog {
    private static final Map table16;
    private static final Map table17;

    private ModuleDescriptionCatalog() {
    }

    public static String description(String str) {
        if("aspectratio".equals(str))return "Меняет соотношение сторон мира и рук: готовые форматы или своё значение.";
        return (String)(table16.getOrDefault(str, ""));
    }

    public static String category(String str) {
        return (String)(table17.getOrDefault(str, ""));
    }

    static {
        Entry[] obj = new Entry[122];
        Entry entry2 = Map.entry("attackaura", "Атакует ближайшие цели с настраиваемой ротацией и дистанцией.");
        obj[0] = entry2;
        Entry entry3 = Map.entry("autocrystal", "Ставит и взрывает кристаллы под цель точно в окно урона.");
        obj[1] = entry3;
        Entry entry4 = Map.entry("autoswap", "Меняет предмет во второй руке по бинду.");
        obj[2] = entry4;
        Entry entry5 = Map.entry(
            "autototem",
            "Берёт тотем во вторую руку при низком здоровье, падении, рядом с кристаллами, якорями или булавой и потом возвращает прежний предмет."
        );
        obj[3] = entry5;
        Entry entry6 = Map.entry("backtrack", "Бьёт по прошлым позициям цели с задержкой пакетов.");
        obj[4] = entry6;
        Entry entry7 = Map.entry("elytratarget", "Преследует цель на элитрах с обгоном по траектории.");
        obj[5] = entry7;
        Entry entry8 = Map.entry("macehelper", "Берёт булаву заранее — при броске заряда ветра под себя или долгом падении, — чтобы кд сервера прошёл до удара.");
        obj[6] = entry8;
        Entry entry9 = Map.entry("maceexploit", "При ауре зависает у земли во время падения, чтобы успеть ударить булавой.");
        obj[7] = entry9;
        Entry entry10 = Map.entry("nofrienddamage", "Не даёт ударить игроков из списка друзей.");
        obj[8] = entry10;
        Entry entry11 = Map.entry("noslotchange", "Сервер не может переключить ваш слот хотбара.");
        obj[9] = entry11;
        Entry entry12 = Map.entry("targetpearl", "Кидает жемчуг следом за улетевшей целью.");
        obj[10] = entry12;
        Entry entry13 = Map.entry("triggerbot", "Бьёт, когда прицел наведён на цель.");
        obj[11] = entry13;
        Entry entry14 = Map.entry("aimbot", "Наводит лук и арбалет с учётом полёта стрелы, запоминает, как двигается цель, и подсвечивает её красным.");
        obj[12] = entry14;
        Entry entry15 = Map.entry("aimassist", "Помогает довести прицел до цели: Обычный просто доводит, Обход — как рука человека.");
        obj[13] = entry15;
        Entry entry16 = Map.entry("airstuck", "Зависает на месте, не отправляя движение серверу.");
        obj[14] = entry16;
        Entry entry17 = Map.entry("elytrabooster", "Ускоряет полёт на элитрах.");
        obj[15] = entry17;
        Entry entry18 = Map.entry("elytramotion", "Останавливает полёт рядом с целью и держит позицию.");
        obj[16] = entry18;
        Entry entry19 = Map.entry("fly", "Ванильный полёт: пробел вверх, Shift вниз.");
        obj[17] = entry19;
        Entry entry20 = Map.entry("inventorymove", "Можно ходить с открытым инвентарём.");
        obj[18] = entry20;
        Entry entry21 = Map.entry("noslow", "Убирает замедление при еде и блоке.");
        obj[19] = entry21;
        Entry entry22 = Map.entry("noweb", "Паутина не замедляет движение.");
        obj[20] = entry22;
        Entry entry23 = Map.entry("spearboost", "Рывок копьём без сброса предмета в руке.");
        obj[21] = entry23;
        Entry entry24 = Map.entry("speed", "Ускоряет передвижение по земле.");
        obj[22] = entry24;
        Entry entry25 = Map.entry("sprint", "Автоматический бег без зажатой клавиши.");
        obj[23] = entry25;
        Entry entry26 = Map.entry("timer", "Меняет скорость игровых тиков.");
        obj[24] = entry26;
        Entry entry27 = Map.entry("waterspeed", "Ускоряет плавание в воде.");
        obj[25] = entry27;
        Entry entry28 = Map.entry("spider", "Лезет по стене без установки блоков: в каждом прыжке кликает кувшинкой из хотбара по стене под ногами.");
        obj[26] = entry28;
        Entry entry29 = Map.entry("nofall", "Убирает урон от падения. Режимы Default и Litka.");
        obj[27] = entry29;
        Entry entry30 = Map.entry("grimglide", "Разгоняет полёт на элитрах под Grim мелкими толчками вперёд и вверх.");
        obj[28] = entry30;
        Entry entry31 = Map.entry("elytraacceleration", "Разгоняет полёт на элитрах в сторону взгляда, с аурой — в сторону её прицела.");
        obj[29] = entry31;
        Entry entry32 = Map.entry("bagger", "ReallyWorld: /rtpdefault, взлёт на элитрах с фейерверком и /spawn одним включением. Нужны элитры и фейерверк.");
        obj[30] = entry32;
        Entry entry33 = Map.entry("autoaccept", "Принимает телепорты и приглашения в клан.");
        obj[31] = entry33;
        Entry entry34 = Map.entry("autoarmor", "Надевает лучшую броню из инвентаря.");
        obj[32] = entry34;
        Entry entry35 = Map.entry("autobrew", "Сам варит зелья в стойках рядом и раскладывает их в сундук.");
        obj[33] = entry35;
        Entry entry36 = Map.entry("autoleave", "Пишет /hub, /spawn или /darena, когда рядом игрок или закончилось PvP.");
        obj[34] = entry36;
        Entry entry37 = Map.entry("autotool", "Берёт подходящий инструмент для блока.");
        obj[35] = entry37;
        Entry entry38 = Map.entry("clickaction", "Быстрые действия с предметами по бинду.");
        obj[36] = entry38;
        Entry entry39 = Map.entry("elytrahelper", "Смена нагрудника на элитры, фейерверк по бинду и ускорение на /fly в элитрах.");
        obj[37] = entry39;
        Entry entry40 = Map.entry("inventorypresets", "Сохраняет и загружает раскладку инвентаря.");
        obj[38] = entry40;
        Entry entry41 = Map.entry("itemscroller", "Shift и перетаскивание быстро переносят стаки.");
        obj[39] = entry41;
        Entry entry42 = Map.entry("lockslot", "Защищает выбранные предметы от выбрасывания.");
        obj[40] = entry42;
        Entry entry43 = Map.entry("lootprotect", "Тушит огонь рядом с вами и лутом после взрывов.");
        obj[41] = entry43;
        Entry entry44 = Map.entry("nodelay", "Убирает задержки прыжка и использования.");
        obj[42] = entry44;
        Entry entry45 = Map.entry("nopush", "Вас не толкают игроки, вода и блоки.");
        obj[43] = entry45;
        Entry entry46 = Map.entry("serverhelper", "Бинды на особые предметы сервера.");
        obj[44] = entry46;
        Entry entry47 = Map.entry("godmode", "Временная десинхронизация с копией на точке входа и выходом через хорус.");
        obj[45] = entry47;
        Entry entry48 = Map.entry("ambience", "Своё время суток на клиенте.");
        obj[46] = entry48;
        Entry entry49 = Map.entry("animations", "Плавное открытие инвентаря, таба и чата и плавная смена вида F5.");
        obj[47] = entry49;
        Entry entry50 = Map.entry("arrows", "Стрелки к игрокам вокруг прицела.");
        obj[48] = entry50;
        Entry entry51 = Map.entry("atmosphere", "Шторм, дождь или снег вокруг камеры, с молниями и громом.");
        obj[49] = entry51;
        Entry entry52 = Map.entry("blockbreak", "Разбрасывает блоки при ломании.");
        obj[50] = entry52;
        Entry entry53 = Map.entry("blockesp", "Подсветка блоков сквозь стены и уведомления в чат. Свои блоки: .blockesp add <блок>.");
        obj[51] = entry53;
        Entry entry54 = Map.entry("blockoverlay", "Обводка блока под прицелом.");
        obj[52] = entry54;
        Entry entry55 = Map.entry("camerasettings", "Соотношение сторон, зум по бинду, дистанция и плавность камеры от третьего лица.");
        obj[53] = entry55;
        Entry entry56 = Map.entry("chinahat", "Шляпа над головой игрока.");
        obj[54] = entry56;
        Entry entry57 = Map.entry("crosshair", "Свой прицел.");
        obj[55] = entry57;
        Entry entry58 = Map.entry("crystalglow", "Переливающаяся подсветка кристаллов и эффект их взрыва.");
        obj[56] = entry58;
        Entry entry59 = Map.entry("dangerzone", "Карта урона от кристаллов и якорей вокруг.");
        obj[57] = entry59;
        Entry entry60 = Map.entry("fireflies", "Светлячки кружат вокруг игрока, освещают землю и роняют искры.");
        obj[58] = entry60;
        Entry entry61 = Map.entry("fogblur", "Размывает дальние объекты по глубине.");
        obj[59] = entry61;
        Entry entry62 = Map.entry("freecamera", "Камера летает отдельно от игрока, тело стоит на месте.");
        obj[60] = entry62;
        Entry entry63 = Map.entry("freelook", "Свободный обзор без поворота игрока.");
        obj[61] = entry63;
        Entry entry64 = Map.entry("fullbright", "Максимальная яркость везде.");
        obj[62] = entry64;
        Entry entry65 = Map.entry("groundcubes", "Светящиеся кубы появляются под ногами.");
        obj[63] = entry65;
        Entry entry66 = Map.entry("hiteffect", "Эффект при попадании по цели.");
        obj[64] = entry66;
        Entry entry67 = Map.entry("hud", "Элементы интерфейса на экране.");
        obj[65] = entry67;
        Entry entry68 = Map.entry("itemesp", "Подсветка предметов на земле.");
        obj[66] = entry68;
        Entry entry69 = Map.entry("dropviewer", "Содержимое выброшенных шалкеров и мешков над их табличкой.");
        obj[67] = entry69;
        Entry entry70 = Map.entry("itemphysics", "Выброшенные предметы падают и лежат плашмя.");
        obj[68] = entry70;
        Entry entry71 = Map.entry("jumpcircle", "Круг на земле при прыжке.");
        obj[69] = entry71;
        Entry entry72 = Map.entry("killeffect", "Эффект при убийстве цели.");
        obj[70] = entry72;
        Entry entry73 = Map.entry("lineglyphs", "Светящиеся линии растут по сетке блоков.");
        obj[71] = entry73;
        Entry entry74 = Map.entry("lowhp", "Края экрана пульсируют при низком здоровье.");
        obj[72] = entry74;
        Entry entry75 = Map.entry("enemycooldowns", "Кулдауны жемчуга, тотема, явной пыли и дезориентации у врагов.");
        obj[73] = entry75;
        Entry entry76 = Map.entry("motionblur", "Размытие в движении.");
        obj[74] = entry76;
        Entry entry77 = Map.entry("nametags", "Свои ники над игроками с бронёй и здоровьем.");
        obj[75] = entry77;
        Entry entry78 = Map.entry("norender", "Отключает отрисовку лишних эффектов.");
        obj[76] = entry78;
        Entry entry79 = Map.entry("orbit", "Светящиеся сферы кружат вокруг игрока.");
        obj[77] = entry79;
        Entry entry80 = Map.entry(
            "pet",
            "Питомец рядом с вами, Claude, Codex или оба сразу: сам гуляет вокруг вас, догоняет, если отстанете, радуется, а при цели растёт и целится вместе с вами."
        );
        obj[78] = entry80;
        Entry entry81 = Map.entry("prediction", "Показывает, куда прилетит снаряд.");
        obj[79] = entry81;
        Entry entry82 = Map.entry("scanworld", "Волна сканирования расходится по миру.");
        obj[80] = entry82;
        Entry entry83 = Map.entry("seeinvisible", "Показывает невидимых игроков.");
        obj[81] = entry83;
        Entry entry84 = Map.entry("shaderesp", "Подсветка игроков сквозь стены: неон, аура, галактика и комикс.");
        obj[82] = entry84;
        Entry entry85 = Map.entry("shaderhand", "Шейдер на руках и предметах.");
        obj[83] = entry85;
        Entry entry86 = Map.entry("shockwave", "Ударная волна при приземлении и ударах.");
        obj[84] = entry86;
        Entry entry87 = Map.entry("skyshader", "Процедурное небо: узоры в цвете темы или живые небеса — сияние, галактика, закат, звездопад.");
        obj[85] = entry87;
        Entry entry88 = Map.entry("chunkanimation", "Новые чанки плавно выезжают, падают или вырастают при прогрузке.");
        obj[86] = entry88;
        Entry entry89 = Map.entry("customfog", "Свой туман: цвет, дальность, перелив и окраска неба.");
        obj[87] = entry89;
        Entry entry90 = Map.entry("spatial", "Камера разворачивается к вам при открытом инвентаре.");
        obj[88] = entry90;
        Entry entry91 = Map.entry("svetoch", "Светящиеся кубы парят вокруг игрока.");
        obj[89] = entry91;
        Entry entry92 = Map.entry("swinganimation", "Своя анимация взмаха.");
        obj[90] = entry92;
        Entry entry93 = Map.entry("targetesp", "Метка на текущей цели.");
        obj[91] = entry93;
        Entry entry94 = Map.entry("totemspirit", "Из того, у кого сработал тотем, вырывается светящийся дух.");
        obj[92] = entry94;
        Entry entry95 = Map.entry("trails", "След за игроком при движении.");
        obj[93] = entry95;
        Entry entry96 = Map.entry("viewmodel", "Положение и размер предметов в руках.");
        obj[94] = entry96;
        Entry entry97 = Map.entry("wetworld", "Мокрый мир с отражениями и дождевой рябью.");
        obj[95] = entry97;
        Entry entry98 = Map.entry("particles", "Светящиеся точки вместо частиц тотема, крита и удара, а ещё при беге, прыжке и приземлении.");
        obj[96] = entry98;
        Entry entry99 = Map.entry("worldparticle", "Частицы в воздухе вокруг игрока.");
        obj[97] = entry99;
        Entry entry100 = Map.entry(
            "ahhelper", "Подсвечивает на аукционе самые дешёвые лоты, цену за штуку и вещи с нужной прочностью, ищет предмет из руки по бинду."
        );
        obj[98] = entry100;
        Entry entry101 = Map.entry("nightgarden", "Светящиеся цветы и ростки вырастают из земли вокруг вас.");
        obj[99] = entry101;
        Entry entry102 = Map.entry("globals", "Создай группу или вступи по коду. Участники видят координаты, HP, броню и метки через VDS.");
        obj[100] = entry102;
        Entry entry103 = Map.entry("autobuy", "Скупает предметы из списка на аукционе.");
        obj[101] = entry103;
        Entry entry104 = Map.entry("autosell", "Выставляет предмет из руки на аукцион на 1 монету за штуку дешевле самого дешёвого такого же лота, по бинду.");
        obj[102] = entry104;
        Entry entry105 = Map.entry("autojoin", "ReallyWorld: открывает выбор сервера компасом и кликает по нужному грифу, пока не пустит.");
        obj[103] = entry105;
        Entry entry106 = Map.entry("autoduel", "Вызывает всех онлайн на дуэль с выбранным китом.");
        obj[104] = entry106;
        Entry entry107 = Map.entry(
            "autowarden",
            "Летает на /fly по городам вардена, лутает сундуки, сдаёт добычу на склад и берёт снаряжение из сундука снабжения. На боте работает в фоне."
        );
        obj[105] = entry107;
        Entry entry108 = Map.entry(
            "ancientbot",
            "Взрывает нетронутый камень в аду TNT (по умолчанию Tier White), прячется от взрыва, прокапывается к открывшимся древним обломкам и сдаёт их на клановый склад. На боте работает в фоне."
        );
        obj[106] = entry108;
        Entry entry109 = Map.entry("autoglowstone", "Летает по аду на /fly, ломает светокамень и сдаёт пыль на клановый стеш. На боте работает в фоне.");
        obj[107] = entry109;
        Entry entry110 = Map.entry(
            "applefarmer",
            "Стоит у дерева: растит его костной мукой, рубит листву и брёвна, собирает яблоки и раскладывает их по сундукам с табличками. На боте работает в фоне."
        );
        obj[108] = entry110;
        Entry entry111 = Map.entry("autovillager", "Скупает у жителей золото за изумруды из сундука и складывает его в сундук по табличке.");
        obj[109] = entry111;
        Entry entry112 = Map.entry("cheststealer", "Быстро забирает всё из сундука.");
        obj[110] = entry112;
        Entry entry113 = Map.entry(
            "basefinder",
            "Базы из bases.json: список с поиском по нику и анархии, а на анархии, где вы сейчас, — метки на базах с тем, что там нашли, и дистанцией."
        );
        obj[111] = entry113;
        Entry entry114 = Map.entry("chesttracker", "Запоминает ресурсы в сундуках базы и подсвечивает нужный сундук и слоты.");
        obj[112] = entry114;
        Entry entry115 = Map.entry("usetracker", "Пишет в чат, что едят, пьют и кидают игроки рядом: чарки, зелья, перлы, тотемы.");
        obj[113] = entry115;
        Entry entry116 = Map.entry("fakeplayer", "Создаёт копию игрока для тестов.");
        obj[114] = entry116;
        Entry entry117 = Map.entry("layoutfixer", "Исправляет команды, набранные в русской раскладке.");
        obj[115] = entry117;
        Entry entry118 = Map.entry("nameprotect", "Подменяет ваш ник (по желанию и ники друзей) на Veylance.fun, а номер анархии на 1337.");
        obj[116] = entry118;
        Entry entry119 = Map.entry("discordrpc", "Активность Discord: статус игры, Telegram и обычная или новогодняя гифка.");
        obj[117] = entry119;
        Entry entry120 = Map.entry("nbtparser", "Копирует данные предмета в буфер обмена.");
        obj[118] = entry120;
        Entry entry121 = Map.entry(
            "fpsbooster",
            "Буст FPS без снижения разрешения: пресеты видео, куллинг листвы и дальних сущностей, без теней, облаков, блюра и лишних анимаций, LOD ZakoOpt, приоритет процесса и видеокарты."
        );
        obj[119] = entry121;
        Entry entry122 = Map.entry("unhook", "Скрывает клиент до ввода кода в чат.");
        obj[120] = entry122;
        Entry entry123 = Map.entry("clickgui", "Оформление меню: тема, размер, прозрачность, скругление, шрифт, анимации и звуки.");
        obj[121] = entry123;
        Map map = Map.ofEntries(obj);
        table16 = map;
        Map map2 = Map.of(
            "Combat",
            "Атака, цели и защита в PvP",
            "Movement",
            "Передвижение, полёт и обходы",
            "Render",
            "Визуал мира, игроков и интерфейса",
            "Player",
            "Инвентарь, предметы и действия",
            "Misc",
            "Сервера, автоматизация и система"
        );
        table17 = map2;
    }
}
