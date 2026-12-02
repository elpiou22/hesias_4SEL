package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.GameListPage;
import fr.kevin.moment_jeux.correction.pages.LoginPage;
import fr.kevin.moment_jeux.correction.pages.RegisterPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

@Feature("Connexion")
public class LoginTest extends BaseTest {

    @Test // 1.2
    @Story("Vérifie que la page de login est affichée.")
    @Severity(SeverityLevel.BLOCKER)
    //@Description("Vérifie que la page de login est affichée.")
    public void testLoginPageIsDisplayed() {
        String title = new LoginPage(driver)
                .open()
                .getPageTitle();

        assertEquals("Se connecter", title);
    }

    @Test // 1.3
    @Story("Vérifie que la page de jeux redirige vers la page de login.")
    @Severity(SeverityLevel.BLOCKER)
    //@Description("Vérifie que la page de jeux redirige vers la page de login.")
    public void testGamesPageRedirectsToLogin() {
        new GameListPage(driver).open();

        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test // 1.4
    @Story("Vérifie que depuis /inscription, le retour en arrière amène sur /login puis que le retour en avant amène sur /inscrition.")
    @Severity(SeverityLevel.BLOCKER)
    //@Description("Vérifie que depuis /inscription, le retour en arrière amène sur /login puis que le retour en avant amène sur /inscrition.")
    public void testNavigateBackToLogin() {
        new LoginPage(driver).open();
        RegisterPage rp = new RegisterPage(driver).open();

        rp.back();
        assertTrue(rp.isExpectedUrl("login"));

        rp.forward();
        assertTrue(rp.isExpectedUrl("inscription"));
    }

    @Test // 2.1
    public void testLoginFormElements() {
//        LoginPage lp = new LoginPage(driver)
//                .open();
//
//        WebElement username = waitUntil(By.name("username"));
//        assertTrue(username.isDisplayed());
//        assertEquals("Pseudo ou email", username.getDomAttribute("placeholder"));
//
//        WebElement password = waitUntil(By.name("password"));
//        assertEquals("password", password.getDomAttribute("type"));
//
//        WebElement title = waitUntil(By.tagName("h1"));
//        assertEquals("Se connecter", title.getText());
//
//        assertTrue(waitUntil(By.partialLinkText("S'inscrire")).isDisplayed());
    }

    @Test // 3.2
    @Severity(SeverityLevel.BLOCKER)
    @Story("Vérifie que jacklynhyde peut se connecter avec son pseudo.")
    public void testLoginAsGamer() {
        String loggedUser = new LoginPage(driver)
                .open()
                .loginAs("jacklynhyde", "123")
                .getLoggedUserName();

        assertTrue(loggedUser.contains("jacklynhyde"));
    }

    @Test // 3.3
    @Severity(SeverityLevel.BLOCKER)
    @Story("Vérifie que la connexion fonctionne avec de bons identifiants.")
    public void testLoginWithEmail() {
        String loggedUser = new LoginPage(driver)
                .open()
                .loginAs("admin", "123")
                .getLoggedUserName();

        assertTrue(loggedUser.contains("admin"));
    }

    @Test // 3.4
    @Severity(SeverityLevel.BLOCKER)
    @Story("Vérifie que la connexion est refusée avec de mauvais identifiants.")
    public void testLoginWithWrongPassword() {
        LoginPage lp = new LoginPage(driver)
                .open();
        lp.loginExpectingError("admin", "12345");

        assertTrue(lp.isExpectedUrl("error"));
        assertTrue(lp.getErrorMessage().contains("Identifiants sont incorrects !"));
    }

    @Test // 3.6
    @Severity(SeverityLevel.BLOCKER)
    @Story("Vérifie que la déconnexion fonctionne une fois connectée.")
    public void testLogout() {
        LoginPage lp = new LoginPage(driver)
                .open()
                .loginAs("admin", "123")
                .logout();

        assertTrue(lp.isDisplayed());
    }

}
