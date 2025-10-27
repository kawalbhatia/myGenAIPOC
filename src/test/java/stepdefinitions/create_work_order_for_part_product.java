package stepdefinitions;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import  org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class create_work_order_for_part_product {
    WebDriver driver;


@Given("the user is on the work order creation page")
public void userIsOnWorkOrderCreationPage() {
System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
driver = new ChromeDriver();
driver.get("url/to/workordercreationpage");
}

@When("the user selects to create a work order for a part product")
public void userSelectsPartProductWorkOrder() {
WebElement partProductButton = driver.findElement(By.id("partProductButton"));
partProductButton.click();
}

@And("the user adds an existing vehicle and account to the work order")
public void userAddsVehicleAndAccount() {
WebElement vehicleDropdown = driver.findElement(By.id("vehicleDropdown"));
vehicleDropdown.sendKeys("existingVehicle");

WebElement accountDropdown = driver.findElement(By.id("accountDropdown"));
accountDropdown.sendKeys("existingAccount");
}

@And("the user adds part products to the work order")
public void userAddsPartProducts() {
WebElement partProduct1 = driver.findElement(By.id("partProduct1"));
partProduct1.sendKeys("part1");

WebElement partProduct2 = driver.findElement(By.id("partProduct2"));
partProduct2.sendKeys("part2");
}

@Then("a work order and service appointment are created successfully")
public void workOrderAndServiceAppointmentCreated() {
// Verify work order and service appointment creation
WebElement successMessage = driver.findElement(By.id("successMessage"));
assert(successMessage.getText().contains("Work order and service appointment created successfully"));

driver.quit();
}

@Given("the user is on the work order page")
public void userIsOnWorkOrderPage() {
System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
driver = new ChromeDriver();
driver.get("http://example.com/workorder");
}

@When("the user updates the service appointment status")
public void userUpdatesServiceAppointmentStatus() {
WebElement statusDropdown = driver.findElement(By.id("statusDropdown"));
statusDropdown.click();

WebElement newStatusOption = driver.findElement(By.xpath("//option[text()='In Progress']"));
newStatusOption.click();

WebElement saveButton = driver.findElement(By.id("saveButton"));
saveButton.click();
}

@Then("the status is successfully updated")
public void statusIsSuccessfullyUpdated() {
WebElement successMessage = driver.findElement(By.id("successMessage"));
String message = successMessage.getText();

// Assert that the success message contains the expected text
assert(message.contains("Status updated successfully"));

driver.quit();
}

@When("the user marks a work order line as completed")
public void userMarksWorkOrderLineAsCompleted() {
WebElement workOrderLine = driver.findElement(By.id("workOrderLineId"));
workOrderLine.click();
WebElement completeButton = driver.findElement(By.id("completeButtonId"));
completeButton.click();
}

@Then("the status of the work order line is updated to completed")
public void workOrderLineStatusIsUpdatedToCompleted() {
WebElement status = driver.findElement(By.id("workOrderLineStatusId"));
String statusText = status.getText();
assert(statusText.equals("Completed"));
}

@When("the user tries to create a work order without adding a vehicle and account")
public void userTriesToCreateWorkOrderWithoutVehicleAndAccount() {
// Perform actions to create work order without adding vehicle and account
WebElement createButton = driver.findElement(By.id("createButton"));
createButton.click();
}

@Then("an error message is displayed prompting the user to add a vehicle and account")
public void errorMessageDisplayedForVehicleAndAccount() {
// Verify error message is displayed
WebElement errorMessage = driver.findElement(By.id("errorMessage"));
String actualErrorMessage = errorMessage.getText();
String expectedErrorMessage = "Please add a vehicle and account";
assert actualErrorMessage.equals(expectedErrorMessage);
}

@When("the user tries to create a work order without adding any part products")
public void userTriesToCreateWorkOrderWithoutParts() {
// Perform actions to create work order without adding any part products
WebElement createButton = driver.findElement(By.id("createButton"));
createButton.click();
}

@Then("an error message is displayed prompting the user to add part products")
public void errorMessageDisplayedForMissingParts() {
// Verify error message is displayed
WebElement errorMessage = driver.findElement(By.id("errorMessage"));
assert(errorMessage.isDisplayed());

driver.quit();
}

@Given("the user is on the service appointment page")
public void userIsOnServiceAppointmentPage() {
// Code to navigate to the service appointment page
}

@When("the user tries to update the service appointment status without selecting a work order")
public void userTriesToUpdateStatusWithoutSelectingWorkOrder() {
// Code to click on the update status button without selecting a work order
}

@Then("an error message is displayed prompting the user to select a work order")
public void errorMessageDisplayedForSelectingWorkOrder() {
// Code to verify if the error message is displayed
boolean errorMessageDisplayed = driver.findElement(By.id("error-message")).isDisplayed();
// Add assertion for the error message display
}

@When("the user tries to mark a work order line as completed without selecting a work order")
public void userTriesToMarkWorkOrderLine() {
WebElement markCompletedButton = driver.findElement(By.id("markCompletedButton"));
markCompletedButton.click();
}

@Then("an error message is displayed prompting the user to select a work order")
public void errorMessageDisplayed() {
WebElement errorMessage = driver.findElement(By.id("errorMessage"));
String actualErrorMessage = errorMessage.getText();
String expectedErrorMessage = "Please select a work order before marking it as completed";
assert actualErrorMessage.equals(expectedErrorMessage);
}

@When("the user creates a service appointment")
public void userCreatesServiceAppointment() {
WebElement createAppointmentButton = driver.findElement(By.id("createAppointmentButton"));
createAppointmentButton.click();
}

@When("updates the service appointment status")
public void userUpdatesAppointmentStatus() {
WebElement statusDropdown = driver.findElement(By.id("statusDropdown"));
statusDropdown.sendKeys("Completed");
}

@When("marks a work order line as completed")
public void userMarksWorkOrderLineCompleted() {
WebElement workOrderLineCheckbox = driver.findElement(By.id("workOrderLineCheckbox"));
workOrderLineCheckbox.click();
}

@Then("the work order for the part product is successfully created and completed")
public void workOrderSuccessfullyCreatedAndCompleted() {
WebElement successMessage = driver.findElement(By.id("successMessage"));
assert(successMessage.getText().contains("Work Order created and completed successfully"));
driver.quit();
}
}
