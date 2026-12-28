package utilities;

import managers.TestContext;
import managers.TestManager;
import models.CrowdsIdAndNameModel;
import models.SurveysIdAndNameModel;
import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.WebElement;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.io.FileInputStream;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.ThreadLocalRandom;

public class MiscUtilities {

	public final static String ALL_CHARS = "\"!@#$%^&()*+,-/0123456789=abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ[]·_";
	public final static String ALL_CHARS_SURVEYS_PUBLIC_NAME = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ\"!@#$%^&*()0123456789[].";
	public final static String ALL_CHARS_SURVEYS_PRIVATE_NAME = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ\"!@#$%^&*()0123456789[]\u2022\uF0A7";
	public final static String ALPHA_NUMERIC_SEQUENCE = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890";

	public static String[] addElementToStringArray(int n, String arr[], String str) {
		int i;
		String newarr[] = new String[n + 1];
		for (i = 0; i < n; i++)
			newarr[i] = arr[i];
		newarr[n] = str;
		return newarr;
	}

	public static List<Date> dateListWithTime(String[] dates, String dateTimePattern, String toReplace) throws ParseException {
		List<Date> datesToReturn = new ArrayList<Date>();
		for (String date : dates) {
			String d = date.replace(toReplace, "").replaceAll("(?<=\\d)(rd|st|nd|th)\\b", "").replace(",", "");
//			d = d.substring(0, d.length() - 2) + (d.substring(d.length() - 2, d.length()).toUpperCase());
			SimpleDateFormat sdf = new SimpleDateFormat(dateTimePattern, Locale.ENGLISH);
			Date date1 = sdf.parse(d);
			datesToReturn.add(date1);
		}
		return datesToReturn;
	}

	public static List<Date> dateList(String[] array, String dateTimePattern, String toReplace){
		List<Date> listdate = new ArrayList<>();
		for(String str: array){
			String sDate2 = str.replace(toReplace,"").replaceAll("(?<=\\d)(rd|st|nd|th)\\b","").replace(",","");
			DateFormat df = new SimpleDateFormat(dateTimePattern, Locale.ENGLISH);
			try {
				Date date1 = df.parse(sDate2);
				listdate.add(date1);
			} catch(Exception e){
				System.out.println("exception: " + e);
				e.printStackTrace();
			}
		}
		return listdate;
	}

	public static String getWeekDateInMMMDDDDFormat(int numberOfDaysBackOrForward) {
		Calendar calendar = Calendar.getInstance();
		Calendar calendar2 = Calendar.getInstance();
		calendar.set(Calendar.DAY_OF_WEEK, calendar.getActualMinimum(Calendar.DAY_OF_WEEK));
		calendar2.set(Calendar.DAY_OF_WEEK, calendar2.getActualMaximum(Calendar.DAY_OF_WEEK));
		calendar.add(Calendar.DAY_OF_WEEK, numberOfDaysBackOrForward);
		calendar2.add(Calendar.DAY_OF_WEEK, numberOfDaysBackOrForward);
		Date firstDayOfTheWeek = calendar.getTime();
		Date lastDayOfTheWeek = calendar2.getTime();
		DateFormat df, df2;
		if (calendar.get(Calendar.MONTH) == calendar2.get(Calendar.MONTH)) {
			df = new SimpleDateFormat("MMM dd ");
			df2 = new SimpleDateFormat(" dd");
		} else {
			df = new SimpleDateFormat("MMM dd ");
			df2 = new SimpleDateFormat(" MMM dd");
		}
		return df.format(firstDayOfTheWeek).toString() + "-" + df2.format(lastDayOfTheWeek).toString();
	}

	public static String getOneMonthCurrentForwardOrBackwardSinceToday(int numberOfMonthsBackOrForward) {
		DateFormat df;
		Calendar cal = Calendar.getInstance();
		Date today = cal.getTime();
		int monthMaxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
		if (numberOfMonthsBackOrForward == -1)
			cal.add(Calendar.DATE, -30);
		else
			cal.add(Calendar.DATE, 30);
		Date oneMonthForward = cal.getTime();
		df = new SimpleDateFormat("MM/dd/YYYY");
		if (numberOfMonthsBackOrForward > 0)
			return df.format(today).toString() + " \u2014 " + df.format(oneMonthForward).toString();
		else
			return df.format(oneMonthForward).toString() + " \u2014 " + df.format(today).toString();

	}

	public static boolean isDateListSorted(List<Date> dates) {
		if (dates.isEmpty() || dates.size() == 1) {
			return true;
		}

		Iterator<Date> iter = dates.iterator();
		Date current, previous = iter.next();
		while (iter.hasNext()) {
			current = iter.next();
			if (previous.compareTo(current) > 0) {
				return false;
			}
			previous = current;
		}
		return true;
	}

	public static boolean isDateListSortedDescending(List<Date> dates) {
		boolean isSorted = true;
		for (int i = 1; i < dates.size(); i++) {
			if (dates.get(i - 1).compareTo(dates.get(i)) < 0) {
				isSorted = false;
				break;
			}
		}
		return isSorted;
	}

	public static boolean isDateListSortedAscending(List<Date> dates) {
		boolean isSorted = true;
		for (int i = 1; i < dates.size(); i++) {
			if (dates.get(i - 1).compareTo(dates.get(i)) > 0) {
				isSorted = false;
				break;
			}
		}
		return isSorted;
	}

	public static boolean isNameListSortedDescending(List<String> arraylist) {
		boolean isSorted = true;
		for (int i = 1; i < arraylist.size(); i++) {
			if (arraylist.get(i - 1).toLowerCase().compareTo(arraylist.get(i).toLowerCase()) < 0) {
				isSorted = false;
				break;
			}
		}
		return isSorted;
	}

	public static boolean isDescendingAlphabetical(List<String> list) {
		for (int i = 0; i < list.size() - 1; i++) {
			String current = list.get(i);
			String next = list.get(i + 1);
			int minLength = Math.min(current.length(), next.length());
			// Compare characters until a difference is found
			for (int j = 0; j < minLength; j++) {
				char currentChar = current.charAt(j);
				char nextChar = next.charAt(j);
				if (currentChar < nextChar) {
					return false;
				} else if (currentChar > nextChar) {
					break;
				}
			}
			// Handle case where one string is a prefix of the other
			if (current.startsWith(next)) {
				return false;
			}
		}
		return true;
	}
	
	public static String returnClipboardValue() throws Exception {
		String link = "";
		link = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
		return link;
	}
	public static String mapCountryToCode(String country){
		String countryCode = "";
		switch (country){
			case "Australia":
				countryCode = "AU";
				break;
			case "Belgium":
				countryCode = "BE";
				break;
			case "Brazil":
				countryCode = "BR";
				break;
			case "Canada":
				countryCode = "CA";
				break;
			case "France":
				countryCode = "FR";
				break;
			case "Germany":
				countryCode = "DE";
				break;
			case "India":
				countryCode = "IN";
				break;
			case "Italy":
				countryCode = "IT";
				break;
			case "United States":
				countryCode = "US";
				break;
		}
		return countryCode;
	}


	public static void customSort(String order, String[] array) {
		final Map<Character, Integer> orderMap = new HashMap<>();
		String temp = order;
		int len = temp.length();
		for (int i = 0; i < len; i++) {
			orderMap.putIfAbsent(temp.charAt(i), orderMap.size());
		}
		Arrays.sort(array, new Comparator<String>() {
			@Override
			public int compare(String o1, String o2) {
				int min = Math.min(o1.length(), o2.length());
				for (int i = 0; i < min; i++) {
					Integer pos1 = orderMap.get(o1.charAt(i));
					if (pos1 == null) {
						// character not found, add it to the "end" of our ordering map
						pos1 = orderMap.size();
						orderMap.put(o1.charAt(i), pos1);
					}
					Integer pos2 = orderMap.get(o2.charAt(i));
					if (pos2 == null) {
						// character not found, add it to the "end" of our ordering map
						pos2 = orderMap.size();
						orderMap.put(o2.charAt(i), pos2);
					}
					if (pos1 != pos2)
						// If their different, we now know the ordering
						return pos1 - pos2;
				}
				// If the start with the same characters, the shortest string should be first
				return o1.length() - o2.length();
			}
		});
		reverse_array(array);
	}
	private static void reverse_array(String[] array){
		int length = array.length;
		for(int i = 0; i < length / 2; i++) {
			String swap = array[i];
			array[i] = array[length - i - 1];
			array[length - i - 1] = swap;
		}
	}

	public static boolean validateIfFileIsDownloaded(List<File> list, String name){
		for(int i = 0; i < list.size(); i++){
			Pattern p = Pattern.compile(name);
			Matcher m = p.matcher(list.get(i).getName());
			if(m.find()){
				new File(list.get(i).getAbsolutePath()).delete();
				return true;
			}
		}
		return false;
	}


	public static List<File> getFilesFromDirectory(String path, String[] extensions){
		List<File> filesList = new ArrayList<>();
		File folder = new File(path);
		List<File> files = (List<File>) FileUtils.listFiles(folder, extensions, true);
		for (File file : files) {
			filesList.add(file);
		}
		return filesList;
	}

	public static HashMap<Integer, List<WebElement>> getSubList(List<WebElement> lst, int subListSize){
		HashMap<Integer, List<WebElement>> listHashMap = new HashMap<>();
		int size = lst.size();
		int i = 0;
		int j = 0;
		while(i <= size - subListSize){
			j += 1;
			listHashMap.put(j ,lst.subList(i, (i + subListSize)));
			for(int k = 0; k < lst.subList(i, (i + subListSize)).size() - 1; k++){
				System.out.println(lst.subList(i, (i + subListSize)).get(k).getText());
			}
			i += subListSize;
		}
		return listHashMap;
	}

	public static String randomStringGenerator(){
		String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
		StringBuilder sb = new StringBuilder();
		Random random = new Random();
		int length = 7;
		for(int i = 0; i < length; i++) {
			int index = random.nextInt(alphabet.length());
			char randomChar = alphabet.charAt(index);
			sb.append(randomChar);
		}
		return sb.toString();
	}

	public static CrowdsIdAndNameModel getRandomCrowdValue(List<CrowdsIdAndNameModel> list){
		Random rand = new Random();
		return list.get(rand.nextInt(list.size()));
	}

	public static SurveysIdAndNameModel getRandomSurveyValue(List<SurveysIdAndNameModel> list){
		Random rand = new Random();
		return list.get(rand.nextInt(list.size()));
	}

	public static String getEnvironmentURL(String url){
		String environment = (String) TestManager.getTestContext().getTestProperty("environment");
		switch (environment.toLowerCase().trim()){
			case "data-qa":
				return "https://data-qa." + url;
			case "core-qa":
				return "https://core-qa." + url;
			case "qual-qa":
				return "https://qual-qa." + url;
			case "web-qa":
				return "https://web-qa." + url;
			default:
				return "https://www." + url;
		}
	}

	public static long generateRandomNumber(int n) {
		long min = (long) Math.pow(10, n - 1);
		return ThreadLocalRandom.current().nextLong(min, min * 10);
	}

	public static int generateRandomNumberBetweenMinAndMax(int min, int max) {
		Random random = new Random();
		return random.nextInt(max + 1 - min) + min;
	}

	public static String generateRandomAlphaNumericString(int len){
		StringBuilder sb = new StringBuilder(len);
		for (int i = 0; i < len; i++) {
			int index = (int)(ALPHA_NUMERIC_SEQUENCE.length() * Math.random());
			sb.append(ALPHA_NUMERIC_SEQUENCE.charAt(index));
		}
		return sb.toString();
	}


	public static String validateIfFileIsDownloadedWithoutDeletion(List<File> list, String name){
		for(int i = 0; i < list.size(); i++){
			Pattern p = Pattern.compile(name);
			Matcher m = p.matcher(list.get(i).getName());
			if(m.find()){
				return list.get(i).getName();
			}
		}
		return "";
	}

	public static String returnResponderCodeFromExport(String path) {
		int colIndex = 0;
		int startRow = 2;
		StringBuilder strb = new StringBuilder("");
		try {
			File file = new File(path);
			FileInputStream fis = new FileInputStream(file);
			XSSFWorkbook wb = new XSSFWorkbook(fis);
			XSSFSheet sheet = wb.getSheetAt(0);
			int maxRow = sheet.getLastRowNum();
			for (int i = startRow; i <= maxRow; i++) {
				Row row = sheet.getRow(i);
				Cell cell = row.getCell(colIndex);
				switch (cell.getCellType()) {
					case BLANK:
					case NUMERIC:
					case BOOLEAN:
						break;
					case STRING:
						System.out.println(cell.getStringCellValue());
						strb.append(cell.getStringCellValue()).append(",");
						break;
				}
			}
			fis.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return strb.toString().substring(0, strb.lastIndexOf(","));
	}

	public static void deleteFile(String path){
		new File(path).delete();
	}
}
