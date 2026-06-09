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
import org.openqa.selenium.support.ui.ExpectedConditions
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.*
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.FluentWait

import java.time.Duration



//The orignial reusable method that worked
/*public class DropdownUtils {
 @Keyword
 static void selectDropDownOption(By dropdownLocator, String optionText, int timeout = 15) {
 WebDriver driver = DriverFactory.getWebDriver()
 WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))
 WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(dropdownLocator))
 ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});", dropdown)
 // ✅ Only click if not already expanded
 String expanded = dropdown.getAttribute("aria-expanded")
 if (!"true".equalsIgnoreCase(expanded)) {
 wait.until(ExpectedConditions.elementToBeClickable(dropdown))
 try {
 dropdown.click()
 } catch (ElementClickInterceptedException e) {
 ((JavascriptExecutor)driver).executeScript("arguments[0].click();", dropdown)
 }
 }
 // Wait for listbox
 By listbox = By.xpath("//ul[@role='listbox']")
 wait.until(ExpectedConditions.visibilityOfElementLocated(listbox))
 // Click option
 By option = By.xpath("//li[@role='option' and normalize-space()='" + optionText + "']")
 WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(option))
 try {
 opt.click()
 } catch (ElementClickInterceptedException e) {
 ((JavascriptExecutor)driver).executeScript("arguments[0].click();", opt)
 }
 // Optional: wait for listbox to disappear (ensures selection applied)
 wait.until(ExpectedConditions.invisibilityOfElementLocated(listbox))
 }
 }*/

//The following is the second version that worked slowly
/*public class DropdownUtils {
 @Keyword
 static void selectDropDownOption(By dropdownLocator, String optionText) {
 selectDropDownOption(dropdownLocator, optionText, Integer.valueOf(15))
 }
 @Keyword
 static void selectDropDownOption(By dropdownLocator, String optionText, int timeout) {
 selectDropDownOption(dropdownLocator, optionText, Integer.valueOf(timeout))
 }
 @Keyword
 static void selectDropDownOption(By dropdownLocator, String optionText, Integer timeout) {
 WebDriver driver = DriverFactory.getWebDriver()
 WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout.longValue()))
 JavascriptExecutor js = (JavascriptExecutor) driver
 WebElement dropdown = wait.until(
 ExpectedConditions.presenceOfElementLocated(dropdownLocator)
 )
 wait.until { WebDriver d ->
 try {
 WebElement el = d.findElement(dropdownLocator)
 return el.isDisplayed() && el.isEnabled()
 } catch (Exception e) {
 return false
 }
 }
 dropdown = driver.findElement(dropdownLocator)
 scrollToElement(js, dropdown)
 String tagName = dropdown.getTagName()
 String role = dropdown.getAttribute("role")
 if ("input".equalsIgnoreCase(tagName) && "combobox".equalsIgnoreCase(role)) {
 selectFromMuiAutocompleteInput(driver, wait, js, dropdownLocator, dropdown, optionText)
 } else {
 selectFromMuiSelect(driver, wait, js, dropdownLocator, dropdown, optionText)
 }
 wait.until { WebDriver d ->
 WebElement updatedDropdown = d.findElement(dropdownLocator)
 String selectedAfter = getSelectedValue(updatedDropdown)
 return normalizeText(selectedAfter).equalsIgnoreCase(normalizeText(optionText))
 }
 WebElement finalDropdown = driver.findElement(dropdownLocator)
 assertSelectedValue(finalDropdown, optionText)
 println("Dropdown selected successfully. Expected: '${optionText}'")
 }
 private static void selectFromMuiSelect(
 WebDriver driver,
 WebDriverWait wait,
 JavascriptExecutor js,
 By dropdownLocator,
 WebElement dropdown,
 String optionText
 ) {
 // Always open the dropdown
 openMuiSelect(js, dropdown)
 WebElement option = wait.until { WebDriver d ->
 List<WebElement> options = d.findElements(
 By.xpath("//*[@role='option' or @role='button' or @role='menuitem']")
 )
 for (WebElement item : options) {
 if (!item.isDisplayed()) {
 continue
 }
 String itemText = normalizeText(item.getText())
 if (itemText.equalsIgnoreCase(normalizeText(optionText))) {
 return item
 }
 }
 return null
 }
 clickElement(js, option)
 }
 private static void selectFromMuiAutocompleteInput(
 WebDriver driver,
 WebDriverWait wait,
 JavascriptExecutor js,
 By dropdownLocator,
 WebElement input,
 String optionText
 ) {
 input.click()
 input.sendKeys(Keys.chord(Keys.CONTROL, "a"))
 input.sendKeys(Keys.BACK_SPACE)
 input.sendKeys(optionText)
 WebElement option = wait.until { WebDriver d ->
 List<WebElement> options = d.findElements(
 By.xpath("//*[@role='option' or @role='button' or @role='menuitem']")
 )
 for (WebElement item : options) {
 if (!item.isDisplayed()) {
 continue
 }
 String itemText = normalizeText(item.getText())
 if (itemText.equalsIgnoreCase(normalizeText(optionText))) {
 return item
 }
 }
 return null
 }
 clickElement(js, option)
 }
 private static void openMuiSelect(JavascriptExecutor js, WebElement dropdown) {
 try {
 js.executeScript("""
 const el = arguments[0];
 el.scrollIntoView({block:'center', inline:'nearest'});
 el.dispatchEvent(new MouseEvent('mousedown', {
 bubbles: true,
 cancelable: true,
 view: window
 }));
 el.dispatchEvent(new MouseEvent('mouseup', {
 bubbles: true,
 cancelable: true,
 view: window
 }));
 el.dispatchEvent(new MouseEvent('click', {
 bubbles: true,
 cancelable: true,
 view: window
 }));
 """, dropdown)
 } catch (Exception e) {
 dropdown.click()
 }
 }
 private static void clickElement(JavascriptExecutor js, WebElement element) {
 try {
 element.click()
 } catch (Exception e) {
 js.executeScript("arguments[0].click();", element)
 }
 }
 private static void scrollToElement(JavascriptExecutor js, WebElement element) {
 try {
 js.executeScript(
 "arguments[0].scrollIntoView({block:'center', inline:'nearest'});",
 element
 )
 } catch (Exception ignored) {
 }
 }
 private static String getSelectedValue(WebElement element) {
 String text = ""
 try {
 text = element.getText()
 } catch (Exception ignored) {
 text = ""
 }
 if (!normalizeText(text).isEmpty()) {
 return normalizeText(text)
 }
 String value = ""
 try {
 value = element.getAttribute("value")
 } catch (Exception ignored) {
 value = ""
 }
 return normalizeText(value)
 }
 private static void assertSelectedValue(WebElement dropdown, String expectedText) {
 String actualText = getSelectedValue(dropdown)
 String expected = normalizeText(expectedText)
 assert actualText.equalsIgnoreCase(expected) :
 "Dropdown selected value mismatch. Expected: '${expected}', Actual: '${actualText}'"
 }
 private static String normalizeText(String text) {
 return text == null ? "" : text.trim().replaceAll("\\s+", " ")
 }
 }*/


public class DropdownUtils {

	@Keyword
	static void selectDropDownOption(By dropdownLocator, String optionText) {
		selectDropDownOption(dropdownLocator, optionText, Integer.valueOf(10))
	}

	@Keyword
	static void selectDropDownOption(By dropdownLocator, String optionText, int timeout) {
		selectDropDownOption(dropdownLocator, optionText, Integer.valueOf(timeout))
	}

	@Keyword
	static void selectDropDownOption(By dropdownLocator, String optionText, Integer timeout) {
		WebDriver driver = DriverFactory.getWebDriver()
		JavascriptExecutor js = (JavascriptExecutor) driver


		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout.longValue()))
		wait.pollingEvery(Duration.ofMillis(75))
		wait.ignoring(NoSuchElementException.class)
		wait.ignoring(StaleElementReferenceException.class)


		WebElement dropdown = wait.until { WebDriver d ->
			WebElement el = d.findElement(dropdownLocator)
			return el.isDisplayed() && el.isEnabled() ? el : null
		}

		js.executeScript(
				"arguments[0].scrollIntoView({block:'center', inline:'nearest'});",
				dropdown
				)

		String tagName = dropdown.getTagName()
		String role = dropdown.getAttribute("role")

		if ("input".equalsIgnoreCase(tagName) && "combobox".equalsIgnoreCase(role)) {
			selectFromAutocompleteFast(driver, wait, js, dropdownLocator, dropdown, optionText)
		} else {
			selectFromMuiSelectFast(driver, wait, js, dropdownLocator, dropdown, optionText)
		}

		assertDropdownValueFast(driver, wait, js, dropdownLocator, optionText)
	}

	private static void selectFromMuiSelectFast(
			WebDriver driver,
			FluentWait<WebDriver> wait,
			JavascriptExecutor js,
			By dropdownLocator,
			WebElement dropdown,
			String optionText
	) {
		openDropdownFast(js, dropdown)

		Boolean clicked = wait.until { WebDriver d ->
			return (Boolean) js.executeScript("""
                const expected = arguments[0].trim();

                function isVisible(el) {
                    if (!el) return false;

                    const style = window.getComputedStyle(el);
                    const rect = el.getBoundingClientRect();

                    return style.display !== 'none'
                        && style.visibility !== 'hidden'
                        && style.opacity !== '0'
                        && rect.width > 0
                        && rect.height > 0;
                }

                const containers = Array.from(document.querySelectorAll(
                    '[role="listbox"], [role="menu"], .MuiAutocomplete-popper, .MuiPopover-root, .MuiMenu-paper'
                )).filter(isVisible);

                for (const container of containers) {
                    const items = Array.from(container.querySelectorAll(
                        '[role="option"], [role="button"], [role="menuitem"], li, button'
                    ));

                    for (const item of items) {
                        if (!isVisible(item)) continue;

                        const text = (item.innerText || item.textContent || '').trim();

                        if (text === expected) {
                            item.scrollIntoView({block:'center', inline:'nearest'});

                            item.dispatchEvent(new MouseEvent('mousedown', {
                                bubbles: true,
                                cancelable: true,
                                view: window
                            }));

                            item.dispatchEvent(new MouseEvent('mouseup', {
                                bubbles: true,
                                cancelable: true,
                                view: window
                            }));

                            item.click();

                            return true;
                        }
                    }
                }

                return false;
            """, optionText)
		}

		if (!clicked) {
			throw new NoSuchElementException("Dropdown option not found: '${optionText}'")
		}
	}

	private static void selectFromAutocompleteFast(
			WebDriver driver,
			FluentWait<WebDriver> wait,
			JavascriptExecutor js,
			By dropdownLocator,
			WebElement input,
			String optionText
	) {
		input.click()

		// Clear the existing value quickly
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"))
		input.sendKeys(Keys.BACK_SPACE)

		// Type expected value to reduce the number of visible options
		input.sendKeys(optionText)

		Boolean clicked = wait.until { WebDriver d ->
			return (Boolean) js.executeScript("""
                const expected = arguments[0].trim();

                function isVisible(el) {
                    if (!el) return false;

                    const style = window.getComputedStyle(el);
                    const rect = el.getBoundingClientRect();

                    return style.display !== 'none'
                        && style.visibility !== 'hidden'
                        && style.opacity !== '0'
                        && rect.width > 0
                        && rect.height > 0;
                }

                const containers = Array.from(document.querySelectorAll(
                    '[role="listbox"], .MuiAutocomplete-popper, .MuiPopper-root'
                )).filter(isVisible);

                for (const container of containers) {
                    const items = Array.from(container.querySelectorAll(
                        '[role="option"], [role="button"], [role="menuitem"], li, button'
                    ));

                    for (const item of items) {
                        if (!isVisible(item)) continue;

                        const text = (item.innerText || item.textContent || '').trim();

                        if (text === expected) {
                            item.scrollIntoView({block:'center', inline:'nearest'});

                            item.dispatchEvent(new MouseEvent('mousedown', {
                                bubbles: true,
                                cancelable: true,
                                view: window
                            }));

                            item.dispatchEvent(new MouseEvent('mouseup', {
                                bubbles: true,
                                cancelable: true,
                                view: window
                            }));

                            item.click();

                            return true;
                        }
                    }
                }

                return false;
            """, optionText)
		}

		if (!clicked) {
			throw new NoSuchElementException("Autocomplete option not found: '${optionText}'")
		}
	}

	private static void openDropdownFast(JavascriptExecutor js, WebElement dropdown) {
		js.executeScript("""
            const el = arguments[0];

            el.scrollIntoView({block:'center', inline:'nearest'});

            el.dispatchEvent(new MouseEvent('mousedown', {
                bubbles: true,
                cancelable: true,
                view: window
            }));

            el.dispatchEvent(new MouseEvent('mouseup', {
                bubbles: true,
                cancelable: true,
                view: window
            }));

            el.dispatchEvent(new MouseEvent('click', {
                bubbles: true,
                cancelable: true,
                view: window
            }));
        """, dropdown)
	}

	private static void assertDropdownValueFast(
			WebDriver driver,
			FluentWait<WebDriver> wait,
			JavascriptExecutor js,
			By dropdownLocator,
			String expectedText
	) {
		Boolean selectedCorrectly = wait.until { WebDriver d ->
			WebElement el = d.findElement(dropdownLocator)
			String actualValue = getSelectedValue(js, el)

			return normalizeText(actualValue).equalsIgnoreCase(normalizeText(expectedText))
		}

		assert selectedCorrectly :
		"Dropdown selected value mismatch. Expected: '${expectedText}'"
	}

	private static String getSelectedValue(JavascriptExecutor js, WebElement element) {
		String value = ""

		try {
			value = (String) js.executeScript("""
                const el = arguments[0];

                return (
                    el.value ||
                    el.getAttribute('value') ||
                    el.innerText ||
                    el.textContent ||
                    ''
                );
            """, element)
		} catch (Exception ignored) {
			value = ""
		}

		return normalizeText(value)
	}

	private static String normalizeText(String text) {
		return text == null ? "" : text.trim().replaceAll("\\s+", " ")
	}
}


