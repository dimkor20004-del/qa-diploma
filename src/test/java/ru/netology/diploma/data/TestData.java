package ru.netology.diploma.data;

import com.github.javafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TestData {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MM");
    private static final DateTimeFormatter YEAR_FMT = DateTimeFormatter.ofPattern("yy");

    // ===== Карты (из gate-simulator/data.json) =====
    public static final String APPROVED_CARD = "4444 4444 4444 4441";
    public static final String DECLINED_CARD = "4444 4444 4444 4442";
    public static final String UNKNOWN_CARD  = "5555 5555 5555 5555";

    // ===== Валидные данные (генерируются) =====
    /** Валидный месяц — следующий от текущего (всегда будущий) */
    public static String getValidMonth() {
        return LocalDate.now().plusMonths(1).format(MONTH_FMT);
    }

    /** Валидный год — следующий от текущего (всегда будущий) */
    public static String getValidYear() {
        return LocalDate.now().plusMonths(1).format(YEAR_FMT);
    }

    /** Случайный владелец — латиница */
    public static String getValidOwner() {
        return (FAKER.name().firstName() + " " + FAKER.name().lastName())
                .toUpperCase(Locale.ROOT);
    }

    /** Случайный CVC — 3 цифры */
    public static String getValidCvc() {
        return String.format("%03d", FAKER.number().numberBetween(100, 1000));
    }

    // ===== Невалидные данные для валидации =====

    // Номер карты
    public static final String CARD_EMPTY       = "";
    public static final String CARD_SHORT       = "4444 4444 4444 444";
    public static final String CARD_WITH_LETTER = "4444 4444 4444 444A";
    public static final String CARD_WITH_DASH   = "4444-4444-4444-4441";

    // Месяц
    public static final String MONTH_EMPTY = "";
    public static final String MONTH_ZERO  = "00";
    public static final String MONTH_13    = "13";

    // Год — сгенерированные от текущей даты
    public static final String YEAR_EMPTY = "";

    /** Просроченный год — прошлый */
    public static String getExpiredYear() {
        return LocalDate.now().minusYears(1).format(YEAR_FMT);
    }

    /** Год более 5 лет вперёд */
    public static String getFarFutureYear() {
        return LocalDate.now().plusYears(10).format(YEAR_FMT);
    }

    // Владелец
    public static final String OWNER_EMPTY         = "";
    public static final String OWNER_CYRILLIC      = "Иван Иванов";
    public static final String OWNER_WITH_DIGITS   = "IVAN 123";
    public static final String OWNER_WITH_SYMBOLS  = "IVAN@IVANOV";
    public static final String OWNER_TOO_LONG      = "IVANOV IVANOV IVANOV IVANOV";

    // CVC
    public static final String CVC_EMPTY       = "";
    public static final String CVC_SHORT       = "12";
    public static final String CVC_WITH_LETTER = "12A";
}