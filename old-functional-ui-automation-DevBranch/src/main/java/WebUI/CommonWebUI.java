package WebUI;

import managers.PageObjectManager;
import managers.TestManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.Random;

//TODO: Rewrite this file to move the react dropdown methods to a UI component class. This todo is only if we reach a dead end where we need to do that, or we got a buffer for the required effort
public class CommonWebUI extends PageObjectManager {

    // Custom React drop down
    By reactDropdownLocator = By.xpath(".//div[contains(@class,'container')]");
    // common Dropdown components
    By reactDropDownControlComponentLocator = By.xpath(".//div[contains(@class,'control')]");
    By selectMenuToggleIconLocator = By.xpath(".//*[contains(@class,'indicatorContainer') or contains(@class,'Select-arrow-zone')][last()]"); // in multi select, there will be 2 icons, the first one is an x to cancel selections
    @FindBy(xpath = "//div[contains(@class,'menu')]//div[contains(@class,'option')]")
    List<WebElement> optionsList;
    String optionToSelect = "//div[contains(@class,'menu')]//div[contains(@class,'option')][contains(.,'%s')]";
    // // Custom React dropdown - Single select element locators:
    By singleSelectSelectedOption = By.xpath(".//*[contains(@class,'singleValue') or contains(@class,'Select-value-label')]");
    By placeHolderLocator = By.xpath(".//div[contains(@class,'placeholder')]");
    // // Custom React dropdown - Multiselect element locators:
    By multiSelectSelectedOptions = By.xpath(".//div[contains(@class,'multiValue')]");
    By removeMultiSelectSelectedOption = By.xpath("./div[contains(@aria-label,'Remove')]");
    By multiSelectCheckBoxes = By.xpath(".//input[@type='checkbox']");

    // Attributes:
    By attributeInputFieldLocator = By.xpath(".//span[@class='input-container']//input");
    By checkIconLocator = By.xpath(".//i[contains(@class,'im-check')][contains(@class,'check-icon')]");
    By attributeErrorMessageLocator = By.xpath(".//p[contains(@class,'attribute-error-message')]");

    // Common attribute components:
    public WebElement getAttributeInput(WebElement attribute){
        return attribute.findElement(attributeInputFieldLocator);
    }
    public String getInputAttributeType(WebElement attribute){
        WebElement inputField = getAttributeInput(attribute);
        String inputType = inputField.getAttribute("type");
        return switch (inputType) {
            case "basic", "text" -> "TextInput";
            case "number" -> "NumericInput";
            case "password" -> "Password";
            case "tel" -> "Telephone";
            default -> "Unknown";
        };
    }

    public boolean isAttributeValueValid(WebElement attribute){
        try{
            attribute.findElement(checkIconLocator);
            return true;
        }catch (Exception e){
            return false;
        }
    }
    public boolean isAttributeInError(WebElement attribute){
        try{
            attribute.findElement(attributeErrorMessageLocator);
            return true;
        }catch(Exception e){
            return false;
        }
    }
    public boolean isDropdownOptionSelected(WebElement reactDropdown){
        try{
            reactDropdown.findElement(placeHolderLocator);
            return false;
        }catch(Exception e){
            return true;
        }
    }

    // Dropdowns:
    public WebElement getReactDropdown(WebElement parentWebElement){
        return parentWebElement.findElement(reactDropdownLocator);
    }
    public boolean isReactDropdownEnabled(WebElement reactDropdown){
        WebElement dropdownControlComponent = reactDropdown.findElement(reactDropDownControlComponentLocator);
        try{
            return !Boolean.parseBoolean(dropdownControlComponent.getAttribute("aria-disabled"));
        }catch (Exception e){
            System.out.println(e);
            return true;
        }
    }
    public boolean isReactDropdownMultiSelect(WebElement reactDropdown){
        toggleReactDropdown(reactDropdown);
        wait.until(ExpectedConditions.visibilityOfAllElements(optionsList));
        try{
            optionsList.get(0).findElement(multiSelectCheckBoxes);
            toggleReactDropdown(reactDropdown);
            return true;
        }catch(Exception e){
            toggleReactDropdown(reactDropdown);
            return false;
        }
    }
    public void toggleReactDropdown(WebElement reactDropdown){
        clickElement(reactDropdown.findElement(selectMenuToggleIconLocator));
    }

    // pass the web element with the class ending with 'container'
    public String reactSingleSelectDropdownSelectByText(WebElement reactDropdown, String optionToChoose){
        for(int i = 0; i < 3; i++) {
            if(isDropdownOptionSelected(reactDropdown)){
                String selectedOption = getReactSingleSelectDropdownSelection(reactDropdown);
                if(selectedOption.contains(optionToChoose))
                    return selectedOption;
            }
            toggleReactDropdown(reactDropdown);
            wait.until(ExpectedConditions.visibilityOfAllElements(optionsList));
            WebElement chosenOption = reactDropdown.findElement(By.xpath(String.format(optionToSelect, optionToChoose)));
            clickElement(chosenOption);
        }
        return null;
    }
    public String reactSingleSelectDropdownSelectRandomChoice(WebElement reactDropdown){
        if(isReactDropdownEnabled(reactDropdown)) {
            String selectedOption = null;
            toggleReactDropdown(reactDropdown);
            wait.until(ExpectedConditions.visibilityOfAllElements(optionsList));
            Random random = new Random();
            int randomOptionIndex = random.nextInt(optionsList.size()-1);
            WebElement chosenOption = optionsList.get(randomOptionIndex);
            selectedOption = getWebElementText(chosenOption);
            clickElement(chosenOption);
            return selectedOption;
        }
        return getReactSingleSelectDropdownSelection(reactDropdown);
    }
    public String reactMultiSelectDropdownSelectRandomChoice(WebElement attribute){
        WebElement reactDropdown = getReactDropdown(attribute);
        if(isReactDropdownEnabled(reactDropdown)){
            toggleReactDropdown(reactDropdown);
            Random random = new Random();
            while(!isAttributeValueValid(attribute)){
                int randomOptionIndex = random.nextInt(optionsList.size()-1);
                WebElement chosenOption = optionsList.get(randomOptionIndex);
                if (!chosenOption.findElement(multiSelectCheckBoxes).isSelected()){
                    clickElement(chosenOption);
                }
            }
            toggleReactDropdown(reactDropdown);
        }
        return getReactMultiSelectDropdownSelections(reactDropdown);
    }
    public String getReactSingleSelectDropdownSelection(WebElement reactDropdown){
        WebElement singleSelectSelectedChoice = reactDropdown.findElement(singleSelectSelectedOption);
        return getWebElementText(singleSelectSelectedChoice);
    }
    public String getReactMultiSelectDropdownSelections(WebElement reactDropdown){
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(multiSelectSelectedOptions));
        List<WebElement> chosenMultiSelectOptions = reactDropdown.findElements(multiSelectSelectedOptions);
        StringBuilder chosenOptions = new StringBuilder();
        chosenMultiSelectOptions.forEach(option->{
            chosenOptions.append(getWebElementText(option));
            if(!(chosenMultiSelectOptions.indexOf(option) == (chosenMultiSelectOptions.size()-1))){
                chosenOptions.append(", ");
            }
        });
        return chosenOptions.toString();
    }
    // pass the web element with the class ending with 'container'
    public void reactMultiSelectDropdownByText(WebElement reactDropdown, String[] elementsToSelect){
        if(isReactDropdownEnabled(reactDropdown)){
            toggleReactDropdown(reactDropdown);
            wait.until(ExpectedConditions.visibilityOfAllElements(optionsList));
            for(String optionToChoose: elementsToSelect){
                WebElement chosenOption = reactDropdown.findElement(By.xpath(String.format(optionToSelect,optionToChoose)));
                clickElement(chosenOption);
            }
            toggleReactDropdown(reactDropdown);
        }
    }
    public String selectDropdownAttribute(WebElement dropdown, String value) {
        String selectedValue = value;
        if (value.toLowerCase().contains("random")) {
            selectedValue = reactSingleSelectDropdownSelectRandomChoice(dropdown);
            LOGGER.info("Selecting random value for current dropdown!");
            LOGGER.info("Chosen value: " + selectedValue);
            // TODO: store the selected attribute value for later validations
            return selectedValue;
        }
        LOGGER.info("Selecting profession: " + value);
        selectedValue = reactSingleSelectDropdownSelectByText(dropdown, value);
        return selectedValue;
    }
}
