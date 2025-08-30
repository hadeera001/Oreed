package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.id("loginform-username");
    private final By passwordField = By.id("loginform-password");
    private final By loginButton   = By.cssSelector("#login-form button[type='submit']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void login(String username, String password) {
        WebElement u = wait.until(ExpectedConditions.elementToBeClickable(usernameField));
        u.clear(); u.sendKeys(username);

        WebElement p = wait.until(ExpectedConditions.elementToBeClickable(passwordField));
        p.clear(); p.sendKeys(password);

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        btn.click();
    }
}
