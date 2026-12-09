package ru.netology.diploma.tests;

import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.pages.MainPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.netology.diploma.data.TestData.*;

public class ValidationTest {

    @BeforeEach
    void setUp() {
        DbHelper.cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        Selenide.closeWebDriver();
    }

    // ===== Пустые поля =====

    @Test
    void shouldShowErrorWhenCardNumberIsEmpty() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(CARD_EMPTY, VALID_MONTH, VALID_YEAR, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при пустом номере карты");
    }

    @Test
    void shouldShowErrorWhenMonthIsEmpty() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_EMPTY, VALID_YEAR, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при пустом месяце");
    }

    @Test
    void shouldShowErrorWhenYearIsEmpty() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, YEAR_EMPTY, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при пустом годе");
    }

    @Test
    void shouldShowErrorWhenOwnerIsEmpty() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, VALID_YEAR, OWNER_EMPTY, VALID_CVC)
                .checkFieldError("Поле обязательно для заполнения");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при пустом владельце");
    }

    @Test
    void shouldShowErrorWhenCvcIsEmpty() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, VALID_YEAR, VALID_OWNER, CVC_EMPTY)
                .checkFieldError("Поле обязательно для заполнения");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при пустом CVC");
    }

    // ===== Неверный формат =====

    @Test
    void shouldShowErrorWhenCardNumberIsShort() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(CARD_SHORT, VALID_MONTH, VALID_YEAR, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при коротком номере карты");
    }

    @Test
    void shouldShowErrorWhenCardNumberHasLetter() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(CARD_WITH_LETTER, VALID_MONTH, VALID_YEAR, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при букве в номере карты");
    }

    @Test
    void shouldShowErrorWhenMonthIs13() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_13, VALID_YEAR, VALID_OWNER, VALID_CVC)
                .checkFieldError("Неверно указан срок действия карты");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при месяце 13");
    }

    @Test
    void shouldShowErrorWhenYearIsExpired() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, YEAR_EXPIRED, VALID_OWNER, VALID_CVC)
                .checkFieldError("Истёк срок действия");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при просроченном годе");
    }

    @Test
    void shouldShowErrorWhenCvcIsShort() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, VALID_YEAR, VALID_OWNER, CVC_SHORT)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "БАГ: запись в БД создалась при коротком CVC");
    }

    // ===== БАГИ: приложение не валидирует эти поля =====
    // Эти тесты ДОЛЖНЫ падать, потому что приложение отправляет запрос
    // и создаёт запись в БД, хотя не должно.

    @Test
    void bug_shouldNotSubmitWhenMonthIsZero() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_ZERO, VALID_YEAR, VALID_OWNER, VALID_CVC);
        assertEquals(0, DbHelper.getPaymentCountWithWait(),
                "БАГ: приложение приняло месяц '00' и создало запись в БД (валидация не работает)");
    }

    @Test
    void bug_shouldNotSubmitWhenOwnerHasCyrillic() {
        new MainPage()
                .openPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, VALID_MONTH, VALID_YEAR, OWNER_CYRILLIC, VALID_CVC);
        assertEquals(0, DbHelper.getPaymentCountWithWait(),
                "БАГ: приложение приняло кириллицу в владельце и создало запись в БД (валидация не работает)");
    }
}