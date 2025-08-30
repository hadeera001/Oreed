package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class CoursePlanTypesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public CoursePlanTypesPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private long stepDelayMs = 600;
    private void pause() { if (stepDelayMs>0) { try { Thread.sleep(stepDelayMs);} catch (InterruptedException ignored) {} } }

    private static final String BASE_URL = "https://automation.dev.sa.vmao.org/admin/course-plan-type";

    private final By addBtn           = By.xpath("/html/body/div[2]/div[3]/div[2]/div/div[2]/div/div/div[1]/div[2]/div/button");
    private final By popupContainer   = By.xpath("/html/body/div[2]/div[2]/div/div");
    private final By titleEn          = By.id("courseplantype-type_en");
    private final By descriptionEn    = By.id("courseplantype-description_en");
    private final By statusDdl        = By.id("courseplantype-status");
    private final By saveBtn          = By.xpath("//*[@id='form']/div[4]/button[1]");

    private final By tableSearchInput = By.id("tablePublicSearchInput");
    private final By successAlert     = By.cssSelector(".alert-success, .toast-success");

    private final By deleteModalAny   = By.cssSelector("#singleDeleteModal.show, .modal.show, .modal.in, .swal2-container.swal2-shown");
    private final By confirmDeleteBtn = By.id("confirm-delete-btn");

    private By rowByName(String n)    { return By.xpath("//table//tr[.//td[normalize-space()='" + n + "']]"); }
    private By cellByName(String n)   { return By.xpath("//table//td[normalize-space()='" + n + "']"); }
    private By actionsMenu(String n)  { return By.id(n); }
    private By updateAction(String n) { return By.id("update_" + n); }
    private By deleteAction(String n) { return By.id("delete_" + n); }

    public void go() {
        driver.navigate().to(BASE_URL);
        pause();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(tableSearchInput),
                ExpectedConditions.elementToBeClickable(addBtn)
        ));
        pause();
    }

    public void waitForPopup() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupContainer));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titleEn));
        pause();
    }

    public void fillForm(String title, String description, String statusValue) {
        WebElement t = wait.until(ExpectedConditions.elementToBeClickable(titleEn));
        t.clear(); t.sendKeys(title); pause();

        WebElement d = wait.until(ExpectedConditions.elementToBeClickable(descriptionEn));
        d.clear(); d.sendKeys(description); pause();

        WebElement ddl = wait.until(ExpectedConditions.elementToBeClickable(statusDdl));
        Select sel = new Select(ddl);
        try { sel.selectByValue(statusValue); } catch (Exception e) { sel.selectByVisibleText(statusValue); }
        pause();
    }

    public void saveForm() {
        WebElement save = wait.until(ExpectedConditions.elementToBeClickable(saveBtn));
        try { save.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", save); }
        pause();
    }

    public void updateTo(String title, String desc, String statusValue) {
        waitForPopup();
        WebElement t = wait.until(ExpectedConditions.elementToBeClickable(titleEn));
        t.clear(); t.sendKeys(title); pause();
        WebElement d = wait.until(ExpectedConditions.elementToBeClickable(descriptionEn));
        d.clear(); d.sendKeys(desc); pause();
        if (statusValue != null && !statusValue.isEmpty()) {
            WebElement ddl = wait.until(ExpectedConditions.elementToBeClickable(statusDdl));
            Select sel = new Select(ddl);
            try { sel.selectByValue(statusValue); } catch (Exception ignore) { sel.selectByVisibleText(statusValue); }
        }
        saveForm();
        waitUntilSuccessOrRow(title);
    }

    public void searchByName(String name) {
        WebElement s = wait.until(ExpectedConditions.visibilityOfElementLocated(tableSearchInput));
        s.click(); pause();
        try { s.clear(); } catch (Exception ignored) {}
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            Keys meta = os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
            s.sendKeys(meta, "a", Keys.BACK_SPACE);
        } catch (Exception ignored) {}
        s.sendKeys(name);
        s.sendKeys(Keys.ENTER);
        pause();
        wait.until(ExpectedConditions.presenceOfElementLocated(cellByName(name)));
        pause();
    }

    public void openActionsMenu(String name) {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(actionsMenu(name)));
        try { menu.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", menu); }
        pause();
    }

    public void selectUpdateFromMenu(String name) {
        WebElement upd = wait.until(ExpectedConditions.elementToBeClickable(updateAction(name)));
        try { upd.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", upd); }
        pause();
    }

    public void selectDeleteFromMenu(String name) {
        try {
            WebElement del = wait.until(ExpectedConditions.elementToBeClickable(deleteAction(name)));
            try { del.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", del); }
            pause();
            return;
        } catch (Exception ignored) {}

        WebElement row = wait.until(ExpectedConditions.presenceOfElementLocated(rowByName(name)));
        WebElement delInRow;
        try {
            delInRow = row.findElement(By.xpath(".//*[self::a or self::button][normalize-space()='Delete' or contains(.,'Delete') or contains(.,'حذف')]"));
        } catch (NoSuchElementException e) {
            delInRow = row.findElement(By.xpath(".//*[self::a or self::button][contains(@class,'delete') or contains(@class,'danger')]"));
        }
        try { delInRow.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", delInRow); }
        pause();
    }

    public void waitForDeletePopup() {
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(deleteModalAny));
        pause();
    }

    public void confirmDelete() {
        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(confirmDeleteBtn));
        try { confirm.click(); } catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm); }
        pause();
    }

    public boolean waitDeletionDone(String name) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(25)).until(
                    ExpectedConditions.or(
                            ExpectedConditions.presenceOfElementLocated(successAlert),
                            ExpectedConditions.invisibilityOfElementLocated(cellByName(name))
                    )
            );
            return driver.findElements(cellByName(name)).isEmpty();
        } catch (TimeoutException e) {
            return driver.findElements(cellByName(name)).isEmpty();
        }
    }

    public boolean deletePlanType(String name) {
        try {
            openActionsMenu(name);
            selectDeleteFromMenu(name);
            waitForDeletePopup();
            confirmDelete();
            return waitDeletionDone(name);
        } catch (Exception e) {
            System.out.println("deletePlanType failed for '" + name + "': " + e);
            return false;
        }
    }

    private void waitUntilSuccessOrRow(String name) {
        By row = cellByName(name);
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(
                ExpectedConditions.or(
                        ExpectedConditions.presenceOfElementLocated(successAlert),
                        ExpectedConditions.presenceOfElementLocated(row)
                )
        );
        pause();
    }
}
