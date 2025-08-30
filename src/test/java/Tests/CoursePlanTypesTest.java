package Tests;

import Pages.CoursePlanTypesPage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CoursePlanTypesTest extends TestBases {

    @Test
    public void testAddUpdateDeletePlanType() throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        CoursePlanTypesPage page = new CoursePlanTypesPage(driver);

        page.go();

        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/div[2]/div[3]/div[2]/div/div[2]/div/div/div[1]/div[2]/div/button")));
        addBtn.click();
        Thread.sleep(800);

        String baseTitle = "Course Plan " + System.currentTimeMillis();
        page.waitForPopup();
        page.fillForm(baseTitle, "desc ...", "1"); 
        page.saveForm();

        boolean added = false;
        try {
            added = wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert-success")),
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "success")
            )) != null;
        } catch (TimeoutException ignored) {}
        Assert.assertTrue(added, "Add should succeed");

        page.searchByName(baseTitle);
        Thread.sleep(800);

        page.openActionsMenu(baseTitle);
        page.selectUpdateFromMenu(baseTitle);

        String updatedTitle = baseTitle + " Updated";
        page.updateTo(updatedTitle, "updated desc", "1");

        page.searchByName(updatedTitle);
        Thread.sleep(800);

        boolean deleted = page.deletePlanType(updatedTitle);
        Assert.assertTrue(deleted, "Delete should succeed");
    }
}
