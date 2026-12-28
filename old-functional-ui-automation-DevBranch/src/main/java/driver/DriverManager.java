package driver;

import managers.TestManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ThreadGuard;

public class DriverManager {

    public static Logger LOGGER = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> adminDriver = new ThreadLocal<>();
    private static final ThreadLocal<WebDriver> subscriberDriver = new ThreadLocal<>();
    private static final ThreadLocal<WebDriver> responderDriver = new ThreadLocal<>();
    public static WebDriver getWebDriver(){
        String platform = (String) TestManager.getTestContext().getTestVariable("__platform");
        platform = platform == null ? "" : platform;
        return switch (platform.toLowerCase()) {
            case "admin" -> getAdminDriver();
            case "subscriber" -> getSubscriberDriver();
            case "responder" -> getResponderDriver();
            default -> null;
        };
    }
    public static WebDriver getAdminDriver(){
        if(adminDriver.get() == null){
            String chosenBrowser = (String) TestManager.getTestContext().getTestProperty("browser");
            LOGGER.info("Setting up "+chosenBrowser+"'s web driver!");
            WebDriver newDriver = ThreadGuard.protect(BrowserFactory.getWebDriver(chosenBrowser));
            if ((boolean) TestManager.getTestContext().getTestProperty("maximizeWindow"))
                newDriver.manage().window().maximize();
            adminDriver.set(newDriver);
        }
        return adminDriver.get();
    }
    public static WebDriver getSubscriberDriver(){
        if(subscriberDriver.get() == null){
            String chosenBrowser = (String) TestManager.getTestContext().getTestProperty("browser");
            LOGGER.info("Setting up "+chosenBrowser+"'s web driver!");
            WebDriver newDriver = ThreadGuard.protect(BrowserFactory.getWebDriver(chosenBrowser));
            if ((boolean) TestManager.getTestContext().getTestProperty("maximizeWindow"))
                newDriver.manage().window().maximize();
            subscriberDriver.set(newDriver);
        }
        return subscriberDriver.get();
    }

    public static WebDriver getResponderDriver(){
        if(responderDriver.get() == null){
            String chosenBrowser = (String) TestManager.getTestContext().getTestProperty("browser");
            LOGGER.info("Setting up "+chosenBrowser+"'s web driver!");
            WebDriver newDriver = ThreadGuard.protect(BrowserFactory.getWebDriver(chosenBrowser));
            if ((boolean) TestManager.getTestContext().getTestProperty("maximizeWindow"))
                newDriver.manage().window().maximize();
            responderDriver.set(newDriver);
        }
        return responderDriver.get();
    }
    public static void nullifyDriver(){
        adminDriver.set(null);
        subscriberDriver.set(null);
        responderDriver.set(null);
    }
    public static void closeDrivers(){
        if(adminDriver.get() != null){
            adminDriver.get().quit();
        }
        if(subscriberDriver.get() != null){
            subscriberDriver.get().quit();
        }
        if(responderDriver.get() != null){
            responderDriver.get().quit();
        }
        nullifyDriver();
    }
}
