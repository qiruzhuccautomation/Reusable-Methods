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

import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

class CheckboxUtils {

	@Keyword
	static void selectCheckboxIfNotSelected(By checkboxLocator, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		WebElement checkbox = wait.until(
				ExpectedConditions.presenceOfElementLocated(checkboxLocator)
				)

		js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", checkbox)

		if (!checkbox.isSelected()) {
			try {
				checkbox.click()
			} catch (Exception e) {
				js.executeScript("arguments[0].click();", checkbox)
			}
		}

		WebElement updatedCheckbox = wait.until(
				ExpectedConditions.presenceOfElementLocated(checkboxLocator)
				)

		if (!updatedCheckbox.isSelected()) {
			throw new AssertionError("Checkbox was not selected: " + checkboxLocator)
		}
	}
}
