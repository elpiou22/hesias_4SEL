package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.*;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Pied de page")
class FooterTest extends BaseTest {
    private Footer footer;

    @BeforeEach void connect() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123").getLoggedUserName();
        footer = new Footer(driver).scrollTo();
    }

    @Test void testScrollToFooter() {
        assertTrue(footer.getMostReviewedGamesCount() > 0);
        assertTrue(footer.getBestReviewsCount() > 0);
        assertTrue(footer.getTopGenresCount() > 0);
    }

    @Test void testMostReviewedGameOpensInNewTab() {
        String original = driver.getWindowHandle();
        String name = footer.getMostReviewedGameName(0);
        GamePage game = footer.openMostReviewedGame(0);
        assertTrue(game.isExpectedUrl("/jeu/"));
        assertEquals(name, game.getPageTitle());
        driver.close();
        driver.switchTo().window(original);
        assertEquals(original, driver.getWindowHandle());
    }

    @Test void testTopGenreLink() {
        String genre = footer.getTopGenreName(0);
        GameListPage games = footer.openTopGenre(0);
        assertEquals(genre, games.getSelectedGenre());
        assertTrue(games.getGameGenres().stream().allMatch(genre::equals));
    }

    @Test void testBestReviewLink() {
        String name = footer.getBestReviewGameName(0);
        GamePage game = footer.openBestReview(0);
        assertTrue(driver.getCurrentUrl().endsWith("#game-reviews"));
        assertEquals(name, game.getName());
    }
}
