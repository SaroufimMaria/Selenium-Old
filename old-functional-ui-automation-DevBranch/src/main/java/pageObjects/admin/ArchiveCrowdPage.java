package pageObjects.admin;

import managers.PageObjectManager;
import models.CrowdsIdAndNameModel;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utilities.WebDriverUtils;

import java.util.ArrayList;
import java.util.List;

public class ArchiveCrowdPage extends PageObjectManager {

    @FindBy(id = "archive-crowds-anchor")
    WebElement archiveCrowdButton;

    @FindBy(xpath = "//h3[normalize-space(text())='Bulk Archive Crowds']")
    WebElement archiveCrowdModal;

    @FindBy(xpath = "//textarea[@class='form-control ']")
    WebElement archiveCrowdTextArea;

    @FindBy(xpath = "//button[normalize-space(text())='Submit']")
    WebElement archiveCrowdSubmitButton;

    @FindBy(xpath = "//button[normalize-space(text())='Cancel']")
    WebElement archiveCrowdCancelButton;

    @FindBy(className = "error")
    List<WebElement> getArchiveCrowdErrorMessage;

    @FindBy(className = "form-control")
    List<WebElement> searchFields;

    @FindBy(xpath = "//button[normalize-space(text())='Yes']")
    WebElement confirmArchiveButton;

    @FindBy(xpath = "//span[normalize-space(text())='New Survey']")
    WebElement newSurveyButton;

    @FindBy(xpath = "//div[contains(@aria-hidden,'false')]//div[contains(@class,'modal-dialog')]")
    WebElement newSurveyModal;

    @FindBy(name = "namePublic")
    WebElement surveyTitleTextBox;
    private By submitSurveyCreationButton = By.xpath("//div[contains(@aria-hidden,'false')]//button[normalize-space()='Submit']");
    @FindBy(xpath = "//a[normalize-space(text())='Crowds']")
    WebElement crowdsTab;

    @FindBy(xpath = "//input[@data-type='inlineSearch']")
    List<WebElement> subscriberAppSearch;

    @FindBy(xpath = "//div[normalize-space(text())='No crowds found']")
    List<WebElement> subscriberCrowdsNotFound;

    @FindBy(xpath = "//td[normalize-space(text())='No results found']")
    List<WebElement> adminCrowdsNotFound;

    @FindBy(className = "error-msg")
    List<WebElement> adminOrSubscriberAppError;

//    @FindBy(xpath = "//i[@class='im-search']")
//    List<WebElement> searchButton;
//
//    @FindBy(xpath = "//div[@class='text']")
//    WebElement chooseAccountModal;

    public void clickArchiveCrowdButton(){
        clickElement(archiveCrowdButton);
        wait.until(ExpectedConditions.visibilityOf(archiveCrowdModal));
    }

    public void enterCrowdID(String text){
        writeText(archiveCrowdTextArea, text);
    }

    public void clickSubmitArchiveCrowdButton() throws Exception{
        clickElement(archiveCrowdSubmitButton);
    }

    public boolean archiveCrowdErrorMessageDisplayed(){
        return isElementDisplayedVersion2(getArchiveCrowdErrorMessage);
    }

    public void clickCancelArchiveCrowdButton(){
        clickElement(archiveCrowdCancelButton);
    }

    public void searchForCrowd(String text){
        wait.until(ExpectedConditions.visibilityOf(archiveCrowdButton));
        searchFields.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        writeText(searchFields.get(0), text);
        searchFields.get(0).sendKeys(Keys.ENTER);
    }

    public List<CrowdsIdAndNameModel> returnCrowdsWithIDFromSubscriptionName(String subscriptionName){
        List<CrowdsIdAndNameModel> nameAndIDList = new ArrayList<>();
        List<WebElement> nameAndIDElements = findElements(By.xpath("//tr/td[@data-th='Subscription']/a[normalize-space(text())='SightXTest02']/parent::td/parent::tr[contains(@class, 'table-row')]//td[@data-th='ID'] | //tr/td[@data-th='Subscription']/a[normalize-space(text())='"+subscriptionName+"']/parent::td/parent::tr[contains(@class, 'table-row')]//td[@data-th='Name']"));
        for(int i = 0; i < nameAndIDElements.size(); i++){
            if (i % 2 == 0) {
                CrowdsIdAndNameModel crowdsIdAndNameModel = new CrowdsIdAndNameModel();
                crowdsIdAndNameModel.setName(getWebElementText(nameAndIDElements.get(i)));
                crowdsIdAndNameModel.setId(getWebElementText(nameAndIDElements.get(i + 1)));
                nameAndIDList.add(crowdsIdAndNameModel);
            }
        }
        return nameAndIDList;
    }

    public void clickConfirmArchive(){
        clickElement(confirmArchiveButton);
        wait.until(ExpectedConditions.visibilityOf(archiveCrowdButton));
    }

    public void clickNewSurveyButton(){
        clickElement(newSurveyButton);
        wait.until(ExpectedConditions.visibilityOf(newSurveyModal));
    }

    public void enterSurveyName(String text){
        writeText(surveyTitleTextBox, text);
    }

    public void clickCreateSurveySubmit(){
        clickElement(submitSurveyCreationButton);
        wait.until(ExpectedConditions.visibilityOf(crowdsTab));
    }

    public boolean isOnCrowdTab(){
        return isElementDisplayed(crowdsTab);
    }

    public void searchForCrowdInSubscriberApp(String text){
        writeText(subscriberAppSearch.get(0), text);
    }

    public boolean noSubscriberCrowdsFound(){
        return isElementDisplayedVersion2(subscriberCrowdsNotFound);
    }

//    public void enterCrowdIDInAdmin(String text){
//        searchFields.get(0).clear();
//        writeText(searchFields.get(0), text);
//        searchFields.get(0).sendKeys(Keys.ENTER);
//        wait.until(ExpectedConditions.visibilityOf(adminCrowdsNotFound.get(0)));
//    }

    public boolean noAdminCrowdsFound() throws Exception{
        return isElementDisplayedVersion2(adminCrowdsNotFound);
    }

    public void navigateToURL(String url, String toReplace, String replaceBy) throws Exception{
        String newURL = url.replace(toReplace, replaceBy);
        ((JavascriptExecutor) driver).executeScript("window.open()");
        ArrayList<String> tabs = new ArrayList<String>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(tabs.size() - 1));
        driver.get(newURL);
        WebDriverUtils.waitForPageToLoad(driver);
    }

    public void switchToMainTab(){
        driver.close();
        ArrayList<String> tabs = new ArrayList<String>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(0));
    }

    public boolean isAdminErrorDisplayed(){
        return isElementDisplayedVersion2(adminOrSubscriberAppError);
    }

    public boolean isSubscriberAppErrorDisplayed(){
        return isElementDisplayedVersion2(adminOrSubscriberAppError);
    }

    public void selectSubscription(String text){
        clickElement(findElement(By.linkText(text)));
    }

    public void navigateToSubscriberURL(String url, String toReplace, String replaceBy){
        String newURL = url.replace(toReplace, replaceBy);
        ((JavascriptExecutor) driver).executeScript("window.open()");
        ArrayList<String> tabs = new ArrayList<String>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(tabs.size() - 1));
        driver.get(newURL);
        WebDriverUtils.waitForPageToLoad(driver);
    }

    public void navigateToNextTab(){
        WebDriverUtils.navigateToAdjacentTab(driver);
    }
}
