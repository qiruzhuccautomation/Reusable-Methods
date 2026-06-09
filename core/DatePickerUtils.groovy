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

class DatePickerUtils {

	@Keyword
	static void selectNextDayByFieldLabel(WebDriver driver, WebDriverWait wait, String fieldLabel) {
		JavascriptExecutor js = (JavascriptExecutor) driver

		By dateIcon = By.xpath("//label[normalize-space(.)='" + fieldLabel + "']/following::button[1]")

		// Visible dialog only
		By visibleDialog = By.xpath(
				"//div[contains(@class,'MuiDialog-root') and not(contains(@style,'display: none'))]"
				)

		By okButton = By.xpath(
				"//div[contains(@class,'MuiDialog-root') and not(contains(@style,'display: none'))]" +
				"//button[normalize-space()='OK' or .//*[normalize-space()='OK']]"
				)

		try {
			WebElement iconEl = wait.until(ExpectedConditions.visibilityOfElementLocated(dateIcon))
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", iconEl)

			try {
				wait.until(ExpectedConditions.elementToBeClickable(dateIcon)).click()
			} catch (Exception e) {
				js.executeScript("arguments[0].click();", iconEl)
			}

			WebElement dialogEl = wait.until(ExpectedConditions.visibilityOfElementLocated(visibleDialog))

			By selectedDayBtn = By.xpath(
					"//div[contains(@class,'MuiDialog-root') and not(contains(@style,'display: none'))]" +
					"//button[contains(@class,'MuiPickersDay-daySelected') or contains(@class,'Mui-selected')]"
					)

			WebElement selectedDayEl = wait.until(ExpectedConditions.visibilityOfElementLocated(selectedDayBtn))
			String selectedText = selectedDayEl.getText().trim()

			if (!selectedText.isInteger()) {
				throw new AssertionError(
				"ASSERTION FAILED — Could not read selected day for field: " +
				fieldLabel + ". Actual text: [" + selectedText + "]"
				)
			}

			int currentDay = Integer.parseInt(selectedText)
			int nextDay = currentDay + 1

			By nextDayBtn = By.xpath(
					"//div[contains(@class,'MuiDialog-root') and not(contains(@style,'display: none'))]" +
					"//button[contains(@class,'MuiPickersDay-day') and .//p[normalize-space()='" + nextDay + "']]"
					)

			println "fieldLabel = " + fieldLabel
			println "selectedText = [" + selectedText + "]"
			println "nextDay = " + nextDay
			println "nextDay matches = " + driver.findElements(nextDayBtn).size()

			WebElement nextDayEl = wait.until(ExpectedConditions.visibilityOfElementLocated(nextDayBtn))
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", nextDayEl)

			try {
				wait.until(ExpectedConditions.elementToBeClickable(nextDayBtn)).click()
			} catch (Exception e) {
				js.executeScript("arguments[0].click();", nextDayEl)
			}

			WebElement okEl = wait.until(ExpectedConditions.visibilityOfElementLocated(okButton))
			try {
				wait.until(ExpectedConditions.elementToBeClickable(okButton)).click()
			} catch (Exception e) {
				js.executeScript("arguments[0].click();", okEl)
			}
		} catch (TimeoutException | StaleElementReferenceException e) {
			throw new AssertionError(
			"ASSERTION FAILED — Unable to select next day for field: " + fieldLabel, e
			)
		}
	}
}