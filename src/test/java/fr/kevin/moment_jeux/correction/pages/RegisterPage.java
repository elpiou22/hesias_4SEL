package fr.kevin.moment_jeux.correction.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import java.util.List;

public class RegisterPage extends BasePage {

    private final By nickname = By.name("nickname");
    private final By email = By.name("email");
    private final By birthedAt = By.name("birthedAt");
    private final By password = By.name("password");
    private final By submit = By.cssSelector("button[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir la page d'inscription")
    public RegisterPage open() {
        goTo(REGISTER_URL);
        return this;
    }

    @Step("Créer un compte pour {login}")
    public LoginPage registerAs(String login, @Param(mode = Parameter.Mode.MASKED) String pwd, String birthedAt, String email) {
        type(nickname, login);
        type(password, pwd);
        type(this.birthedAt, birthedAt);
        type(this.email, email);
        click(submit);
        return new LoginPage(driver);
    }

    // Remplit les quatre champs
    @Step("Remplir le formulaire d'inscription pour {nickname}")
    public RegisterPage fillForm(String nickname, String email, String birthDate, @Param(mode = Parameter.Mode.MASKED) String password){
        type(this.nickname, nickname);
        type(this.email, email);
        type(this.birthedAt, birthDate);
        type(this.password, password);
        return this;
    }

    // Envoie un formulaire valide
    @Step("Envoyer le formulaire d'inscription")
    public LoginPage submit(){
        click(submit);
        return new LoginPage(driver);
    }

    // Envoie un formulaire invalide
    @Step("Envoyer le formulaire d'inscription invalide")
    public RegisterPage submitExpectingErrors(){
        clickAndWaitReload(submit);
        return this;
    }

    public List<String> getErrorMessages() {
        return getTexts(By.cssSelector(".invalid-feedback"));
    }

    public String getNicknameError() {
        return getText(By.id("nickname.errors"));
    }

}
