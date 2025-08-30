package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class CategoriesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By popupContainer        = By.xpath("/html/body/div[2]/div[2]/div/div");
    private final By categoryNameEnField   = By.id("vmacategory-name_en");
    private final By saveCategoryButton    = By.xpath("//*[@id='form']/div[2]/button[1]");
    private final By tableSearchInput      = By.id("tablePublicSearchInput");
    private final By confirmModalAny       = By.cssSelector("#singleDeleteModal.show, .modal.show, .modal.in");
    private final By confirmDeleteBtn      = By.id("confirm-delete-btn");

    private By actionsMenu(String categoryName) { return By.id(categoryName); }
    private By updateAction(String categoryName) { return By.id("update_" + categoryName); }
    private By deleteAction(String categoryName) { return By.id("delete_" + categoryName); }
    private By rowCell(String categoryName) { return By.xpath("//table//td[normalize-space()='" + categoryName + "']"); }

    public CategoriesPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public void waitForPopup() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupContainer));
        wait.until(ExpectedConditions.visibilityOfElementLocated(categoryNameEnField));
    }

    public void setCategoryNameEn(String name) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(categoryNameEnField));
        field.clear();
        field.sendKeys(name);
    }

    public void clickSaveInPopup() {
        WebElement save = wait.until(ExpectedConditions.elementToBeClickable(saveCategoryButton));
        save.click();
    }

    public void fillAndSavePopup(String name) {
        waitForPopup();
        setCategoryNameEn(name);
        clickSaveInPopup();
    }

    public void searchByName(String name) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(tableSearchInput));
        search.clear();
        search.sendKeys(name, Keys.ENTER);
        wait.until(ExpectedConditions.presenceOfElementLocated(rowCell(name)));
    }

    public void openActionsMenu(String name) {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(actionsMenu(name)));
        menu.click();
    }

    public void selectUpdateFromMenu(String name) {
        WebElement update = wait.until(ExpectedConditions.elementToBeClickable(updateAction(name)));
        update.click();
    }

    public void selectDeleteFromMenu(String name) {
        try {
            WebElement del = wait.until(ExpectedConditions.elementToBeClickable(deleteAction(name)));
            del.click();
        } catch (Exception e) {
            WebElement del = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tr[.//td[normalize-space()='" + name + "']]//*[contains(.,'Delete')]")
            ));
            del.click();
        }
    }

    public void confirmDelete() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmModalAny));
        WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(confirmDeleteBtn));
        confirmBtn.click();
    }

    public boolean waitDeletionDone(String name) {
        By successAlert = By.cssSelector(".alert-success, .toast-success");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(successAlert),
                    ExpectedConditions.invisibilityOfElementLocated(rowCell(name))
            ));
        } catch (TimeoutException ignored) {}
        return driver.findElements(rowCell(name)).isEmpty();
    }

    public boolean deleteCategory(String name) {
        openActionsMenu(name);
        selectDeleteFromMenu(name);
        confirmDelete();
        return waitDeletionDone(name);
    }
}
