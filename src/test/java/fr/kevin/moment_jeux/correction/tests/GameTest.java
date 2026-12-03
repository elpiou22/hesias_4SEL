package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.*;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Fiche de jeu")
class GameTest extends BaseTest {
    @BeforeEach void connect() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123").getLoggedUserName();
    }

    @Test void testGameDetails() {
        GamePage game = new SearchBar(driver).search("witcher").openResult("The witcher III");
        assertEquals("CD Projekt Red", game.getPublisher());
        assertEquals("RPG", game.getGenre());
        assertEquals("18/01/2017", game.getReleaseDate());
        assertFalse(game.getPlatforms().isEmpty());
    }

    @Test void testGameReviewsPagination() {
//        GamePage game = new GamePage(driver).open("minecraft");
//        assertEquals(6, game.getReviewCount());
//        assertTrue(game.getPaginationText().contains("page 1 sur"));
//        game.nextReviewsPage();
//        assertTrue(game.getPaginationText().contains("page 2 sur"));
//        assertEquals("Minecraft", game.getName());
    }

    @Test void testGoToReviews() {
        GamePage game = new GamePage(driver).open("elden-ring");
        game.goToReviews();
        assertTrue(driver.getCurrentUrl().endsWith("#game-reviews"));
        assertEquals("Commentaires", game.getReviewsHeading());
    }

    @Test void testReadFullReview() {
//        GamePage game = new GamePage(driver).open("minecraft");
//        assertFalse(game.isFirstReviewFullTextDisplayed());
//        String excerpt = game.getFirstReviewExcerpt();
//        assertTrue(game.expandFirstReview().getFirstReviewFullText().length() > excerpt.length());
    }
}
