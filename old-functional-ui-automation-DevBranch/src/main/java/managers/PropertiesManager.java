package managers;

import java.util.Properties;

public class PropertiesManager {
    static ConfigFileReader configFileReader = new ConfigFileReader();
    public static Properties configuration = configFileReader.getPropValues("configuration.properties");
}
