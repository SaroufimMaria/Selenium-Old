package driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import managers.PropertiesManager;
import managers.TestContext;
import managers.TestManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.devicefarm.DeviceFarmClient;
import software.amazon.awssdk.services.devicefarm.model.CreateTestGridUrlRequest;
import software.amazon.awssdk.services.devicefarm.model.CreateTestGridUrlResponse;
import utilities.security.AES;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class BrowserFactory {
    // useless:
    private static WebDriver adminDriver;

    private static URL testGridUrl;

    public static Logger LOGGER = LogManager.getLogger(DriverManager.class);

    public static String downloadDirectory = System.getProperty("user.dir")+ File.separator+"target"+File.separator+"downloads";

    // TODO: Review if there's a better approach for setting up device farm when we get to work on that part.
    private static URL openDeviceFarmConnection() {
        LOGGER.info("Open connection to AWS Device farm with encrypted credentials");
        String myProjectARN = "arn:aws:devicefarm:us-west-2:591636224332:testgrid-project:5e5456db-45ca-42d8-915f-e19e514caae8";
        AES aes = new AES();
        Properties props = System.getProperties();
        try {
            props.setProperty("aws.accessKeyId", aes.decrypt("Zwjqjy91GtcxZZ1wLy1bexi7mcDA4SOYlNVEWULWRNk="));
            props.setProperty("aws.secretAccessKey", aes.decrypt("c2gUxNsUh+w2bac42vpFHTVqMpnLDt+gF0uHgM1QXRha0os/AFUQkmXV9Shty+S5"));

        } catch (Exception e) {
            e.printStackTrace();
        }
        DeviceFarmClient client = DeviceFarmClient.builder().region(Region.US_WEST_2).build();

        CreateTestGridUrlRequest request = CreateTestGridUrlRequest.builder().expiresInSeconds(10000).projectArn(myProjectARN).build();
        CreateTestGridUrlResponse response = client.createTestGridUrl(request);
        try {
            testGridUrl = new URL(response.url());
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }

        return testGridUrl;
    }

    private static WebDriver getRemoteDriver() {
        if (testGridUrl == null)
            testGridUrl = openDeviceFarmConnection();
        WebDriver driver = null;

        DesiredCapabilities desiredCapabilities = new DesiredCapabilities();
        desiredCapabilities.setCapability("browserName", (String) TestManager.getTestContext().getTestProperty("browser"));
        desiredCapabilities.setCapability("browserVersion", "latest");
        // TODO: Handle platform using a better approach when we get to set up a device farm
        desiredCapabilities.setCapability("platform",  System.getProperty("platform"));
        driver = new RemoteWebDriver(testGridUrl, desiredCapabilities);
        if (PropertiesManager.configuration.getProperty("windowMaximize").equals("true"))
            driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis((int) TestManager.getTestContext().getTestProperty("implicitWait")));

        return driver;
    }
    // TODO: implement a more reasonable approach for defining run location for the driver
    public static String getRunLocation() {
        String runOn = System.getProperty("runOn");
        if (runOn == null) {
            LOGGER.info("No run location is defined in System Property. Reading from config file");
            runOn = PropertiesManager.configuration.getProperty("runOn");
        }
        return runOn;
    }
    public static WebDriver getWebDriver(String browserName){
        LOGGER.info("Initializing web driver for the "+ browserName + " browser");
        WebDriver driver = null;
        if (browserName.equalsIgnoreCase("chrome")){
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver(getChromeOptions());
        }
        if (browserName.equalsIgnoreCase("firefox")){
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver(getFirefoxOptions());
        }
        if (driver == null){
            return null;
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis((int) TestManager.getTestContext().getTestProperty("implicitWait")));
        if (PropertiesManager.configuration.getProperty("windowMaximize").equals("true"))
            driver.manage().window().maximize();
        return driver;
    }

    public static ChromeOptions getChromeOptions(){
        Map<String, Object> prefs = new HashMap<String, Object>();
        prefs.put("profile.content_settings.exceptions.automatic_downloads.*.setting", 1 );
        prefs.put("profile.default_content_settings.popups", 0);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("download.default_directory", downloadDirectory);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.setExperimentalOption("excludeSwitches",new String[] {"enable-automation"}); // useless preference that shows the browser as a regular browser
        if ((boolean) TestManager.getTestContext().getTestProperty("headless")){
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-notifications");
        options.addArguments("--ignore-certificate-errors");
        return options;
    }

    public static FirefoxOptions getFirefoxOptions(){
        FirefoxProfile profile = new FirefoxProfile();
        profile.setPreference("security.sandbox.content.level", 5);
        profile.setPreference("browser.cache.disk.enable", false);
        profile.setPreference("browser.cache.memory.enable", false);
        profile.setPreference("browser.cache.offline.enable", false);
        profile.setPreference("network.http.use-cache", false);
        profile.setPreference("browser.download.folderList", 2);
        profile.setPreference("browser.download.dir", downloadDirectory);
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk", "application/vnd.ms-excel");
        profile.setPreference("pdfjs.disabled", true);
        FirefoxOptions options = new FirefoxOptions();
        options.setProfile(profile);
        if ((boolean) TestManager.getTestContext().getTestProperty("headless")){
            options.addArguments("-headless");
        }
        return options;
    }
}
