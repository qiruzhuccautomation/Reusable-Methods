package core

import java.time.Duration
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.StaleElementReferenceException
import org.openqa.selenium.TimeoutException
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory

/*public class DateOfBirthUtils {

	@Keyword
	static void enterDateDirectly(By dateInputLocator, String dateValue, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		int attempts = 0
		int maxAttempts = 3

		while (attempts < maxAttempts) {
			try {
				WebElement dateInput = wait.until(ExpectedConditions.presenceOfElementLocated(dateInputLocator))
				wait.until(ExpectedConditions.visibilityOf(dateInput))

				js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", dateInput)
				wait.until(ExpectedConditions.elementToBeClickable(dateInput))

				dateInput.click()
				dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"))
				dateInput.sendKeys(Keys.DELETE)
				dateInput.sendKeys(dateValue)
				dateInput.sendKeys(Keys.TAB)

				wait.until(ExpectedConditions.attributeToBe(dateInputLocator, "value", dateValue))

				KeywordUtil.logInfo("Date entered successfully: ${dateValue} into ${dateInputLocator}")
				return
			} catch (StaleElementReferenceException e) {
				attempts++
				KeywordUtil.logInfo("Retrying date entry for locator: ${dateInputLocator}. Attempt ${attempts} of ${maxAttempts}")
			} catch (TimeoutException e) {
				KeywordUtil.markFailedAndStop("Timed out after ${timeoutSeconds} seconds entering date '${dateValue}' into: ${dateInputLocator}. Error: ${e.message}")
			} catch (Exception e) {
				attempts++
				if (attempts == maxAttempts) {
					KeywordUtil.markFailedAndStop("Failed to enter date '${dateValue}' into: ${dateInputLocator}. Error: ${e.message}")
				}
			}
		}
	}
}*/

public class DateOfBirthUtils {
@Keyword
static void enterDateDirectly(By dateInputLocator, String dateValue, int timeoutSeconds = 15) {
	WebDriver driver = DriverFactory.getWebDriver()
	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
	JavascriptExecutor js = (JavascriptExecutor) driver

	// Check whether the React page crashed before looking for the DOB field
	List<WebElement> reactErrors = driver.findElements(
		By.xpath("//*[contains(normalize-space(),'Minified React error') or contains(normalize-space(),'There was a problem displaying contents')]")
	)

	if (!reactErrors.isEmpty()) {
		KeywordUtil.markFailedAndStop(
			"Application page crashed before entering date '${dateValue}'. " +
			"React error shown on page: ${reactErrors[0].getText()}"
		)
	}

	int attempts = 0
	int maxAttempts = 3

	while (attempts < maxAttempts) {
		try {
			WebElement dateInput = wait.until(ExpectedConditions.presenceOfElementLocated(dateInputLocator))
			wait.until(ExpectedConditions.visibilityOf(dateInput))

			js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", dateInput)
			wait.until(ExpectedConditions.elementToBeClickable(dateInput))

			dateInput.click()
			dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"))
			dateInput.sendKeys(Keys.DELETE)
			dateInput.sendKeys(dateValue)
			dateInput.sendKeys(Keys.TAB)

			wait.until(ExpectedConditions.attributeToBe(dateInputLocator, "value", dateValue))

			KeywordUtil.logInfo("Date entered successfully: ${dateValue} into ${dateInputLocator}")
			return

		} catch (StaleElementReferenceException e) {
			attempts++
			KeywordUtil.logInfo("Retrying date entry for locator: ${dateInputLocator}. Attempt ${attempts} of ${maxAttempts}")

		} catch (TimeoutException e) {
			KeywordUtil.markFailedAndStop(
				"Timed out after ${timeoutSeconds} seconds entering date '${dateValue}' into: ${dateInputLocator}. " +
				"The DOB field was not found. The page may not have loaded correctly, or the application may have crashed. Error: ${e.message}"
			)

		} catch (Exception e) {
			attempts++
			if (attempts == maxAttempts) {
				KeywordUtil.markFailedAndStop("Failed to enter date '${dateValue}' into: ${dateInputLocator}. Error: ${e.message}")
			}
		}
	}
 }
}