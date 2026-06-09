package core

import com.kms.katalon.core.annotation.Keyword
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

public class ButtonClickUtils {

	@Keyword
	static void clickEnabledSaveNext(WebDriver driver, WebDriverWait wait) {
		By saveNext = By.xpath("//button[.//span[normalize-space()='Save & Next'] and not(contains(@class,'btn-disabled'))]")
		WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(saveNext))
		JavascriptExecutor js = (JavascriptExecutor) driver

		js.executeScript("arguments[0].scrollIntoView({block:'center'});", btn)

		try {
			btn.click()
		} catch (Exception e) {
			js.executeScript("arguments[0].click();", btn)
		}
	}
}
