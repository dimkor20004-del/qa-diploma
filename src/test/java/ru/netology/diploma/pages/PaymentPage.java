package ru.netology.diploma.pages;

import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class PaymentPage {

    private final SelenideElement cardNumber = $("input[placeholder='0000 0000 0000 0000']");
    private final SelenideElement month = $("input[placeholder='08']");
    private final SelenideElement year = $("input[placeholder='22']");
    private final SelenideElement owner = $x("//span[contains(@class,'input__inner')][.//span[text()='Владелец']]//input");
    private final SelenideElement cvc = $("input[placeholder='999']");
    private final SelenideElement continueButton = $x("//button[contains(., 'Продолжить')]");

    private final SelenideElement successNotification = $x("//*[contains(@class,'notification_status_ok')]");
    private final SelenideElement errorNotification = $x("//*[contains(@class,'notification_status_error')]");
    private final SelenideElement fieldError = $x("//span[contains(@class,'input__sub')]");

    private static final Duration NOTIFICATION_TIMEOUT = Duration.ofSeconds(45);

    public PaymentPage fillForm(String card, String m, String y, String holder, String code) {
        cardNumber.setValue(card);
        month.setValue(m);
        year.setValue(y);
        owner.setValue(holder);
        cvc.setValue(code);
        continueButton.click();
        return this;
    }

    public PaymentPage checkSuccess() {
        successNotification.shouldBe(visible, NOTIFICATION_TIMEOUT).shouldHave(text("Успешно"));
        return this;
    }

    /** Успешное уведомление не должно появиться (негативные сценарии, баг-тесты) */
    public PaymentPage checkNoSuccess() {
        // Ждём фактический исход: класс notification_visible появляется
        // только у реально показанного уведомления. Далее убеждаемся, что это не «Успешно».
        $x("//*[contains(@class,'notification_visible')]")
                .shouldBe(visible, NOTIFICATION_TIMEOUT)
                .shouldNotHave(text("Успешно"));
        return this;
    }

    public PaymentPage checkError() {
        errorNotification.shouldBe(visible, NOTIFICATION_TIMEOUT).shouldHave(text("Ошибка"));
        return this;
    }

    public PaymentPage checkFieldError(String expected) {
        fieldError.shouldBe(visible).shouldHave(text(expected));
        return this;
    }
}
