package utilities.security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.Key;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class AES extends Cryptography {

    private static final String ALGORITHM = "AES";
    private static byte[] keyValue;
    private static final int ITERATIONS = 1;

    public static Logger LOGGER = LogManager.getLogger(AES.class);
    /**
     * For encryption job
     *
     * @param value value To be Encrypt
     * @return
     * @throws Exception
     */

    public String encrypt(String value) throws Exception {

        String salt = new KeyGenerator().getSalt();
        Key key = generateKey();
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.ENCRYPT_MODE, key);

        String valueToEnc = null;
        String eValue = value;
        for (int i = 0; i < ITERATIONS; i++) {
            valueToEnc = salt + eValue;
            byte[] encValue = c.doFinal(valueToEnc.getBytes());

            //   eValue = new BASE64Encoder().encode(encValue);
            eValue = Base64.getEncoder().encodeToString(encValue);
        }
        return eValue;
    }

    /**
     * For decryption
     *
     * @param value value To be Decrypt
     * @return
     * @throws Exception
     */
    public String decrypt(String value){
        try {
            String salt = new KeyGenerator().getSalt();
            Key key = generateKey();
            Cipher c = Cipher.getInstance(ALGORITHM);
            c.init(Cipher.DECRYPT_MODE, key);

            String dValue = null;
            String valueToDecrypt = value;
            for (int i = 0; i < ITERATIONS; i++) {
                //  byte[] decordedValue = new BASE64Decoder().decodeBuffer(valueToDecrypt);
                byte[] decordedValue = Base64.getDecoder().decode(valueToDecrypt);
                byte[] decValue = c.doFinal(decordedValue);
                dValue = new String(decValue).substring(salt.length());
                valueToDecrypt = dValue;
            }
            return dValue;
        }catch (Exception e){
            LOGGER.info("Failed to decrypt the required value!");
            return "";
        }
    }

    /**
     * Build Key instance
     *
     * @return
     * @throws Exception
     */
    private static Key generateKey() throws Exception {
        keyValue = new KeyGenerator().getKeyByte(); //return GlobalVars.key
        Key key = new SecretKeySpec(keyValue, ALGORITHM);
        return key;
    }
}