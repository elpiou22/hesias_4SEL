package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.LoginPage;
import fr.kevin.moment_jeux.correction.pages.NewGamePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Formulaire de jeu")
class NewGameTest extends BaseTest {
    private NewGamePage game;

    @BeforeEach void connect() {
        new LoginPage(driver).open().loginAs("admin", "123").getLoggedUserName();
        game = new NewGamePage(driver).open();
    }

    @Test void testSelectGameFields() {
        game.selectGenre("RPG").selectClassification("PEGI 16").selectPublisher("Nintendo");
        assertEquals("RPG", game.getSelectedGenre());
        assertEquals("PEGI 16", game.getSelectedClassification());
        assertEquals("Nintendo", game.getSelectedPublisher());
    }

    @Test void testSelectPlatforms() {
        game.selectPlatforms("PC", "PS5", "Switch");
        assertEquals(3, game.getSelectedPlatforms().size());
        game.deselectPlatform("PS5");
        assertEquals(2, game.getSelectedPlatforms().size());
        assertTrue(game.getPlatformsSummary().contains("PC"));
        assertTrue(game.getPlatformsSummary().contains("Switch"));
        assertFalse(game.getPlatformsSummary().contains("PS5"));
    }

    @Test void testCreateGameWithoutPlatform() {
        game.setName("Jeu sans plateforme").setReleaseDate("10102020")
                .setDescription("Une description pour le test de validation.")
                .submitExpectingErrors();
        assertTrue(game.getErrorMessages().contains("Choisissez au moins une plateforme"));
    }
}
