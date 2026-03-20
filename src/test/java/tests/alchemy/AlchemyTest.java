package tests.alchemy;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import tests.base.BaseTest;

import java.time.Duration;
import java.util.List;

public class AlchemyTest extends BaseTest {

    @Override
    protected String getAppPackage()  { return "com.ilyin.alchemy"; }
    @Override
    protected String getAppActivity() { return "com.ilyin.app_google_core.GoogleAppActivity"; }

    private final By BTN_PLAY = AppiumBy.xpath(
            "//x2.f1/android.view.View/android.view.View/android.view.View/android.view.View[5]");

    private final By BTN_HINTS = AppiumBy.xpath(
            "//x2.f1/android.view.View/android.view.View/android.view.View/android.view.View[1]/android.view.View[1]");

    private final By BTN_WATCH = AppiumBy.xpath(
            "//x2.f1/android.view.View/android.view.View/android.view.View/android.view.View[2]/android.view.View/android.view.View/android.view.View/android.view.View[3]/android.view.View[2]/android.view.View");

    private final By BTN_AD_PLAY_1 = AppiumBy.xpath(
            "//android.widget.RelativeLayout[@content-desc=\"pageIndex: 1\"]" +
                    "/android.widget.FrameLayout/android.widget.FrameLayout" +
                    "/android.view.ViewGroup/android.view.ViewGroup" +
                    "/android.view.ViewGroup[2]/android.view.ViewGroup[1]" +
                    "/android.view.ViewGroup/android.view.ViewGroup[2]" +
                    "/android.view.ViewGroup[3]/android.widget.ImageView");

    private final By BTN_AD_PLAY_2 = AppiumBy.xpath(
            "//android.widget.RelativeLayout[@content-desc=\"pageIndex: 2\"]" +
                    "/android.widget.FrameLayout/android.widget.FrameLayout" +
                    "/android.view.ViewGroup/android.view.ViewGroup" +
                    "/android.view.ViewGroup[2]/android.view.ViewGroup[1]" +
                    "/android.view.ViewGroup/android.view.ViewGroup[2]" +
                    "/android.view.ViewGroup[3]/android.widget.ImageView");

    private final By BTN_CLOSE_AD = AppiumBy.xpath(
            "//android.widget.RelativeLayout[@content-desc=\"pageIndex: 3\"]" +
                    "/android.widget.FrameLayout/android.widget.FrameLayout" +
                    "/android.view.ViewGroup/android.view.ViewGroup" +
                    "/android.view.ViewGroup[1]/android.widget.ImageView");

    @Test(description = "Алхимия: получить подсказку за рекламу, счётчик увеличился на 2")
    public void testHintAfterAd() throws InterruptedException {

        WebDriverWait wait     = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Шаг 1: Нажать Play
        wait.until(ExpectedConditions.elementToBeClickable(BTN_PLAY)).click();
        System.out.println("[STEP 1] Нажата кнопка Play.");

        // Шаг 2: Нажать на кнопку подсказок
        wait.until(ExpectedConditions.elementToBeClickable(BTN_HINTS)).click();
        System.out.println("[STEP 2] Открыт экран подсказок.");

        // Считываем начальное значение счётчика
        Thread.sleep(1000);
        int initialHints = getHintsCount();
        System.out.println("[STEP 2] Начальное количество подсказок: " + initialHints);
        Assert.assertNotEquals(initialHints, -1, "Не удалось прочитать начальное значение счётчика");

        // Шаг 3: Ждём кнопку Watch и нажимаем
        wait.until(ExpectedConditions.elementToBeClickable(BTN_WATCH)).click();
        System.out.println("[STEP 3] Нажата кнопка Watch.");

        // Обрабатываем рекламные ролики
        Thread.sleep(2000);
        handleAdPlayback();
        Thread.sleep(2000);

        // Шаг 4: Проверяем что счётчик увеличился на 2
        int actualHints = getHintsCount();
        System.out.println("[STEP 4] Новое количество подсказок: " + actualHints);

        int expectedHints = initialHints + 2;
        Assert.assertEquals(actualHints, expectedHints,
                "Ожидалось " + expectedHints + " подсказок, получено: " + actualHints);
        System.out.println("[ПОЗИТИВНЫЙ СЦЕНАРИЙ] Тест пройден! Было: "
                + initialHints + ", стало: " + actualHints);
    }

    // Ищем TextView с числом — это и есть счётчик подсказок
    private int getHintsCount() {
        List<WebElement> allTextViews = driver.findElements(
                AppiumBy.xpath("//android.widget.TextView"));
        for (WebElement tv : allTextViews) {
            String text = tv.getText().trim();
            try {
                int val = Integer.parseInt(text);
                if (val >= 0 && val < 10000) {
                    return val;
                }
            } catch (NumberFormatException ignored) {}
        }
        return -1;
    }
    private void handleAdPlayback() throws InterruptedException {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

        for (int attempt = 0; attempt < 10; attempt++) {
            System.out.println("[AD] Попытка " + (attempt + 1) + ": ищем Play или X...");

            List<WebElement> closeBtns = driver.findElements(BTN_CLOSE_AD);
            if (!closeBtns.isEmpty() && closeBtns.get(0).isDisplayed()) {
                closeBtns.get(0).click();
                System.out.println("[AD] Нажат крестик X — реклама закрыта.");
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
                return;
            }

            List<WebElement> play1 = driver.findElements(BTN_AD_PLAY_1);
            if (!play1.isEmpty() && play1.get(0).isDisplayed()) {
                play1.get(0).click();
                System.out.println("[AD] Нажат Play ролика 1, ждём...");
                Thread.sleep(2000);
                continue;
            }

            List<WebElement> play2 = driver.findElements(BTN_AD_PLAY_2);
            if (!play2.isEmpty() && play2.get(0).isDisplayed()) {
                play2.get(0).click();
                System.out.println("[AD] Нажат Play ролика 2, ждём...");
                Thread.sleep(2000);
                continue;
            }

            Thread.sleep(1000);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }
}