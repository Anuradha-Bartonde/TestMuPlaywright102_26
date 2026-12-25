package Testcases;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitUntilState;
import com.tngtech.java.junit.dataprovider.DataProviderRunner;
import com.tngtech.java.junit.dataprovider.UseDataProvider;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

@RunWith(DataProviderRunner.class)
public class Scenario3Test extends BaseTest {
  String testURL = "https://www.lambdatest.com/selenium-playground/input-form-demo";

  @Test
  @UseDataProvider(value = "getDefaultTestCapability", location = LTCapability.class)
  public void TestScenario3(JsonObject capability) {
    Driver driver;
    Page page = null;
    try {
      driver = super.createConnection(capability);
      page = driver.getPage();
      page.navigate(testURL,new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
      Thread.sleep(1000);
      page.setViewportSize(1900, 1050);
      Thread.sleep(2000);
            page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("Input Form Submit").setExact(true)).click();
            assertThat(page).hasURL(Pattern.compile(".*input-form-demo.*"));
            page.waitForFunction("() => window.next && window.next.router && window.next.router.isReady");

            Locator form = page.locator("#seleniumform");
            Locator name = form.locator("#name");
            Locator submit = form.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("Submit").setExact(true));
            submit.click();
                Thread.sleep(2000);
            assertThat(name).isFocused();
            assertEquals("Please fill out this field.", name.evaluate("element => element.validationMessage"));

            name.fill("Test User");
            form.getByPlaceholder("Email", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("test.user@example.com");
            form.getByPlaceholder("Password", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("ExamplePassword123!");
            form.getByPlaceholder("Company", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("Example Company");
                          Thread.sleep(2000);
            form.getByPlaceholder("Website", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("https://example.com");
            form.locator("select[name='country']").selectOption(new SelectOption().setLabel("United States"));
            form.getByPlaceholder("City", new Locator.GetByPlaceholderOptions().setExact(true)).fill("New York");
            form.getByPlaceholder("Address 1", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("123 Example Street");
            form.getByPlaceholder("Address 2", new Locator.GetByPlaceholderOptions().setExact(true))
                    .fill("Suite 100");
            form.getByPlaceholder("State", new Locator.GetByPlaceholderOptions().setExact(true)).fill("New York");
            form.getByPlaceholder("Zip code", new Locator.GetByPlaceholderOptions().setExact(true)).fill("10001");
                  Thread.sleep(2000);
            submit.click();
            Thread.sleep(2000);
            Locator success = page.locator(".success-msg");
            Thread.sleep(2000);
            assertThat(success).isVisible();
            assertThat(success).hasText("Thanks for contacting us, we will get back to you shortly.");
      Thread.sleep(1000);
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
