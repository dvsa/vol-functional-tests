@vol7352
Feature: VOL-7352 shared form components meet the DAC form requirements
  These are targeted regression checks, not certification of every service form.
  AC2/3/5/7/9 run shared semantic checks on the DAC pages and other consumers.
  AC4 exercises real failed submissions and clicks every error link.
  AC6 checks date markup, distinct invalid dates, future birth dates and the API.
  AC8 checks both names and behaviour of TM home/work postcode controls.
  AC10 includes internal AJAX popups and JavaScript-disabled server submissions.
  AC11 checks Welsh error prefixes and translated form content.
  The DVSA accessibility library collects page violations for the existing
  end-of-run HTML report under target/reports; axe findings are also in Allure.
  Run @vol7352-nojs with Chromium/CDP; no JavaScript is used to submit those forms.

  Manual release gate (AC1, AC5, AC10, AC11; not represented as automated passes):
  Retest every DAC row in the ticket on its cited page with NVDA or JAWS AND Dragon.
  Repeat on other forms sharing each changed helper, including internal consumers.
  Confirm legends, hints/errors and error-summary focus are actually announced.
  Say each checkbox label and "Day" in Dragon, inspect the GOV.UK focus outline,
  and check surrender conditional reveals at 400 percent zoom.
  Review regenerated PHP form/table snapshot diffs in vol-app for intended changes only.
  Smoke all eight parts internally, including cascade/show-hide and date-time forms.
  Repeat complete journeys without JavaScript, not just the two automated samples.
  Review new/changed English, cy_GB and cy_NI wording with a Welsh speaker.
  Check financial-evidence heading/list/video parity and the advert-page product decision.
  This feature does not replace those human checks or claim full shared-form coverage.

  @vol7352-sections @ac2 @ac3 @ac4 @ac9
  Scenario Outline: An invalid field on <section> has accessible validation
    Given i have a "goods" "GB" partial application
    When I open the VOL7352 application section "<section>"
    And I submit VOL7352 field "<field>" as "<value>" using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 inline errors use prefix "Error:"
    And the VOL7352 form has accessible groups descriptions labels and headings

    Examples:
      | section                             | field                                                               | value |
      | Business details                    | data[natureOfBusiness]                                              |       |
      | Operating centres and authorisation | data[totAuthHgvVehiclesFieldset][totAuthHgvVehicles]                  | 0     |
      | Safety and compliance               | licence[safetyInsVehicles]                                          | 0     |
      | Addresses                           | contact[email]                                                      | wrong |

  @vol7352-fresh-choices @ac2 @ac3 @ac4 @ac5 @ac9
  Scenario Outline: Fresh <section> questions require an explicit answer
    Given the partial application uses business type "org_t_rc" with unanswered financial evidence
    And i have a "goods" "GB" partial application
    When I open the VOL7352 application section "<section>"
    Then the fresh VOL7352 questions have no selected answers
    When I submit the VOL7352 form using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the fresh VOL7352 questions have no selected answers
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

    Examples:
      | section            |
      | Financial history  |
      | Financial evidence |

  @vol7352-earlier-answer @ac5
  Scenario: A saved financial-evidence answer belongs to the user and is restored
    Given the partial application uses business type "org_t_rc" with unanswered financial evidence
    And i have a "goods" "GB" partial application
    When I open the VOL7352 application section "Financial evidence"
    Then the fresh VOL7352 questions have no selected answers
    When I choose VOL7352 answer "evidence[uploadNow]" value "2" and save using "form-actions[save]"
    And I open the VOL7352 application section "Financial evidence"
    Then my saved VOL7352 answer is restored
    And I audit this VOL7352 page with the DVSA accessibility library

  @vol7352-psv @ac5
  Scenario: PSV vehicle questions do not choose an answer for a new applicant
    Given i have a "public" "GB" partial application
    When I open the VOL7352 application section "Vehicles"
    Then the fresh VOL7352 questions have no selected answers
    When I submit the VOL7352 form using "form-actions[save]"
    Then the fresh VOL7352 questions have no selected answers
    And I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

  @vol7352-operating-centre @ac2 @ac3 @ac4 @ac5 @ac9
  Scenario: An empty operating centre gives specific accessible errors and a usable confirmation
    Given i have a "goods" "GB" partial application
    When I open a new VOL7352 operating centre
    And I submit the VOL7352 form using "form-actions[submit]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings
    And the VOL7352 checkbox "data[permission][permission]" works through its label and keyboard

  @vol7352-advert @ac6 @ac9
  Scenario: A partially completed advert date is rejected rather than discarded
    Given i have a "goods" "GB" partial application
    When I open a new VOL7352 operating centre
    And I submit a VOL7352 partially completed advert date
    Then the VOL7352 advert date error identifies its missing month
    And I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field

  @vol7352-director-dates @ac3 @ac4 @ac6
  Scenario Outline: Director date of birth distinguishes <mistake>
    Given i have a "goods" "GB" partial application
    When I open a new VOL7352 director entry
    And I submit VOL7352 date of birth "<day>" "<month>" "<year>" using "form-actions[submit]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 date error is "<message>" targeting "<target>" and highlighting "<parts>"
    And the VOL7352 date inputs have these accessible names
      | Day   |
      | Month |
      | Year  |

    Examples:
      | mistake           | day | month | year     | message                                | target    | parts          |
      | an empty date     |     |       |          | Enter Date of birth                    | dob_day   | day,month,year |
      | a missing day     |     | 1     | 1980     | Date of birth must include a day        | dob_day   | day            |
      | a missing month   | 1   |       | 1980     | Date of birth must include a month      | dob_month | month          |
      | a missing year    | 1   | 1     |          | Date of birth must include a year       | dob_year  | year           |
      | two missing parts |     |       | 1980     | Date of birth must include a day and month | dob_day | day,month    |
      | an impossible day | 31  | 2     | 1980     | Date of birth must be a real date       | dob_day   | day,month,year |
      | non-numeric input | ab  | 1     | 1980     | Date of birth must be a real date       | dob_day   | day            |
      | invalid month     | 1   | 13    | 1980     | Date of birth must be a real date       | dob_month | month          |
      | a short year      | 1   | 1     | 80       | Date of birth must be a real date       | dob_year  | year           |
      | a future date     |     |       | tomorrow | Date of birth must be in the past       | dob_day   | day,month,year |

  @vol7352-sole-trader @ac6 @ac7
  Scenario: A sole trader's own details support autofill and reject a future birth date
    Given the partial application uses business type "org_t_st" with answered financial evidence
    And i have a "goods" "GB" partial application
    When I open the VOL7352 application section "People"
    And I submit VOL7352 date of birth "" "" "tomorrow" using "form-actions[saveAndContinue]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 date error is "Date of birth must be in the past" targeting "dob_day" and highlighting "day,month,year"
    And my VOL7352 personal fields have autocomplete
      | data[forename]             | given-name  |
      | data[familyName]           | family-name |
      | data[birthDate][day]       | bday-day    |
      | data[birthDate][month]     | bday-month  |
      | data[birthDate][year]      | bday-year   |

  @vol7352-partner @ac6
  Scenario: The shared partner form also rejects a future birth date
    Given the partial application uses business type "org_t_p" with answered financial evidence
    And i have a "goods" "GB" partial application
    When I open a new VOL7352 partner entry
    And I submit VOL7352 date of birth "" "" "tomorrow" using "form-actions[submit]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 date error is "Date of birth must be in the past" targeting "dob_day" and highlighting "day,month,year"

  @vol7352-tm @ac3 @ac6 @ac7 @ac8 @ac9
  Scenario: TM Save rejects a future birth date and home and work address controls are distinguishable
    Given i have a "goods" "GB" partial application
    When I open my own VOL7352 transport manager details
    And I submit VOL7352 date of birth "" "" "tomorrow" using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 date error is "Date of birth must be in the past" targeting "dob_day" and highlighting "day,month,year"
    And the VOL7352 home and work postcode controls have different names and reveal their own address
    And my VOL7352 personal fields have autocomplete
      | details[emailAddress]    | email          |
      | homeAddress[addressLine1] | address-line1 |
      | homeAddress[town]         | address-level2 |
      | homeAddress[postcode]     | postal-code   |
    And the VOL7352 form has accessible groups descriptions labels and headings

  @vol7352-api @ac6
  Scenario: Direct API requests cannot bypass future-birth-date validation
    Given i have a "goods" "GB" partial application
    Then the VOL7352 people API rejects a future date of birth after accepting a valid control

  @vol7352-financial-history @ac9
  Scenario: Every financial history question includes its own complete introduction
    Given i have a "goods" "GB" partial application
    When I open the VOL7352 application section "Financial history"
    And I submit the VOL7352 form using "form-actions[save]"
    Then each VOL7352 financial history question starts with "Has anyone named on your licence ever been"
    And the VOL7352 form has accessible groups descriptions labels and headings
    And I audit this VOL7352 page with the DVSA accessibility library

  @vol7352-headings @ac9
  Scenario Outline: <section> uses meaningful section headings
    Given i have a "goods" "GB" partial application
    When I open the VOL7352 application section "<section>"
    And I submit the VOL7352 form using "form-actions[save]"
    Then the VOL7352 section has these real headings
      | <heading> |
    And I audit this VOL7352 page with the DVSA accessibility library

    Examples:
      | section               | heading                 |
      | Financial evidence    | How much will you need? |
      | Safety and compliance | Safety inspectors       |

  @vol7352-surrender @ac2 @ac3 @ac4 @ac5
  Scenario: Current discs choices form one labelled group and reject an empty answer
    Given i have a valid "goods" "standard_international" licence
    When I open the VOL7352 surrender current discs page
    And I submit the VOL7352 form using "submit"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 surrender checkboxes share the question "Where are your discs?"
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

  @vol7352-welsh @ac3 @ac4 @ac11
  Scenario Outline: Welsh <section> validation uses Welsh errors and focusable links
    Given i have a "goods" "GB" partial application
    When I open the VOL7352 application section "<section>"
    And I change the VOL7352 form language to "cy"
    And I submit VOL7352 field "<field>" as "<value>" using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 inline errors use prefix "Gwall:"
    And the VOL7352 error summary starts with "Gwall:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

    Examples:
      | section               | field                       | value |
      | Business details      | data[natureOfBusiness]      |       |
      | Addresses             | contact[email]              | wrong |
      | Safety and compliance | licence[safetyInsVehicles]  | 0     |

  @vol7352-nojs @ac10
  Scenario: Business details reject invalid input and persist valid input without JavaScript
    Given i have a "goods" "GB" partial application
    When I open the VOL7352 application section "Business details"
    And I disable JavaScript and reload the VOL7352 form
    And I submit VOL7352 field "data[natureOfBusiness]" as "" using "form-actions[save]"
    Then the VOL7352 server-rendered error summary starts with "Error:"
    And the VOL7352 business details can be saved without JavaScript as "Road haulage VOL7352"

  @vol7352-nojs @ac6 @ac10
  Scenario: Date validation also runs on the server when JavaScript is disabled
    Given i have a "goods" "GB" partial application
    When I open a new VOL7352 director entry
    And I disable JavaScript and reload the VOL7352 form
    And I submit VOL7352 date of birth "" "" "tomorrow" using "form-actions[submit]"
    Then the VOL7352 server-rendered error summary starts with "Error:"
    And the VOL7352 summary has these specific field errors
      | dob_day | Date of birth must be in the past |

  @vol7352-internal @ac2 @ac3 @ac4 @ac10
  Scenario Outline: Shared components still validate internal <section> forms
    Given I have a "goods" "standard_national" application
    When I open the VOL7352 internal application section "<section>"
    And I submit VOL7352 field "<field>" as "<value>" using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

    Examples:
      | section               | field                       | value |
      | Business details      | data[natureOfBusiness]      |       |
      | Safety and compliance | licence[safetyInsVehicles]  | 0     |

  @vol7352-internal-ajax @ac4 @ac6 @ac10
  Scenario: Error summary JavaScript is reinitialised after each failed popup response
    Given i have a valid "goods" "standard_national" licence
    When I open the VOL7352 internal licence section "Transport Managers"
    And I open the VOL7352 internal TM competence popup
    Then two invalid VOL7352 popup submissions keep working error links and title prefix "Error:"
    And I audit this VOL7352 page with the DVSA accessibility library

  @vol7352-other-consumers @ac2 @ac3 @ac4 @ac9
  Scenario Outline: The same validation contract applies to <context> <section>
    Given i have a valid "goods" "standard_national" licence
    When I open the VOL7352 "<context>" section "<section>"
    And I submit VOL7352 field "<field>" as "<value>" using "form-actions[save]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

    Examples:
      | context   | section               | field                       | value |
      | licence   | Addresses             | contact[email]              | wrong |
      | licence   | Safety and compliance | licence[safetyInsVehicles]  | 0     |
      | variation | Addresses             | contact[email]              | wrong |
      | variation | Safety and compliance | licence[safetyInsVehicles]  | 0     |

  @vol7352-registration @ac2 @ac3 @ac4 @ac7
  Scenario: Registration validates personal details with labelled autocomplete inputs
    Given I am on the registration page
    When I open the VOL7352 registration details
    And I submit the VOL7352 form using "form-actions[submit]"
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And my VOL7352 personal fields have autocomplete
      | fields[forename]      | given-name  |
      | fields[familyName]    | family-name |
      | fields[emailAddress]  | email       |

  @vol7352-contact-autocomplete @ac7
  Scenario: The operator's contact details have phone email and address autocomplete
    Given the partial application uses business type "org_t_st" with answered financial evidence
    And i have a "goods" "GB" partial application
    When I open the VOL7352 application section "Addresses"
    And I submit VOL7352 field "contact[email]" as "wrong" using "form-actions[save]"
    Then my VOL7352 personal fields have autocomplete
      | contact[email]                      | email          |
      | contact[phone_primary]              | tel            |
      | correspondence_address[addressLine1] | address-line1 |
      | correspondence_address[town]        | address-level2 |
      | correspondence_address[postcode]    | postal-code    |
    And I audit this VOL7352 page with the DVSA accessibility library

  @vol7352-vehicles @ac4 @ac5
  Scenario: Manage your vehicles has a question and requires an action before continuing
    Given i have a valid "goods" "standard_national" licence
    When I submit VOL7352 vehicle management without choosing an action
    Then I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
    And the VOL7352 form has accessible groups descriptions labels and headings

  @vol7352-advert @ac9
  Scenario: Uploading an advert requires the newspaper and publication date
    Given i have a "goods" "GB" partial application
    When I open a new VOL7352 operating centre
    And I submit a VOL7352 advert without its newspaper and publication date
    Then the VOL7352 summary identifies these mistaken fields
      | adPlacedIn       |
      | adPlacedDate_day |
    And I audit this VOL7352 page with the DVSA accessibility library
    And the VOL7352 error summary starts with "Error:" and each link focuses its field
