package core
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import org.openqa.selenium.WebDriver
import org.openqa.selenium.By
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.logging.KeywordLogger
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import utilities.ConfigurationReader


public class CPUtils {
	public static driver = DriverFactory.getWebDriver()

	/**
	 * @param driver, initialized in TestBase
	 * @param emailAddress
	 * @param password
	 * @author shakir
	 */

	@Keyword
	public static void login(String emailAddress, String password) {
		// Navigate to the login page


		WebUI.navigateToUrl('https://wecare-dev-web-test.azurewebsites.net/')

		KeywordLogger logger = new KeywordLogger()

		WebUI.maximizeWindow()

		WebUI.click(findTestObject('adb2c-screen/sign-up-or-sign-in/signUpLoginButton'))

		WebUI.switchToWindowTitle('Community Portal - Sign up or sign in')

		logger.logInfo('User is on Community Portal Sign up or sign in page')


		WebUI.sendKeys(findTestObject('adb2c-screen/sign-up-or-sign-in/emailAddressInput'), emailAddress)

		WebUI.sendKeys(findTestObject('adb2c-screen/sign-up-or-sign-in/passwordInput'), password)

		WebUI.click(findTestObject('adb2c-screen/sign-up-or-sign-in/signInButton'))

		WebUI.switchToWindowTitle('We Care')

		//WebUI.verifyTextPresent('Welcome', false)

		logger.logInfo('You are on Home Page with existed user credentials')
	}


	@Keyword
	def static void logout() {
		//Clicking on Logout Button
		WebUI.enhancedClick(findTestObject('home-page/profileButton'))

		WebUI.delay(2)

		WebUI.enhancedClick(findTestObject('home-page/logoutButton'))

		WebUI.verifyElementVisible(findTestObject('adb2c-screen/sign-up-or-sign-in/signUpLoginButton'))
	}

	@Keyword
	def static void deleteData() {
		//clicking on delete button
		WebUI.click(findTestObject('Object Repository/deleteButton'))
		//driver.findElement(By.xpath("//a[@title='Delete']")).click()
		//clicking Yes to confirm for deleting
		WebUI.click(findTestObject('Object Repository/okToDelete'))
		//driver.findElement(By.xpath("//div[@class='ajs-primary ajs-buttons']/button[1]")).click()
	}


	@Keyword
	public static void deleteApplication() {
		//clicking Delete button on Summary Page
		driver.findElement(By.xpath("//div[@class='MuiContainer-root MuiContainer-maxWidthLg']/div/div/div[4]/div[4]/div/div[2]/ul/li[4]/span[2]/button")).click()
		//		Clicking Delete for the Alert
		driver.findElement(By.xpath("//div[@class='ajs-primary ajs-buttons']/button[1]")).click()
	}
}
