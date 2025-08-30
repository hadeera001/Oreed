package Tests;

import Pages.CategoriesPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class CategoriesTest extends TestBases {

    @Test
    public void testAddUpdateDeleteCategory() throws InterruptedException {
        driver.navigate().to("https://automation.dev.sa.vmao.org/admin/category/index");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        CategoriesPage page = new CategoriesPage(driver);

        // Add
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(.,'Add Category')]")));
        addBtn.click();
        Thread.sleep(1000);

        String baseName = "Automation Category " + System.currentTimeMillis();
        page.fillAndSavePopup(baseName);

        boolean addSuccess = false;
        try {
            addSuccess = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".alert-success, .toast-success"))) != null;
        } catch (Exception ignored) {}
        Assert.assertTrue(addSuccess, "Add: success message should be visible.");

        // Search
        page.searchByName(baseName);
        Thread.sleep(1500);

        // Update
        page.openActionsMenu(baseName);
        page.selectUpdateFromMenu(baseName);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("vmacategory-name_en")));
        WebElement editName = wait.until(ExpectedConditions.elementToBeClickable(By.id("vmacategory-name_en")));
        String updatedName = baseName + " Updated";
        editName.clear();
        editName.sendKeys(updatedName);
        WebElement saveEdit = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id='form']/div[2]/button[1]")));
        saveEdit.click();

        boolean updateSuccess = false;
        try {
            updateSuccess = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".alert-success, .toast-success"))) != null;
        } catch (Exception ignored) {}
        Assert.assertTrue(updateSuccess, "Update: success message should be visible.");

        // Delete
        page.searchByName(updatedName);
        Thread.sleep(1500);
        boolean deleted = page.deleteCategory(updatedName);
        Assert.assertTrue(deleted, "Delete: category should be deleted.");
    }
}
