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


import org.openqa.selenium.*
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

public class WaitUtils {

	static void waitForLoadingOverlayToDisappear(WebDriver driver, int timeout = 15) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		By loadingOverlay = By.xpath(
		"//*[@role='alert' and @aria-live='assertive' and contains(@style,'position: fixed')]"
		)

		try {
			wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingOverlay))
		} catch (TimeoutException ignored) {
			// Continue only if no visible overlay is actually blocking the page
			Boolean overlayVisible = (Boolean) ((JavascriptExecutor) driver).executeScript("""
                const overlays = Array.from(document.querySelectorAll(
                    '[role="alert"][aria-live="assertive"]'
                ));

                return overlays.some(el => {
                    const style = window.getComputedStyle(el);
                    const rect = el.getBoundingClientRect();

                    return style.display !== 'none'
                        && style.visibility !== 'hidden'
                        && style.pointerEvents !== 'none'
                        && rect.width > 0
                        && rect.height > 0;
                });
            """)

			if (overlayVisible) {
				throw new TimeoutException("Loading overlay is still visible and blocking the page.")
			}
		}
	}
}