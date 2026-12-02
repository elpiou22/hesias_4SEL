package fr.kevin.moment_jeux.correction.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import io.qameta.allure.Step;

public class AuthenticatedPage extends BasePage{
    private final By loggedUser = By.cssSelector("a.logged-user");
    private final By logoutButton = By.xpath("//button[@title='Se déconnecter']");

    protected AuthenticatedPage(WebDriver driver) {
        super(driver);
    }

    // Renvoie le pseudo affiché en haut à droite
    public String getLoggedUserName(){
        return getText(loggedUser);
    }

    // Clique sur le bouton de déconnexion
    @Step("Se déconnecter")
    public LoginPage logout(){
        click(logoutButton);
        return new LoginPage(driver);
    }

    // Clique sur le pseudo de l'utilisateur connecté
    @Step("Ouvrir le profil utilisateur")
    public void openProfile(){
        click(loggedUser);
    }
}
