package me.lovelace.LoveAdaptation.textures;

import me.lovelace.LoveAdaptation.models.AdaptationType;

/**
 * Централизованное хранилище base64 текстур голов (skull textures) плагина LoveAdaptation.
 * <p>
 * Каждая текстура здесь совпадает со значением {@code head_texture} по умолчанию в
 * {@code config.yml} и используется как резервный вариант, если админ удалит или очистит
 * соответствующий ключ конфигурации — {@link me.lovelace.LoveAdaptation.managers.AdaptationManager#getHeadTexture}
 * подставляет эти константы вместо пустой строки, чтобы голова адаптации никогда не осталась
 * без текстуры. Сам config.yml остаётся источником истины (админ может переопределить текстуру
 * для каждой адаптации) — это не хардкод вместо конфигурации, а единая точка правды для
 * дефолтных значений, вместо того чтобы дублировать одни и те же base64-строки по коду.
 * <p>
 * Иконки служебных кнопок нативного GUI (info/close) читаются из heads.yml через
 * {@link me.lovelace.LoveAdaptation.config.HeadsConfig} — {@code BASE_INFO_FALLBACK} и
 * {@code BASE_CLOSE_FALLBACK} ниже служат тем же резервным вариантом на случай отсутствия ключа.
 */
public final class HeadTextures {

    private HeadTextures() {
        // Утилитарный класс-константа, инстанцирование не предполагается
    }

    /**
     * Текстура головы базовой формы (адаптация ещё не выбрана).
     */
    public static final String BASE =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTk3ZTRlMjdhMDRhZmE1ZjA2MTA4MjY1YTliZmI3OTc2MzAzOTFjN2YzZDg4MGQyNDRmNjEwYmIxZmYzOTNkOCJ9fX0=";

    /**
     * Текстура головы адаптации «Дельфин» (вода).
     */
    public static final String WATER =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWQ3NWVlMDYyMDQxY2I2MWE2NzNmMGZmYzIxNWYyZDRiZTI3ZWQ0NWUwMzk2NjYzNTFiYmJhZjMzMTBlMjEyNiJ9fX0=";

    /**
     * Текстура головы адаптации «Адепт огня» (Ад).
     */
    public static final String NETHER =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzA4NmFjYzg0MzkzNDdiNjBiMzdlNDBhMGJjZjY1YjI4ZTBiYjQwOGU0Mzc1Y2YyMjk4Nzg4NjEwNTQ4MWRmNyJ9fX0=";

    /**
     * Текстура головы адаптации «Зрение во мраке» (пещеры).
     */
    public static final String CAVE =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzRiZTY3YWVkZWRlMzE2ZTVmMDBhN2FkM2ZiZTMwYTgxY2VmNjdkNGRmN2NlZDEzMGZiZTAyYmUwMTU0OGJjZSJ9fX0=";

    /**
     * Текстура головы адаптации «Падальщик» (падения).
     */
    public static final String HEIGHT =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjYzMGMzMTcxYzQwMjg1NDRmZjk3OWJhODdmYTAzMTAyYWFjYmMxZTkxN2FjZTk5ODRkOGVlNTFhOWJiZDViYSJ9fX0=";

    /**
     * Текстура головы адаптации «Страж Бездны» (Warden / Deep Dark).
     */
    public static final String ABYSS =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWYwMGMzNDI5YTYzZjMzZjcyM2RlY2MzNThkMTcyM2U2ZDBjMzkyYTI2N2QwYzFmZTM2YTEzNjE3NTA0N2U2ZSJ9fX0=";

    /**
     * Текстура головы адаптации «Боевой закал» (бой).
     */
    public static final String COMBAT =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjEyNDY5YTVjMzE0ZTAyZjZlOWUxMzU2ZjViY2FkYzJkZGU1OTAzOGU2Y2YwOTM1YWZlZmVkNWQ3NjhiYmY1In19fQ==";

    /**
     * Текстура головы адаптации «Странник» (путешествия).
     */
    public static final String TRAVEL =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzAzZmRkMjU3NjNiM2Q0NzVlMDlmOGJmNWE0MmU4NjgzZTQ4YWI3MzIzYTNjYzU0MmJiOGQ5OWFlNGI3MDNiOSJ9fX0=";

    /**
     * Текстура кнопки "Информация" нативного GUI (резерв на случай отсутствия ключа {@code info} в heads.yml).
     */
    public static final String BASE_INFO_FALLBACK =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjcwNWZkOTRhMGM0MzE5MjdmYjRlNjM5YjBmY2ZiNDk3MTdlNDEyMjg1YTAyYjQzOWUwMTEyZGEyMmIyZTJlYyJ9fX0=";

    /**
     * Текстура кнопки "Закрыть" нативного GUI (резерв на случай отсутствия ключа {@code close} в heads.yml)
     * — стандартная иконка ✕ из UNIFIED STANDARD (gui_gen v2.1).
     */
    public static final String BASE_CLOSE_FALLBACK =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2VkMWFiYTczZjYzOWY0YmM0MmJkNDgxOTZjNzE1MTk3YmUyNzEyYzNiOTYyYzk3ZWJmOWU5ZWQ4ZWZhMDI1In19fQ==";

    /**
     * Текстура кнопки "Назад" нативного GUI (резерв на случай отсутствия ключа {@code back} в heads.yml)
     * — стандартная иконка ← из UNIFIED STANDARD (gui_gen v2.1).
     */
    public static final String BASE_BACK_FALLBACK =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmQ2OWUwNmU1ZGFkZmQ4NGU1ZjNkMWMyMTA2M2YyNTUzYjJmYTk0NWVlMWQ0ZDcxNTJmZGM1NDI1YmMxMmE5In19fQ==";

    /**
     * Текстура кнопки "Уведомления" нативного GUI (колокол, резерв на случай отсутствия ключа в heads.yml).
     */
    public static final String BASE_NOTIFICATIONS_FALLBACK =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTI2MDZiY2M4MDY3MTZjZWI4YjM0NmE2ZmQ4NTI3ZWEzZjQ0ODkyYWUwZGM2MjMxMTk0YWQ3NzU3MmZkNTQ3MCJ9fX0=";

    /**
     * Возвращает резервную текстуру головы для указанного типа адаптации.
     */
    public static String forType(AdaptationType type) {
        return switch (type) {
            case WATER -> WATER;
            case NETHER -> NETHER;
            case CAVE -> CAVE;
            case HEIGHT -> HEIGHT;
            case ABYSS -> ABYSS;
            case COMBAT -> COMBAT;
            case TRAVEL -> TRAVEL;
            case BASE -> BASE;
        };
    }
}
