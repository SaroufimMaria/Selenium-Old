package managers;


import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.*;
import java.util.Properties;


/**
 * Created by Lama on 2021-01-21.
 */

public class ConfigFileReader {
    public static Logger LOGGER = LogManager.getLogger(ConfigFileReader.class);

    public Properties getPropValues(String propFileName) {
        Properties prop = new Properties();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(propFileName);
        try {
            LOGGER.info("Reading file '"+propFileName+"'...");
            prop.load(inputStream);
        } catch (IOException e) {
            LOGGER.error("Failed reading properties file '" + propFileName + "'!!");
            e.printStackTrace();
        }
        return prop;
    }
}
