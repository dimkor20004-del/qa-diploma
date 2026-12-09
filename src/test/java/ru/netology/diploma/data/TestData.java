package ru.netology.diploma.data;

public class TestData {

    // ===== Тестовые карты (из gate-simulator/data.json) =====
    public static final String APPROVED_CARD = "4444 4444 4444 4441";
    public static final String DECLINED_CARD = "4444 4444 4444 4442";
    public static final String UNKNOWN_CARD  = "5555 5555 5555 5555";

    // ===== Валидные данные (используются как «остальные поля» в негативных тестах) =====
    public static final String VALID_MONTH  = "12";
    public static final String VALID_YEAR   = "27";
    public static final String VALID_OWNER  = "IVAN IVANOV";
    public static final String VALID_CVC    = "123";

    // ===== Невалидные значения для поля «Номер карты» =====
    public static final String CARD_EMPTY       = "";
    public static final String CARD_SHORT       = "4444 4444 4444 444";
    public static final String CARD_WITH_LETTER = "4444 4444 4444 444A";
    public static final String CARD_WITH_DASH   = "4444-4444-4444-4441";

    // ===== Невалидные значения для поля «Месяц» =====
    public static final String MONTH_EMPTY = "";
    public static final String MONTH_ZERO  = "00";
    public static final String MONTH_13    = "13";

    // ===== Невалидные значения для поля «Год» =====
    public static final String YEAR_EMPTY   = "";
    public static final String YEAR_EXPIRED = "25";
    public static final String YEAR_TOO_FAR = "32";

    // ===== Невалидные значения для поля «Владелец» =====
    public static final String OWNER_EMPTY        = "";
    public static final String OWNER_CYRILLIC     = "Иван Иванов";
    public static final String OWNER_WITH_DIGITS  = "IVAN 123";
    public static final String OWNER_WITH_SYMBOLS = "IVAN@IVANOV";
    public static final String OWNER_TOO_LONG     = "IVANOV IVANOV IVANOV IVANOV";

    // ===== Невалидные значения для поля «CVC/CVV» =====
    public static final String CVC_EMPTY       = "";
    public static final String CVC_SHORT       = "12";
    public static final String CVC_WITH_LETTER = "12A";
}