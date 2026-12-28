package managers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TestManager {
    public static Logger LOGGER = LogManager.getLogger(TestManager.class);
    private static final ThreadLocal<TestContext> testContext = new ThreadLocal<>();
    public static TestContext getTestContext(){
        if(testContext.get()==null){
            testContext.set(new TestContext());
        }
        return testContext.get();
    }
    public static void setTestContext(TestContext context){
        testContext.set(context);
    }

}
