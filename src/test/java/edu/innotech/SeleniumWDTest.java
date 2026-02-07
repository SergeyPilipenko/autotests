package edu.innotech;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.with;

public class SeleniumWDTest {

    static WebDriver driver;
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    @BeforeAll
    public static void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Маскировка Selenium
        options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(50));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @Test
    public void pobedaElementsAvailibility() {
        //Открываем поисковик Google
        driver.get("https://www.google.com/");
        Assertions.assertEquals("https://www.google.com/", driver.getCurrentUrl());
        Assertions.assertEquals("Google", driver.getTitle());

        //Ищем Сайт компании Победа и переходим на него
        WebElement googleSearchInput = driver.findElement(By.cssSelector("[aria-label='Найти']"));
        googleSearchInput.click();
        googleSearchInput.sendKeys("Сайт компании Победа");
        googleSearchInput.sendKeys(Keys.ENTER);
        driver.findElement(By.cssSelector("h3")).click();
        Assertions.assertEquals("https://www.flypobeda.ru/", driver.getCurrentUrl());

        //Дожидаемся баннера "Летим в калининград"
        WebElement imgKaliningrad = driver.findElement(By.cssSelector("button>img[src*=\"KALINIGRAD\"]"));
        WebElement titleKaliningrad = driver.findElement(
                By.cssSelector("button:has(img[src*=\"KALINIGRAD\"])>div>div>div:nth-of-type(1)"));
        waitElementVisibility(imgKaliningrad);

        Assertions.assertTrue(imgKaliningrad.isDisplayed());
        Assertions.assertTrue(titleKaliningrad.isDisplayed());
        Assertions.assertEquals("Полетели в Калининград!", titleKaliningrad.getText());

        //Переключаемся на анг версию сайта и проверяем наличие кнопок и их названия
        driver.findElement(By.xpath("//button[@aria-label='Поиск']/preceding-sibling::button")).click();
        driver.findElement(By.cssSelector("div[data-autofocus='true']>div[role='menuitem']:nth-of-type(2)")).click();
        WebElement swithLangBtnEng = driver.findElement(By.xpath("//button[@aria-label='Search']/preceding-sibling::button"));
        wait.until(ExpectedConditions.textToBePresentInElement(swithLangBtnEng, "ENG"));

        String[] expectedRootButtonsNames = new String[]{"Ticket search", "Online check-in", "Manage my booking"};
        List<WebElement> rootButtons = driver.findElements(By.cssSelector("div[class*='root-tabsControlList'] button"));

        Assertions.assertEquals(expectedRootButtonsNames.length, rootButtons.size());
        for (int i = 0; i < rootButtons.size(); i++) {
            String rootButtonName = rootButtons.get(i).findElement(By.cssSelector("span:nth-of-type(2)")).getText();
            Assertions.assertEquals(expectedRootButtonsNames[i], rootButtonName);
        }
    }

    @Test
    public void pikabuPopupAuthError() {
        driver.get("https://pikabu.ru/");
        Assertions.assertEquals(driver.getCurrentUrl(), "https://pikabu.ru/");
        Assertions.assertEquals(driver.getTitle(), "Горячее – самые интересные и обсуждаемые посты | Пикабу");

        driver.findElement(By.cssSelector("div.header-right-menu>button")).click();
        Assertions.assertTrue(driver.findElement(By.cssSelector("div.auth-modal")).isDisplayed());

        WebElement authPopupUsername = driver.findElement(By.cssSelector("div.auth-modal input[name='username']"));
        WebElement authPopupPassword = driver.findElement(By.cssSelector("div.auth-modal input[name='password']"));
        authPopupUsername.click();
        authPopupUsername.sendKeys("Qwerty");
        authPopupPassword.click();
        authPopupPassword.sendKeys("Qwerty");
        driver.findElement(By.cssSelector("div.auth-modal button[type='submit']")).click();

        WebElement errorAuthBlock = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.popup__content>div>span.auth__error_top")));

        Assertions.assertTrue(errorAuthBlock.isDisplayed());
        Assertions.assertEquals(errorAuthBlock.getText(), "Ошибка. Вы ввели неверные данные авторизации");
    }

    @AfterAll
    public static void ShutDown() {
        driver.quit();
    }

    public void waitElementVisibility(WebElement we) {
        with().pollDelay(500, TimeUnit.MILLISECONDS).await()
                .atMost(100, TimeUnit.SECONDS).until(we::isDisplayed);
    }
}
