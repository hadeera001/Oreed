package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class ActivityTypesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By popupContainer        = By.xpath("/html/body/div[2]/div[2]/div/div");
    private final By nameEnField           = By.id("activitytype-name_en");
    private final By saveButton            = By.xpath("//*[@id='form']/div[2]/button[1]");
    private final By tableSearchInput      = By.id("tablePublicSearchInput");

    private final By confirmModalAny       = By.cssSelector("#singleDeleteModal.show, .modal.show, .modal.in");
    private final By confirmDeleteBtn      = By.id("confirm-delete-btn");

    private By actionsMenu(String name)  { return By.id(name); }
    private By updateAction(String name) { return By.id("update_" + name); }
    private By deleteAction(String name) { return By.id("delete_" + name); }
    private By rowCell(String name)      { return By.xpath("//table//td[normalize-space()='" + name + "']"); }

    public ActivityTypesPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void waitForPopup() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupContainer));
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameEnField));
    }

    public void setNameEn(String name) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(nameEnField));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", field);
        field.click();
        try { field.clear(); } catch (Exception ignored) {}
        field.sendKeys(name);
    }

    public void clickSaveInPopup() {
        WebElement save = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        try { save.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", save); }
    }

    public void fillAndSavePopup(String nameEn) {
        waitForPopup();
        setNameEn(nameEn);
        clickSaveInPopup();
    }

    public void searchByName(String name) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(tableSearchInput));
        search.click();
        try { search.clear(); } catch (Exception ignored) {}
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            Keys meta = os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
            search.sendKeys(meta, "a", Keys.BACK_SPACE);
        } catch (Exception ignored) {}
        search.sendKeys(name);
        search.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.presenceOfElementLocated(rowCell(name)));
    }

    public void openActionsMenu(String name) {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(actionsMenu(name)));
        try { menu.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", menu); }
    }

    public void selectUpdateFromMenu(String name) {
        WebElement update = wait.until(ExpectedConditions.elementToBeClickable(updateAction(name)));
        try { update.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", update); }
    }

    public void selectDeleteFromMenu(String name) {
        try {
            WebElement del = wait.until(ExpectedConditions.elementToBeClickable(deleteAction(name)));
            try { del.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", del); }
            return;
        } catch (Exception ignored) {}
        WebElement row = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tr[.//td[normalize-space()='" + name + "']]")));
        WebElement delInRow;
        try {
            delInRow = row.findElement(By.xpath(".//*[self::a or self::button][normalize-space()='Delete' or contains(.,'Delete') or contains(.,'حذف')]"));
        } catch (NoSuchElementException e) {
            delInRow = row.findElement(By.xpath(".//*[self::a or self::button][contains(@class,'delete') or contains(@class,'danger')]"));
        }
        try { delInRow.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", delInRow); }
    }

    public void confirmDelete() {
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(25));
        longWait.until(ExpectedConditions.visibilityOfElementLocated(confirmModalAny));
        WebElement confirmBtn = longWait.until(ExpectedConditions.elementToBeClickable(confirmDeleteBtn));
        try { confirmBtn.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirmBtn); }
    }

    public boolean waitDeletionDone(String name) {
        By successAlert = By.cssSelector(".alert-success, .toast-success");
        By rowWithName  = rowCell(name);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(
                    ExpectedConditions.or(
                            ExpectedConditions.presenceOfElementLocated(successAlert),
                            ExpectedConditions.invisibilityOfElementLocated(rowWithName)
                    )
            );
        } catch (TimeoutException ignored) {}
        return driver.findElements(rowWithName).isEmpty();
    }

    public boolean deleteActivityType(String name) {
        openActionsMenu(name);
        selectDeleteFromMenu(name);
        confirmDelete();
        return waitDeletionDone(name);
    }
}
