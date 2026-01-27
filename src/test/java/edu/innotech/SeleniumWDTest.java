package edu.innotech;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SeleniumWDTest {

    static WebDriver driver;

    @BeforeAll
    public static void setUp() {
        // Драйвер Version: 144.0.7559.96 (r1552494)
        // https://googlechromelabs.github.io/chrome-for-testing/#stable
        System.setProperty("webdriver.chrome.driver",
                "C:\\Users\\spilipenko\\Documents\\learning_autotests\\chromedriver-win64\\chromedriver.exe");
        driver = new ChromeDriver();

        driver.get("https://pikabu.ru/");
    }

    @Test
    public void pikabuPopupAuthError() {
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

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement errorAuthBlock = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.popup__content>div>span.auth__error_top")));

        Assertions.assertTrue(errorAuthBlock.isDisplayed());
        Assertions.assertEquals(errorAuthBlock.getText(), "Ошибка. Вы ввели неверные данные авторизации");
    }

    @AfterEach
    public void ShutDown() {
        driver.quit();
    }
}
