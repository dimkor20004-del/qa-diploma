package ru.netology.diploma.tests;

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

    // ===== Пустые поля =====

    @Test
    void shouldShowErrorWhenCardNumberIsEmpty() {
        new MainPage()
                .clickBuy()
                .fillForm(CARD_EMPTY, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenMonthIsEmpty() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_EMPTY, getValidYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenYearIsEmpty() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), YEAR_EMPTY, getValidOwner(), getValidCvc())
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenOwnerIsEmpty() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), OWNER_EMPTY, getValidCvc())
                .checkFieldError("Поле обязательно для заполнения");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenCvcIsEmpty() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), getValidOwner(), CVC_EMPTY)
                .checkFieldError("Поле обязательно для заполнения");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    // ===== Неверный формат =====

    @Test
    void shouldShowErrorWhenCardNumberIsShort() {
        new MainPage()
                .clickBuy()
                .fillForm(CARD_SHORT, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenCardNumberHasLetter() {
        new MainPage()
                .clickBuy()
                .fillForm(CARD_WITH_LETTER, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenMonthIs13() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_13, getValidYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Неверно указан срок действия карты");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenYearIsExpired() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getExpiredYear(), getValidOwner(), getValidCvc())
                .checkFieldError("Истёк срок действия");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    @Test
    void shouldShowErrorWhenCvcIsShort() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), getValidOwner(), CVC_SHORT)
                .checkFieldError("Неверный формат");
        assertEquals(0, DbHelper.getPaymentCount(), "Запись в БД не должна создаваться");
    }

    // ===== БАГИ =====

    @Test
    void bug_shouldNotSubmitWhenMonthIsZero() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_ZERO, getValidYear(), getValidOwner(), getValidCvc())
                .checkNoSuccess();

        assertEquals(0, DbHelper.getPaymentCount(),
                "БАГ: приложение приняло месяц '00' и создало запись в БД");
    }

    @Test
    void bug_shouldNotSubmitWhenOwnerHasCyrillic() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), OWNER_CYRILLIC, getValidCvc())
                .checkNoSuccess();

        assertEquals(0, DbHelper.getPaymentCount(),
                "БАГ: приложение приняло кириллицу и создало запись в БД");
    }
}
