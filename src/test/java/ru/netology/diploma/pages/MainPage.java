package ru.netology.diploma.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

public class MainPage {

    private final SelenideElement buyButton = $x("//button[normalize-space(.)='Купить']");
    private final SelenideElement buyCreditButton = $x("//button[normalize-space(.)='Купить в кредит']");

    public MainPage openPage() {
        open("http://localhost:8080");
        return this;
    }

    public PaymentPage clickBuy() {
        buyButton.click();
        return new PaymentPage();
    }

    public PaymentPage clickBuyCredit() {
        buyCreditButton.click();
        return new PaymentPage();
    }
}