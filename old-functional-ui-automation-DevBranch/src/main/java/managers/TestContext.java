package managers;


import driver.DriverManager;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

// This class will become the root of handling:
// 1- web drivers
// 2- dynamically storing and retrieving test data
// This class will be REQUIRED by ALL(or at least most) classes of the project in the future
public class TestContext {
    private Map<String, Object> environmentVariables = new HashMap<>();
    private Map<String, Object> testVariables = new HashMap<>();

    public void setTestProperty(String variableName, Object variable){
        environmentVariables.put(variableName, variable);
    }
    public Object getTestProperty(String variableName) {
        return environmentVariables.get(variableName);
    }
    public void setTestVariable(String variableName, Object variable){
        testVariables.put(variableName, variable);
    }
    public Object getTestVariable(String variableName){
        return testVariables.get(variableName);
    }

    public WebDriver getWebDriver() {
        return DriverManager.getWebDriver();
    }
}
