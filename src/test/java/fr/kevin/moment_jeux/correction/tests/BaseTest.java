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
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Map;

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
        ChromeOptions options = new ChromeOptions();
        // Disable the check passsword security from the web browser
        options.setExperimentalOption("prefs", Map.of(
            "profile.password_manager_leak_detection", false
        ));
        options.addArguments("--window-size=1920,1080", "--lang=fr-FR");
        if ("true".equalsIgnoreCase(System.getenv("HEADLESS"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        String gridUrl = System.getenv("GRID_URL");
        if (gridUrl == null || gridUrl.isBlank()) {
            driver = new ChromeDriver(options);
        } else {
            RemoteWebDriver remoteDriver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            remoteDriver.setFileDetector(new LocalFileDetector());
            driver = remoteDriver;
        }
//        System.out.println(!"true".equalsIgnoreCase(System.getenv("HEADLESS")));
//        if (!"true".equalsIgnoreCase(System.getenv("HEADLESS"))) {
//            driver.manage().window().maximize();
//        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

}
