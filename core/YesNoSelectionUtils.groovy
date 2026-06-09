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

class YesNoSelectionUtils {

	@Keyword
	static void selectOptionIfNotSelected(WebDriver driver, WebDriverWait wait, String optionXpath, String selectedXpath, String optionName = "Option") {
		By optionLocator = By.xpath(optionXpath)
		By selectedLocator = By.xpath(selectedXpath)
		JavascriptExecutor js = (JavascriptExecutor) driver

		// If already selected, just assert and return
		if (!driver.findElements(selectedLocator).isEmpty()) {
			WebElement selectedEl = driver.findElement(selectedLocator)
			if (!selectedEl.isDisplayed()) {
				throw new AssertionError("ASSERTION FAILED — '${optionName}' is selected in DOM but not visible.")
			}
			return
		}

		// Not selected yet, so try to select it
		try {
			WebElement optionEl = wait.until(ExpectedConditions.visibilityOfElementLocated(optionLocator))
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", optionEl)

			try {
				wait.until(ExpectedConditions.elementToBeClickable(optionLocator))
				optionEl = driver.findElement(optionLocator)
				optionEl.click()
			} catch (Exception e) {
				optionEl = driver.findElement(optionLocator)
				js.executeScript("arguments[0].click();", optionEl)
			}

			wait.until(ExpectedConditions.visibilityOfElementLocated(selectedLocator))
		} catch (TimeoutException | StaleElementReferenceException e) {
			throw new AssertionError("ASSERTION FAILED — Unable to select '${optionName}' using locator: " + optionXpath, e)
		}

		// Final assertion
		if (driver.findElements(selectedLocator).isEmpty()) {
			throw new AssertionError("ASSERTION FAILED — '${optionName}' not selected for: " + optionXpath)
		}

		WebElement selectedEl = driver.findElement(selectedLocator)
		if (!selectedEl.isDisplayed()) {
			throw new AssertionError("ASSERTION FAILED — '${optionName}' selected element is not visible for: " + selectedXpath)
		}
	}
}