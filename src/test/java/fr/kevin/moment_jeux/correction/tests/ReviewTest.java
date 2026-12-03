package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.GamePage;
import fr.kevin.moment_jeux.correction.pages.LoginPage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Commentaires")
class ReviewTest extends BaseTest {
    @Test void testAddReviewWithInvalidRating() {
//        new LoginPage(driver).open().loginAs("jacklynhyde", "123").getLoggedUserName();
//        GamePage game = new GamePage(driver).open("portal-2").openReviewForm()
//                .addReview("Un commentaire pour tester la validation", "25");
//        assertTrue(game.isReviewFormDisplayed());
//        assertTrue(game.getReviewFormErrors().contains("La note doit être au maximum de 20"));
    }

    @Test void testModeratorCannotAddReview() {
        new LoginPage(driver).open().loginAs("admin", "123").getLoggedUserName();
        assertFalse(new GamePage(driver).open("portal-2").canAddReview());
    }
}
