package stepdefinitions.admin.Surveys;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import managers.PropertiesManager;
import org.testng.Assert;
import pageObjects.admin.Surveys.AdminSurveyOverview;
import stepdefinitions.TestBase;
import utilities.jsonFileReader.JSONFileReader;

public class AdminSurveysSteps extends TestBase {
    String subscriptionTest = "";
    AdminSurveyOverview adminSurveysOverviewPage;
    public AdminSurveysSteps(){
        adminSurveysOverviewPage = new AdminSurveyOverview();
    }
    @When("user clicks on filter survey")
    public void user_clicks_on_filter_survey(){
        adminSurveysPage.userClicksOnFilterSurvey();
    }

    @Then("the filter section is displayed")
    public void the_filter_section_is_displayed(){
        Assert.assertTrue(adminSurveysPage.filterSurveyDisplayed(), "Filter Surveys are NOT displayed");
    }

    @When("user enters {string} in subscription textfield in survey filter")
    public void user_enters_in_subscription_textfield_in_survey_filter(String subscriptionName) throws Exception {
        subscriptionTest = subscriptionName;
        adminSurveysPage.userEntersASubscriptionName(subscriptionName);
    }

    @When("user selects {string} option from survey status dropdown")
    public void user_selects_option_from_survey_status_dropdown(String statusOption) {
        adminSurveysPage.selectsSurveyStatusFilterOption(statusOption);
        Assert.assertTrue(adminSurveysPage.gettingStatusSorted(statusOption), "Type column is NOT sorted by " + statusOption);
    }

    @When("user selects {string} option from survey type dropdown")
    public void user_selects_option_from_survey_type_dropdown(String typeName) {
        adminSurveysPage.userSelectsATypeOption(typeName);
        adminSurveysPage.waitForLoading();
        Assert.assertTrue(adminSurveysPage.gettingTypeSorted(typeName), "Type column is NOT sorted by " + typeName);
    }

    @Then("a new survey list is displayed")
    public void a_new_survey_list_is_displayed() {
        System.out.println("survey list is ordered by " + subscriptionTest);
        Assert.assertTrue(adminSurveysPage.matchingSubscriptionEnteredInSubscriptionColumn(subscriptionTest), "Displayed Subscription list is not filter by " + subscriptionTest);
    }
    @Given("a survey earned a new completion")
    public void survey_completed_by_responder(){
        adminSurveysPage.closeAllTabs(); // close the tab of the subscriber
    }
    @When("user searches for test survey by id")
    public void user_searches_for_test_survey_id(){
        String testSurveyId = subscriberHomePage.getSurveyId();
        adminSurveysPage.searchForSurvey(testSurveyId);
    }
    @Then("the test survey status should be {string}")
    public void validate_test_survey_status(String status){
        String testSurveyId = subscriberHomePage.getSurveyId();
        String displayedStatus = adminSurveysPage.getSurveyStatus(testSurveyId);
        Assert.assertEquals(displayedStatus,status, "Failed to validate the expected test survey status!");
    }

    @Then("the progress should show {string} completion with {string}")
    public void validate_survey_progress(String percentage, String expectedCompletes){
        String testSurveyId = subscriberHomePage.getSurveyId();
        boolean isExpectedPercentage = adminSurveysPage.validateSurveyPercentageProgress(testSurveyId, percentage);
        String displayedSurveyCompletion = adminSurveysPage.getDisplayedCompletion(testSurveyId);
        Assert.assertTrue(isExpectedPercentage, "Couldn't confirm the survey progress percentage! Expected "+percentage);
        Assert.assertEquals(displayedSurveyCompletion, expectedCompletes, "Couldn't confrim the survey completes!");
    }
    @When("user clicks on the test survey")
    public void navigate_to_test_survey(){
        String testSurveyId = subscriberHomePage.getSurveyId();
        adminSurveysPage.clickSurveyById(testSurveyId);
    }
    @Then("the {string} should be {string}")
    public void validate_attribute_value(String attributeName, String value){
        boolean attributeValidation = adminSurveysPage.validateSurveyAttributeValue(attributeName, value);
        Assert.assertTrue(attributeValidation, "Couldn't confirm that the "+attributeName+" was "+value);
    }
    @Then("the invitation for the {string} user should show the status {string}")
    public void validate_test_user_invitation_status(String brandUser,String expectedStatus){
        try {
            //TODO: Need to make it from one general location
            String testUser = null;
            switch (brandUser) {
                case "dual":
                    testUser = JSONFileReader.getValueByPath(JSONFileReader.LOGIN_CREDENTIALS, "responderCredentials", "dualResponderCredentials", "username");
                    break;
                case "os":
                    testUser = JSONFileReader.getValueByPath(JSONFileReader.LOGIN_CREDENTIALS, "responderCredentials", "osResponderCredentials", "username");
                    break;
                case "incrowd":
                    testUser = JSONFileReader.getValueByPath(JSONFileReader.LOGIN_CREDENTIALS, "responderCredentials", "icResponderCredentials", "username");
                    break;
                default:
                    throw new RuntimeException("Invalid brand user name!");
            }
            String invitationStatus = adminSurveysPage.getSurveyInvitationStatus(testUser);
            Assert.assertEquals(invitationStatus, expectedStatus, "Couldn't confirm the correct survey invitation status; Expected = "+expectedStatus+ " || Actual = "+invitationStatus);
        }catch(Exception e){
            Assert.fail("Failed to read test user name!! Verify the test data!");
        }
    }
    @When("user closes all surveys with the status {string}")
    public void close_surveys_with_status(String surveyStatus){
        adminMenuItems.navigateToMenuItem("Surveys");
        adminSurveysPage.userClicksOnFilterSurvey();
        adminSurveysPage.selectsSurveyStatusFilterOption(surveyStatus);
        adminSurveysOverviewPage.waitForLoading();
        while(!adminSurveysPage.isSurveyListEmpty()){
            adminSurveysPage.openFirstSurveyInNewTab();
            try {
                adminSurveysOverviewPage.navigateToTab("Actions");
                adminSurveysOverviewPage.executeAction("Close Survey");
                adminSurveysOverviewPage.confirmJqueryDialog();
                adminSurveysOverviewPage.waitForCloseSurveyAction();
            }catch(Exception e){
                // just continue after failure
            }
            adminSurveysOverviewPage.closeCurrentTab();
            adminSurveysPage.searchForSurvey("");
            adminSurveysOverviewPage.waitForLoading();
        }
    }

    @And("user clicks on preview survey on admin app")
    public void userClicksOnPreviewSurvey() {
        adminSurveysPage.userClicksOnPreviewSurvey();
    }

    @When("user searches for test qual survey by id")
    public void user_searches_for_test_qual_survey_id(){
        String testSurveyId = qualProjectPage.getQualSurveyID();
        adminSurveysPage.searchForSurvey(testSurveyId);
    }
}