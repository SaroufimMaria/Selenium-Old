package WebUI.admin.Modals;

import managers.PageObjectManager;
import org.openqa.selenium.By;

public class ConfirmationDialogModal extends PageObjectManager {
    By dialogRootLocator = By.cssSelector("div.type-dialog[role='dialog'][aria-label='dialog']");
    
}
