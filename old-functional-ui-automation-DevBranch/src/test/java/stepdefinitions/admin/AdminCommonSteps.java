package stepdefinitions.admin;

import WebUI.UIComponents.Table;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import stepdefinitions.TestBase;
import utilities.jsonFileReader.JSONFileReader;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AdminCommonSteps extends TestBase {



    @Then("table is sorted by {} in {} order")
    public void tableIsSortedByInAscendingOrder(String columnName, String order) {
        Table table = new Table(By.xpath("(//table)[1]"));
        columnName = columnName.toLowerCase();
        boolean isSorted = false;
        switch (columnName) {
            case "created on", "start time", "end time", "registration date", "upload time", "paid on", "upload date" ->
                    isSorted = table.validateTableDateSort(columnName, order, "dd MMM YYYY, h:mm a");
            case "activation","expiration" -> isSorted = table.validateTableDateSort(columnName, order, "YYYY-MM-dd");
            case "id" -> isSorted = table.validateSortingDigit(columnName, order);
            case "amount" -> isSorted = table.validateSortingCurrency(columnName, order);
            case "short code","company","public name","name","title" ->
                    isSorted = table.validateSortingString(columnName, order);
            default -> assertThat(false).withFailMessage("Invalid column name").isTrue();
        }
        assertThat(isSorted).withFailMessage("Table is not sorted by " + columnName + " in "+order+" order").isTrue();
    }

    @Then("table is displayed with the following columns {string}")
    public void tableIsDisplayedWithTheFollowingColumns(String columns) {
        Table table = new Table(By.xpath("(//table)[1]"));
        String[] expectedColumns = columns.split(",");
        String[] actualColumns = table.getTableColumnNames();
        assertThat(actualColumns).containsExactly(expectedColumns);
    }

    @When("search for {} in the table")
    public void searchForInTable(String searchText) {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        setTestVariable("searchValue", searchText);
        table.searchInTable(searchText);
    }

    @When("search for existing {} in table")
    public void searchForExistingInTable(String itemName) {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        String searchText = "";
        switch (itemName) {
            case "subscription" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "subscriptionValue");
            case "crowd" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "crowdsValue");
            case "survey" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "surveysValue");
            case "user" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.LOGIN_CREDENTIALS,"subscriberCredentials","adminCredential","username");
            case "contract" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "contractValue");
            case "payment" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "paymentValue");
            case "questionTemplate" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "questionTemplateValue");
            case "selfServiceQualProject" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "selfServiceQualProjectValue");
            case "market" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "marketValue");
            case "country" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "countriesValue");
            case "customEmail" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "customEmailValue");
            case "communicationOptOut" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "communicationOptOutsValue");
            case "questionTemplateCategory" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "questionTemplateCategoriesValue");
            case "referralType" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "referralTypesValue");
            case "preValidatedList" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "preValidatedListValue");
            case "videoUploader" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "videoUploaderValue");
            case "bulkUserImport" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "bulkUserImportValue");
            case "userImportVendor" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "userImportVendorsValue");
            default -> assertThat(false).withFailMessage("Invalid item name").isTrue();
        }
        table.searchInTable(searchText);
        adminUI.waitForLoading();
    }

    @When("user clears the search field and clicks Enter")
    public void userClearsTheSearchField() {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        table.clearSearchFieldAndClickEnter();
        adminUI.waitForLoading();
    }

    @Then("validate the table has {} in any row")
    public void validateTheTableHasInAnyColumn(String searchText) {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        assertThat(table.isValuePresentInTable(searchText)).isTrue();
    }

    @Then("validate the table results has the existing {}")
    public void validateTheTableResultsHasExisting(String searchText) {
        //TODO: Review Table usage
        adminUI.waitForLoading();
        Table table = new Table(By.xpath("(//table)[1]"));
        switch (searchText) {
            case "subscription" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "subscriptionValue");
            case "crowd" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "crowdsValue");
            case "survey" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "surveysValue");
            case "user" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.LOGIN_CREDENTIALS,"subscriberCredentials","adminCredential","username");
            case "contract" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "contractValue");
            case "questionTemplate" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "questionTemplateValue");
            case "selfServiceQualProject" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "selfServiceQualProjectValue");
            case "market" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "marketValue");
            case "country" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "countriesValue");
            case "customEmail" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "customEmailValue");
            case "communicationOptOut" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "communicationOptOutsValue");
            case "questionTemplateCategory" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "questionTemplateCategoriesValue");
            case "referralType" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "referralTypesValue");
            case "preValidatedList" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "preValidatedListValue");
            case "videoUploader" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "videoUploaderValue");
            case "bulkUserImport" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "bulkUserImportValue");
            case "userImportVendor" -> searchText = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, "userImportVendorsValue");
            default -> assertThat(false).withFailMessage("Invalid item name").isTrue();
        }
        assertThat(table.isValuePresentInTable(searchText)).isTrue();
    }

    @When("user select {} number of rows per page")
    public void userSelectNumberOfRowsPerPage(String rowsPerPage) {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        table.selectRecordsPerPage(Integer.parseInt(rowsPerPage));
        adminUI.waitForLoading();
    }

    @Then("validate the table shows {} number of rows per page or less")
    public void validateTheTableShowsNumberOfRowsPerPage(String rowsPerPage) {
        //TODO: Review Table usage
        Table table = new Table(By.xpath("(//table)[1]"));
        assertThat(table.getCountOfResultsInTable()).isLessThanOrEqualTo(Integer.parseInt(rowsPerPage));
    }

    @When("user clicks on caret {string} times to sort table by {string}")
    public void userClicksOnCaretTimesToSortTableBy(String times, String columnName) {
        Table table = new Table(By.xpath("(//table)[1]"));
        for (int i = 1; i <= Integer.parseInt(times); i++) {
            table.clickColumnSorter(columnName);
        }
    }

    @When("user clicks on edit button for row index {int}")
    public void userClicksOnEditButtonForRowIndex(int rowIndex) {
        Table table = new Table(By.xpath("(//table)[1]"));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            // nothing to worry about, the application is too slow for us :(
        }
        table.clickEditButton(rowIndex);
    }

    @Then("user can see the popup with title {string}")
    public void userCanSeeThePopupWithTitle(String title) {
        adminUI.waitForPopupToBeVisible();
        assertThat(adminUI.getPopupTitle()).isEqualTo(title);
    }

    @When("user clicks on the cancel button in the popup")
    public void userClicksOnTheCancelButtonInThePopup() {
        adminUI.clickPopupCancelButton();
    }

    @Then("the popup is invisible")
    public void thePopupIsInvisible() {
        adminUI.waitForPopupToBeInvisible();
    }

    @When("user clicks on {string}")
    public void userClicksOnButton(String buttonName) {
        adminUI.clickElement(By.xpath("//*[normalize-space(text())='" + buttonName + "']"));
    }

    @When("user clicks table {string} button")
    public void userClicksCreateButton(String buttonName) {
        adminUI.clickCreateButton(buttonName.trim());
    }

    @When("user selects {string} from the {string} dropdown")
    public void userSelectsFromTheDropdown(String option, String dropdownName) {
        adminUI.filerResultsFromDropdown(dropdownName, option);
    }

    @Then("validate the table results has {string} in {string} column")
    public void validateTheTableResultsHasInColumn(String searchText, String columnName) {
        Table table = new Table(By.xpath("(//table)[1]"));
        String searchValue;
        if (searchText.startsWith("JSON:"))
            searchValue = JSONFileReader.getValueByPath(JSONFileReader.ADMIN_DATA, searchText.replace("JSON:", ""));
        else {
            searchValue = searchText;
        }
        List<String> columnValues = table.getTableColumnValues(columnName);
        // assert that all values equals the search value
        assertThat(columnValues).allMatch(value -> value.equalsIgnoreCase(searchValue));
    }

    @When("user navigates to the {string} admin page if not already there")
    public void userNavigatesToTheAdminPageIfNotAlreadyThere(String pageName) {
        String currentUrl =adminUI.returnCurrentURL();
        String expectedUrl = "admin.apollointelligence.net/#"+pageName;
        if(!currentUrl.contains(expectedUrl)){
            adminUI.navigateToAdminPage(pageName);
        }
    }

}
