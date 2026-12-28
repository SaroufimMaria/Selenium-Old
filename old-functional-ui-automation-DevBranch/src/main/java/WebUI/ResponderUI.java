package WebUI;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ResponderUI extends CommonWebUI{

    By dropdownAttributeLabelLocator = By.xpath(".//p[@class='filter-title']");
    By inputAttributeLabelLocator = By.xpath(".//label[@class='basic-label']");
    By phoneNumberLabelLocator = By.xpath(".//label[@class='sibling-label']");

    public String getRegistrationAttributeType(WebElement attribute){
        try{
            LOGGER.info("Checking if attribute is a dropdown...");
            attribute.findElement(dropdownAttributeLabelLocator);
            LOGGER.info("Attribute is a dropdown!");
            // Detect whether it's a mutliselect or single select dropdown!
            WebElement currentAttributeDropdown = getReactDropdown(attribute);
            if(isReactDropdownMultiSelect(currentAttributeDropdown)){
                return "multiSelectDropdown";
            }
            return "singleSelectDropdown";
        }catch(Exception e){
            LOGGER.info("Attribute is not a dropdown!");
        }
        try{
            LOGGER.info("Checking if attribute is an input...");
            attribute.findElement(inputAttributeLabelLocator);
            LOGGER.info("Attribute is an input!");
            return "input";
        }catch (Exception e2){
            LOGGER.info("Attribute is not an input!");
        }
        try{
            LOGGER.info("Checking if attribute is phone number...");
            attribute.findElement(phoneNumberLabelLocator);
            LOGGER.info("Attribute is phone number!");
            return "PhoneNumber";
        }catch (Exception e){
            LOGGER.info("Attribute is not phone number");
        }
        return "Unknown";
    }
    public String getRegistrationAttributeErrorMessage(WebElement attribute){
        if (isAttributeInError(attribute)){
            return getWebElementText(attribute.findElement(attributeErrorMessageLocator));
        }
        return null;
    }
    public String getRegistrationAttributeLabel(WebElement attribute){
        String label;
        try{
            label = getWebElementText(attribute.findElement(dropdownAttributeLabelLocator));
            LOGGER.info("Current attribute label = "+ label);
            return label;
        }catch(Exception e){
            LOGGER.info("Attribute is not a dropdown!");
        }
        try{
            label = getWebElementText(attribute.findElement(inputAttributeLabelLocator));
            LOGGER.info("Current attribute label = "+ label);
            return label;
        }catch (Exception e2){
            return "";
        }
    }
}
