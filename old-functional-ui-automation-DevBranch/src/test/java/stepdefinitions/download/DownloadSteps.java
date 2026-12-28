package stepdefinitions.download;

import driver.BrowserFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;
import stepdefinitions.TestBase;
import utilities.MiscUtilities;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DownloadSteps extends TestBase {

    String[] extensions = {"xlsx", "csv", "docx"};

    List<File> fileNames = new ArrayList<>();

    @Given("user opens download directory")
    public void user_opens_directory() {
        fileNames = MiscUtilities.getFilesFromDirectory(BrowserFactory.downloadDirectory, extensions);
    }

    @Then("user validates if {string} is downloaded")
    public void userValidatesIfIsDownloaded(String fileName) {
        boolean validFileName = MiscUtilities.validateIfFileIsDownloaded(fileNames, fileName);
        Assert.assertTrue(validFileName, "Error! File: " + fileName + " was not downloaded");
    }
}
