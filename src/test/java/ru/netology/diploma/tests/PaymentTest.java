package ru.netology.diploma.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.pages.MainPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static ru.netology.diploma.data.TestData.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PaymentTest {

    @BeforeEach
    void setUp() {
        DbHelper.cleanDatabase();
    }

    @Test
    @Order(1)
    void shouldSuccessfullyPayWithApprovedCard() {
        new MainPage()
                .clickBuy()
                .fillForm(APPROVED_CARD, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkSuccess();

        assertEquals("APPROVED", DbHelper.getLastPaymentStatus(),
                "Статус платежа в БД должен быть APPROVED");
        assertEquals(1, DbHelper.getOrderCount(),
                "В order_entity должна быть создана запись");
        assertFalse(DbHelper.isCardDataStored(),
                "Данные карты не должны сохраняться в БД");
    }

    @Test
    @Order(2)
    void shouldShowErrorWhenBankDeclinesCard() {
        new MainPage()
                .clickBuy()
                .fillForm(DECLINED_CARD, getValidMonth(), getValidYear(), getValidOwner(), getValidCvc())
                .checkError();

        assertEquals("DECLINED", DbHelper.getLastPaymentStatus(),
                "Статус платежа в БД должен быть DECLINED");
    }
}
