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
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.*
import org.openqa.selenium.support.ui.*
import java.time.Duration

public class MuiDropdownUtils {

	static void selectMuiDropdownOption(
			WebDriver driver,
			WebDriverWait wait,
			By dropdownBy,
			String optionText
	) {
		JavascriptExecutor js = (JavascriptExecutor) driver
		Actions actions = new Actions(driver)

		WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(dropdownBy))

		js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", dropdown)

		wait.until { WebDriver d ->
			dropdown.isDisplayed() && dropdown.isEnabled()
		}

		// MUI Select usually opens on mousedown, not normal click.
		try {
			actions.moveToElement(dropdown).clickAndHold().release().perform()
		} catch (Exception ignored) {
			js.executeScript("""
                const el = arguments[0];
                el.dispatchEvent(new MouseEvent('mousedown', {
                    bubbles: true,
                    cancelable: true,
                    view: window
                }));
            """, dropdown)
		}

		// Fallback: force mousedown if Actions did not open it.
		if (driver.findElements(By.xpath("//ul[@role='listbox'] | //li[@role='option']")).isEmpty()) {
			js.executeScript("""
                const el = arguments[0];
                el.dispatchEvent(new MouseEvent('mousedown', {
                    bubbles: true,
                    cancelable: true,
                    view: window
                }));
            """, dropdown)
		}

		wait.until(ExpectedConditions.presenceOfElementLocated(
				By.xpath("//ul[@role='listbox'] | //li[@role='option']")
				))

		String safeOptionText = optionText.replace("'", "\\'")

		By optionBy = By.xpath(
				"//li[@role='option' and normalize-space()='" + optionText + "']" +
				" | //ul[@role='listbox']//li[normalize-space()='" + optionText + "']"
				)

		WebElement option = wait.until(ExpectedConditions.elementToBeClickable(optionBy))
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", option)

		try {
			option.click()
		} catch (Exception ignored) {
			js.executeScript("arguments[0].click();", option)
		}

		wait.until(ExpectedConditions.invisibilityOfElementLocated(
				By.xpath("//ul[@role='listbox']")
				))
	}
}