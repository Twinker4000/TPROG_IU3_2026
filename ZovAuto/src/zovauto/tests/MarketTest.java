package zovauto.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import zovauto.auto.component.Component;
import zovauto.auto.component.Engine;
import zovauto.company.Company;
import zovauto.market.Market;

import static org.junit.jupiter.api.Assertions.*;

// Тесты рынка комплектующих: покупка, продажа, обновление.

@DisplayName("Рынок комплектующих")
public class MarketTest {

    private Market market;
    private Company buyer;

    @BeforeEach
    void setUp() {
        market = new Market();
        buyer = TestFactory.richCompany();
    }

    @Test
    @DisplayName("Рынок создаётся с начальными товарами")
    void marketHasInitialComponents() {
        assertFalse(market.isEmpty(),
                "Новый рынок должен содержать компоненты");
        assertTrue(market.getAll().size() >= 6,
                "Должно быть как минимум по 1 компоненту каждого типа");
    }

    @Test
    @DisplayName("Покупка удаляет компонент с рынка и добавляет покупателю")
    void buyRemovesFromMarketAddsToCompany() {
        Component first = market.getAll().getFirst();
        int sizeBefore = market.getAll().size();

        assertTrue(market.buy(buyer, first));

        assertEquals(sizeBefore - 1, market.getAll().size(),
                "После покупки на рынке должно стать на 1 товар меньше");
        assertTrue(buyer.getInventory().contains(first),
                "Купленный компонент должен быть в инвентаре покупателя");
    }

    @Test
    @DisplayName("Покупка компонента, которого нет на рынке, отклоняется")
    void buyNonexistentFails() {
        Engine outside = TestFactory.atmosphericBudgetEngine();
        assertFalse(market.buy(buyer, outside),
                "Нельзя купить компонент, которого нет на рынке");
    }

    @Test
    @DisplayName("Продажа добавляет компонент на рынок и начисляет 70% стоимости")
    void sellAddsToMarketAndGives70Percent() {
        // Сначала покупаем
        Component c = market.getAll().getFirst();
        market.buy(buyer, c);

        double budgetBefore = buyer.getBudget();
        int expectedSellPrice = (int) (c.getPriceWithWear() * 0.7);

        int actual = market.sell(buyer, c);

        assertEquals(expectedSellPrice, actual,
                "Продажная цена должна быть 70% от текущей стоимости");
        assertTrue(buyer.getBudget() > budgetBefore,
                "Бюджет должен увеличиться после продажи");
        assertTrue(market.getAll().contains(c),
                "Компонент должен вернуться на рынок");
    }

    @Test
    @DisplayName("refresh() добавляет новые товары на рынок")
    void refreshAddsComponents() {
        int sizeBefore = market.getAll().size();
        market.refresh();
        assertTrue(market.getAll().size() >= sizeBefore,
                "После обновления товаров должно быть не меньше");
    }

    @Test
    @DisplayName("getByDisplayIndex возвращает корректный компонент")
    void displayIndexWorks() {
        Component first = market.getByDisplayIndex(1);
        assertNotNull(first, "Индекс 1 должен вернуть компонент");

        Component outOfRange = market.getByDisplayIndex(999);
        assertNull(outOfRange, "Несуществующий индекс должен вернуть null");
    }
}