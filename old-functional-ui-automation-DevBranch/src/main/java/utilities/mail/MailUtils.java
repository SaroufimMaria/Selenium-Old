package utilities.mail;

import jakarta.mail.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class MailUtils {

    public static boolean validateMail(String date, String hostKey, String host, String portKey, String port, String enabledKey, String enabled, String storeV, String folder, String user, String password, String subject) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("YYY-MM-dd");
            //create properties field
            Properties properties = new Properties();

            properties.put(hostKey, host);
            properties.put(portKey, port);
            properties.put(enabledKey, enabled);
            Session emailSession = Session.getDefaultInstance(properties, null);

            //create the POP3 store object and connect with the pop server
            Store store = emailSession.getStore(storeV);

            store.connect(host, user, password);

            //create the folder object and open it
            Folder emailFolder = store.getFolder(folder);
            emailFolder.open(Folder.READ_ONLY);
            Message[] messages = emailFolder.getMessages();

            for (int i = messages.length - 1; i >= 0; i--) {
                Message message = messages[i];
                String mailSentDt = sdf.format(message.getSentDate());
                if(message.getSubject().toLowerCase().equals(subject.toLowerCase()) && (mailSentDt.equals(date))){
                    message.setFlag(Flags.Flag.DELETED, true);
                    return true;
                }
                else if(!mailSentDt.equals(date)){
                    return false;
                }
            }
            emailFolder.close(false);
            store.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
