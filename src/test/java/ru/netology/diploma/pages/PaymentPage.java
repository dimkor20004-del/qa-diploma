package ru.netology.diploma.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class PaymentPage {

    private final SelenideElement cardNumber = $("input[placeholder='0000 0000 0000 0000']");
    private final SelenideElement month      = $("input[placeholder='08']");
    private final SelenideElement year       = $("input[placeholder='22']");
    private final SelenideElement owner      = $x("//span[contains(@class,'input__inner')][.//span[text()='Владелец']]//input");
    private final SelenideElement cvc        = $("input[placeholder='999']");
    private final SelenideElement continueButton = $x("//button[contains(., 'Продолжить')]");

    private final SelenideElement successNotification = $x("//*[contains(@class,'notification_status_ok')]");
    private final SelenideElement errorNotification   = $x("//*[contains(@class,'notification_status_error')]");
    private final SelenideElement fieldError          = $x("//span[contains(@class,'input__sub')]");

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
        successNotification.should(exist);
        String text = successNotification.getAttribute("textContent");
        if (text == null || !text.contains("Успешно")) {
            throw new AssertionError("Ожидалось 'Успешно', получено: '" + text + "'");
        }
        return this;
    }

    public PaymentPage checkError() {
        errorNotification.should(exist);
        String text = errorNotification.getAttribute("textContent");
        if (text == null || !text.contains("Ошибка")) {
            throw new AssertionError("Ожидалось 'Ошибка', получено: '" + text + "'");
        }
        return this;
    }

    public PaymentPage checkFieldError(String expected) {
        fieldError.should(exist);
        String text = fieldError.getAttribute("textContent");
        if (text == null || !text.contains(expected)) {
            throw new AssertionError("Ожидалось '" + expected + "', получено: '" + text + "'");
        }
        return this;
    }
}