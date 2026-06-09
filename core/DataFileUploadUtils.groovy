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
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import com.kms.katalon.core.configuration.RunConfiguration

import java.time.Duration

import internal.GlobalVariable

public class DataFileUploadUtils {
	
	
	@Keyword
	static boolean isDocumentAlreadyUploaded(WebDriver driver, String sectionLabel, int timeoutSeconds = 5) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
	
		By uploadedFileLocator = By.xpath(
			"//p[contains(@class,'doc-head') and .//span[normalize-space()='" + sectionLabel + "']]" +
			"/following::*[" +
				"self::a[normalize-space()='Download'] " +
				"or self::p[contains(normalize-space(), '.pdf')] " +
				"or self::span[contains(normalize-space(), '.pdf')] " +
				"or self::div[contains(normalize-space(), '.pdf')]" +
			"][1]"
		)
	
		try {
			WebElement uploadedFile = wait.until(
				ExpectedConditions.visibilityOfElementLocated(uploadedFileLocator)
			)
	
			WebUI.comment("Existing uploaded file found for section: " + sectionLabel)
			return uploadedFile.isDisplayed()
		} catch (Exception e) {
			WebUI.comment("No uploaded file found for section: " + sectionLabel)
			return false
		}
	}
	

	@Keyword
	static void uploadDocumentBySectionLabel(WebDriver driver, String sectionLabel, String filePath, int timeoutSeconds = 15) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
		JavascriptExecutor js = (JavascriptExecutor) driver

		By uploadBtnLocator = By.xpath(
				"//p[contains(@class,'doc-head') and .//span[normalize-space()='" + sectionLabel + "']]//button[@type='button' and .//img[@alt='add']]")

		WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(uploadBtnLocator))
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", uploadBtn)

		try {
			uploadBtn.click()
		} catch (Exception e) {
			js.executeScript("arguments[0].click();", uploadBtn)
		}

		By fileInputLocator = By.id("contained-button-file")
		WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(fileInputLocator))
		fileInput.sendKeys(filePath)

		By uploadConfirmLocator = By.xpath("//button[@title='Upload' and not(@disabled)]")
		WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(uploadConfirmLocator))

		try {
			confirmBtn.click()
		} catch (Exception e) {
			js.executeScript("arguments[0].click();", confirmBtn)
		}

		By uploadedFileLocator = By.xpath(
				"//a[normalize-space()='Download'] | //p[contains(normalize-space(), '.pdf')] | //span[contains(normalize-space(), '.pdf')]"
				)
		wait.until(ExpectedConditions.visibilityOfElementLocated(uploadedFileLocator))

		WebUI.comment("File uploaded successfully: " + filePath)
	}
}
