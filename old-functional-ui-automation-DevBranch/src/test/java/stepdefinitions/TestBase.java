package stepdefinitions;

import WebUI.AdminUI;
import io.cucumber.java.Scenario;
import managers.PropertiesManager;
import managers.TestContext;
import managers.TestManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.openqa.selenium.WebDriver;
import pageObjects.LogoutPage;
import pageObjects.SubscriberResponderLoginPage;
import pageObjects.admin.*;
import pageObjects.I2.*;
import pageObjects.admin.ArchiveCrowdPage;
import pageObjects.admin.ApolloPanelists.ApolloPanelistsPage;
import pageObjects.admin.Surveys.AdminSurveysPage;
import pageObjects.admin.SurveysReportsPage;
import pageObjects.admin.PPTXPage;
import pageObjects.adminAndResponder.AdminAndResponderPage;
import pageObjects.responder.*;
import pageObjects.quant.*;
import pageObjects.sightx.*;

/**
 * Created by Lama on 2021-02-17.
 */
public class TestBase {
    public WebDriver driver;

//
//	public LoginPage subscriberLoginPage;
//	public LoginPage responderLoginPage;
    public SubscriberHomePage subscriberHomePage;
    public SubscriberResponderLoginPage subscriberLoginPage;
    public SubscriberResponderLoginPage responderLoginPage;
    public QualProfilePage qualProfilePage;
    public QualMySchedulePage qualMySchedulePage;

    public QuantProfilePage quantProfilePage;
    public QuantMenuItemsPage quantMenuItemsPage;
    public QuantCrowdsPage quantCrowdsHomePage;
    public QuantProjectAndSurveyPage quantProjectAndSurveyPage;
    public QuantCreditsPage quantCreditsPage;
    public QuantFileManagerPage quantFileManagerPage;
    public QuantTeamPage quantTeamPage;

    public ChooseAccountPage chooseAccountPage;

    public Scenario scenario;
    private String baseURL;

    public QualProjectPage qualProjectPage;
    public NewQualProjectPage newQualProjectPage;
    public QualInterviewsPage qualInterviewsPage;
    public AdminLoginPage adminLoginPage;
    public AdminPage adminPage;
    public QualMenuItems qualMenuItems;
    public LogoutPage logoutPage;

    public ResponderMenuItems responderMenuItems;
    public ResponderSurveysPage responderSurveysPage;
    public ResponderProfilePage responderProfilePage;
    public ResponderPaymentPage responderPaymentPage;
    public ResponderSocialMediaInfoLinksPage responderSocialMediaInfoLinksPage;
    public ResponderReferAFriendPage responderReferAFriendPage;
    public ResponderFAQPage responderFAQPage;
    public ResponderAccountPage responderAccountPage;
    public ResponderLogoutPage responderLogoutPage;
    public ResponderProfileEditPage responderProfileEditPage;


    public TermsOfUsePage termsOfUsePage;
    public PrivacyPolicyPage privacyPolicyPage;
    public ResourcesPage resourcesPage;
    public PrivacyRequestFormPage privacyRequestFormPage;
    public RightToOptOutFormPage rightToOptOutFormPage;

    public AdminUI adminUI;

    public AdminMenuItems adminMenuItems;
    public AdminSubscriptionsPage adminSubscriptionsPage;
    public AdminCrowdsPage adminCrowdsPage;
    public AdminSurveysPage adminSurveysPage;
    public AdminReportsPage adminReportsPage;
    public AdminContractsPage adminContractsPage;
    public AdminSelfServicePage adminSelfServicePage;
    public AdminUniversalPanelAttributesPage adminUniversalPanelAttributesPage;
    public AdminCustomEmailsPage adminCustomEmailsPage;
    public AdminRegistrationReviewListPage adminRegistrationReviewListPage;

    public ArchiveCrowdPage archiveCrowdPage;
    public SurveysReportsPage surveysReportsPage;
    public PPTXPage pptxPage;
    public AdminAndResponderPage adminAndResponderPage;

    //SightX
    public SightXInCrowdPage sightXInCrowdPage;
    public SightXBuildPage sightXBuildPage;
    public SightXDistributePage sightXDistributePage;
    public SightXAnalyzePage sightXAnalyzePage;
    public SightXSurveyAdminPage sightXSurveyAdminPage;
    public ApolloPanelistsPage apolloPanelistsPage ;

    TestContext context;
    public Logger LOGGER = LogManager.getLogger(TestBase.class);
    public TestBase(){
        context = TestManager.getTestContext();
        System.out.println("CURRENT TEST CONTEXT =============================== "+context.toString());
        // TODO: Use a better approach to manage the WebDriver so that the following condition can be removed.
        updateDriver();
        initializePageObjects();
    }

    private String getBaseUrl() {
        String env = (String) context.getTestProperty("environment");

        if (env == null) {
            System.out.println("No environmnet defined in System Property. Reading from config file");
            env = PropertiesManager.configuration.getProperty("environment");
        }

        switch (env) {
            case "core-qa":
                baseURL = PropertiesManager.configuration.getProperty("coreqa_url");
                break;
            case "qual-qa":
                baseURL = PropertiesManager.configuration.getProperty("qualqa_url");
                break;
            case "data-qa":
                baseURL = PropertiesManager.configuration.getProperty("dataqa_url");
                break;
            case "web-qa":
                baseURL = PropertiesManager.configuration.getProperty("webqa_url");
                break;
            case "prod":
                baseURL = PropertiesManager.configuration.getProperty("prod_url");
                break;

        }
        return baseURL;
    }

    // TODO: Remove actions and navigations from TestBase
    public void user_navigates_to_app(String string) {
        LOGGER.info("User navigates to " + string + " app");
        // TODO: remove the next line and rely on @useAdminDriver @useResponderDriver @useSubscriberDriver tags for the relevant scenarios
        updateDriver();
        initializePageObjects();
        switch (string.toLowerCase()) {
            case "admin":
                driver.get(getBaseUrl() + "login/admin");
                break;
            case "responder", "subscriber":
                driver.get(getBaseUrl() + "login/");
                break;
            case "os_responder":
                //TODO make getBaseURL support IC and OS
                driver.get(getBaseUrl().replace("incrowd","opinionsite")+"login/");
                break;
        }
    }
    public void updateDriver(){
        driver = context.getWebDriver();
    }
    public void initializePageObjects() {
        if (driver != null) {
            initializeAdminPages();
            initializeResponderPages();
            initializeSubscriberPages();
        }
    }
    public void initializeAdminPages() {
        adminLoginPage = new AdminLoginPage();
        adminPage = new AdminPage();
        subscriberHomePage = new SubscriberHomePage();
        qualMenuItems = new QualMenuItems();
        qualProjectPage = new QualProjectPage();
        qualInterviewsPage = new QualInterviewsPage();
        newQualProjectPage = new NewQualProjectPage();
        qualProfilePage = new QualProfilePage();
        qualMySchedulePage = new QualMySchedulePage();
        adminUI = new AdminUI();
        logoutPage = new LogoutPage();


        quantProjectAndSurveyPage = new QuantProjectAndSurveyPage();
        quantProfilePage = new QuantProfilePage();
        quantCrowdsHomePage = new QuantCrowdsPage();
        quantCreditsPage = new QuantCreditsPage();
        quantFileManagerPage = new QuantFileManagerPage();
        quantTeamPage = new QuantTeamPage();
        quantMenuItemsPage = new QuantMenuItemsPage();
        chooseAccountPage = new ChooseAccountPage();


        responderMenuItems = new ResponderMenuItems();
        responderSurveysPage = new ResponderSurveysPage();
        responderSocialMediaInfoLinksPage = new ResponderSocialMediaInfoLinksPage();
        responderReferAFriendPage = new ResponderReferAFriendPage();
        responderLogoutPage = new ResponderLogoutPage();
        responderProfileEditPage = new ResponderProfileEditPage();
        responderProfilePage = new ResponderProfilePage();
        responderLoginPage = new SubscriberResponderLoginPage();
        responderPaymentPage = new ResponderPaymentPage();
        responderAccountPage = new ResponderAccountPage();
        privacyPolicyPage = new PrivacyPolicyPage();
        resourcesPage = new ResourcesPage();
        termsOfUsePage = new TermsOfUsePage();
        privacyRequestFormPage = new PrivacyRequestFormPage();
        rightToOptOutFormPage = new RightToOptOutFormPage();
        responderFAQPage = new ResponderFAQPage();

        adminMenuItems = new AdminMenuItems();
        adminSubscriptionsPage = new AdminSubscriptionsPage();
        adminCrowdsPage = new AdminCrowdsPage();
        adminSurveysPage = new AdminSurveysPage();
        adminReportsPage = new AdminReportsPage();
        adminSelfServicePage = new AdminSelfServicePage();
        adminContractsPage = new AdminContractsPage();
        adminUniversalPanelAttributesPage = new AdminUniversalPanelAttributesPage();
        adminCustomEmailsPage = new AdminCustomEmailsPage();
        adminRegistrationReviewListPage = new AdminRegistrationReviewListPage();
        apolloPanelistsPage = new ApolloPanelistsPage();

        //REGRESSION
        archiveCrowdPage = new ArchiveCrowdPage();
        surveysReportsPage = new SurveysReportsPage();
        pptxPage = new PPTXPage();
        adminAndResponderPage = new AdminAndResponderPage();

        //SightX
        sightXInCrowdPage = new SightXInCrowdPage();
        sightXBuildPage = new SightXBuildPage();
        sightXDistributePage = new SightXDistributePage();
        sightXAnalyzePage = new SightXAnalyzePage();
        sightXSurveyAdminPage = new SightXSurveyAdminPage();
    }

    public void initializeResponderPages() {
        responderLoginPage = new SubscriberResponderLoginPage();
        responderMenuItems = new ResponderMenuItems();
        responderSurveysPage = new ResponderSurveysPage();
        responderProfilePage = new ResponderProfilePage();
        responderPaymentPage = new ResponderPaymentPage();
        responderSocialMediaInfoLinksPage = new ResponderSocialMediaInfoLinksPage();
        responderReferAFriendPage = new ResponderReferAFriendPage();
        responderLogoutPage = new ResponderLogoutPage();
        responderFAQPage = new ResponderFAQPage();
        responderAccountPage = new ResponderAccountPage();
        responderProfileEditPage = new ResponderProfileEditPage();


        resourcesPage = new ResourcesPage();
        termsOfUsePage = new TermsOfUsePage();
        privacyPolicyPage = new PrivacyPolicyPage();
        privacyRequestFormPage = new PrivacyRequestFormPage();
        rightToOptOutFormPage = new RightToOptOutFormPage();

        adminAndResponderPage = new AdminAndResponderPage();
    }

    public void initializeSubscriberPages() {
        subscriberLoginPage = new SubscriberResponderLoginPage();
        subscriberHomePage = new SubscriberHomePage();
        qualMenuItems = new QualMenuItems();
        qualProjectPage = new QualProjectPage();
        qualInterviewsPage = new QualInterviewsPage();
        newQualProjectPage = new NewQualProjectPage();
        qualProfilePage = new QualProfilePage();
        qualMySchedulePage = new QualMySchedulePage();
        logoutPage = new LogoutPage();
        chooseAccountPage = new ChooseAccountPage();


        quantProjectAndSurveyPage = new QuantProjectAndSurveyPage();
        quantProfilePage = new QuantProfilePage();
        quantCrowdsHomePage = new QuantCrowdsPage();
        quantCreditsPage = new QuantCreditsPage();
        quantFileManagerPage = new QuantFileManagerPage();
        quantTeamPage = new QuantTeamPage();
        quantMenuItemsPage = new QuantMenuItemsPage();

    }

    public void setTestVariable(String variableName, Object value){
        context.setTestVariable(variableName, value);
    }
    public Object getTestVariable(String variableName){
        return context.getTestVariable(variableName);
    }

}