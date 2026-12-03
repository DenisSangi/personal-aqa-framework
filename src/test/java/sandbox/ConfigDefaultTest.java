package sandbox;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.Test;

import com.codeborne.selenide.Configuration;

public class ConfigDefaultTest {

    @Test
    public void configDefaultBrowserSettingsTest() {
        System.out.println("browser = " + Configuration.browser);
        System.out.println("remote mode = " + Configuration.remote);
        System.out.println("default timeout = " + Configuration.timeout);
        System.out.println("headless mode = " + Configuration.headless);
    }
    @Test
    public void configDefaultSeleniumImplicitWaitsTest() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=true");
        ChromeDriver driver = new ChromeDriver(options);
        System.out.println("implicit wait = " + driver.manage().timeouts().getImplicitWaitTimeout());
        driver.quit();
    }
}
