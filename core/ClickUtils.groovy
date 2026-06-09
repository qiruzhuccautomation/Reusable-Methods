package core

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.ElementClickInterceptedException
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.StaleElementReferenceException
import org.openqa.selenium.TimeoutException
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

public class ClickUtils {

	@Keyword
	static void waitAndClick(By locator, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		int attempts = 0
		int maxAttempts = 3

		while (attempts < maxAttempts) {
			try {
				WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator))
				js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element)
				element = wait.until(ExpectedConditions.elementToBeClickable(locator))
				element.click()

				KeywordUtil.logInfo("Clicked element successfully: ${locator}")
				return
			} catch (ElementClickInterceptedException | StaleElementReferenceException e) {
				attempts++
				KeywordUtil.logInfo("Retrying click for locator: ${locator}. Attempt ${attempts} of ${maxAttempts}")

				if (attempts == maxAttempts) {
					WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator))
					js.executeScript("arguments[0].click();", element)
					KeywordUtil.logInfo("Clicked element successfully using JavaScript fallback: ${locator}")
					return
				}
			} catch (TimeoutException e) {
				KeywordUtil.markFailedAndStop("Timed out after ${timeoutSeconds} seconds waiting to click element: ${locator}. Error: ${e.message}")
			} catch (Exception e) {
				KeywordUtil.markFailedAndStop("Failed to click element: ${locator}. Error: ${e.message}")
			}
		}
	}
}
