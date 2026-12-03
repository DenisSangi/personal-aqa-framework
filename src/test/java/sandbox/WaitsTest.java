package sandbox;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class WaitsTest {

    String page = "data:text/html,<script>setTimeout(()=>{let b=document.createElement('button');b.id='late';b.textContent='late';document.body.appendChild(b)},2000)</script>";

    @Test
    public void defaultSeleniumWaitsTest() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=true");
        ChromeDriver driver = new ChromeDriver(options);
        long start = 0;

        try {
            driver.get(page);
            start = System.currentTimeMillis();
            driver.findElement(By.id("late"));
        } finally {
            System.out.println("Waits time = " + (System.currentTimeMillis() - start));
            driver.quit();
        }
    }

    @Test
    public void explicitSeleniumWaitsTest() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=true");
        ChromeDriver driver = new ChromeDriver(options);

        long start = 0;

        try {
            driver.get(page);
            start = System.currentTimeMillis();
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.visibilityOfElementLocated(By.id("late")));
        } finally {
            System.out.println("Waits time = " + (System.currentTimeMillis() - start));
            driver.quit();
        }
    }

    @Test
    public void defaultSelenideWaitsTest() {
        Configuration.headless = true;
        long start = 0;
        try {
            open(page);
            start = System.currentTimeMillis();
            $("#late").shouldBe(visible);
        } finally {
            System.out.println("Waits time = " + (System.currentTimeMillis() - start));
        }
    }

}
