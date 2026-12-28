package utilities.security;

import managers.PropertiesManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;

public class KeyGenerator {
    protected final static Logger LOGGER = LogManager.getLogger(KeyGenerator.class);

    protected KeyGenerator() {

    }

    protected byte[] getKeyByte() throws IOException {
        String encryptionKey = System.getProperty("keysPath");
        if(encryptionKey == null || encryptionKey.length()==0){
            LOGGER.warn("SALT/KEY FILE path not provided. Reading from configuration file");
            encryptionKey = PropertiesManager.configuration.getProperty("keysPath");
        }
        return SecurityUtilities.readKey(encryptionKey);
    }

    protected String getSalt() throws IOException {
        String encryptionSalt = System.getProperty("keysPath");
        if(encryptionSalt == null || encryptionSalt.length()==0){
            LOGGER.warn("SALT/KEY FILE path not provided. Reading from configuration file");
            encryptionSalt = PropertiesManager.configuration.getProperty("keysPath");
        }
        return SecurityUtilities.readSalt(encryptionSalt);
    }
}