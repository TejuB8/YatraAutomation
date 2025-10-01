package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {
		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable-notifications");

		WebDriver wd = new ChromeDriver(chromeOptions);
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));

		wd.manage().window().maximize();
		wd.get("https://www.yatra.com/");
		
		closePopUp(wait);

		clickDepartureDate(wait);
		WebElement currentMonthWebElement=selectTheMonthFromcalendar(wait,0); 
		WebElement nexttMonthWebElement=selectTheMonthFromcalendar(wait,1);
	
		Thread.sleep(2000);
		
		String lowestPriceforThecurrentMonth=getMeLowtestPrice(currentMonthWebElement);
		String lowestPriceforTheNextMonth=getMeLowtestPrice(nexttMonthWebElement);
		
		System.out.println(lowestPriceforThecurrentMonth);
		System.out.println(lowestPriceforTheNextMonth);
		
		compareToMonthsPrices(lowestPriceforThecurrentMonth,lowestPriceforTheNextMonth);
		
	}

	private static void clickDepartureDate(WebDriverWait wait) {
		By departureDateButtonLocator = By.xpath("//div[@aria-label='Departure Date inputbox' and @role='button']");

		WebElement departureDateButtonWebElement = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));

		departureDateButtonWebElement.click();
	}

	private static void closePopUp(WebDriverWait wait) {
		By popUplocator=By.xpath("//div[contains(@class,'style_popup')][1]");
		try {
		WebElement popUpWebElement=wait.until(ExpectedConditions.visibilityOfElementLocated(popUplocator));
		WebElement crossButton=popUpWebElement.findElement(By.xpath("//img[@alt='cross']"));
		crossButton.click();
		
		}
		catch(TimeoutException e) {
			System.out.println("Pop Up is not shown!!");
		}
	}

	private static String getMeLowtestPrice(WebElement monthWebElement) {
		By priceLocator = By.xpath(".//span[contains(@class,'custom-day-content')]");
		List<WebElement> priceLocatorList = monthWebElement.findElements(priceLocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement=null;

		for (WebElement price : priceLocatorList) {
			String priceString = price.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replaceAll(",", "");
				int priceInt = Integer.parseInt(priceString);

				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement=price;
				}
			}
		}

	
		WebElement dateElement=priceElement.findElement(By.xpath(".//../.."));
	    String result=dateElement.getAttribute("aria-label")+ "----Price is Rs" + lowestPrice;
		return result;
	}
	
	public static WebElement selectTheMonthFromcalendar(WebDriverWait wait,int index) {
		By calendarMonthsLocator = By.xpath("//div[@class='react-datepicker__month-container']");
		List<WebElement> calendarMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));
		WebElement monthCalendarWebElement = calendarMonthsList.get(index);
		return monthCalendarWebElement;
	}
	
	public static void compareToMonthsPrices(String currentMonthPrice,String nextMonthPrice) {
		
		int currentMonthRSIndex=currentMonthPrice.indexOf("Rs");
		int nextMonthRSIndex=nextMonthPrice.indexOf("Rs");
		String currentPrice=currentMonthPrice.substring(currentMonthRSIndex+2);
		String nextPrice=nextMonthPrice.substring(nextMonthRSIndex+2);
		
		int current=Integer.parseInt(currentPrice);
		int next=Integer.parseInt(nextPrice);
		
		
		if(current<next) {
			System.out.println("The lowest month for the two months is:" + current);
		}
		else if(next<current) {
			System.out.println("The lowest month for the two months is:" + next);
		}else {
			System.out.println("Price is same for Both the both choose whatever you prefer");
		}
		
	
	}

}
