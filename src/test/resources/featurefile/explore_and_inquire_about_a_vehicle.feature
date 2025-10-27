Feature: Explore and Inquire About a Vehicle

Scenario: User navigates to the vehicle inventory page
Given the user opens the homepage
When the user clicks on the "Buy Cars" menu option
Then the user should be taken to the vehicle inventory listing page

Scenario: User views the list of available vehicles with basic information
Given the user is on the vehicle inventory listing page
Then the system should display a list/grid of available vehicles with make, model, price, mileage, and thumbnail image

Scenario: User filters vehicles by make
Given the user is on the vehicle inventory listing page
When the user applies a filter by make (e.g., Toyota)
Then the system should display only vehicles of the selected make

Scenario: User sorts vehicles by price in ascending order
Given the user is on the vehicle inventory listing page
When the user selects to sort by price from low to high
Then the system should display vehicles in ascending order of price

Scenario: User views detailed specifications of a selected vehicle
Given the user is on the vehicle inventory listing page
When the user clicks on a specific vehicle
Then the user should be taken to the Vehicle Detail Page displaying detailed specifications

Scenario: User submits the lead form with all required information
Given the user is on the Vehicle Detail Page
When the user fills out the "Connect with a Salesperson" form with name, email, and preferred contact time
And submits the form
Then a confirmation message should be displayed
And the form data should be sent to the CRM system for lead follow-up

Scenario: User submits the lead form without providing email
Given the user is on the Vehicle Detail Page
When the user fills out the "Connect with a Salesperson" form without providing an email
And submits the form
Then an error message should be displayed prompting the user to provide an email

Scenario: User submits the lead form with invalid phone number format
Given the user is on the Vehicle Detail Page
When the user fills out the "Connect with a Salesperson" form with an invalid phone number format
And submits the form
Then an error message should be displayed prompting the user to provide a valid phone number

Scenario: User submits the lead form without filling out required fields
Given the user is on the Vehicle Detail Page
When the user submits the "Connect with a Salesperson" form without filling out required fields
Then an error message should be displayed prompting the user to fill out the required fields