package zovauto.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import zovauto.company.BotCompany;
import zovauto.market.EngineerSchool;
import zovauto.market.ComponentMarket;
import zovauto.market.PilotSchool;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Тесты поведения бота: подготовка к гонке, покупка с рынка, сборка.

@DisplayName("Бот-компания")
public class BotCompanyTest {
    private ComponentMarket componentMarket;
    private PilotSchool pilotSchool;
    private EngineerSchool engineerSchool;

    @BeforeEach
    void setUp() {
        // Общие ресурсы, из которых бот покупает
        componentMarket = new ComponentMarket();
        pilotSchool = new PilotSchool();
        engineerSchool = new EngineerSchool();
    }

    @Test
    @DisplayName("Бот с достаточным бюджетом нанимает пилота и инженера")
    void botHiresPersonnel() {
        BotCompany bot = new BotCompany(5_000_000);

        bot.prepareForRace(componentMarket, pilotSchool, engineerSchool);

        assertFalse(bot.getPilots().isEmpty(),
                "Бот должен нанять хотя бы одного пилота");
        assertFalse(bot.getEngineers().isEmpty(),
                "Бот должен нанять хотя бы одного инженера");
    }

    @Test
    @DisplayName("Бот собирает болид из купленных компонентов")
    void botAssemblesCar() {
        // Достаточный бюджет для покупки всех компонентов
        BotCompany bot = new BotCompany(5_000_000);

        bot.prepareForRace(componentMarket, pilotSchool, engineerSchool);

        // Бот может не собрать из-за несовместимости — повторяем несколько раз
        // с разными ботами и рынками
        boolean anyBotReady = false;
        for (int i = 0; i < 10; i++) {
            BotCompany tryBot = new BotCompany(5_000_000);
            ComponentMarket freshMarket = new ComponentMarket();
            tryBot.prepareForRace(freshMarket, pilotSchool, engineerSchool);
            if (tryBot.canRace()) {
                anyBotReady = true;
                break;
            }
        }

        assertTrue(anyBotReady,
                "За 10 попыток хотя бы один бот должен собрать рабочий болид");
    }

    @Test
    @DisplayName("Бот не покупает при нехватке бюджета")
    void poorBotCannotPrepare() {
        BotCompany poorBot = new BotCompany(10); // бюджет = 10$

        poorBot.prepareForRace(componentMarket, pilotSchool, engineerSchool);

        // С бюджетом 10$ бот не может ничего купить
        assertTrue(poorBot.getCars().isEmpty(),
                "Бедный бот не должен иметь болидов");
    }

    @Test
    @DisplayName("Бот покупает компоненты с общего рынка (рынок уменьшается)")
    void botBuysFromSharedMarket() {
        int marketSizeBefore = componentMarket.size();

        BotCompany bot = new BotCompany(5_000_000);
        bot.prepareForRace(componentMarket, pilotSchool, engineerSchool);

        if (bot.canRace()) {
            assertTrue(componentMarket.size() < marketSizeBefore,
                    "После покупок бота рынок должен уменьшиться");
        }
    }

    @Test
    @DisplayName("generateBots создаёт заданное количество ботов")
    void generateBotsCreatesCorrectCount() {
        List<BotCompany> bots = BotCompany.generateBots(5);

        assertEquals(5, bots.size(),
                "Должно быть создано ровно 5 ботов");
        bots.forEach(bot -> {
            assertNotNull(bot.getName(), "Каждый бот должен иметь имя");
            assertTrue(bot.getBudget() > 0, "Каждый бот должен иметь бюджет > 0");
        });
    }

    @Test
    @DisplayName("Бот разбирает сломанный болид и пытается собрать новый")
    void botHandlesBrokenCar() {
        BotCompany bot = new BotCompany(5_000_000);
        ComponentMarket freshMarket = new ComponentMarket();

        // Первая подготовка — бот собирает болид
        bot.prepareForRace(freshMarket, pilotSchool, engineerSchool);

        if (bot.canRace()) {
            // Ломаем двигатель
            bot.getCars().getFirst().getEngine().destroy();

            // Повторная подготовка — бот должен разобрать и попытаться собрать
            freshMarket.refresh(); // добавляем товаров
            bot.prepareForRace(freshMarket, pilotSchool, engineerSchool);

            // Сломанный болид должен быть разобран
            for (var car : bot.getCars()) {
                assertFalse(car.hasDestroyedComponents(),
                        "Бот не должен оставлять болиды с разрушенными компонентами");
            }
        }
    }

    @Test
    @DisplayName("Бот не нанимает второго пилота, если уже есть один")
    void botDoesNotHireDuplicatePilot() {
        BotCompany bot = new BotCompany(5_000_000);

        bot.prepareForRace(componentMarket, pilotSchool, engineerSchool);
        int pilotsAfterFirst = bot.getPilots().size();

        bot.prepareForRace(componentMarket, pilotSchool, engineerSchool);
        int pilotsAfterSecond = bot.getPilots().size();

        assertEquals(pilotsAfterFirst, pilotsAfterSecond,
                "Повторная подготовка не должна нанимать лишних пилотов");
    }
}