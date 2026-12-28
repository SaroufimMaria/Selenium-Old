package stepdefinitions.admin.ApolloPanelists;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import pageObjects.admin.ApolloPanelists.ApolloPanelistsAUSPage;
import stepdefinitions.TestBase;

public class AdminAdvancedUserSearchSteps extends TestBase {
    ApolloPanelistsAUSPage ausPage = new ApolloPanelistsAUSPage();

    @Given("user navigates to AUS {string} tab")
    public void switch_to_AUS_tab(String tabName){
        ausPage.switchToAUSCategoryTab(tabName);
    }
    @When("user applies the AUS filters")
    @When("user filters results")
    public void filter_results(){
        ausPage.filterResults();
    }
}
