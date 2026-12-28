package pageObjects.admin;

import managers.PageObjectManager;
import models.PPTXDimensions;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.MiscUtilities;
import utilities.WebDriverUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class PPTXPage extends PageObjectManager {

    public static enum  SurveyType {
        Standard,
        MicroTracker,
        Parallel,

        SightX,
        Default
    }

    public static SurveyType surveyType = SurveyType.Default;

    String inputTypeChartSettingsXpath = "//div[@role='option' and @aria-label='%s']";
    String startFromScratchUsedSavedXpath = "//span[@class='label-text' and text()='%s']";
    String generatedPPTXpath = "//div/ol/li[contains(@title,'%s')]";
    String originalWindow = "";

    By pptxTabBy = By.xpath("//a[@data-toggle='tab' and contains(.,'PPTX Builder')]");

    @FindBy(className = "Select-arrow")
    List<WebElement> inputChartSettingsDropdowns;

    @FindBy(xpath = "//small[contains(.,'ID: ')]")
    WebElement surveyId;

    @FindBy(xpath = "//h1[text()[normalize-space() = 'PPTX Builder Slide Generator']] ")
    WebElement pptxMainTitle;

    @FindBy(className = "input-mask")
    WebElement significanceCheckBox;

    @FindBy(xpath = "//button[normalize-space(text())='Create Slides']")
    WebElement createSlidesButton;

    @FindBy(xpath = "//button[text()[normalize-space() = 'Create Question Choice Group']]")
    WebElement createQuestionOrChoiceGroup;

    @FindBy(xpath = "(//div[@class='Select-menu-outer']//span)[1]")
    WebElement choicesOrCrowdFirstOption;

    @FindBy(className = "slide-name")
    List<WebElement> slidesList;

    @FindBy(xpath = "//i[@class='glyphicon glyphicon-stats']")
    WebElement chartSettingsInPPTX;

    @FindBy(xpath = "//i[@class='glyphicon glyphicon-floppy-disk']")
    WebElement saveInPPTX;

    @FindBy(name = "saveGroup")
    WebElement saveGroup;

    @FindBy(id="powerpoint-cross-tabs")
    WebElement pageBackground;

    @FindBy(className = "im-trash")
    WebElement deleteCrowdGroup;

    @FindBy(xpath = "//div[text()='Select Waves']//span[@class='label-text']")
    List<WebElement> wavesNameList;

    @FindBy(xpath = "//div[text()='Select Countries / Waves']//span[@class='label-text']")
    List<WebElement> countriesNameList;

    public static String publicChartSettings = "";
    public void switchToOriginalTab() {
       ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(0));
        driver.close();
        driver.switchTo().window(tabs.get(1));
        originalWindow = driver.getWindowHandle();
    }
    private void selectOptionBasedOnText(Select select, String text) {
        select.selectByVisibleText(text);
    }

    public boolean userIsOnSurveyPage() {
        wait.until(ExpectedConditions.visibilityOf(surveyId));
        return true;
    }

    public void clickPPTXTab() {
        clickElement(pptxTabBy);
        wait.until(ExpectedConditions.visibilityOf(pptxMainTitle));
    }

    public void navigateToURLInSameTab(String url, String toReplace, String replaceBy) throws Exception {
        String newURL = url.replace(toReplace, replaceBy);
        ((JavascriptExecutor) driver).executeScript("window.open()");
        ArrayList<String> tabs = new ArrayList<String>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(tabs.size() - 1));
        driver.get(newURL);
        WebDriverUtils.waitForPageToLoad(driver);
    }

    public void selectInputType(String inputType) {
        clickElement(inputChartSettingsDropdowns.get(0));
        WebElement inputTypeElement = getWebElement(inputTypeChartSettingsXpath,inputType);
        clickElement(inputTypeElement);
    }

    public void clickStartFromScratchUseSaved(String text) {
        clickElement(getWebElement(startFromScratchUsedSavedXpath, text));
    }

    public void selectChartSettings(String input, String chartSettings) {
        WebElement chartSettingsElement = null;
        switch (PPTXPage.surveyType) {
            case MicroTracker:
                if (input.equalsIgnoreCase("Select Waves")) {
                    clickElement(inputChartSettingsDropdowns.get(2));
                } else {
                    clickElement(inputChartSettingsDropdowns.get(1));
                }
                chartSettingsElement = getWebElement(inputTypeChartSettingsXpath,chartSettings);
                clickElement(chartSettingsElement);
                break;
            case Parallel:
                if (input.equalsIgnoreCase("All Countries")) {
                    clickElement(inputChartSettingsDropdowns.get(1));
                } else {
                    clickElement(inputChartSettingsDropdowns.get(2));
                }
                chartSettingsElement = getWebElement(inputTypeChartSettingsXpath,chartSettings);
                clickElement(chartSettingsElement);
                break;
            default:
                System.out.println("Invalid Survey Type");
                break;
        }
    }

    public void checkSignificance() {
        clickElement(significanceCheckBox);
    }

    public void clickCreateSlides() throws InterruptedException {
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(120));
         originalWindow = driver.getWindowHandle();
        //Click the link which opens in a new window
        clickElement(createSlidesButton);
        // Create Slides button takes a while to load
        longWait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//p[@class='loading-text']")));
        //Wait for the new window or tab
        wait.until(WebDriverUtils.customWaitCondition(driver.getWindowHandles().size() >= 2));
        //Loop through until we find a new window handle
//        switchToAnotherTab(driver, originalWindow);
        WebDriverUtils.navigateToAdjacentTab(driver);
    }

    public void navigateToSurveyTab() {
        driver.switchTo().window(originalWindow);
    }

    public void clickCreateQuestionOrChoiceGroup() {
        clickElement(createQuestionOrChoiceGroup);
    }

    public void selectChoiceOrCrowd() {
        clickElement(inputChartSettingsDropdowns.get(1));
        clickElement(choicesOrCrowdFirstOption);
        clickElement(pageBackground);
        clickElement(saveGroup);
    }

    public boolean validateIfPPTXIsGenerated(String text) {
        List<WebElement> elements = getWebElements(generatedPPTXpath, text);
        wait.until(ExpectedConditions.visibilityOf(elements.get(1)));
        return isElementDisplayed(elements.get(1));
    }

    public void clickSlide() {
        switch (surveyType){
            case Standard:
            case SightX:
                clickElement(slidesList.get(3));
                break;
            case Default:
                System.out.println("Invalid Survey Type");
                break;
            default:
                clickElement(slidesList.get(6));
                break;
        }
    }

    private PPTXDimensions returnDimensions() {
        WebElement element = findElement(By.xpath("(//*[@class='highcharts-point'])"));
        PPTXDimensions pptxDimensions = new PPTXDimensions();
        pptxDimensions.setX(element.getAttribute("x"));
        pptxDimensions.setY(element.getAttribute("y"));
        pptxDimensions.setWidth(element.getAttribute("width"));
        pptxDimensions.setHeight(element.getAttribute("height"));
        return pptxDimensions;
    }

    public PPTXDimensions returnElementDimensions(String chartStg) {
        if (!chartStg.equalsIgnoreCase("Data Table"))
            return returnDimensions();
        else {
            PPTXDimensions pptxDimensions = new PPTXDimensions();
            return pptxDimensions.getPPTXDimensions(" ", " ", " ", " ");
        }

    }

    public void clickChartSettings() {
        WebElement randomElement;
        clickElement(chartSettingsInPPTX);

        // getting selected value
        WebElement options = findElement(By.xpath("//select[@name='chart_type']"));
        List<WebElement> optionsList = driver.findElements(By.xpath("//select[@name='chart_type']/option"));

        String selectedOption = getWebElementText(options.findElement(By.tagName("option")));

        do {
            // generating random index value
            int randomNumber = MiscUtilities.generateRandomNumberBetweenMinAndMax(0, 1);
            // getting random element
            randomElement = optionsList.get(randomNumber);
        } while (getWebElementText(randomElement).equalsIgnoreCase(selectedOption.trim()));

        // setting select
        Select select = new Select(options);
        selectOptionBasedOnText(select, randomElement.getText().trim());
        publicChartSettings = randomElement.getText().trim();
    }

    public void clickSavePPTX() {
        clickElement(saveInPPTX);
    }

    public void closePPTXTab() {
        driver.close();
        driver.switchTo().window(originalWindow);
    }

    public boolean returnDimensionComparison(PPTXDimensions originalElement, PPTXDimensions newElement) {
        return originalElement.toString().equals(newElement.toString());
    }

    public boolean isDeleteCrowdGroupVisible(){
        return isElementDisplayed(deleteCrowdGroup);
    }

    public void deleteCrowdGroup(){
        if(isElementDisplayed(deleteCrowdGroup)){
            clickElement(deleteCrowdGroup);
            By modalDeleteButtonBy = By.xpath("//span[@class='btn-content' and normalize-space(text())='Delete']");
            System.out.println("modalDeleteButton " + getWebElementText(modalDeleteButtonBy));
            clickElement(modalDeleteButtonBy);
        }
    }

    public void selectWaves(String input){
        switch (PPTXPage.surveyType) {
            case MicroTracker:
                if (input.equalsIgnoreCase("Select Waves")) {
                    WebElement waveElement = null;
                    clickElement(inputChartSettingsDropdowns.get(1));
                    int rand = MiscUtilities.generateRandomNumberBetweenMinAndMax(0, wavesNameList.size() - 1);
                    waveElement = wavesNameList.get(rand);
                    clickElement(waveElement);
                    clickElement(pageBackground);
                }
                break;
            case Parallel:
                if (input.equalsIgnoreCase("Select Specific Countries / Waves")) {
                    WebElement waveElement = null;
                    clickElement(inputChartSettingsDropdowns.get(1));
                    int rand = MiscUtilities.generateRandomNumberBetweenMinAndMax(0, countriesNameList.size() - 1);
                    waveElement = countriesNameList.get(rand);
                    clickElement(waveElement);
                    clickElement(pageBackground);
                }
                break;
            default:
                System.out.println("Invalid Survey Type");
                break;
        }


    }
}
