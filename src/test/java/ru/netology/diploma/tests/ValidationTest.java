package ru.netology.diploma.tests;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.pages.MainPage;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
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

    // ===== БАГИ (подтверждены вручную и по БД) =====
    // Приложение принимает невалидные значения, отправляет запрос в банк,
    // получает APPROVED и создаёт запись в БД. Пауза 10 с обязательна:
    // shouldNotBe не ожидает появления элемента, а отправка и запись в БД
    // происходят через несколько секунд после клика.

    @Test
    void bug_shouldNotSubmitWhenMonthIsZero() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, MONTH_ZERO, getValidYear(), getValidOwner(), getValidCvc());

        // Даём приложению время завершить отправку и запись в БД
        Selenide.sleep(10_000);

        // За это время «Успешно» появиться не должно (негативный сценарий)
        $(".notification_status_ok").shouldNotBe(Condition.visible);

        assertEquals(0, DbHelper.getPaymentCount(),
                "БАГ: приложение приняло месяц '00' и создало запись в БД");
    }

    @Test
    void bug_shouldNotSubmitWhenOwnerHasCyrillic() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), OWNER_CYRILLIC, getValidCvc());

        Selenide.sleep(10_000);

        $(".notification_status_ok").shouldNotBe(Condition.visible);

        assertEquals(0, DbHelper.getPaymentCount(),
                "БАГ: приложение приняло кириллицу в поле 'Владелец' и создало запись в БД");
    }
}
