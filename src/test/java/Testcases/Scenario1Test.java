package Testcases;

import com.google.gson.JsonObject;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;
import com.tngtech.java.junit.dataprovider.DataProviderRunner;
import com.tngtech.java.junit.dataprovider.UseDataProvider;

import static org.junit.Assert.assertTrue;

import java.util.regex.Pattern;

import org.junit.Test;
import org.junit.runner.RunWith;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@RunWith(DataProviderRunner.class)
public class Scenario1Test extends BaseTest {
  String testURL = "https://www.testmuai.com/selenium-playground/";

  @Test
  @UseDataProvider(value = "getDefaultTestCapability", location = LTCapability.class)
  public void TestScenario1(JsonObject capability) {
    Driver driver;
    Page page = null;
    try {
      driver = super.createConnection(capability);
      page = driver.getPage();
      page.navigate(testURL,
              new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
      Thread.sleep(200);
      page.setViewportSize(1900, 1050);
      
      page.getByRole(AriaRole.LINK,
              new Page.GetByRoleOptions().setName("Simple Form Demo").setExact(true)).click();
      assertThat(page).hasURL(Pattern.compile(".*simple-form-demo.*"));
      page.waitForLoadState(LoadState.LOAD);
      Thread.sleep(2000);
      
      String message = "Welcome to TestMu AI";
      page.getByPlaceholder("Please enter your Message",
              new Page.GetByPlaceholderOptions().setExact(true)).fill(message);
      page.getByRole(AriaRole.BUTTON,
              new Page.GetByRoleOptions().setName("Get Checked Value").setExact(true)).click();

      assertThat(page.locator("#message")).hasText(message);
      System.out.println("Page Title: "+page.title());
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

