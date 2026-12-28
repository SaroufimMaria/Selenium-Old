package utilities.security;

public abstract class Cryptography {

    protected Cryptography() {
    }

    /**
     * For encryption
     *
     * @param valueToEncrypt
     * @param args
     * @return
     * @throws Exception
     */
    public abstract String encrypt(String valueToEncrypt) throws Exception;

    /**
     * For decryption
     *
     * @param valueToDecrypt
     * @param args
     * @return
     * @throws Exception
     */
    public abstract String decrypt(String valueToDecrypt) throws Exception;
}
