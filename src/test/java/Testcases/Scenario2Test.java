package Testcases;

import com.google.gson.JsonObject;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitUntilState;
import com.tngtech.java.junit.dataprovider.DataProviderRunner;
import com.tngtech.java.junit.dataprovider.UseDataProvider;

import java.util.regex.Pattern;

import org.junit.Test;
import org.junit.runner.RunWith;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@RunWith(DataProviderRunner.class)
public class Scenario2Test extends BaseTest {
    String testURL = "https://www.testmuai.com/selenium-playground/";

    @Test
    @UseDataProvider(value = "getDefaultTestCapability", location = LTCapability.class)
    public void TestScenario2(JsonObject capability) {
        Driver driver;
        Page page = null;
        try {
            driver = super.createConnection(capability);
            page = driver.getPage();
            page.navigate(testURL);
            Thread.sleep(200);
            page.setViewportSize(1900, 1050);

                     Thread.sleep(2000);
            page.navigate("https://www.testmuai.com/selenium-playground/",
                    new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    Thread.sleep(2000);
            page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("Drag & Drop Sliders").setExact(true)).click();
            assertThat(page).hasURL(Pattern.compile(".*drag-drop-range-sliders-demo.*"));

            Locator slider = page.locator("input[type='range'][value='15']");
            Locator rangeValue = page.locator("#rangeSuccess");
            slider.waitFor();

            BoundingBox bounds = slider.boundingBox();
            if (bounds == null) {
                throw new AssertionError("The slider is not visible.");
            }

            double minValue = Double.parseDouble(slider.getAttribute("min"));
            double maxValue = Double.parseDouble(slider.getAttribute("max"));
            double thumbSize = bounds.height;
            double centerY = bounds.y + bounds.height / 2;
            double startX = bounds.x + thumbSize / 2
                    + (bounds.width - thumbSize) * ((15 - minValue) / (maxValue - minValue));
            double targetX = bounds.x + thumbSize / 2
                    + (bounds.width - thumbSize) * ((95 - minValue) / (maxValue - minValue));

            page.mouse().move(startX, centerY);
            Thread.sleep(2000);
            page.mouse().down();
            Thread.sleep(2000);
            page.mouse().move(targetX, centerY, new Mouse.MoveOptions().setSteps(20));
            Thread.sleep(2000);
            page.mouse().up();
Thread.sleep(2000);
            for (int adjustment = 0; adjustment < 5; adjustment++) {
                int currentValue = Integer.parseInt(rangeValue.textContent().trim());
                if (currentValue == 95) {
                    break;
                }
                slider.press(currentValue > 95 ? "ArrowLeft" : "ArrowRight");
                Thread.sleep(3000);
            }

            assertThat(rangeValue).hasText("95");

            Thread.sleep(2000);
            if (page.title().equalsIgnoreCase("Selenium Grid Online | Run Selenium Test On Cloud")) {
                super.setTestStatus("passed", "Title matched", page);
            } else {
                super.setTestStatus("failed", "Title not matched", page);
            }
            super.closeConnection(driver);
        } catch (Exception e) {
            e.printStackTrace();
            super.setTestStatus("failed", e.getMessage(), page);
        }
    }
}
