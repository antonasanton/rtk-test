package tests.base;

import com.codeborne.selenide.Configuration;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public abstract class BaseTest {

    protected AndroidDriver driver;

    // переопределяется в каждом тесте
    protected abstract String getAppPackage();
    protected abstract String getAppActivity();

    @BeforeMethod
    public void setUp() throws MalformedURLException {

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setPlatformVersion("11")
                .setDeviceName("emulator-5554")
                .setAppPackage(getAppPackage())
                .setAppActivity(getAppActivity())
                .setNoReset(true)
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));

        driver = new AndroidDriver(
                new URL("http://127.0.0.1:4723"),   // Appium Server
                options
        );

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        Configuration.browser = "android";
        com.codeborne.selenide.WebDriverRunner.setWebDriver((RemoteWebDriver) driver);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            try {
                Process process = Runtime.getRuntime().exec(
                        new String[]{"adb", "shell", "am", "force-stop", getAppPackage()});
                process.waitFor();
                System.out.println("[TEARDOWN] Приложение " + getAppPackage() + " закрыто.");
            } catch (Exception e) {
                System.out.println("[TEARDOWN] Ошибка закрытия: " + e.getMessage());
            }
        }
    }
}