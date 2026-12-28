package WebUI;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AdminUI extends CommonWebUI {

    By jqueryDialogYesButton = By.xpath("//button[contains(@class,'jquery-msgbox-button-submit')]");
    String pageTabsLocator = "//div[@class='model-detail-content']//a[contains(.,'%s')]";
    String actionsListItemLocator = "//ul[@class='model-detail-actions']/li/a[contains(.,'%s')]";

    // Checkbox component:
    By checkboxInputMaskLocator = By.xpath(".//span[contains(@class,'input-mask')]");
    By checkboxInputLocator = By.xpath(".//input[@type='checkbox']");
    By successToastMessage = By.cssSelector( "div.toast.toast-success");

    By popupModal = By.cssSelector("div.modal-content");

    By popupTitle = By.cssSelector("h3.modal-title");

    By popupCancelButton = By.cssSelector("button.modal-cancel");

    String createButtonLocator = "//a[normalize-space()='%s']";
    String filterDropdownLocator = "//div[@class='form-group']/label[text()='%s']/..//div[@class='controls']";
    String filterOptionLocator = "//li[contains(@class,'result') and normalize-space(text())='%s']";
    By tableLocator = By.xpath("(//table)[1]");


    public void navigateToTab(String tabName){
        By tabLocator = By.xpath(String.format(pageTabsLocator, tabName));
        clickElement(tabLocator);
    }
    public void executeAction(String actionName){
        By actionLocator = By.xpath(String.format(actionsListItemLocator, actionName));
        clickElement(actionLocator);
    }
    public void waitForCloseSurveyAction(){
        By actionLocator = By.xpath(String.format(actionsListItemLocator, "Closing survey, please wait..."));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(actionLocator));
        }catch(Exception e){
            // action was performed fast I guess
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(actionLocator));
    }
    public void confirmJqueryDialog(){
        jsClickElement(jqueryDialogYesButton);
    }

    public void toggleCustomCheckbox(WebElement checkboxParentElement, boolean checked){
        wait.until(ExpectedConditions.visibilityOf(checkboxParentElement));
        WebElement checkboxInputMask = checkboxParentElement.findElement(checkboxInputMaskLocator);
        WebElement checkboxInput = checkboxParentElement.findElement(checkboxInputLocator);
        if(checkboxInput.isSelected() && !checked){
            clickElement(checkboxInputMask);
            wait.until(driver -> !checkboxInput.isSelected());
        }
        if(!checkboxInput.isSelected() && checked){
            clickElement(checkboxInputMask);
            wait.until(driver -> checkboxInput.isSelected());
        }
    }
    public void toggleCustomCheckbox(By checkboxParentLocator, boolean checked){
        toggleCustomCheckbox(findElement(checkboxParentLocator), checked);
    }
    public void waitForSuccessToastMessage(){
        waitForElementToBeVisible(successToastMessage);
    }

    public String  getSuccessToastMessage(){
        return getWebElementText(successToastMessage);
    }


    public boolean loopForElementTillDisplayed(By element){
        wait.until((driver)-> {
            if(!isElementDisplayed(element)){
                refreshBrowser();
            }
            return isElementDisplayed(element);
        });
        waitForElementToBeVisible(element);
        return isElementDisplayed(element);
    }

    public String getPopupTitle() {
        return getWebElementText(popupTitle);
    }

    public void waitForPopupToBeVisible() {
        waitForElementToBeVisible(popupModal);
    }

    public void waitForPopupToBeInvisible() {
        waitForElementToBeInVisible(popupModal);
    }

    public void clickPopupCancelButton() {
        clickElement(popupCancelButton);
    }

    public void clickCreateButton(String buttonName) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        clickElement(By.xpath(String.format(createButtonLocator, buttonName)));
    }

    private void clickOnFilterDropdown(String dropdownName) {
        clickElement(By.xpath(String.format(filterDropdownLocator, dropdownName)));
    }

    private void selectOptionFromDropdown(String option) {
        clickElement(By.xpath(String.format(filterOptionLocator, option)));
    }

    public void filerResultsFromDropdown(String dropdownName, String option) {
        clickOnFilterDropdown(dropdownName);
        selectOptionFromDropdown(option);
        clickOnFilterDropdown(dropdownName);
    }

    public void navigateToAdminPage(String pageName) {
        // Fixed part of the URL
        String fixedPart = "admin.apollointelligence.net/#";
        String originalUrl = returnCurrentURL();

        int fixedPartIndex = originalUrl.indexOf(fixedPart);

        String trimmedUrl = (fixedPartIndex != -1) ? originalUrl.substring(0, fixedPartIndex + fixedPart.length()) : originalUrl;

        String targetUrl = trimmedUrl + pageName.toLowerCase();
        driver.navigate().to(targetUrl);
        waitForLoading();
    }


}
