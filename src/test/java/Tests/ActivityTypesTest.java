package Tests;

import Pages.ActivityTypesPage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class ActivityTypesTest extends TestBases {

    @Test
    public void testAddUpdateDeleteActivityType() throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        ActivityTypesPage page = new ActivityTypesPage(driver);

        driver.navigate().to("https://automation.dev.sa.vmao.org/admin/activity-type/index");

        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/div[2]/div[3]/div[2]/div/div[2]/div/div/div[1]/div[2]/div/button")));
        addBtn.click();
        Thread.sleep(1000);

        String baseName = "Automation Activity Type " + System.currentTimeMillis();
        page.fillAndSavePopup(baseName);

        boolean added = false;
        try {
            added = wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")),
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "success")
            )) != null;
        } catch (TimeoutException ignored) {}
        Assert.assertTrue(added, "Add should succeed");

        page.searchByName(baseName);
        Thread.sleep(1000);

        page.openActionsMenu(baseName);
        page.selectUpdateFromMenu(baseName);

        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("activitytype-name_en")));
        WebElement editName = wait.until(ExpectedConditions.elementToBeClickable(By.id("activitytype-name_en")));
        String updatedName = baseName + " Updated";
        editName.clear();
        editName.sendKeys(updatedName);
        Thread.sleep(500);

        WebElement saveEdit = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id='form']/div[2]/button[1]")));
        saveEdit.click();

        boolean updated = false;
        try {
            updated = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")),
                            ExpectedConditions.invisibilityOfElementLocated(By.id("activitytype-name_en"))
                    )) != null;
        } catch (TimeoutException ignored) {}
        Assert.assertTrue(updated, "Update should succeed");

        page.searchByName(updatedName);
        Thread.sleep(1000);

        boolean deleted = page.deleteActivityType(updatedName);
        Assert.assertTrue(deleted, "Delete should succeed");
    }
}
