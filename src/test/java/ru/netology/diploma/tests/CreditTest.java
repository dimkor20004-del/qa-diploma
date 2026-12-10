package ru.netology.diploma.tests;

import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.pages.MainPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.netology.diploma.data.TestData.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CreditTest {

    @BeforeEach
    void setUp() {
        DbHelper.cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        Selenide.closeWebDriver();
    }

    @Test
    @Order(1)
    void shouldSuccessfullyGetCreditWithApprovedCard() {
        new MainPage()
                .clickBuyCredit()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkSuccess();

        assertEquals("APPROVED", DbHelper.getLastCreditStatus(),
                "Статус кредита в БД должен быть APPROVED");
        assertEquals(1, DbHelper.getOrderCount(),
                "В order_entity должна быть создана запись");
    }

    @Test
    @Order(2)
    void shouldShowErrorWhenBankDeclinesCredit() {
        new MainPage()
                .clickBuyCredit()
                .fillForm(DECLINED_CARD, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkError();

        assertEquals("DECLINED", DbHelper.getLastCreditStatus(),
                "Статус кредита в БД должен быть DECLINED");
    }
}
