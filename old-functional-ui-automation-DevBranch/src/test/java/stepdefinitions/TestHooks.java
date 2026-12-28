package stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.SkipException;

import java.util.Collection;

/**
 * Created by Lama on 2021-02-23.
 */
public class TestHooks extends TestBase{

    @Before
    public void SetupScenario(Scenario name) {
        //Code to restrict the execution of regression test cases in Production env
        String env = (String) context.getTestProperty("environment");;
        Collection<String> scenarioTags = name.getSourceTagNames();
        // TODO: Tag scenarios that shouldn't be run on prod independently to allow using an identifying tag for them since some sanity scenarios are repeated in regression files
        if (scenarioTags.contains("@regression")
                && (env.equalsIgnoreCase("prod"))){
            System.out.println("ATTEMPTED TO RUN A REGRESSION SCENARIO ON PRODUCTION, SKIPPING THE TEST");
            throw new SkipException("Test skipped");
        }

        LOGGER.info("========Before Scenario===========");
        LOGGER.info("Name : " + name.getName());
        System.out.println("========Before Scenario===========");
        System.out.println("Name : " + name.getName());
        scenario = name;

        if(scenarioTags.contains("@useAdminDriver")){
            setTestVariable("__platform", "admin");
        }
        if(scenarioTags.contains("@useSubscriberDriver")){
            setTestVariable("__platform", "subscriber");
        }
        if(scenarioTags.contains("@useResponderDriver")){
            setTestVariable("__platform", "responder");
        }


    }


    @After
    public void tearDownScenario(Scenario name){
        LOGGER.info("========After Scenario===========");
        LOGGER.info("Name : " + name.getName());
        LOGGER.info(name.getSourceTagNames());

        System.out.println("========After Scenario===========");
        System.out.println("Name : " + name.getName());
        System.out.println(name.getSourceTagNames());

        if(name.isFailed()){
            //------------------------- Attaching Screen shot in the Report -------------------------
            try {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                name.attach(screenshot, "image/png", name.getName());
            }catch(Exception e){
                LOGGER.error("WARNING. Failed to take screenshot with following exception : "+e.getMessage());
                name.log("WARNING. Failed to take screenshot with following exception : "+e.getMessage());
            }
        }
    }
}
