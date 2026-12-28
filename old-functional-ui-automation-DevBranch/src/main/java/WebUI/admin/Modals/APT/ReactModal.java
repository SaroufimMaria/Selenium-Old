package WebUI.admin.Modals.APT;

import WebUI.AdminUI;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

// This class is for the react modal used across the different actions in the APT panelist view
// The same modal is used for confirmation on the attributes page
public class ReactModal extends AdminUI {
    // TODO: Add the locators for the close button, header, and other common parts in this component to be used later
    By reactModalOverlay = By.cssSelector("div.ReactModal__Overlay");
    By reactModalContainer = By.cssSelector("div.ReactModal__Content");

    By submitButtonLocator = By.cssSelector("span.react-modal-footer-actions button.btn.submit");
    By cancelButtonLocator = By.cssSelector("span.react-modal-footer-actions button.btn.cancel");

    public boolean isModalPresent() {
        try {
            return driver.findElement(reactModalOverlay).isDisplayed() && driver.findElement(reactModalContainer).isDisplayed();
        }catch (Exception e){
            return false;
        }
    }

    public WebElement getReactModalContainer(){
        return findElement(reactModalContainer);
    }
    public void reactModalClickSubmit(){
        clickElement(submitButtonLocator);
    }
    public void submitModal(){
        reactModalClickSubmit();
    }
    public void reactModalClickCancel(){
        clickElement(cancelButtonLocator);
    }
    public void cancelModal(){
        reactModalClickCancel();
    }
}
