package WebUI.UIComponents;

import managers.PageObjectManager;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.assertj.core.api.Assertions.assertThat;

public class MaterialUICheckbox extends PageObjectManager {

    WebElement checkboxRoot;
    By checkboxInput = By.xpath(".//input[@type='checkbox']");
    By checkBoxMask = By.xpath(".//span[@class='input-mask']");

    public MaterialUICheckbox(WebElement checkboxContainer){
        checkboxRoot = checkboxContainer;
    }
    public MaterialUICheckbox(By checkboxContainerLocator){
        checkboxRoot = findElement(checkboxContainerLocator);
    }

    public void check(){
        if(!isChecked()){
            wait.until((driver)->checkboxRoot.findElement(checkboxInput).isEnabled());
            clickElement(checkboxRoot.findElement(checkBoxMask));
            wait.until((driver)-> isChecked());
        }
        assertThat(isChecked()).isTrue();
    }
    public void uncheck(){
        if(isChecked()) {
            wait.until((driver)->checkboxRoot.findElement(checkboxInput).isEnabled());
            clickElement(checkboxRoot.findElement(checkBoxMask));
            wait.until((driver)-> !isChecked());
        }
        assertThat(isChecked()).isFalse();
    }
    public boolean isChecked(){
        return checkboxRoot.findElement(checkboxInput).isSelected();
    }

}
