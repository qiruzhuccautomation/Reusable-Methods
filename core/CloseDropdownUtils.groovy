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

public class CloseDropdownUtils {

	static void closeMuiDropdown(WebDriver driver, WebDriverWait wait) {
		JavascriptExecutor js = (JavascriptExecutor) driver

		By dropdownOverlayLocator = By.xpath(
				"//ul[@role='listbox'] | " +
				"//div[contains(@class,'MuiPopover-root')] | " +
				"//div[contains(@class,'MuiMenu-paper')]"
				)

		By backdropLocator = By.cssSelector(".MuiBackdrop-root")

		if (driver.findElements(dropdownOverlayLocator).isEmpty()) {
			return
		}

		try {
			WebElement active = driver.switchTo().activeElement()
			if (active != null) {
				active.sendKeys(Keys.ESCAPE)
				wait.until(ExpectedConditions.invisibilityOfElementLocated(dropdownOverlayLocator))
				return
			}
		} catch (Exception ignored) {
		}

		try {
			List<WebElement> backdrops = driver.findElements(backdropLocator)
			WebElement visibleBackdrop = backdrops.find { it.isDisplayed() }
			if (visibleBackdrop != null) {
				js.executeScript("arguments[0].click();", visibleBackdrop)
				wait.until(ExpectedConditions.invisibilityOfElementLocated(dropdownOverlayLocator))
				return
			}
		} catch (Exception ignored) {
		}

		try {
			WebElement body = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")))
			js.executeScript("arguments[0].click();", body)
			wait.until(ExpectedConditions.invisibilityOfElementLocated(dropdownOverlayLocator))
			return
		} catch (Exception ignored) {
		}

		throw new AssertionError("Failed to close MUI dropdown.")
	}
}


