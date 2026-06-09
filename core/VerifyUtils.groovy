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
import org.openqa.selenium.*
import org.openqa.selenium.support.ui.*
import java.time.Duration

/*public class VerifyUtils {

	@Keyword
	public static void verifyTextByXPath(String xpath, String expectedText, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))

		By locator = By.xpath(xpath)
		WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator))

		String actual = el.getText().trim()
		if (actual != expectedText.trim()) {
			throw new AssertionError("Expected '${expectedText}' but found '${actual}' for xpath=${xpath}")
		}
	}
}*/

public class VerifyUtils {
		static void verifyTextByXPath(String xpath, String expectedText) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15))
		
		WebElement element = wait.until(
			ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)))
		
		String actualText = element.getText()
			.replace('\u00A0', ' ')
			.replaceAll("\\s+", " ")
			.trim()
		
		String normalizedExpected = expectedText
			.replace('\u00A0', ' ')
			.replaceAll("\\s+", " ")
			.trim()
		
		assert actualText == normalizedExpected :
			"Expected '${normalizedExpected}' but found '${actualText}' for xpath=${xpath}"
		}
}