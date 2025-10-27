Feature: Create Work Order for Part Product

Scenario: User creates a work order for a part product
Given the user is on the work order creation page
When the user selects to create a work order for a part product
And the user adds an existing vehicle and account to the work order
And the user adds part products to the work order
Then a work order and service appointment are created successfully

Scenario: User updates service appointment status
Given the user is on the work order page
When the user updates the service appointment status
Then the status is successfully updated

Scenario: User completes a work order line
Given the user is on the work order page
When the user marks a work order line as completed
Then the status of the work order line is updated to completed

Scenario: User tries to create a work order without adding a vehicle and account
Given the user is on the work order creation page
When the user tries to create a work order without adding a vehicle and account
Then an error message is displayed prompting the user to add a vehicle and account

Scenario: User tries to create a work order without adding any part products
Given the user is on the work order creation page
When the user tries to create a work order without adding any part products
Then an error message is displayed prompting the user to add part products

Scenario: User tries to update service appointment status without selecting a work order
Given the user is on the service appointment page
When the user tries to update the service appointment status without selecting a work order
Then an error message is displayed prompting the user to select a work order

Scenario: User tries to mark a work order line as completed without selecting a work order
Given the user is on the work order page
When the user tries to mark a work order line as completed without selecting a work order
Then an error message is displayed prompting the user to select a work order

Scenario: End-to-End scenario
Given the user is on the work order creation page
When the user selects to create a work order for a part product
And the user adds an existing vehicle and account to the work order
And the user adds part products to the work order
And the user creates a service appointment
And updates the service appointment status
And marks a work order line as completed
Then the work order for the part product is successfully created and completed.