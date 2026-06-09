package core

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import internal.GlobalVariable

import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

class OverlayUtils {

	@Keyword
	static void closeMuiOverlays(WebDriver driver, int timeoutSeconds = 5) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		By overlayLocator = By.xpath(
				"//ul[@role='listbox'] | " +
				"//div[contains(@class,'MuiPopover-root')] | " +
				"//div[contains(@class,'MuiMenu-paper')] | " +
				"//div[contains(@class,'MuiDialog-root')]"
				)

		if (driver.findElements(overlayLocator).isEmpty()) {
			return
		}

		try {
			new Actions(driver)
					.sendKeys(Keys.ESCAPE)
					.pause(Duration.ofMillis(200))
					.sendKeys(Keys.ESCAPE)
					.perform()

			wait.until(ExpectedConditions.invisibilityOfElementLocated(overlayLocator))
			return
		} catch (Exception ignored) {
		}

		try {
			List<WebElement> backdrops = driver.findElements(By.cssSelector(".MuiBackdrop-root"))
			WebElement visibleBackdrop = backdrops.find { it.isDisplayed() }
			if (visibleBackdrop != null) {
				js.executeScript("arguments[0].click();", visibleBackdrop)
				wait.until(ExpectedConditions.invisibilityOfElementLocated(overlayLocator))
				return
			}
		} catch (Exception ignored) {
		}

		try {
			js.executeScript("document.body.click();")
			wait.until(ExpectedConditions.invisibilityOfElementLocated(overlayLocator))
			return
		} catch (Exception ignored) {
		}

		throw new AssertionError("Failed to close MUI overlay or dropdown.")
	}
}
