package fr.kevin.moment_jeux.correction.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;

public class LoginPage extends BasePage {

    private final By username = By.name("username");
    private final By password = By.name("password");
    private final By buttonSubmit = By.cssSelector("button[type='submit']");
    private final By registerLink = By.cssSelector("a[href='/inscription']");
    private final By invalidFeedback = By.cssSelector("p.invalid-feedback");
    private final By accountCreatedSuccess = By.cssSelector("div.alert");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // 	Ouvre /login
    @Step("Ouvrir la page de connexion")
    public LoginPage open() {
        goTo(LOGIN_URL);
        return this;
    }

    // Se connecte en cliquant sur le bouton
    @Step("Se connecter avec le pseudo ou l'email {login}")
    public HomePage loginAs(String login, @Param(mode = Parameter.Mode.MASKED) String pwd) {
        type(username, login);
        type(password, pwd);
        click(buttonSubmit);
        return new HomePage(driver);
    }

    // Se connecte en validant avec la touche Entrée
    @Step("Se connecter avec {login} en appuyant sur Entrée")
    public HomePage loginWithEnter(String login, @Param(mode = Parameter.Mode.MASKED) String pwd){
        type(username, login);
        type(password, pwd);
        keyEnter(buttonSubmit);
        return new HomePage(driver);
    }

    // Tente de se connecter avec de mauvais identifiants
    @Step("Tenter une connexion avec {login} et attendre une erreur")
    public LoginPage loginExpectingError(String login, @Param(mode = Parameter.Mode.MASKED) String pwd){
        type(username, login);
        type(password, pwd);
        keyEnter(buttonSubmit);
        return new LoginPage(driver);
    }

    // Renvoie le message d'erreur
    public String getErrorMessage(){
        return getText(invalidFeedback);
    }

    // Renvoie le placeholder du champ pseudo
    public String getUsernamePlaceholder(){
        return waitVisible(username).getDomAttribute("placeholder");
    }

    // Renvoie le type du champ mot de passe
    public String getPasswordFieldType(){
        return waitVisible(password).getDomAttribute("type");
    }

    // Renvoie le titre h1 de la page
    public String getHeading(){
        return getText(By.cssSelector("h1"));
    }

    // Indique si le lien "S'inscrire" est présent
    public boolean hasRegisterLink(){
        return !driver.findElements(registerLink).isEmpty();
    }

    // Clique sur le lien "S'inscrire"
    @Step("Ouvrir la page d'inscription depuis la connexion")
    public RegisterPage goToRegister() {
        click(registerLink);
        return new RegisterPage(driver);
    }

    // Indique si on est bien sur la page de connexion
    public boolean isDisplayed(){
        return isExpectedUrl(LOGIN_URL);
    }


    public String getInvalidFeedbackText() {
        return getText(invalidFeedback);
    }

    public String getSuccessCreatedAccountAlert() {
        return getText(accountCreatedSuccess);
    }

    //
}
