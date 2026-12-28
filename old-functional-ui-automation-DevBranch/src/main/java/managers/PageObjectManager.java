package managers;

import net.datafaker.Faker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.MiscUtilities;
import utilities.WebDriverUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class PageObjectManager {
	protected final static Logger LOGGER = LogManager.getLogger(PageObjectManager.class);
	protected WebDriver driver;
	public WebDriverWait wait;
    public Actions actions;
    public TestContext context;
    public Faker dataFaker;

    public By loadersLocator = By.xpath("//*[contains(@class,'spinner') or contains(@class,'loading-dots') or contains(@class,'loader') or contains(@class,'fetching-progress-cover') or contains(@class,'loading') or contains(@class,'circle-0')]");

	public PageObjectManager() {
		context = TestManager.getTestContext();
		driver = context.getWebDriver();
		PageFactory.initElements(driver, this);
        actions = new Actions(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds((int) context.getTestProperty("explicitWait")));
        dataFaker = new Faker();
    }

	public void setTestVariable(String variableName, Object value){
		context.setTestVariable(variableName, value);
	}

	public Object getTestVariable(String variableName){
		return context.getTestVariable(variableName);
	}

	public WebElement findElement(By locator){
		wait.until(ExpectedConditions.presenceOfElementLocated(locator));
//		wait.until(ExpectedConditions.visibilityOfElementLocated(locator)); commented out as I found that I needed to find an element that isn't displayed on the page :(
		return driver.findElement(locator);
	}
	public WebElement getWebElement(String xpath, String text){
		return findElement(By.xpath(String.format(xpath, text)));
	}

	public List<WebElement> findElements(By locator){
		wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		return driver.findElements(locator);
	}
	public List<WebElement> getWebElements(String xpath, String text){
		return findElements(By.xpath(String.format(xpath, text)));
	}
	public boolean isElementDisplayed(WebElement element) {
		LOGGER.info("Check if "+element+ " is displayed");
		try {
			return element.isDisplayed();
		}catch(Exception e){
			return false;
		}
	}
	public boolean isElementDisplayed(By locator){
		LOGGER.info("Check if "+locator+ " is displayed");
		try{
			// keep the driver.findElement to get an immediate True/False, if the element was expected to be displayed
			// then use the findElement method in the page object and pass it in the 'element' version of isElementDisplayed
			return isElementDisplayed(driver.findElement(locator));
		}catch(Exception e){
			return false;
		}
	}
	public boolean isElementDisplayed(By locator, int duration){
        WebDriverWait temporaryWait = new WebDriverWait(driver, Duration.ofSeconds(duration));
        try {
			temporaryWait.until((ExpectedCondition<Boolean>) driver -> isElementDisplayed(locator));
			return true;
		}catch(Exception e){
			return false;
		}
	}
	public boolean isElementNotDisplayed(By locator, int duration){
        WebDriverWait temporaryWait = new WebDriverWait(driver, Duration.ofSeconds(duration));
        try {
			temporaryWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
			return true;
		}catch(Exception e){
			return false;
		}
	}
	public boolean isElementDisplayedVersion2(List<WebElement> elements) {
		LOGGER.info("Check if webelement is displayed");
		try {
			if(elements.size()>0)
			{
				return true;
			}
		} catch (Exception e) {
			LOGGER.error("Webelement using is not displayed");
			return false;
		}
		return false;
	}
	public String getWebElementText(WebElement element) {
		LOGGER.info("Wait for visibility of: "+element);
		wait.until(ExpectedConditions.visibilityOf(element));
		LOGGER.info("Wait for element text to be present: "+ element);
		waitForElementTextToBeVisible(element);
		LOGGER.info("Get the text of "+element);
		String elementText = element.getText().trim();
		LOGGER.info("Element text = "+ elementText);
		return elementText;
	}
	public String getWebElementText(By locator){
		LOGGER.info("Wait for visibility of: "+locator);
		wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		try{
			return getWebElementText(findElement(locator));
		}catch (StaleElementReferenceException exception){
			// retry!
			return getWebElementText(findElement(locator));
		}
	}

	public String getWebElementText(By locator,int elementIndex){
		LOGGER.info("Wait for visibility of: "+locator);
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, elementIndex));
		try{
			return getWebElementText(findElements(locator).get(elementIndex));
		}catch (StaleElementReferenceException exception){
			// retry!
			return getWebElementText(findElements(locator).get(elementIndex));
		}
	}
	public void scrollToThePageBottom() {
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
	}



	// general methods
	public void clickElement(WebElement element) {
		LOGGER.info("Wait for visibility of: "+element);
		wait.until(ExpectedConditions.visibilityOf(element));
		LOGGER.info("Scrolling to "+element);
		scrollToElement(element);
		LOGGER.info("Wait for "+element+ " to be clickable!");
		wait.until(ExpectedConditions.elementToBeClickable(element));
		LOGGER.info("Click "+element);
		element.click();
	}
	public void clickElement(By locator){
		clickElement(locator,Duration.ofSeconds(2));
	}

	public void clickElement(By by, Duration duration) {
		WebDriverWait temporaryWait = new WebDriverWait(driver, duration);
		LOGGER.info("Will try to click "+by);
		temporaryWait.until((ExpectedCondition<Boolean>) driver ->{
			try {
				clickElement(findElement(by));
				LOGGER.info("Done clicking "+by);
				return true;
			}catch (StaleElementReferenceException | ElementClickInterceptedException e){
				LOGGER.info("Faced Stale Element Exception or Element Click Intercepted Exception while clicking "+by);
				clickElement(findElement(by));
				return true;
			}
		});
	}

	public void clickElement(By locator, int index){
		LOGGER.info("Wait for elements to be more than "+index+" For Locator "+locator);
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, index));
		LOGGER.info("Wait for elements to be clickable for Locator "+locator);
		wait.until(ExpectedConditions.elementToBeClickable(locator));
		List<WebElement> elements = findElements(locator);
		LOGGER.info("Try to click index "+index+" For Locator "+locator);
		clickElement(elements.get(index));
	}
    public void jsClickElement(WebElement element) {
        LOGGER.info("Wait for visibility of: "+element);
        wait.until(ExpectedConditions.visibilityOf(element));
        LOGGER.info("Scrolling to "+element);
        scrollToElement(element);
        LOGGER.info("Wait for "+element+ " to be clickable!");
        wait.until(ExpectedConditions.elementToBeClickable(element));
        LOGGER.info("Click "+element);
        ((JavascriptExecutor)driver).executeScript("arguments[0].click();", element);
    }
	public void jsClickElement(By locator){
		jsClickElement(findElement(locator));
	}
	public void writeText(WebElement element, String text) {
		LOGGER.info("Write "+text+ " in "+element);
		wait.until(ExpectedConditions.visibilityOf(element));
		clickElement(element);
		element.clear();
		element.sendKeys(text);
//		wait.until(ExpectedConditions.attributeToBe(element,"value",text));
	}

	public void writeText(WebElement element,String text, Duration duration) {
		WebDriverWait temporaryWait = new WebDriverWait(driver, duration);
		LOGGER.info("Write "+text+ " in "+element);
		temporaryWait.until((ExpectedCondition<Boolean>) driver ->{
			try {
				wait.until(ExpectedConditions.visibilityOf(element));
				clickElement(element);
				element.clear();
				element.sendKeys(text);
				LOGGER.info("Done writing "+text+ " in "+element);
				return true;
			}catch (StaleElementReferenceException e){
				LOGGER.info("Faced Stale Element Exception while writing  "+element);
				return false;
			}
		});
	}
	public void writeText(By locator,String text, Duration duration) {
		writeText(findElement(locator), text,duration);
	}

	public void writeText(By by, String text) {
		writeText(findElement(by), text);
	}

	public void writeElement(By locator, int index, String text) {
		LOGGER.info("Wait for elements to be more than " + index + " For Locator " + locator);
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, index));
		LOGGER.info("Wait for elements to be clickable for Locator " + locator);
		wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		List<WebElement> elements = findElements(locator);
		LOGGER.info("Try to click index " + index + " For Locator " + locator);
		writeText(elements.get(index),text);
	}
	public void hoverOnElement(WebElement element){
		LOGGER.info("Performing mouse hover to " + element);
		wait.until(ExpectedConditions.visibilityOf(element));
		actions.moveToElement(element).build().perform();
		System.out.println("Mouse-Hover Done");
	}
	public void hoverOnElement(By locator){
		WebElement targetElement = findElement(locator);
		hoverOnElement(targetElement);
	}
	public void sightxWriteText(String text) {
		Actions actions = new Actions(driver);
		actions.sendKeys(text).build().perform();

	}

	public boolean checkIfElementExist(WebElement element) {
		// TODO: replace all areas that use this method with "isElementDisplayed" update this method to take performance into consideration
		LOGGER.info("Check if "+element+" exists");
		return element.isDisplayed();
	}

	public List<String> getWebelementsTextToArray(List<WebElement> listOfProjectsElement) {
		List<String> listOfWebElementsText = new ArrayList<>();
		for (WebElement element : listOfProjectsElement) {
			//TODO: fix the element locator to resolve stale element exception
			listOfWebElementsText.add(element.getText());
		}
		return listOfWebElementsText;
	}

	public String[] getWebelementsDateToArray(List<WebElement> listOfProjectsElement, String toReplace) {
		String[] listOfWebElementsDate = new String[0];
		if (listOfProjectsElement.size() >= 1) {
			for (WebElement element : listOfProjectsElement) {
				listOfWebElementsDate = MiscUtilities.addElementToStringArray(listOfWebElementsDate.length,
						listOfWebElementsDate, element.getText().replace(toReplace, "").replace(",", ""));
			}
		}
		return listOfWebElementsDate;
	}

	public String returnElementAttributeValue(WebElement element) {
		return element.getAttribute("value");
	}

	public void selectRadioButton(List<WebElement> listOfRadioButtons, String text) {
		for (WebElement element : listOfRadioButtons) {
			if (element.getText().equalsIgnoreCase(text)) {
				clickElement(element);
				break;
			} else {
				continue;
			}
		}
	}

//	public void deteteText(WebElement element, String text) {
//		LOGGER.info("Delete "+text+ " from "+ element);
//		for (int i = 0; i < text.length(); i++) {
//			element.sendKeys(Keys.BACK_SPACE);
//		}
//	}

	public void selectElementByText(WebElement element, String text) {
		LOGGER.info("Select "+element+" by its visible text "+text);
		wait.until(ExpectedConditions.visibilityOf(element));
		wait.until((driver)->element.isEnabled());
		scrollToElement(element);
		Select dropdown = new Select(element);
		dropdown.selectByVisibleText(text);
	}
	public void selectElementByText(By locator, String text) {
		wait.until((driver)->{
			try{
				return findElement(locator).isEnabled();
			}catch (Exception e){
				return false;
			}
		});
		selectElementByText(findElement(locator),text);
	}

	// TODO: Use selenium's methods to clear input fields .clear()
	public void clearFieldData(WebElement element) {
		LOGGER.info("Delete text from "+ element);
		String os = System.getProperty("os.name");
		if (os.toLowerCase().contains("WINDOWS".toLowerCase())) {
			element.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.BACK_SPACE));
		} else {
			element.sendKeys(Keys.chord(Keys.COMMAND, "a", Keys.BACK_SPACE));
		}
	}

	public void clearFieldData(By locator) {
		LOGGER.info("Delete text from "+ locator);
		clearFieldData(findElement(locator));
	}
	public void waitForFilteredListOfElements(By locator, String text){
		// Only use this if it's an expectation that all elements will have fit a search criteria
		wait.until((ExpectedCondition<Boolean>)driver->{
			List<WebElement> elements = findElements(locator);
			if(elements.isEmpty())
				return false;
			LOGGER.info(elements.size() + " elements located!");
			// This will check if all the elements match the filter.
			for (int i=0;i<elements.size();i++){
				if(!getWebElementText(locator,i).toLowerCase().contains(text.toLowerCase())){
					return false;
				}
			}
			return true;
		});
	}

	public void clickBack() {
		LOGGER.info("Returning to previous page");
		driver.navigate().back();
	}

	public boolean validateUrl(String urlName) {
		LOGGER.info("Validating " + urlName + " page");
		return(driver.getCurrentUrl().contains(urlName));
	}

    public void closeCurrentWindow() {
        LOGGER.info("Closing current window");
        List<String> tabs = WebDriverUtils.getTabsList(driver);
        String currentWindowHandle = WebDriverUtils.getCurrentWindowHandle(driver);
        for (int i = 0; i < tabs.size(); i++) {
            String tabHandle = tabs.get(i);
            if (tabHandle.equals(currentWindowHandle)) {
                driver.close();
                if (tabs.size() > 1 && i > 0) {
                    driver.switchTo().window(tabs.get(i - 1));
                }
                break;
            }
        }
    }

	public void refreshBrowser(){
		driver.navigate().refresh();
	}

	public void switchToIFrame(){
		driver.switchTo().frame(findElement(By.tagName("iframe")));
	}

	public String returnCurrentURL(){
		return driver.getCurrentUrl();
	}

	public void scrollToBottomOfPage(){
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("window.scrollBy(0,document.body.scrollHeight)");
	}

	// Will conflict with Project Refactoring branch :)
	public void scrollToElement(WebElement element){
		((JavascriptExecutor) driver).executeScript("""
                arguments[0].scrollIntoView({
                            behavior: 'auto',
                            block: 'center',
                            inline: 'center'
                        });""", element);
	}

	public String getOriginalHandle(){
		ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
		return tabs.get(0);
	}

	public void closeSession(){
		driver.quit();
	}

	public void waitForElementToBeVisible(WebElement targetElement)
	{
		wait.until(ExpectedConditions.visibilityOf(targetElement));
	}
	public void waitForElementToBeVisible(By elementLocator){
		wait.until(ExpectedConditions.visibilityOfElementLocated(elementLocator));
	}

	public void waitForElementToBeInVisible(By elementLocator){
		wait.until(ExpectedConditions.invisibilityOfElementLocated(elementLocator));
	}

	public boolean validateColorHex(WebElement element, String brand_color_key, HashMap<String, String> responderDataMap){
		String css = element.getCssValue("backgroundColor");
		String hexCss = Color.fromString(css).asHex();
		System.out.println("hexCss: " + hexCss);
		System.out.println("responderDataMap.get(brand_color_key): " + responderDataMap.get(brand_color_key));
		return responderDataMap.get(brand_color_key).equals(hexCss);
	}

	public void waitForLoading(){
		isElementDisplayed(loadersLocator, 2);
		wait.until(ExpectedConditions.invisibilityOfElementLocated(loadersLocator));
	}
	public void waitForElementTextToBeVisible(WebElement element){
		wait.until((ExpectedCondition<Boolean>) driver-> !element.getText().isEmpty());
	}
	public void openURLInNewTab(String url){
		driver.switchTo().newWindow(WindowType.TAB);
		driver.get(url);
	}
	public void waitForTabsCountToBe(int numbersOfTabs){
		wait.until(ExpectedConditions.numberOfWindowsToBe(numbersOfTabs));
	}
	public void switchToTab(int index){
		List<String> tabs = new ArrayList<>(driver.getWindowHandles());
		driver.switchTo().window(tabs.get(index));
	}
	public void switchToNextTab(){
		List<String> tabs = new ArrayList<>(driver.getWindowHandles());
		int currentTabIndex = tabs.indexOf(driver.getWindowHandle());
		int nextTabIndex = currentTabIndex + 1;
		if(tabs.size() > nextTabIndex){
			driver.switchTo().window(tabs.get(nextTabIndex));
		}
	}
	public void closeCurrentTab(){
		driver.close();
		driver.switchTo().window(""); // switch to the first tab
	}
	public void switchToAnotherTab(WebDriver driver, String originalWindow){
		for (String windowHandle : driver.getWindowHandles()) {
			if(!originalWindow.contentEquals(windowHandle)) {
				driver.switchTo().window(windowHandle);
				break;
			}
		}
	}
	public void closeAllTabs(){
		ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
		for(int i = 1; i <= tabs.size() - 1; i++){
			driver.switchTo().window(tabs.get(i));
			driver.close();
		}
		driver.switchTo().window(tabs.get(0));
	}
	public void switchToIFrame(WebElement element){
		driver.switchTo().frame(element);
	}
	public void switchToIFrame(By locator){
		switchToIFrame(findElement(locator));
	}
	public void exitFromIFrame(){
		driver.switchTo().defaultContent();
	}

	public int getAlreadyOpenedTabs(){
		return driver.getWindowHandles().size();
	}

	public boolean isTheNewTabOpened (int oldTabsCount) {
		try{
			return wait.until((ExpectedCondition<Boolean>) driver -> driver.getWindowHandles().size() > oldTabsCount);
		} catch (Exception e){
			return false;
		}
	}
	public String getAttributeValueForElement(WebElement element, String attributeType){
		return element.getAttribute(attributeType);
	}
	public void fillTextAndPressEnterButton (WebElement element, String text){
		element.sendKeys(text);
		element.sendKeys(Keys.ENTER);
	}
	public void fillTextAndPressEnterButton (By locator, String text){
		fillTextAndPressEnterButton(findElement(locator), text);
	}
	public String getAttributeValueForElement(By locator, String attributeType){
		return getAttributeValueForElement(findElement(locator), attributeType).trim();
	}
	public Object executeScriptUsingJS(String script, WebElement element){
		JavascriptExecutor js = (JavascriptExecutor) driver;
		return js.executeScript(script, element);
	}
	public Object executeScriptUsingJS(String script, By element){
		return (executeScriptUsingJS(script, findElement(element)));
	}
}
