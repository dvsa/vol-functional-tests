@SS-changes-not-variation
@ss_regression
@FullRegression
@printAndSign

Feature: Self Serve users can make changes to their valid licence.

  Background:
    Given i have a valid "public" "standard_national" licence

  @update-business-details
  Scenario: A self serve user changes their business details
    When i make changes to the business details page
    Then the changes to the business details page are made

  @update-address
  Scenario: A self serve user changes their addresses
    When i make changes to the addresses page
    Then the changes to the addresses page are made

  @update-address-validation @ss_regression
  Scenario: A self serve user cannot save addresses with mandatory fields missing
    When i clear the mandatory correspondence address fields and save
    Then the addresses page should display the validation errors
      | correspondence_address[addressLine1] | Enter the first line of your address            |
      | correspondence_address[town]         | Enter your town/city                            |
      | correspondence_address[postcode]     | Postcode: Postcode is required for UK addresses |
      | contact[phone_primary]               | Contact number is missing                       |
    And the original correspondence address should not have been changed

  @update-vehicles
  Scenario: A self serve user changes their vehicles
    When i make changes to the vehicles page
    Then the changes to the vehicles page are made

  @update-disc
  Scenario: A self serve user changes their licence discs (public only)
    When i make changes to the licence discs page
    Then the changes to the licence discs page are made

  @update-safety
  Scenario: A self serve user changes their safety and compliance
    When i make changes to the safety and compliance page
      | inspection interval      | 6              |
      | external analysis bureau | Test Company   |
      | safety inspector         | Test Inspector |
    Then the changes to the safety and compliance page are made
      | inspection interval      | 6              |
      | external analysis bureau | Test Company   |
      | safety inspector         | Test Inspector |