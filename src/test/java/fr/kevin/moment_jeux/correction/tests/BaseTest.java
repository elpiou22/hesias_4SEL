package fr.kevin.moment_jeux.correction.tests;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

// Spring met en cache et partage le contexte entre les tests de même configuration :
// l'application n'a donc pas besoin de redémarrer pour chaque test.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    // Par défaut, JUnit crée une instance de la classe pour chaque méthode de test :
    // chaque test possède ainsi son propre driver et son propre navigateur.
    protected WebDriver driver;


    @RegisterExtension
    AfterTestExecutionCallback screenshotOnFailure = context -> {
        if (context.getExecutionException().isPresent() && driver instanceof TakesScreenshot) {
            try {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Capture d'écran", "image/png", new ByteArrayInputStream(screenshot), ".png");
            } catch (WebDriverException e) {
                System.err.println("Impossible de capturer l'écran : " + e.getMessage());
            }
        }
    };

    @BeforeEach
    public void setUp() throws Exception {
        String browser = System.getenv().getOrDefault("BROWSER", "chrome").trim().toLowerCase(Locale.ROOT);
        boolean headless = "true".equalsIgnoreCase(System.getenv("HEADLESS"));
        MutableCapabilities options;
        if (browser.equals("chrome")) {
            ChromeOptions chrome = new ChromeOptions();
            chrome.setExperimentalOption("prefs", Map.of("profile.password_manager_leak_detection", false));
            chrome.addArguments("--window-size=1920,1080", "--lang=fr-FR");
            if (headless) {
                chrome.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
            }
            options = chrome;
        } else if (browser.equals("firefox")) {
            FirefoxOptions firefox = new FirefoxOptions();
            firefox.addPreference("intl.accept_languages", "fr-FR,fr");
            firefox.addPreference("intl.regional_prefs.use_os_locales", false);
            firefox.addArguments("-width", "1920", "-height", "1080");
            if (headless) {
                firefox.addArguments("-headless");
            }
            options = firefox;
        } else {
            throw new IllegalArgumentException("BROWSER doit être chrome ou firefox : " + browser);
        }
        String gridUrl = System.getenv("GRID_URL");
        if (gridUrl == null || gridUrl.isBlank()) {
            driver = browser.equals("chrome")
                    ? new ChromeDriver((ChromeOptions) options)
                    : new FirefoxDriver((FirefoxOptions) options);
        } else {
            RemoteWebDriver remoteDriver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            remoteDriver.setFileDetector(new LocalFileDetector());
            driver = remoteDriver;
        }
        writeAllureEnvironment((RemoteWebDriver) driver, gridUrl);
    }

    private static synchronized void writeAllureEnvironment(RemoteWebDriver browser, String gridUrl) throws Exception {
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Files.createDirectories(results);
        Properties environment = new Properties();
        environment.setProperty("Navigateur", browser.getCapabilities().getBrowserName());
        environment.setProperty("Version", browser.getCapabilities().getBrowserVersion());
        environment.setProperty("Grid", gridUrl == null || gridUrl.isBlank() ? "Local" : gridUrl);
        try (OutputStream output = Files.newOutputStream(results.resolve("environment.properties"))) {
            environment.store(output, "Environnement des tests");
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

}
