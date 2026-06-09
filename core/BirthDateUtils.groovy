package core

import com.kms.katalon.core.annotation.Keyword
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.StaleElementReferenceException
import org.openqa.selenium.TimeoutException
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class BirthDateUtils {

	@Keyword
	static void selectDateFromCalendar(
			WebDriver driver,
			WebDriverWait wait,
			String labelXpath,
			By openButtonLocator,
			By inputLocator,
			String expectedLabelText,
			String yearText,
			String monthYearText,
			String dayText,
			int timeoutSeconds = 25
	) {
		JavascriptExecutor js = (JavascriptExecutor) driver
		WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))

		VerifyUtils.verifyTextByXPath(labelXpath, expectedLabelText)

		ClickUtils.waitAndClick(openButtonLocator, timeoutSeconds)

		By dialog = By.cssSelector("div.MuiDialog-root")
		localWait.until(ExpectedConditions.visibilityOfElementLocated(dialog))

		By toolbarYear = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersToolbar')]//*[string-length(normalize-space())=4 and translate(normalize-space(),'0123456789','')='']"
				)
		clickFresh(driver, localWait, toolbarYear)

		By yearOption = By.xpath("//div[contains(@class,'MuiDialog-root')]//*[normalize-space()='" + yearText + "']")
		clickFresh(driver, localWait, yearOption)

		By calendarHeader = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersCalendarHeader')]"
				)
		By toolbarDate = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersToolbarText') and contains(normalize-space(.), ',')]"
				)

		try {
			localWait.until(ExpectedConditions.visibilityOfElementLocated(calendarHeader))
		} catch (TimeoutException ignored) {
			clickFresh(driver, localWait, toolbarDate)
			localWait.until(ExpectedConditions.visibilityOfElementLocated(calendarHeader))
		}

		navigateToTargetMonth(driver, localWait, monthYearText)

		By targetDay = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//button[normalize-space()='" + dayText + "' and not(@disabled)]"
				)
		clickFresh(driver, localWait, targetDay)

		By okButton = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//button[normalize-space()='OK' or .//span[normalize-space()='OK']]"
				)
		clickFresh(driver, localWait, okButton)

		localWait.until(ExpectedConditions.invisibilityOfElementLocated(dialog))

		String expectedValue = buildDateValue(monthYearText, dayText)
		localWait.until {
			String actual = driver.findElement(inputLocator).getAttribute("value")?.trim()
			actual == expectedValue
		}

		String actual = driver.findElement(inputLocator).getAttribute("value")?.trim()
		if (actual != expectedValue) {
			throw new AssertionError("Expected DOB '${expectedValue}' but found '${actual}'")
		}
	}


	private static void navigateToTargetMonth(WebDriver driver, WebDriverWait wait, String targetMonthYearText) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

		By monthHeader = By.xpath(
				"//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersCalendarHeader')]//*[normalize-space()='" + targetMonthYearText + "']" +
				" | //div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersCalendarHeader')]//*[contains(text(),' ')]"
				)

		By prevMonthButton = By.xpath(
				"(//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersCalendarHeader')]//button)[1]"
				)

		By nextMonthButton = By.xpath(
				"(//div[contains(@class,'MuiDialog-root')]//*[contains(@class,'MuiPickersCalendarHeader')]//button)[2]"
				)

		YearMonth targetMonth = YearMonth.parse(targetMonthYearText, formatter)

		for (int i = 0; i < 24; i++) {
			WebElement headerEl = wait.until(ExpectedConditions.visibilityOfElementLocated(monthHeader))
			String currentHeaderText = headerEl.getText().trim()
			YearMonth currentMonth = YearMonth.parse(currentHeaderText, formatter)

			if (currentMonth.equals(targetMonth)) {
				return
			}

			if (currentMonth.isAfter(targetMonth)) {
				clickFresh(driver, wait, prevMonthButton)
			} else {
				clickFresh(driver, wait, nextMonthButton)
			}
		}

		throw new AssertionError("Unable to reach target month/year: " + targetMonthYearText)
	}


	private static void clickFresh(WebDriver driver, WebDriverWait wait, By locator) {
		JavascriptExecutor js = (JavascriptExecutor) driver

		for (int i = 0; i < 3; i++) {
			try {
				WebElement el = wait.until(ExpectedConditions.refreshed(
						ExpectedConditions.presenceOfElementLocated(locator)
						))
				js.executeScript("arguments[0].scrollIntoView({block:'center'});", el)

				try {
					wait.until(ExpectedConditions.elementToBeClickable(locator))
					driver.findElement(locator).click()
				} catch (Exception ignored) {
					el = driver.findElement(locator)
					js.executeScript("arguments[0].click();", el)
				}
				return
			} catch (StaleElementReferenceException ignored) {
			}
		}

		throw new AssertionError("Unable to click element: " + locator)
	}

	private static String buildDateValue(String monthYearText, String dayText) {
		Map<String, String> months = [
			"January":"01", "February":"02", "March":"03", "April":"04",
			"May":"05", "June":"06", "July":"07", "August":"08",
			"September":"09", "October":"10", "November":"11", "December":"12"
		]

		String[] parts = monthYearText.split(" ")
		String month = months[parts[0]]
		String year = parts[1]
		String day = dayText.padLeft(2, '0')

		return "${month}/${day}/${year}"
	}
}