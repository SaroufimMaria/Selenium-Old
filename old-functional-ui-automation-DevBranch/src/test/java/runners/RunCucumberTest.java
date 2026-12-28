package runners;

import driver.DriverManager;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import managers.PropertiesManager;
import managers.TestManager;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions"},
        plugin = {"pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"},
        tags = "@dev"
)

public class RunCucumberTest extends AbstractTestNGCucumberTests {
    @BeforeClass
    public void initializeTestProperties(ITestContext testContext){
        String environment = testContext.getCurrentXmlTest().getParameter("environment");
        // if environment is not specified in the TestNG xml, use the configuration.properties file
        environment = environment==null ? PropertiesManager.configuration.getProperty("environment") : environment;
        // if browser is not specified in the TestNG xml, use the configuration.properties file
        String browser = testContext.getCurrentXmlTest().getParameter("browser");
        browser = browser==null ? PropertiesManager.configuration.getProperty("browser") : browser;

        String headlessProperty = testContext.getCurrentXmlTest().getParameter("headless");
        headlessProperty = headlessProperty == null ? PropertiesManager.configuration.getProperty("headless") : headlessProperty;
        boolean headless = Boolean.parseBoolean(headlessProperty);


        String maximizeWindowProperty = testContext.getCurrentXmlTest().getParameter("maximizedWindow");
        maximizeWindowProperty = maximizeWindowProperty == null ? PropertiesManager.configuration.getProperty("windowMaximize") : maximizeWindowProperty;
        boolean maximizeWindow = Boolean.parseBoolean(maximizeWindowProperty);

        String implicitWaitDuration = testContext.getCurrentXmlTest().getParameter("implicitWait");
        implicitWaitDuration = implicitWaitDuration == null ? PropertiesManager.configuration.getProperty("implicitWait") : implicitWaitDuration;
        String explicitWaitDuration = testContext.getCurrentXmlTest().getParameter("explicitWait");
        explicitWaitDuration = explicitWaitDuration == null ? PropertiesManager.configuration.getProperty("explicitWait") : explicitWaitDuration;

        if (environment == null || environment.isBlank()){
            environment = "web-qa"; // default environment to web-qa if nothing is specified in the TestNG xml or the configuration.properties
        }
        if(browser==null || browser.isBlank()){
            browser = "chrome"; // default browser to chrome if nothing is specified in the TestNG xml or the configuration.properties
        }
        // temporarily set to 10 on dev until refactor is done:
        if (implicitWaitDuration == null){
            implicitWaitDuration = "10"; // default implicit wait to 10 seconds if it's not specified in the TestNG xml or the configuration.properties
        }
        if (explicitWaitDuration == null){
            explicitWaitDuration = "60"; // default explicit wait to 60 seconds if it's not specified in the TestNG xml or the configuration.properties
        }

        // Store test properties
        System.out.println("Executing on environment: "+environment);
        TestManager.getTestContext().setTestProperty("environment", environment.trim());
        System.out.println("Executing tests using the "+browser+" browser.");
        TestManager.getTestContext().setTestProperty("browser", browser.trim());
        System.out.println("Executing tests using headless mode? "+ headless);
        TestManager.getTestContext().setTestProperty("headless", headless);
        System.out.println("Executing tests using a maximized window? "+maximizeWindow);
        TestManager.getTestContext().setTestProperty("maximizeWindow", maximizeWindow);
        System.out.println("Executing tests using implicit wait duration = "+implicitWaitDuration+" seconds.");
        TestManager.getTestContext().setTestProperty("implicitWait", Integer.valueOf(implicitWaitDuration));
        System.out.println("Executing tests using explicit wait duration = "+explicitWaitDuration+" seconds.");
        TestManager.getTestContext().setTestProperty("explicitWait", Integer.valueOf(explicitWaitDuration));
    }
    @AfterClass
    public void tearDownDriver(){
        DriverManager.closeDrivers();
    }
}

