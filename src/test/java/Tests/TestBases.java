package Tests;

import Pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class TestBases {
    protected static WebDriver driver;

    @BeforeSuite
    public void globalSetup() {
        if (driver == null) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            driver = new ChromeDriver(options);

            driver.get("https://automation.dev.sa.vmao.org/admin/site/login");
            new LoginPage(driver).login("automation@oreed.org", "Asdf0987#");

            new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.not(ExpectedConditions.urlContains("/site/login")),
                            ExpectedConditions.presenceOfElementLocated(By.cssSelector(".navbar, .sidebar, a[href*='logout']"))
                    ));
        }
    }

    @AfterSuite(alwaysRun = true)
    public void globalTeardown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
