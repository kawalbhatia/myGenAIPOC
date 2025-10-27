package stepdefinitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class explore_and_inquire_about_a_vehicle {
    WebDriver driver;


@Given("the user opens the homepage")
public void openHomePage() {
System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
driver = new ChromeDriver();
driver.get("http://example.com");
}

@When("the user clicks on the {string} menu option")
public void clickBuyCarsMenu(String menuOption) {
WebElement buyCarsMenu = driver.findElement(By.linkText(menuOption));
buyCarsMenu.click();
}

@Then("the user should be taken to the vehicle inventory listing page")
public void verifyVehicleInventoryPage() {
String currentUrl = driver.getCurrentUrl();
assert currentUrl.equals("http://example.com/vehicle-inventory");
}

@Given("the user is on the vehicle inventory listing page")
public void userIsOnVehicleInventoryPage() {
System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
driver = new ChromeDriver();
driver.get("http://example.com/vehicle-inventory");
}

@Then("the system should display a list/grid of available vehicles with make, model, price, mileage, and thumbnail image")
public void verifyVehicleListDisplayed() {
WebElement vehicleList = driver.findElement(By.id("vehicle-list"));
WebElement make = vehicleList.findElement(By.className("make"));
WebElement model = vehicleList.findElement(By.className("model"));
WebElement price = vehicleList.findElement(By.className("price"));
WebElement mileage = vehicleList.findElement(By.className("mileage"));
WebElement thumbnail = vehicleList.findElement(By.className("thumbnail"));

// Assert that all elements are displayed
assert make.isDisplayed();
assert model.isDisplayed();
assert price.isDisplayed();
assert mileage.isDisplayed();
assert thumbnail.isDisplayed();
}

@When("the user applies a filter by make {string}")
public void userAppliesFilterByMake(String make) {
WebElement makeFilter = driver.findElement(By.id("makeFilter"));
makeFilter.sendKeys(make);

WebElement applyButton = driver.findElement(By.id("applyButton"));
applyButton.click();
}

@Then("the system should display only vehicles of the selected make")
public void systemDisplaysSelectedMakeVehicles() {
// Verify that only vehicles of the selected make are displayed
// You can add assertions here to verify the displayed vehicles
}

@Given("the user is on the vehicle inventory listing page")
public void userIsOnVehicleInventoryListingPage() {
System.setProperty("webdriver.chrome.driver", "path_to_chromedriver");
driver = new ChromeDriver();
driver.get("url_to_vehicle_inventory_listing_page");
}

@When("the user selects to sort by price from low to high")
public void userSelectsSortByPriceLowToHigh() {
WebElement sortByPriceDropdown = driver.findElement(By.id("priceSortDropdown"));
sortByPriceDropdown.click();
WebElement lowToHighOption = driver.findElement(By.xpath("//option[contains(text(),'Low to High')]"));
lowToHighOption.click();
}

@Then("the system should display vehicles in ascending order of price")
public void systemDisplaysVehiclesInAscendingOrder() {
// Verify that vehicles are displayed in ascending order of price
List<WebElement> vehiclePrices = driver.findElements(By.xpath("//div[@class='vehicle-price']"));
List<Integer> prices = new ArrayList<>();
for (WebElement priceElement : vehiclePrices) {
String priceText = priceElement.getText().replace("$", "").replace(",", "");
prices.add(Integer.parseInt(priceText));
}
List<Integer> sortedPrices = new ArrayList<>(prices);
Collections.sort(sortedPrices);
Assert.assertEquals(prices, sortedPrices);

driver.quit();
}

@When("the user clicks on a specific vehicle")
public void userClicksOnSpecificVehicle() {
WebElement specificVehicle = driver.findElement(By.xpath("//locator for specific vehicle"));
specificVehicle.click();
}

@Then("the user should be taken to the Vehicle Detail Page displaying detailed specifications")
public void userIsTakenToVehicleDetailPage() {
// Code to verify if the user is on the Vehicle Detail Page
// Code to verify if detailed specifications are displayed
}

@Given("the user is on the Vehicle Detail Page")
public void userIsOnVehicleDetailPage() {
System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
driver = new ChromeDriver();
driver.get("url/to/vehicleDetailPage");
}

@When("the user fills out the {string} form with name, email, and preferred contact time")
public void fillOutLeadForm(String formName) {
WebElement nameInput = driver.findElement(By.id("name"));
nameInput.sendKeys("John Doe");

WebElement emailInput = driver.findElement(By.id("email"));
emailInput.sendKeys("johndoe@example.com");

WebElement contactTimeInput = driver.findElement(By.id("contactTime"));
contactTimeInput.sendKeys("10:00 AM");
}

@When("submits the form")
public void submitForm() {
WebElement submitButton = driver.findElement(By.id("submit"));
submitButton.click();
}

@Then("a confirmation message should be displayed")
public void verifyConfirmationMessage() {
WebElement confirmationMessage = driver.findElement(By.id("confirmationMessage"));
assert(confirmationMessage.isDisplayed());
}

@Then("the form data should be sent to the CRM system for lead follow-up")
public void verifyFormDataSentToCRM() {
// Add code to verify form data is sent to CRM system
}

@When("the user fills out the {string} form without providing an email")
public void userFillsOutFormWithoutEmail(String formName) {
WebElement form = driver.findElement(By.id("formId"));
form.findElement(By.id("nameField")).sendKeys("John Doe");
form.findElement(By.id("phoneField")).sendKeys("1234567890");
// Do not provide email
}

@When("submits the form")
public void userSubmitsForm() {
WebElement submitButton = driver.findElement(By.id("submitButton"));
submitButton.click();
}

@Then("an error message should be displayed prompting the user to provide an email")
public void errorMessageDisplayedForEmail() {
WebElement errorMessage = driver.findElement(By.id("errorMessage"));
// Assert that error message is displayed
}

@When("the user fills out the {string} form with an invalid phone number format")
public void fillOutFormWithInvalidPhoneNumber(String formName) {
WebElement phoneNumberInput = driver.findElement(By.id("phone_number"));
phoneNumberInput.sendKeys("1234567890"); // Invalid phone number format
}

@Then("an error message should be displayed prompting the user to provide a valid phone number")
public void verifyErrorMessage() {
WebElement errorMessage = driver.findElement(By.id("error_message"));
// Add assertion to check if error message is displayed
}

@When("the user submits the {string} form without filling out required fields")
public void userSubmitsFormWithoutFillingRequiredFields(String formName) {
WebElement submitButton = driver.findElement(By.id("submit-button"));
submitButton.click();
}

@Then("an error message should be displayed prompting the user to fill out the required fields")
public void errorMessageDisplayedForRequiredFields() {
WebElement errorMessage = driver.findElement(By.id("error-message"));
assert(errorMessage.isDisplayed());
}
}
