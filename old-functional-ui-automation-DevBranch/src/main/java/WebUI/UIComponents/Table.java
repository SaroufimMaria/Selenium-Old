package WebUI.UIComponents;

import managers.PageObjectManager;
import org.openqa.selenium.By;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.text.Collator;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Table extends PageObjectManager {
    WebElement tableRoot;
    By tableHeadersLocator = By.xpath(".//thead/tr/th");
    By tableRows = By.xpath(".//tbody/tr");
    By tableCell = By.xpath(".//td");
    String tableDataCellLocator = ".//tbody/tr/td[%d]";

    By recordsPerPageBy= By.cssSelector(".per-page.input-xsmall");

    String getColumnSorter = "//th/div[text()='%s']/..//div[contains(@class,'badge')]";

    String editButtonLocator = "//tbody/tr[%d]/td[contains(@class,'action')]/a[@class='edit-model']";

    String detailedViewLocator = "//tbody/tr[%d]/td[contains(@class,'action')]/a/a[@class='detail-view']";

    By searchInputLocator = By.cssSelector(".tableview-header-section .table-search input");
    public Table(WebElement table){
        tableRoot = table;
    }
    public Table(By tableLocator){
        tableRoot = findElement(tableLocator);
    }
    public List<String> getColumnValues(String columnName){
        List<WebElement> tableHeaders = tableRoot.findElements(tableHeadersLocator);
        WebElement targetHeader = tableHeaders.stream().filter(header -> header.getText().contains(columnName)).findFirst().orElse(null);
        int columnIndex = tableHeaders.indexOf(targetHeader);
        List<WebElement> column = tableRoot.findElements(By.xpath(String.format(tableDataCellLocator, columnIndex+1)));
        return column.stream().map(WebElement::getText).toList();
    }

    public List<WebElement> getColumnWebElements(String columnName){
        List<WebElement> tableHeaders = tableRoot.findElements(tableHeadersLocator);
        WebElement targetHeader = tableHeaders.stream().filter(header -> header.getText().contains(columnName)).findFirst().orElse(null);
        int columnIndex = tableHeaders.indexOf(targetHeader);
        List<WebElement> column = tableRoot.findElements(By.xpath(String.format(tableDataCellLocator, columnIndex+1)));
        return column;
    }
    public Map<String, String> getRow(int rowIndex){
        Map<String, String> rowData = new HashMap<>();
        List<String> tableHeaders = tableRoot.findElements(tableHeadersLocator).stream().map(this::getWebElementText).toList();
        WebElement tableRow = tableRoot.findElements(tableRows).get(rowIndex);
        List<String> rowCells = tableRow.findElements(tableCell).stream().map(x->{
            try{
                return x.getText(); // Used to get the text from an already rendered element, it's used to speed up the execution instead of waiting when the text is blank
            }catch (Exception e){
                return "";
            }
        }).toList();
        for(int i = 0; i < tableHeaders.size(); i++)
            rowData.put(tableHeaders.get(i), rowCells.get(i));
        return rowData;
    }

    public int getCountOfResultsInTable(){
        try{
            return tableRoot.findElements(tableRows).size();
        }catch (Exception e){
            // No records found
            return 0;
        }
    }

    public String[] getTableColumnNames(){
        List<WebElement> headers = tableRoot.findElements(By.xpath(".//th"));
        // if I faced stale element exception, I will try to find the headers again
        try {
            return headers.stream().map(WebElement::getText).toArray(String[]::new);
        }catch (Exception e){
            headers = findElements(By.xpath(".//th"));
            return headers.stream().map(WebElement::getText).toArray(String[]::new);
        }
    }

    public List<String> getTableColumnValues(String columnName){
        List<String> columnValues = new ArrayList<>();

        // Find the position of the column based on the header
        List<WebElement> headers = tableRoot.findElements(By.xpath("//th"));
        int columnIndex = -1;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getText().trim().equalsIgnoreCase(columnName)) {
                columnIndex = i + 1; // XPath is 1-indexed
                break;
            }
        }

        if (columnIndex == -1) {
            throw new RuntimeException("Column with name " + columnName + " not found");
        }

        // Use the column index to find the cells in the table body
        List<WebElement> columnElements = findElements(By.xpath("//tbody[1]/tr[contains(@class,'table-row')]/td[" + columnIndex + "]"));

        LOGGER.info("Found " + columnElements.size() + " elements in column " + columnName+ "url is "+driver.getCurrentUrl());

        for (WebElement columnElement : columnElements) {
            String text = getWebElementText(columnElement);
            columnValues.add(text);
        }

        return columnValues;
    }

    public List<String> getTableRowValues(int rowIndex){
        LOGGER.info("Getting values of row: " + rowIndex);
        List<String> rowValues = new ArrayList<>();
        List<WebElement> rowElements = tableRoot.findElements(By.xpath(".//tbody/tr[" + rowIndex + "]/td[not(contains(@class,'action'))and string-length(normalize-space()) > 0]"));
        for (WebElement rowElement : rowElements) {
            LOGGER.info("Row Element: " + getWebElementText(rowElement));
            rowValues.add(getWebElementText(rowElement));
        }
        return rowValues;
    }

    public void clearSearchFieldAndClickEnter() {
        writeText(searchInputLocator, "" + Keys.ENTER);
    }

    public void searchInTable(String searchText){
        writeText(searchInputLocator, searchText+ Keys.ENTER);
        waitForLoading();
    }

    public boolean isValuePresentInTable(String searchValue) {
        int totalRecords = getCountOfResultsInTable();
        if (totalRecords == 0) {
            return false;
        }
        for (int i = 1; i <= totalRecords; i++) {
            List<String> rowValues = getTableRowValues(i);
            if (rowValues.stream().noneMatch(value -> value.contains(searchValue))) {
                LOGGER.info("Value not found in row: " + i + " values: " + rowValues);
                return false;
            }
        }
        return true;
    }

    public void selectRecordsPerPage(int recordsPerPage){
        selectElementByText(recordsPerPageBy, String.valueOf(recordsPerPage));
    }

    public void clickColumnSorter(String columnName) {
        clickElement(By.xpath(String.format(getColumnSorter, columnName)));
        waitForLoading();
    }

    public void clickEditButton(int rowIndex) {
        clickElement(By.xpath(String.format(editButtonLocator, rowIndex)));
        waitForLoading();
    }

    public void clickDetailedViewButton(int rowIndex) {
        clickElement(By.xpath(String.format(detailedViewLocator, rowIndex)));
        waitForLoading();
    }


    public boolean getTotalDisplayedRecords(String columnName, int totalRequired) {
        int totalDisplayed = getTableColumnValues(columnName).size();
        return totalDisplayed <= totalRequired;
    }

    public boolean validateTableDateSort(String columnName, String order, String pattern) {
        waitForLoading();
        List<String> rowsValue = getTableColumnValues(columnName.toLowerCase());
        if(columnName.equalsIgnoreCase("start time") || columnName.equalsIgnoreCase("end time")){
            // remove all values with "NOT YET FIELDED" as they are not sortable
            rowsValue = rowsValue.stream().filter(value -> !value.equalsIgnoreCase("NOT YET FIELDED")).collect(Collectors.toList());
            if (columnName.equalsIgnoreCase("end time")) {
                // remove all values with "unknown" as they are not sortable
                rowsValue = rowsValue.stream().filter(value -> !value.equalsIgnoreCase("unknown")).collect(Collectors.toList());
            }
            if (rowsValue.size() == 0) {
                LOGGER.info("No sortable values found in column: " + columnName);
                return true;
            }
        }
        assert rowsValue.size() > 0;

        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern, Locale.ENGLISH);
        List<Date> dates = new ArrayList<>();
        boolean sorted = false;
        for (String dateString : rowsValue) {
            try {
                Date parsedDate = dateFormat.parse(dateString);
                dates.add(parsedDate);
            } catch (ParseException e) {
                e.printStackTrace();
                throw new RuntimeException("Error parsing date: " + dateString, e);
            }
        }

        // Create a copy of the dates list and sort it
        List<Date> expectedSortedDates = new ArrayList<>(dates);
        if ("asc".equalsIgnoreCase(order)) {
            expectedSortedDates.sort(Date::compareTo);
        } else if ("desc".equalsIgnoreCase(order)) {
            expectedSortedDates.sort(Collections.reverseOrder(Date::compareTo));
        } else {
            throw new IllegalArgumentException("Invalid sort order: " + order);
        }
        // Log original, expected, and actual sorted dates for debugging
        System.out.println("Original dates: " + rowsValue);
        System.out.println("Parsed dates: " + dates);
        System.out.println("Expected sorted dates: " + expectedSortedDates);

        // Sort the actual dates based on the sort order
        if ("asc".equalsIgnoreCase(order)) {
            dates.sort(Date::compareTo);
        } else if ("desc".equalsIgnoreCase(order)) {
            dates.sort(Collections.reverseOrder(Date::compareTo));
        }

        // Log sorted dates for debugging
        System.out.println("Actual sorted dates: " + dates);

        return dates.equals(expectedSortedDates);
    }

    public boolean validateSortingDigit(String columnName, String order){
        waitForLoading();
        LOGGER.info("Validating sorting of column: " + columnName + " in order: " + order);
        List<String> rowsValue = getTableColumnValues(columnName.toLowerCase());
        assert rowsValue.size() > 0;
        boolean sorted = false;
        List<Integer> actualIntList = rowsValue.stream().map(Integer::parseInt).toList();
        List<Integer> sortedIntList;

        switch (order.toLowerCase()) {
            case "ascending", "asc" -> sortedIntList = actualIntList.stream().sorted().collect(Collectors.toList());
            case "descending", "desc" -> sortedIntList = actualIntList.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            default -> throw new InvalidArgumentException("Invalid sort order");
        }
        LOGGER.info("Sorted List: " + sortedIntList);
        LOGGER.info("Actual List: " + actualIntList);
        sorted = sortedIntList.equals(actualIntList);
        LOGGER.info("Sorting of column: " + columnName + " in order: " + order + " is " + sorted);
        return sorted;
    }

    public boolean validateSortingString(String columnName, String order) {
        waitForLoading();
        LOGGER.info("Validating sorting of column: " + columnName + " in order: " + order);
        List<String> rowsValue = getTableColumnValues(columnName.toLowerCase());
        assert rowsValue.size() > 0;

        List<String> actualStringList = rowsValue.stream().toList();
        List<String> sortedStringList;

        switch (order.toLowerCase()) {
            case "ascending", "asc" -> sortedStringList = actualStringList.stream()
                    .sorted(Comparator.comparing(String::toLowerCase))
                    .collect(Collectors.toList());
            case "descending", "desc" -> sortedStringList = actualStringList.stream()
                    .sorted((s1, s2) -> s2.toLowerCase().compareTo(s1.toLowerCase()))
                    .collect(Collectors.toList());
            default -> throw new InvalidArgumentException("Invalid sort order");
        }

        boolean sorted = sortedStringList.equals(actualStringList);
        LOGGER.info("Sorted List: " + sortedStringList);
        LOGGER.info("Actual List: " + actualStringList);
        LOGGER.info("Sorting of column: " + columnName + " in order: " + order + " is " + sorted);
        return sorted;
    }

    public boolean validateSortingCurrency(String columnName, String order) {
        //List will be "$1578" or "€1578" or "£1578"
        waitForLoading();
        LOGGER.info("Validating sorting of column: " + columnName + " in order: " + order);
        List<String> rowsValue = getTableColumnValues(columnName.toLowerCase());
        assert rowsValue.size() > 0;
        boolean sorted = false;
        List<Double> actualDoubleList = rowsValue.stream().map(x -> Double.parseDouble(x.replaceAll("[^0-9.]", ""))).toList();
        List<Double> sortedDoubleList;
        switch (order.toLowerCase()) {
            case "ascending", "asc" -> sortedDoubleList = actualDoubleList.stream().sorted().collect(Collectors.toList());
            case "descending", "desc" -> sortedDoubleList = actualDoubleList.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            default -> throw new InvalidArgumentException("Invalid sort order");
        }
        sorted = sortedDoubleList.equals(actualDoubleList);
        LOGGER.info("Sorted List: " + sortedDoubleList);
        LOGGER.info("Actual List: " + actualDoubleList);
        LOGGER.info("Sorting of column: " + columnName + " in order: " + order + " is " + sorted);
        return sorted;
    }
}
