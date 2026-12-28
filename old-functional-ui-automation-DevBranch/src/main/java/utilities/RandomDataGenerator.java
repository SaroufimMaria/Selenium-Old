package utilities;
import java.util.Calendar;
import java.util.Random;

public class RandomDataGenerator {

    static Random random = new Random();
    public static String getRandomNumericString(int size){

        // Generate a random 10-digit string
        StringBuilder stringBuilder = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            int digit = random.nextInt(10); // Generate a random digit (0-9)
            stringBuilder.append(digit);
        }
        return stringBuilder.toString();
    }
    public static String getRandomTextString(int minLength, int maxLength){
        // Define the allowed characters for the random string
        String allowedCharacters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        // Generate a random length for the string between minLength and maxLength
        int length = random.nextInt(maxLength - minLength + 1) + minLength;

        // Generate the random string
        StringBuilder stringBuilder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(allowedCharacters.length());
            char randomChar = allowedCharacters.charAt(randomIndex);
            stringBuilder.append(randomChar);
        }
        return stringBuilder.toString();
    }
    public static String getRandomYear(){

        // Get the current year
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        // Generate a random year between 1900 and the current year
        int minYear = 1900;
        int randomYear = random.nextInt(currentYear - minYear + 1) + minYear;
        return String.valueOf(randomYear);
    }
    public static String getPhoneNumber(){
        StringBuilder phoneNumber = new StringBuilder();
        // Generate the area code
        int areaCode = random.nextInt(898) + 100; // Exclude 800, 900, and 888 area codes
        phoneNumber.append("1").append(areaCode);
        // Generate the first three digits
        int prefix = random.nextInt(899) + 100;
        phoneNumber.append(prefix);
        // Generate the last four digits
        int suffix = random.nextInt(10000);
        phoneNumber.append(suffix);
        return phoneNumber.toString();
    }
    public static String getRandomEmail(){
        String [] validTLD = {".com", ".net", ".org"};
        StringBuilder email = new StringBuilder();
        String emailName = String.format("AutomationEmail_%s",System.currentTimeMillis());
        email.append(emailName);
        email.append("@");
        String domainName = getRandomTextString(4, 14);
        email.append(domainName);
        String TLD = validTLD[random.nextInt(validTLD.length-1)];
        email.append(TLD);
        return email.toString();
    }
    public static int getRandomIntegerNumber(int max){
        return random.nextInt(max);
    }
}
