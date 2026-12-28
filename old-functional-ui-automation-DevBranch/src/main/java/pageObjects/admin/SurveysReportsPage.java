package pageObjects.admin;

import WebUI.AdminUI;
import managers.PageObjectManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import utilities.DownloadReportsHelper;
import utilities.WebDriverUtils;

import java.util.ArrayList;


public class SurveysReportsPage extends AdminUI {

    @FindBy(className = "toggle-survey-filters")
    WebElement filterSurveysButton;

    @FindBy(xpath = "//label[@for='subscriptionId']")
    WebElement subscriptionLabel;

    @FindBy(xpath = "//input[@placeholder='All Types']")
    WebElement surveyTypesDropdown;

    @FindBy(xpath = "//ul[@role='tree']")
    WebElement surveyTypesDropdownValues;

    By exportsTab = By.xpath ("//a[@data-toggle='tab' and contains(.,'Exports')]");
    @FindBy(xpath = "//small[contains(.,'ID: ')]")
    WebElement surveyId;

    public By preparingDownloadMsg = By.xpath("//span[text()='Preparing download']");
    public By downloadReportStatusMsg = By.xpath("//div[@class='ui-pnotify-text']");
    By surveyIdBy = By.xpath("//small[contains(.,'ID: ')]");

    String surveyTypeToSelect = "//li[@role='treeitem' and contains(text(), '%s')]";
    String exportButton = "//div[@class='survey-detail-exports']/ul/li/a[normalize-space(.)='%s']";
    String highlightedTabGenerticLlocator = "//li[@class='active']/a[normalize-space()='%s']";
    WebElement webElement;
    DownloadReportsHelper helper = new DownloadReportsHelper();

    public void clickSurveyFilter(){
        clickElement(filterSurveysButton);
        wait.until(ExpectedConditions.visibilityOf(subscriptionLabel));
    }

    public void clickSurveyTypesDropdown(){
        clickElement(surveyTypesDropdown);
        wait.until(ExpectedConditions.visibilityOf(surveyTypesDropdownValues));
    }

    public void downloadReport(String buttonText) throws Exception{
        DownloadReportsHelper.initialFilesCount = helper.getFilesCount();
        clickElement(By.xpath(String.format(exportButton, buttonText)));
        try{
            wait.until(ExpectedConditions.invisibilityOfElementLocated(preparingDownloadMsg));
            Thread.sleep(2000);
        }catch(Exception e){
            Assert.fail("Download preparation toast message is not shown");
        }
   }

    public void clickExportTab(){
        clickElement(exportsTab);
    }

    public boolean userIsOnSurveyPage(){
        wait.until(ExpectedConditions.visibilityOfElementLocated(surveyIdBy));
        return isElementDisplayed(surveyIdBy);
    }

    public String getOriginalHandle(){
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        return tabs.get(0);
    }

    public void closeAllNewTabs(String originalHandle){
        WebDriverUtils.closureOfAllNewlyOpenedTabs(driver, originalHandle);
    }

    public boolean tabIsHighlighted(String tabName) {
        By highlightedTabLocator = By.xpath(String.format(highlightedTabGenerticLlocator, tabName));
        return isElementDisplayed(driver.findElement(highlightedTabLocator));
    }

    public String getSurveyId(){
        // text is in the format "ID: 123456"
        return getWebElementText(surveyId).split(":")[1].trim();
    }

}
