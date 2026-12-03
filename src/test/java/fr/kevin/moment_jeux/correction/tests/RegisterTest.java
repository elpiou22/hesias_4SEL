package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.LoginPage;
import fr.kevin.moment_jeux.correction.pages.RegisterPage;
import fr.kevin.moment_jeux.repository.UserRepository;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Inscription")
public class RegisterTest extends BaseTest {

    private static final String PASSWORD = "gamer123";
    private String createdNickname;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    @Override
    public void tearDown() {
        try {
            if (createdNickname != null) {
                userRepository.findByNickname(createdNickname).ifPresent(userRepository::delete);
            }
        } finally {
            super.tearDown();
        }
    }

    @Test // 3.7
    @Story("Créer un compte joueur")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Vérifie la création d'un compte joueur et la connexion avec ce compte.")
    public void testRegisterNewGamer() {
        createdNickname = "gamer_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        LoginPage lp = new RegisterPage(driver)
                .open()
                .fillForm(
                    createdNickname,
                    createdNickname + "@example.com",
                    "10102000",
                    PASSWORD
                )
                .submit();

        assertTrue(lp.getFlashMessage().contains("Votre compte a été créé avec succès !"));

        String loggedUser = lp.loginAs(createdNickname, PASSWORD)
                .getLoggedUserName();

        assertTrue(loggedUser.contains(createdNickname));
    }

    @Test
    @Story("Un utilisateur s'inscrit")
    @Description("Le formulaire vide affiche les messages d'erreur obligatoires.")
    void testRegisterWithEmptyForm() {
        List<String> errors = new RegisterPage(driver).open()
                .submitExpectingErrors().getErrorMessages();
        assertEquals(4, errors.size());
        assertTrue(errors.contains("Le pseudo est obligatoire"));
    }

    @Test
    @Story("Un utilisateur s'inscrit")
    @Description("Un pseudo invalide provoque un message d'erreur.")
    void testRegisterWithInvalidNickname() {
        String error = new RegisterPage(driver).open()
                .fillForm("é", "invalid@test.fr", "10102000", "123")
                .submitExpectingErrors().getNicknameError();
        assertTrue(error.startsWith("Le pseudo doit contenir entre 3 et 30 caractères"));
    }

    @Test
    @Story("Inscription avec un pseudo existant")
    void testRegisterWithExistingNickname() {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        LoginPage login = new RegisterPage(driver).open()
                .fillForm("admin", email, "10102000", PASSWORD).submit();
        assertTrue(login.getFlashMessage().contains("Votre compte a été créé avec succès !"));
        assertTrue(login.loginExpectingError("admin", PASSWORD).getErrorMessage().contains("Identifiants sont incorrects"));
        assertEquals("admin", login.loginAs("admin", "123").getLoggedUserName());
    }
}
