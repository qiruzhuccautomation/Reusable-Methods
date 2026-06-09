/*package core

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

class RaceUtils {

	@Keyword
	static void clearAndSelectTwoOrThreeRaceOptions(By dropdownLocator, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		WebElement raceDropdownElement = wait.until(
				ExpectedConditions.elementToBeClickable(dropdownLocator)
				)

		js.executeScript("arguments[0].scrollIntoView({block:'center'});", raceDropdownElement)

		try {
			raceDropdownElement.click()
		} catch (Exception e) {
			js.executeScript("arguments[0].click();", raceDropdownElement)
		}

		By visibleRaceOptionsLocator = By.xpath(
				"//li[@role='option' and not(contains(@style,'display: none')) and normalize-space()]"
				)
		wait.until(ExpectedConditions.visibilityOfElementLocated(visibleRaceOptionsLocator))

		def jsClick = { WebElement el ->
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", el)
			try {
				el.click()
			} catch (Exception ex) {
				js.executeScript("arguments[0].click();", el)
			}
		}

		def getVisibleRaceOptions = {
			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(visibleRaceOptionsLocator))
			driver.findElements(visibleRaceOptionsLocator).findAll {
				it.isDisplayed() && it.getText().trim()
			}
		}

		def getSelectedRaceTexts = {
			List<WebElement> currentOptions = getVisibleRaceOptions()
			currentOptions.findAll { opt ->
				"true".equalsIgnoreCase(opt.getAttribute("aria-selected"))
			}.collect { it.getText().trim() }
		}

		def clickOptionByText = { String txt ->
			By optionByText = By.xpath("//li[@role='option' and normalize-space()=\"${txt}\"]")
			WebElement optionEl = wait.until(ExpectedConditions.elementToBeClickable(optionByText))
			jsClick(optionEl)
		}

		List<String> initiallySelectedRaceTexts = getSelectedRaceTexts()

		if (!initiallySelectedRaceTexts.isEmpty()) {
			println("Already selected race option(s) found: " + initiallySelectedRaceTexts)
			for (String txt : initiallySelectedRaceTexts) {
				println("Deselecting: " + txt)
				clickOptionByText(txt)
			}
		} else {
			println("No pre-selected race options found.")
		}

		List<WebElement> availableRaceOptions = getVisibleRaceOptions()
		List<String> availableRaceTexts = availableRaceOptions.collect { it.getText().trim() }.findAll { it }

		int toSelect = availableRaceTexts.size() >= 3 ? 3 : Math.min(2, availableRaceTexts.size())

		if (toSelect == 0) {
			throw new AssertionError("No race options are available to select.")
		}

		println("Selecting " + toSelect + " race option(s).")

		for (int i = 0; i < toSelect; i++) {
			String txt = availableRaceTexts[i]
			println("Selecting: " + txt)

			By optionByText = By.xpath("//li[@role='option' and normalize-space()=\"${txt}\"]")
			WebElement optionEl = wait.until(ExpectedConditions.elementToBeClickable(optionByText))

			if (!"true".equalsIgnoreCase(optionEl.getAttribute("aria-selected"))) {
				jsClick(optionEl)
			}
		}

		List<String> finalSelectedRaceTexts = getSelectedRaceTexts()
		println("Final selected race option(s): " + finalSelectedRaceTexts)

		if (finalSelectedRaceTexts.size() < 2 || finalSelectedRaceTexts.size() > 3) {
			throw new AssertionError(
			"Expected 2 to 3 selected race options, but found: " + finalSelectedRaceTexts.size()
			)
		}

		new Actions(driver).sendKeys(Keys.ESCAPE).perform()
	}
}*/

package core

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

class RaceUtils {

	@Keyword
	static void clearAndSelectTwoOrThreeRaceOptions(By dropdownLocator, int timeoutSeconds = 15) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		WebElement dropdownElement = wait.until(
				ExpectedConditions.elementToBeClickable(dropdownLocator)
		)

		js.executeScript("arguments[0].scrollIntoView({block:'center'});", dropdownElement)

		openMuiDropdown(driver, wait, js, dropdownElement)

		/*
		 * Supports MUI dropdown options rendered as:
		 * - li role='option'
		 * - div role='option'
		 * - button role='option'
		 * - role='button'
		 * - MuiMenuItem-root
		 *
		 * The locator is scoped to the opened MUI menu/listbox so it does not pick up
		 * unrelated page buttons like Yes, No, Back, Save & Next, Exit, etc.
		 */
		By visibleOptionsLocator = By.xpath(
				"//*[self::ul or self::div]" +
				"[" +
					"@role='listbox' or @role='menu' or " +
					"contains(@class,'MuiMenu-list') or " +
					"contains(@class,'MuiPopover-paper') or " +
					"contains(@class,'MuiMenu-paper')" +
				"]" +
				"//*[(" +
					"@role='option' or " +
					"@role='button' or " +
					"contains(@class,'MuiMenuItem-root')" +
				") and normalize-space()]" +
				"[not(@aria-hidden='true')]"
		)

		wait.until { WebDriver d ->
			List<WebElement> options = d.findElements(visibleOptionsLocator)
			return options.any { safeDisplayed(it) && it.getText()?.trim() }
		}

		def jsClick = { WebElement el ->
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", el)
			try {
				wait.until(ExpectedConditions.elementToBeClickable(el))
				el.click()
			} catch (Exception ex) {
				js.executeScript("arguments[0].click();", el)
			}
		}

		def getVisibleOptions = {
			List<WebElement> options = driver.findElements(visibleOptionsLocator)
			return options.findAll {
				safeDisplayed(it) && it.getText()?.trim()
			}
		}

		def isSelectedOption = { WebElement opt ->
			String ariaSelected = opt.getAttribute("aria-selected")
			String ariaPressed = opt.getAttribute("aria-pressed")
			String checked = opt.getAttribute("aria-checked")
			String className = opt.getAttribute("class") ?: ""

			return "true".equalsIgnoreCase(ariaSelected) ||
				   "true".equalsIgnoreCase(ariaPressed) ||
				   "true".equalsIgnoreCase(checked) ||
				   className.contains("Mui-selected")
		}

		def getSelectedTexts = {
			List<WebElement> currentOptions = getVisibleOptions()
			return currentOptions.findAll { opt ->
				isSelectedOption(opt)
			}.collect { it.getText().trim() }
		}

		def xpathTextLiteral = { String text ->
			if (!text.contains("'")) {
				return "'${text}'"
			}
			if (!text.contains('"')) {
				return "\"${text}\""
			}
			return "concat('" + text.replace("'", "',\"'\",'") + "')"
		}

		def clickOptionByText = { String txt ->
			String safeText = xpathTextLiteral(txt)

			By optionByText = By.xpath(
					"//*[self::ul or self::div]" +
					"[" +
						"@role='listbox' or @role='menu' or " +
						"contains(@class,'MuiMenu-list') or " +
						"contains(@class,'MuiPopover-paper') or " +
						"contains(@class,'MuiMenu-paper')" +
					"]" +
					"//*[(" +
						"@role='option' or " +
						"@role='button' or " +
						"contains(@class,'MuiMenuItem-root')" +
					") and normalize-space()=${safeText}]"
			)

			WebElement optionEl = wait.until(ExpectedConditions.elementToBeClickable(optionByText))
			jsClick(optionEl)
		}

		List<String> initiallySelectedTexts = getSelectedTexts()

		if (!initiallySelectedTexts.isEmpty()) {
			println("Already selected option(s) found: " + initiallySelectedTexts)

			for (String txt : initiallySelectedTexts) {
				println("Deselecting: " + txt)
				clickOptionByText(txt)
			}
		} else {
			println("No pre-selected options found.")
		}

		List<WebElement> availableOptions = getVisibleOptions()
		List<String> availableTexts = availableOptions.collect {
			it.getText().trim()
		}.findAll {
			it
		}.unique()

		int toSelect = availableTexts.size() >= 3 ? 3 : Math.min(2, availableTexts.size())

		if (toSelect == 0) {
			throw new AssertionError("No dropdown options are available to select.")
		}

		println("Selecting " + toSelect + " option(s).")

		for (int i = 0; i < toSelect; i++) {
			String txt = availableTexts[i]
			println("Selecting: " + txt)

			clickOptionByText(txt)
		}

		List<String> finalSelectedTexts = getSelectedTexts()
		println("Final selected option(s): " + finalSelectedTexts)

		if (finalSelectedTexts.size() < 2 || finalSelectedTexts.size() > 3) {
			throw new AssertionError(
					"Expected 2 to 3 selected options, but found: " + finalSelectedTexts.size() +
					". Selected options: " + finalSelectedTexts
			)
		}

		new Actions(driver).sendKeys(Keys.ESCAPE).perform()
	}

	private static void openMuiDropdown(
			WebDriver driver,
			WebDriverWait wait,
			JavascriptExecutor js,
			WebElement dropdownElement
	) {
		try {
			dropdownElement.click()
		} catch (Exception e1) {
			try {
				new Actions(driver).moveToElement(dropdownElement).click().perform()
			} catch (Exception e2) {
				js.executeScript("arguments[0].click();", dropdownElement)
			}
		}

		/*
		 * MUI sometimes needs a real mouse event instead of only JavaScript click.
		 * This helps when the element is a div role='button'.
		 */
		try {
			js.executeScript("""
				var element = arguments[0];
				element.dispatchEvent(new MouseEvent('mousedown', {
					bubbles: true,
					cancelable: true,
					view: window
				}));
				element.dispatchEvent(new MouseEvent('mouseup', {
					bubbles: true,
					cancelable: true,
					view: window
				}));
				element.dispatchEvent(new MouseEvent('click', {
					bubbles: true,
					cancelable: true,
					view: window
				}));
			""", dropdownElement)
		} catch (Exception ignored) {
			// Continue to wait below.
		}

		By openedMenuLocator = By.xpath(
				"//*[self::ul or self::div]" +
				"[" +
					"@role='listbox' or @role='menu' or " +
					"contains(@class,'MuiMenu-list') or " +
					"contains(@class,'MuiPopover-paper') or " +
					"contains(@class,'MuiMenu-paper')" +
				"]"
		)

		wait.until { WebDriver d ->
			List<WebElement> menus = d.findElements(openedMenuLocator)
			return menus.any { safeDisplayed(it) }
		}
	}

	private static boolean safeDisplayed(WebElement element) {
		try {
			return element != null && element.isDisplayed()
		} catch (Exception e) {
			return false
		}
	}
}