package utilities;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.testng.Assert;

/**
 * Created by Lama on 2021-02-04.
 */
public class WebDriverUtils {

	private final static Logger LOGGER = LogManager.getLogger(WebDriverUtils.class);

    public static void waitAfterSearchField(WebElement element, int sec, String text) {
        LOGGER.info("Wait some time for search results to load");
        int waitTime = 0;
        Boolean isWritten = false;
        while (waitTime <= sec) {
            try {
                element.sendKeys(text);
                isWritten = true;
                Thread.sleep(5000);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }
        if (!isWritten) {
            LOGGER.error("Element not available after " + sec + " seconds\"");
            throw new RuntimeException("Element not available after " + sec + "seconds");
        }
    }
    public static void waitAfterSearchFieldThread(WebElement element, int sec, String text,long msec) throws Exception {
        LOGGER.info("Wait some time for search results to load");
        int waitTime = 0;
        Boolean isWritten = false;
        while (waitTime <= sec) {
            try {
                element.sendKeys(text);
                isWritten = true;
                Thread.sleep(msec);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }
        if (!isWritten) {
            LOGGER.error("Element not available after " + sec + " seconds\"");
            throw new RuntimeException("Element not available after " + sec + "seconds");
        }
    }


    //write in element with wait
    public static void writeTextWithWait(WebDriver driver, WebElement element, String text, int sec) {
        LOGGER.info("Write "+text+" in "+element+" with "+sec+" wait");
        int waitTime = 0;
        Boolean isWritten = false;

        while (waitTime <= sec) {
            try {
                element.sendKeys(text);
                isWritten = true;
                Thread.sleep(1000);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isWritten)
            LOGGER.error("Text not written after " + sec + "seconds");
        throw new RuntimeException("Text not written after " + sec + "seconds");
    }

	// wait for element
	public static void clickDropDownElementWithWait(WebElement element, int sec) {
		LOGGER.info("Click dropdown with wait of "+sec+ " seconds");
		int waitTime = 0;
		Boolean isClicked = false;

		while (waitTime <= sec) {
			try {
				element.click();
				Thread.sleep(5000);
				isClicked = true;
				break;
			} catch (Exception e) {
				try {
					Thread.sleep(500);
				} catch (InterruptedException e1) {
					e1.printStackTrace();
				}
				waitTime++;
			}
		}

		if (!isClicked)
			LOGGER.error("Element not clickable after " + sec + "seconds");
			throw new RuntimeException("Element not clickable after " + sec + "seconds");
	}
	
	    public static void selectDropdownElementByVisibleTextElementWihTime(Select selectElement, String optionText, int sec,long msec){
        int waitTime = 0;
        Boolean isClicked = false;

        while (waitTime <= sec) {
            try {
//                selectElement.getWrappedElement().click();
//                Thread.sleep(3000);
                selectElement.selectByVisibleText(optionText);
                Thread.sleep(msec);
                isClicked = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isClicked)
            throw new RuntimeException("Element not clickable after " + sec + "seconds");
    }
	    
	    public static void selectDropdownElementByValueWihTime(Select selectElement, String optionText, int sec){
	        int waitTime = 0;
	        Boolean isClicked = false;

	        while (waitTime <= sec) {
	            try {
//	                selectElement.getWrappedElement().click();
//	                Thread.sleep(3000);
	                selectElement.selectByValue(optionText);
	                Thread.sleep(1500);
	                isClicked = true;
	                break;
	            } catch (Exception e) {
	                try {
	                    Thread.sleep(500);
	                } catch (InterruptedException e1) {
	                    e1.printStackTrace();
	                }
	                waitTime++;
	            }
	        }

	        if (!isClicked)
	            throw new RuntimeException("Element not clickable after " + sec + "seconds");
	    }   

	// drop down
    // 2023/08/21: Please try to avoid using this method unless there's a serious need for it, and in that case try to eliminate the need for editing the implicit wait
	public static void waitForElementControl(WebDriver driver, WebElement element, int sec) {

		driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
		int waitTime = 0;

		try {
			Thread.sleep(500);
		} catch (Exception e) {
			e.printStackTrace();
		}

		while (waitTime <= sec) {
			try {
				element.isDisplayed();
				element.getLocation();
				element.isEnabled();
				break;
			} catch (Exception e) {
				try {
					Thread.sleep(500);
				} catch (InterruptedException e1) {
					e1.printStackTrace();
				}
				waitTime++;
			}
		}
	}
	
	public static WebElement waitForWebElementVisible(WebDriver driver, WebElement webElement, int timeToWait) {
		LOGGER.info("Wait for "+webElement+" to be visible");
        WebElement myDynamicElement;
        try {
            myDynamicElement = (new WebDriverWait(driver, Duration.ofSeconds(timeToWait)))
                    .until(ExpectedConditions.visibilityOf(webElement));
        } catch (Exception e) {
            LOGGER.error("Element is not waiting", e);
            throw new RuntimeException("Element is not waiting", e);
        }
        return myDynamicElement;
    }

    public static void waitForPageToLoad(WebDriver driver){
    	LOGGER.info("Wait for page to load");
        WebDriverWait wait= new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor jsExector = (JavascriptExecutor)driver;

        ExpectedCondition<Boolean> jsLoad = webDriver ->  ((JavascriptExecutor)driver)
                .executeScript("return document.readyState").toString().equals("complete");

        //Get JS Ready
        boolean jsReady = jsExector.executeScript("return document.readyState").toString().equals("complete");

        if(!jsReady) {
        	LOGGER.info("Page is not ready! Continue waiting");
            wait.until(jsLoad);
        }
        else
            LOGGER.info("Page is ready !");

    }


    public static WebElement waitForWebElementToBecomeVisibleAndEnabled(WebDriver driver, WebElement webElementToWaitFor, int timeOutInSeconds, String errorMessageUponTimingOut) {
    	LOGGER.info("Wait for "+webElementToWaitFor+" to become visible and enabled");
    	WebElement dynamicWebElement;
        try {
            dynamicWebElement = (new WebDriverWait(driver, Duration.ofSeconds(timeOutInSeconds)))
                    .until(ExpectedConditions.elementToBeClickable(webElementToWaitFor));
        } catch (TimeoutException timeOutException) {
            throw new RuntimeException(errorMessageUponTimingOut);
        }
        Assert.assertNotNull(dynamicWebElement, errorMessageUponTimingOut);
        return dynamicWebElement;
    }

    public static void waitForElementInvisible(WebDriver driver, WebElement element, int sec) {
        LOGGER.info("Wait for " + element + " to become invisible");
        int waitTime = 0;
        Boolean isVisible = false;

        while (waitTime <= sec) {
            try {
                element.isDisplayed();
                isVisible = true;
                Thread.sleep(500);
            } catch (Exception e) {
                isVisible = false;
                break;
            }
            waitTime++;
        }


        if (isVisible) {
            LOGGER.error("Element is still visible after " + sec + "seconds");
            throw new RuntimeException("Element is still visible after " + sec + "seconds");
        }
    }

    
//    public static void waitForElementVisible(WebDriver driver, WebElement element, int sec) {
//        int waitTime = 0;
//        Boolean isVisible = false;
//
//        while (waitTime <= sec) {
//            try {
//                element.isDisplayed();
//                isVisible = true;
//                Thread.sleep(500);
//            } catch (Exception e) {
//                isVisible = false;
//                    break;
//                }
//                waitTime++;
//            }
//
//        System.out.println("isVisible: " + isVisible + "element: " + element.getText());
//        if (!isVisible)
//            throw new RuntimeException("Element is still invisible after " + sec + "seconds");
//    }

    //click eleemnt with wait
    public static void clickElementWithWait(WebDriver driver, WebElement element, int sec) {
//    	LOGGER.info("Click "+element+" with "+sec+" wait");
        int waitTime = 0;
        Boolean isClicked = false;

        while (waitTime <= sec) {
            try {
                element.click();
                Thread.sleep(5000);
                isClicked = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isClicked)
//        	LOGGER.error("Element not clickable after " + sec + "seconds");
            throw new RuntimeException("Element not clickable after " + sec + "seconds");
    }

    public static void clickElementWithWaitThread(WebDriver driver, WebElement element, int sec, int msec) {
//    	LOGGER.info("Click "+element+" with "+sec+" wait");
        int waitTime = 0;
        boolean isClicked = false;

        while (waitTime <= sec) {
            try {
                element.click();
                Thread.sleep(msec);
                isClicked = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isClicked)
//        	LOGGER.error("Element not clickable after " + sec + "seconds");
            throw new RuntimeException("Element not clickable after " + sec + "seconds");
    }
    


    public static void writeTextAfterElementLoad(WebDriver driver, WebElement element, String text){
	    try{
            Thread.sleep(1500);
            element.sendKeys(text);
        }catch(InterruptedException ex){
            LOGGER.error(ex.toString());
        }
    }

    public static boolean verifyCheckBoxIsSelectedWithWait(WebDriver driver, WebElement element, int sec) {
        LOGGER.info("Verify "+element+" is selected with "+sec+" wait");
        int waitTime = 0;
        Boolean isSelected = false;

        while (waitTime <= sec) {
            try {
                Thread.sleep(1500);
                if(element.isSelected())
                    isSelected = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }
        return isSelected;
    }

    public static boolean isCheckboxCheckedByValue(WebElement element, String attribute){
        return element.getAttribute(attribute).trim().equalsIgnoreCase("true");
    }
    
    public static List<String> getTabsList(WebDriver driver){
    	LOGGER.info("Get drivers tab list");
    	List<String> tabs = new ArrayList<String>();
    	tabs = new ArrayList<String> (driver.getWindowHandles());
		return tabs;
    }

    public static void navigateToAdjacentTab(WebDriver driver) {
    	LOGGER.info("Navigating to next tab");
		List<String> tabs = WebDriverUtils.getTabsList(driver);
		for (int i = 0; i < tabs.size(); i++){
		    if(tabs.get(i).equals(getCurrentWindowHandle(driver))){
                driver.switchTo().window(tabs.get(i + 1));
                break;
            }
        }
	}

    public static String getCurrentWindowHandle(WebDriver driver) {
        LOGGER.info("Get current window handle");
        return driver.getWindowHandle();
    }

    public static void scrollToAnElement(WebDriver driver, WebElement element){
        LOGGER.info("Scroll to "+ element);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("""
                arguments[0].scrollIntoView({
                            behavior: 'auto',
                            block: 'center',
                            inline: 'center'
                        });""",element );

    }

    public static void returnToParentPage(WebDriver driver){
        Set<String> allWindowsHandle = driver.getWindowHandles();
        if(!allWindowsHandle.isEmpty())
            driver.switchTo().window(allWindowsHandle.iterator().next());
    }

    public static void clearFieldData(WebElement element) {
        LOGGER.info("Delete text from "+ element);
        String os = System.getProperty("os.name");
        if (os.toLowerCase().contains("WINDOWS".toLowerCase())) {
            element.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.BACK_SPACE));
        } else {
            element.sendKeys(Keys.chord(Keys.COMMAND, "a", Keys.BACK_SPACE));
        }
    }
    public static void writeTextAfterElementLoad(WebElement element, String text) {
        try{
            Thread.sleep(2000);
            element.sendKeys(text);
        }catch(InterruptedException ex){
            LOGGER.error(ex.toString());
        }
    }
    public static void quitDriver(WebDriver driver){
        if(driver!=null){
        driver.quit();
        }
    }

    public static boolean validateSearchForTextByColumnName(String text, String column, List<String> columnRowValues) {
        int size = columnRowValues.size();
        if (columnRowValues == null || size == 0 || size == 1) {
            return true;
        } else {
            for (String value : columnRowValues) {
                if (!value.toLowerCase().contains(text.toLowerCase())) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean validateTables(WebDriver driver, String tableName, String tableHeaders, String xpath){
        List<WebElement> headers = driver.findElements(By.xpath(xpath));
        String headersConcatenated = "";
        for(WebElement element: headers){
            headersConcatenated = headersConcatenated + element.getText().trim() + ", ";
        }
        return (tableHeaders.equalsIgnoreCase(headersConcatenated.trim().substring(0, headersConcatenated.trim().length() - 1)));
    }

    public static void navigateBack(WebDriver driver){
        try{
            driver.navigate().back();
            Thread.sleep(1000);
        }catch (Exception ex){
            System.out.println(ex);
        }
    }

    public static void sendKeysWithWait(WebElement element, Keys keys, int sec) throws Exception {
        LOGGER.info("Wait some time for search results to load");
        int waitTime = 0;
        boolean isSent = false;
        while (waitTime <= sec) {
            try {
                element.sendKeys(keys);
                isSent = true;
                Thread.sleep(2000);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }
        if (!isSent) {
            LOGGER.error("Keys not sent after " + sec + " seconds\"");
            throw new RuntimeException("Keys not sent after " + sec + "seconds");
        }
    }

    public static boolean validateLink(WebDriver driver, String url) {
        return driver.getCurrentUrl().toLowerCase().contains(url.toLowerCase());
    }

    public static void switchToIFrame(WebDriver driver, WebElement element){
        driver.switchTo().frame(element);
    }

    public static void exitFromIFrame(WebDriver driver){
        driver.switchTo().defaultContent();
    }

    public static void clickOnDownloadWithWait(WebDriver driver, WebElement element, int sec) {
//    	LOGGER.info("Click "+element+" with "+sec+" wait");
        int waitTime = 0;
        boolean isClicked = false;

        while (waitTime <= sec) {
            try {
                Thread.sleep(3000);
                element.click();
                isClicked = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isClicked)
//        	LOGGER.error("Element not clickable after " + sec + "seconds");
            throw new RuntimeException("Element not clickable after " + sec + "seconds");
    }

    public static void clickOnPreviewWithWait(WebDriver driver, WebElement element, int sec, int threadTime) {
//    	LOGGER.info("Click "+element+" with "+sec+" wait");
        int waitTime = 0;
        boolean isClicked = false;

        while (waitTime <= sec) {
            try {
                Thread.sleep(threadTime);
                element.click();
                isClicked = true;
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
                waitTime++;
            }
        }

        if (!isClicked)
//        	LOGGER.error("Element not clickable after " + sec + "seconds");
            throw new RuntimeException("Element not clickable after " + sec + "seconds");
    }

    public static void switchToChildWindow(WebDriver driver){
        String currentHandle= driver.getWindowHandle();
		Set<String> handles=driver.getWindowHandles();
		for(String actual: handles) {
            if(!actual.equalsIgnoreCase(currentHandle)) {
                driver.switchTo().window(actual);
			}
		}
    }

    public static void closureOfAllNewlyOpenedTabs(WebDriver driver, String originalHandle){
//        for(String handle : driver.getWindowHandles()) {
//            if (!handle.equals(originalHandle)) {
//                driver.switchTo().window(handle);
//                driver.close();
//            }
//        }
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        for(int i = 1; i <= tabs.size() - 1; i++){
            driver.switchTo().window(tabs.get(i));
            driver.close();
        }
        driver.switchTo().window(originalHandle);
    }

    public static void navigateToLeftTab(WebDriver driver) {
        List<String> tabs = WebDriverUtils.getTabsList(driver);
        for (int i = tabs.size() - 1; i > 0; i--){
            if(tabs.get(i).equals(getCurrentWindowHandle(driver))){
                driver.switchTo().window(tabs.get(i - 1));
                break;
            }
        }
    }

    public static void navigateToOriginalAdminTab(WebDriver driver) {
        List<String> tabs = WebDriverUtils.getTabsList(driver);
        driver.switchTo().window(tabs.get(0));
    }

    public static void closeAllTabs(WebDriver driver){
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        for(int i = 1; i <= tabs.size() - 1; i++){
            driver.switchTo().window(tabs.get(i));
            driver.close();
        }
        driver.switchTo().window(tabs.get(0));
    }

    public static ExpectedCondition<Boolean> customWaitCondition(boolean condition){
        return new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver driver) {
                try {
                    return condition;
                } catch (WebDriverException var3) {
                    return null;
                }
            }

            public String toString() {
                return "Error";
            }
        };
    }
}

