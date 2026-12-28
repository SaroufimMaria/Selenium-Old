package stepdefinitions.admin;

import io.cucumber.java.en.And;
import models.CrowdsIdAndNameModel;
import org.testng.Assert;
import stepdefinitions.TestBase;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import utilities.MiscUtilities;

import java.util.ArrayList;
import java.util.List;

public class ArchiveCrowdsRegressionSteps extends TestBase{

    public static String selectedCrowdId;
    public static String selectedCrowdName;

    List<CrowdsIdAndNameModel> crowdsIDName = new ArrayList<>();

    @Given("user clicks on archive crowd button")
    public void user_clicks_on_archive_crowd_button() {
        archiveCrowdPage.clickArchiveCrowdButton();
    }

    @When("user enters {string} in archive crowd field")
    public void user_enters_in_archive_crowd_field(String text) {
        archiveCrowdPage.enterCrowdID(text);
    }

    @When("user clicks on submit button to archive crowd")
    public void user_clicks_on_submit_button_to_archive_crowd() throws Exception{
        archiveCrowdPage.clickSubmitArchiveCrowdButton();
    }

    @Then("crowd archive error is displayed")
    public void crowd_archive_error_is_displayed() {
        Assert.assertTrue(archiveCrowdPage.archiveCrowdErrorMessageDisplayed(), "Crowd archive error is not displayed");
    }

    @When("user clicks on cancel to close archive crowd modal")
    public void user_clicks_on_cancel_to_close_archive_crowd_modal() {
        archiveCrowdPage.clickCancelArchiveCrowdButton();
    }

    @Given("user searches for crowd {string}")
    public void user_searches_for_crowd(String text) {
        archiveCrowdPage.searchForCrowd(text);
    }

    @When("user selects crowds of subscription {string}")
    public void user_selects_crowds_of_subscription(String subscriptionName) {
        crowdsIDName = archiveCrowdPage.returnCrowdsWithIDFromSubscriptionName(subscriptionName);
        CrowdsIdAndNameModel selectedModel = MiscUtilities.getRandomCrowdValue(crowdsIDName);
        selectedCrowdName = selectedModel.getName().trim();
        selectedCrowdId = selectedModel.getId().trim();
        System.out.println("selectedCrowdId: " + selectedCrowdId + " → " + "selectedCrowdName: " + selectedCrowdName);
    }

    @When("user enters a randomly selected crowd id")
    public void user_enters_a_randomly_selected_crowd_id() {
        archiveCrowdPage.enterCrowdID(selectedCrowdId);
    }

    @When("user clicks on {string} to confirm crowd archiving")
    public void user_clicks_on_to_confirm_crowd_archiving(String text) {
        archiveCrowdPage.clickConfirmArchive();
    }

    @When("user clicks on {string} span")
    public void user_clicks_on_span(String text) {
        archiveCrowdPage.clickNewSurveyButton();
    }

    @When("user enters {string} to be created")
    public void user_enters_to_be_created(String text) {
        archiveCrowdPage.enterSurveyName(text);
    }

    @When("user clicks on submit button to create survey")
    public void user_clicks_on_submit_button_to_create_survey() {
        archiveCrowdPage.clickCreateSurveySubmit();
    }

    @Then("user in on the {string} tab")
    public void user_in_on_the_tab(String text) {
        Assert.assertTrue(archiveCrowdPage.isOnCrowdTab(), "User is not on " + text + " tab");
    }

    @Given("user enters crowd name or id in search field")
    public void user_enters_crowd_name_or_id_in_search_field() {
        archiveCrowdPage.searchForCrowdInSubscriberApp(selectedCrowdId);
    }

    @Then("{string} message is displayed")
    public void message_is_displayed(String string) {
        Assert.assertTrue(archiveCrowdPage.noSubscriberCrowdsFound(), "Crowds were found when searching for crowd id: " + selectedCrowdId + " or crowd name: " + selectedCrowdName);
    }

    @Given("user searches for archived crowd")
    public void user_searches_for_archived_crowd() {
        archiveCrowdPage.searchForCrowd(selectedCrowdName);
    }

    @Then("{string} should be displayed")
    public void should_be_displayed(String string)  throws Exception{
        Assert.assertTrue(archiveCrowdPage.noAdminCrowdsFound(), "Crowds were found when searching for crowd id: " + selectedCrowdId + " or crowd name: " + selectedCrowdName);
    }

    @Given("users navigates to {string}")
    public void users_navigates_to(String url) throws Exception{
        archiveCrowdPage.navigateToURL(url, "toReplace", selectedCrowdId);
    }

    @And("user switches to main tab")
    public void userSwitchesToMainTab() {
        archiveCrowdPage.switchToMainTab();
    }

    @Then("subscriber app {string} is displayed")
    public void subscriberAppIsDisplayed(String arg0) {
        Assert.assertTrue(archiveCrowdPage.isSubscriberAppErrorDisplayed(), arg0 + " is not displayed");
    }

    @When("user select {string} from choose account page")
    public void userSelectFromChooseAccountPage(String subscriptionName) {
        archiveCrowdPage.navigateToNextTab();
        archiveCrowdPage.selectSubscription(subscriptionName);
    }

    @Given("users navigates to subscriber {string}")
    public void usersNavigatesToSubscriber(String arg0) {
        archiveCrowdPage.navigateToSubscriberURL(arg0, "toReplace", selectedCrowdId);
    }

    @Then("admin archived message {string} is displayed")
    public void adminArchivedMessageIsDisplayed(String arg0) {
        Assert.assertTrue(archiveCrowdPage.isAdminErrorDisplayed(), "Monolith crowd error is not displayed");Assert.assertTrue(archiveCrowdPage.isAdminErrorDisplayed(), "Monolith crowd error is not displayed");
    }
}
