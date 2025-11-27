package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.AdmissionFormPage;

import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * TestNG test class for validating the College Admission Form.
 * Uses Selenium WebDriver + WebDriverManager for browser automation.
 */
public class AdmissionFormTest {

    private WebDriver driver;
    private AdmissionFormPage form;
    private WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setupClass() {
        // Setup ChromeDriver using WebDriverManager
        WebDriverManager.chromedriver().setup();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Uncomment below for headless (no visible browser)
        // options.addArguments("--headless=new");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-extensions");
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        // explicit wait used for visibility checks
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        form = new AdmissionFormPage(driver);

        // Load local admission_form.html with fallback handling
        URL resource = getClass().getClassLoader().getResource("admission_form.html");
        if (resource != null) {
            form.openLocalForm(resource.toString());
        } else {
            String path = Paths.get("src", "test", "resources", "admission_form.html")
                    .toAbsolutePath().toUri().toString();
            form.openLocalForm(path);
        }

        // Wait until the form's first input is present/visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fullname")));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // TEST 1: Valid submission
    @Test(description = "Valid input should show success message")
    public void testValidSubmission() {
        form.fullname().sendKeys("Alice Student");
        form.email().sendKeys("alice@example.com");
        form.age().sendKeys("18");
        form.phone().sendKeys("9876543210");
        form.submitBtn().click();

        // Wait for success text to appear
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("success"), "Form submitted successfully!"));
        String successMsg = form.getSuccessText().trim();
        Assert.assertEquals(successMsg, "Form submitted successfully!",
                "Expected success message not shown. Actual: " + successMsg);
    }

    // TEST 2: Missing full name
    @Test(description = "Missing full name should trigger validation")
    public void testMissingFullNameShowsError() {
        // ensure fullname empty
        form.fullname().clear();
        form.email().sendKeys("bob@example.com");
        form.age().sendKeys("20");
        form.phone().sendKeys("9876543210");
        form.submitBtn().click();

        // wait until name error is visible then assert
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("err_name")));
        String err = form.getErrorText("err_name").trim();
        Assert.assertTrue(err.contains("Full name"), "Expected 'Full name' validation error but got: " + err);
    }

    // TEST 3: Invalid email
    @Test(description = "Invalid email should show validation error")
    public void testInvalidEmailShowsError() {
        form.fullname().sendKeys("Carol Student");
        form.email().sendKeys("invalid-email");
        form.age().sendKeys("21");
        form.phone().sendKeys("9876543210");
        form.submitBtn().click();

        // wait until email error visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("err_email")));
        String err = form.getErrorText("err_email").trim();
        System.out.println("Captured Email Error: [" + err + "]");

        // Match exact message from HTML file
        Assert.assertEquals(err, "Enter a valid email address.",
                "Expected 'Enter a valid email address.' but got: " + err);
    }

    // TEST 4: Short phone number
    @Test(description = "Short phone number should show error")
    public void testPhoneLengthValidation() {
        form.fullname().sendKeys("Dave Student");
        form.email().sendKeys("dave@example.com");
        form.age().sendKeys("22");
        form.phone().sendKeys("12345");
        form.submitBtn().click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("err_phone")));
        String err = form.getErrorText("err_phone").trim();
        Assert.assertTrue(err.contains("Phone"), "Expected phone validation error but got: " + err);
    }

    // TEST 5: Age below minimum
    @Test(description = "Age below 16 should show validation error")
    public void testAgeBoundaryValidation() {
        form.fullname().sendKeys("Eve Student");
        form.email().sendKeys("eve@example.com");
        form.age().sendKeys("15"); // below minimum
        form.phone().sendKeys("9876543210");
        form.submitBtn().click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("err_age")));
        String err = form.getErrorText("err_age").trim();
        Assert.assertTrue(err.contains("Age"), "Expected age validation error but got: " + err);
    }
}
