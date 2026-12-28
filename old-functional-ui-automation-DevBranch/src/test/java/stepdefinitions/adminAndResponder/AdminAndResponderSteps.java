package stepdefinitions.adminAndResponder;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import databases.DatabaseManager;
import managers.PropertiesManager;
import managers.TestManager;
import org.testng.Assert;
import staticVars.Queries;
import stepdefinitions.TestBase;
import utilities.MiscUtilities;
import utilities.jsonFileReader.JSONFileReader;
import utilities.security.AES;

public class AdminAndResponderSteps extends TestBase {
    public static String environment = (String) TestManager.getTestContext().getTestProperty("environment");
    public static String url = "incrowdanswers.com/admin/#users/toReplace/10";

    public static String userID = "";
    public static String userEmail = "";
    public static String userPassword = "";
    public static double responderUnpaidRewards = 0;

    public static boolean accountDisabled = false;

    public static String resetPasswordLink = "";

    DatabaseManager databaseManager = new DatabaseManager();
    AES aes = new AES();

    @Given("user logs in to responder app with valid responder credentials")
    public void user_logs_in_to_responder_app_with_valid_responder_credentials() throws Exception{
        AES aes = new AES();
        user_navigates_to_app("responder");
        responderLoginPage.selectResponderProfessional();
        userEmail = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUser");
        responderLoginPage.enterUserName(userEmail);
        userPassword = aes.decrypt(JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUserPassword"));
        adminAndResponderPage.enterPassword(userPassword);
    }

    @When("user clicks on redeem by {string}")
    public void user_clicks_on_redeem_by(String redeemText) {
        adminAndResponderPage.clickRedeemByElement(redeemText);
    }

    @Then("user redeems awards")
    public void user_redeems_awards() throws Exception{
        String userIDJsonKey = switch (environment.toLowerCase().trim()){
            case "core-qa" -> "testUserIDCoreQA";
            default -> "testUserIDWebQA";
        };
        userID = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, userIDJsonKey);

        //Connection to DB
//        databaseManager.connectToDatabase(host, username, password, schema, port);
        databaseManager.connectToDatabase();

        //Get Responder Total Rewards Unpaid
        responderUnpaidRewards = databaseManager.getResponderTotalRewardsUnpaid(userID);

        if(responderUnpaidRewards <= 0){
            // UPDATE COST AND CREDIT_STATUS_ID
            databaseManager.executeUpdateQuery(Queries.UPDATE_COST_AND_CREDIT_STATUS_ID_IN_CREDIT, userID);
        }

        // Update last payment date
        databaseManager.executeUpdateQuery(Queries.UPDATE_RESPONDER_LAST_PAYMENT_CREATED_ON_DATE, userID);

        // Close DB Connection
        databaseManager.closeConnection();

        // Redeem Rewards
        adminAndResponderPage.redeemAwards();


        Assert.assertTrue(adminAndResponderPage.correctAmountRedeemed(), "Error redeeming amount");
    }

    @Given("user clicks submit to disable account")
    public void user_clicks_submit_to_disable_account() {
        adminAndResponderPage.clickDisableAccount();
    }

    @Then("responder {string} is displayed")
    public void responder_is_displayed(String message) {
        accountDisabled = adminAndResponderPage.isAccountDisabledMessageDisplayed();
        Assert.assertTrue(accountDisabled, "Account not disabled");
    }

    @Then("responder login {string} is displayed")
    public void responder_login_is_displayed(String message) {
        Assert.assertTrue(adminAndResponderPage.isAccountDisabledLoginMessageDisplayed(), "Able to login with disabled user");
    }

    @Then("user close responder window")
    public void user_close_responder_window() {
        adminAndResponderPage.navigateToResponderLogin();
    }

    @Given("responder user was disabled")
    public void responder_user_was_disabled() {
        Assert.assertTrue(adminAndResponderPage.isAccountDisabledCheck(accountDisabled), "Responder account is not disabled");
        if(accountDisabled) adminAndResponderPage.closeResponderWindow();
    }

    @Given("user navigates to test users page")
    public void user_navigates_to_test_users_page() throws Exception{
        String urlWithDomain = "";
        switch (environment.toLowerCase().trim()){
            case "web-qa":
                userID = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUserIDWebQA");
                break;
            case "core-qa":
                userID = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUserIDCoreQA");
                break;
        }
        urlWithDomain = MiscUtilities.getEnvironmentURL(url);
        Thread.sleep(5000);
        adminAndResponderPage.openURLInSameTab(urlWithDomain, "toReplace", userID);
    }

    @Then("user is on the test user's page")
    public void user_is_on_the_test_user_s_page() {
        Assert.assertTrue(adminAndResponderPage.userIsOnUserPage(), "User is not on test user's page");
    }

    @When("user clicks on {string} to enable responder account")
    public void user_clicks_on_to_enable_responder_account(String text) {
        adminAndResponderPage.clickEnableAccountButton();
    }

    @Then("responder user is enabled")
    public void responder_user_is_enabled() {
        Assert.assertFalse(adminAndResponderPage.isEnabledButtonNotDisplayed(), "User still disabled");
        accountDisabled = false;
    }

    @Given("responder user was enabled")
    public void responder_user_was_enabled() {
        Assert.assertFalse(adminAndResponderPage.isAccountDisabledCheck(accountDisabled), "Responder account is still disabled");
    }

    @When("admin logs out")
    public void admin_logs_out() throws Exception{
        // required thread.sleep to allow 1- reset link popup to not be disaplyed, explicit wait is not stable. 2- redirection
        Thread.sleep(10000);
        if(!accountDisabled) {
            adminAndResponderPage.clickLogout();
            Thread.sleep(5000);
        }
    }

    @Then("user logs in to responder app")
    public void userLogsInToResponderApp() throws Exception{
        AES aes = new AES();
        userEmail = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUser");
        userPassword = aes.decrypt(JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "testUserPassword"));
        adminAndResponderPage.enterEmail(userEmail);
        // required to allow loading of captcha
        Thread.sleep(1000);
        adminAndResponderPage.enterPassword(userPassword);
    }

    @When("user enters the current pass field with {string}")
    public void user_enters_the_current_pass_field_with(String string) {
        adminAndResponderPage.setCurrentPasswordTextField(string);
    }

    @When("user enters the new pass with {string}")
    public void user_enters_the_new_pass_with(String string) {
        adminAndResponderPage.setNewPasswordTextField(string);
    }

    @When("user enters the confirm pass with {string}")
    public void user_enters_the_confirm_pass_with(String string) {
        adminAndResponderPage.setConfirmNewPasswordTextField(string);
    }

    @Then("responder password updated {string} is displayed")
    public void responder_password_updated_is_displayed(String text) {
        Assert.assertTrue(adminAndResponderPage.isPasswordUpdateDisplayed(), "Password not updated");
    }

    @Given("responder logs out")
    public void responder_logs_out(){
        adminAndResponderPage.clickResponderLogout();
    }

    @Then("user is on responder home page")
    public void user_is_on_responder_home_page() {
        Assert.assertTrue(adminAndResponderPage.isOnResponderPage(), "User not on responder page");
    }

    @And("user closes session")
    public void user_closes_session(){
        adminAndResponderPage.closeResponderWindow();
    }

    @Given("user navigates to admin app")
    public void user_navigates_to_admin_app() {
        adminAndResponderPage.navigateToAdminLogin();
    }

    @When("user clicks on {string} to reset responder account password")
    public void user_clicks_on_to_reset_responder_account_password(String string) {
        adminAndResponderPage.clickGetPasswordReset();
        resetPasswordLink = adminAndResponderPage.getPasswordResetLink();
        System.out.println(resetPasswordLink);
    }

    @Then("user resets their password")
    public void user_resets_their_password() {
        adminAndResponderPage.openResetPasswordLink(resetPasswordLink);
        adminAndResponderPage.enterResetPasswordNew(userPassword);
        adminAndResponderPage.enterResetPasswordConfirmNew(userPassword);
        adminAndResponderPage.clickResetPasswordModalSubmit();
    }
}
