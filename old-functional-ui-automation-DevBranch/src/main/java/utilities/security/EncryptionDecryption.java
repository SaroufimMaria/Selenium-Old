package utilities.security;

public class EncryptionDecryption {

    Cryptography cryptography;

    public EncryptionDecryption() {
        cryptography = new AES();
    }

    public String encrypt(String data) {
        try {
            return cryptography.encrypt(data);
        } catch (Exception ex) {
            return data;
        }
    }

    public String decrypt(String data) {
        try {
            return cryptography.decrypt(data);
        } catch (Exception ex) {
            return data;
        }
    }
}