package fr.kevin.moment_jeux.correction.pages;

import fr.kevin.moment_jeux.correction.utils.TestConfig;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public abstract class BasePage {

    protected static final String BASE_URL = baseUrl();
    protected static final String LOGIN_URL = BASE_URL + "/login";
    protected static final String GAME_URL = BASE_URL + "/jeu";
    protected static final String REGISTER_URL = BASE_URL + "/inscription";
    protected static final String GAME_PATH = "/jeu";
    protected static final String NEW_GAME_PATH = GAME_PATH + "/nouveau";
    private final By flashMessage = By.cssSelector(".alert");

    private static String baseUrl() {
        String configured = System.getenv("BASE_URL");
        return configured == null || configured.isBlank()
                ? "http://localhost:" + TestConfig.get("server.port")
                : configured.replaceFirst("/+$", "");
    }

    protected WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void goTo(String path) {
        driver.get(path.startsWith("http://") || path.startsWith("https://") ? path : BASE_URL + path);
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void keyEnter(By locator) {
        waitClickable(locator).sendKeys(Keys.ENTER);
    }

    protected void type(By locator, String text) {
        WebElement field = waitVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected void typeDate(By locator, String date) {
        LocalDate parsed = date.matches("\\d{8}")
                ? LocalDate.parse(date, DateTimeFormatter.ofPattern("ddMMuuuu"))
                : LocalDate.parse(date);
        WebElement field = waitVisible(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', {bubbles:true})); arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                field, parsed.toString());
    }

    public String getText(By locator) {
        return waitVisible(locator).getText();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public boolean isExpectedUrl(String url) {
        return wait.until(ExpectedConditions.urlContains(url));
    }

    @Step("Revenir à la page précédente")
    public void back() {
        driver.navigate().back();
    }

    @Step("Avancer dans l'historique du navigateur")
    public void forward() {
        driver.navigate().forward();
    }

    protected List<String> getTexts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected void waitInvisibility(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void waitTitleIs(String title) {
        wait.until(ExpectedConditions.titleIs(title));
    }

    protected void waitStalenessOf(WebElement element) {
        wait.until(ExpectedConditions.stalenessOf(element));
    }

    protected void clickAndWaitReload(By locator) {
        WebElement page = driver.findElement(By.tagName("html"));
        click(locator);
        waitStalenessOf(page);
    }

    protected void selectByText(By locator, String text) {
        new Select(waitVisible(locator)).selectByVisibleText(text);
    }

    protected void deselectByText(By locator, String text) {
        new Select(waitVisible(locator)).deselectByVisibleText(text);
    }

    protected String getSelectedText(By locator) {
        return new Select(waitVisible(locator)).getFirstSelectedOption().getText();
    }

    protected List<String> getSelectedTexts(By locator) {
        return new Select(waitVisible(locator)).getAllSelectedOptions().stream().map(WebElement::getText).toList();
    }

    protected void switchToNewTab() {
        String currentTab = driver.getWindowHandle();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(currentTab)) {
                driver.switchTo().window(handle);
                return;
            }
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    // Renvoie le texte du message affiché en haut de page
    public String getFlashMessage(){
        return waitVisible(flashMessage).getText();
    }

    // Attend que le message disparaisse
    public boolean isFlashMessageGone(){
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(flashMessage)
        );
    }

    // 	Attend la pop-up JavaScript et renvoie son texte
    public String getAlertText(){
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    // Clique sur "OK" dans la pop-up
    public void acceptAlert(){
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    // Clique sur "Annuler" dans la pop-up
    public void dismissAlert(){
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
    }

}
