package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AdmissionFormPage {
    private WebDriver driver;

    public AdmissionFormPage(WebDriver driver) {
        this.driver = driver;
    }

    public WebElement fullname() { return driver.findElement(By.id("fullname")); }
    public WebElement email() { return driver.findElement(By.id("email")); }
    public WebElement age() { return driver.findElement(By.id("age")); }
    public WebElement phone() { return driver.findElement(By.id("phone")); }
    public WebElement submitBtn() { return driver.findElement(By.id("submit")); }

    public String getErrorText(String id) {
        try {
            WebElement e = driver.findElement(By.id(id));
            return e.isDisplayed() ? e.getText() : "";
        } catch (Exception ex) {
            return "";
        }
    }

    public String getSuccessText() {
        try {
            WebElement e = driver.findElement(By.id("success"));
            return e.getText();
        } catch (Exception ex) {
            return "";
        }
    }

    public void openLocalForm(String fileUrl) {
        driver.get(fileUrl);
    }
}
