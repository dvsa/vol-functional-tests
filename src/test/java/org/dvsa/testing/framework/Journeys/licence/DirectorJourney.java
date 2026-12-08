package org.dvsa.testing.framework.Journeys.licence;

import activesupport.IllegalBrowserException;
import org.dvsa.testing.framework.Injectors.World;
import activesupport.faker.FakerUtils;
import activesupport.string.Str;
import org.dvsa.testing.framework.Utils.Generic.UniversalActions;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.dvsa.testing.framework.axe.AXEScanner;
import org.hamcrest.MatcherAssert;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;

public class DirectorJourney extends BasePage {

    private World world;
    private FakerUtils faker = new FakerUtils();
    private String directorFirstName;
    private String directorLastName;

    public String directorsTitle = "Directors";
    public String directorLinks = "//*[@class='govuk-table__body']/tr";
    public String addButton = "//button[@name='table[action]']";
    public String directorDetailsTitle = "Add person";
    public String financialHistoryTitle = "Financial history";
    public String licenceHistoryTitle = "Licence history";
    public String convictionsAndPenaltiesTitle = "Convictions and Penalties";
    public String directorVariationDetailsTitle = "Add a director";
    public String directorTitleDropdown = "//select[@id='title']";
    public String firstNameField = "//input[@name='data[forename]']";
    public String lastNameField = "//input[@name='data[familyName]']";
    public String additionalInformation = "//*[@id='data[insolvencyDetails]']";
    public String deleteDirectorButtons = "//button[contains(@name,'table[action][delete]')]";
    public String deleteDirectorConfirmationTitle = "Are you sure you want to remove this person?";
    public String lastDirectorRemovedMessage = "Last director removed";

    public String internalDirectorTask = "//a[text()='Add director(s)']";
    public String GVPeopleChangeSnapshot = "GV81";
    public String PSVPeopleChangeSnapshot = "PSV431";

    public String validationTitle = "There is a problem";
    public String listOfSummaryErrors = "//ol/li/a";
    public String listOfInlineErrors = "//*[@class='govuk-error-message']";
    public String titleValidation = "Select an option for: \"Title\"";
    public String firstNameValidation = "Enter first name";
    public String lastNameValidation = "Enter last name";
    public String dateOfBirthEmptyFieldValidation = "Enter date of birth";
    public String bankruptcyValidation = "Bankruptcy: Choose an option";
    public String liquidationValidation = "Liquidation: Choose an option";
    public String receivershipValidation = "Receivership: Choose an option";
    public String administrationValidation = "Administration: Choose an option";
    public String disqualifiedValidation = "Disqualified: Choose an option";
    public String convictionsAndPenaltiesValidation = "Value is required";


    public DirectorJourney(World world) {
        this.world = world;
    }

    public String getDirectorName() {
        return directorFirstName.concat(" ").concat(directorLastName);
    }

    public void addDirectorWithNoFinancialHistoryConvictionsOrPenalties(boolean scanOrNot) throws IllegalBrowserException, IOException {
        waitAndClick(addButton, SelectorType.XPATH);
        if (isTitlePresent(directorDetailsTitle, 5)) {
            addPersonDetails();
        } else if (isTitlePresent(directorVariationDetailsTitle, 5)) {
            addDirectorDetails();
        }
        if (isTitlePresent(financialHistoryTitle, 3)) {
            completeDirectorFinancialHistory("N");
        }
        if (isTitlePresent(licenceHistoryTitle, 3)) {
            completeLicenceHistory("N");
        }
        if (isTitlePresent(convictionsAndPenaltiesTitle, 5)) {
            completeConvictionsAndPenalties("N");
        }
            AXEScanner.scan(activesupport.driver.Browser.navigate());
        }


    public void addDirectorDetails() {
        personDetails();
        UniversalActions.clickSaveAndContinue();
    }

    public void beginDirectorConvictionDeclaration() {
        waitAndClick("//button[@name='table[action]']", SelectorType.XPATH);
        addDirectorDetails();
        answerFinancialHistory("No");
        UniversalActions.clickSaveAndContinue();
        completeLicenceHistory("N");
        waitForTitleToBePresent("Convictions and Penalties");
    }

    public void submitEmptyDirectorConvictionDeclaration() {
        UniversalActions.clickSaveAndContinue();
        waitForElementToBePresent("//*[contains(concat(' ', normalize-space(@class), ' '), ' govuk-error-summary ')]");
    }

    public void verifyDirectorConvictionDeclarationRequired(String expectedError) {
        assertTrue(getCurrentUrl().contains("/director-change/") && getCurrentUrl().contains("/convictions-penalties/"),
                "Validation should remain on the director conviction declaration");
        assertFalse(findElement("//input[@name='data[question]' and @value='Y']", SelectorType.XPATH).isSelected(),
                "Yes should remain unselected");
        assertFalse(findElement("//input[@name='data[question]' and @value='N']", SelectorType.XPATH).isSelected(),
                "No should remain unselected");
        assertEquals(expectedError, getText("//*[contains(concat(' ', normalize-space(@class), ' '), ' govuk-error-summary ')]//a[@href='#data[question]']", SelectorType.XPATH),
                "The validation summary should identify the conviction declaration");
        assertEquals(expectedError, getText("//div[contains(@class,'validation-wrapper')]"
                        + "[.//input[@name='data[question]']]//p[contains(@class,'govuk-error-message')]",
                SelectorType.XPATH).replace("Error:", "").trim(),
                "The conviction declaration should show its inline error");
    }

    public void submitEmptyDirectorDetails() {
        waitAndClick("//button[@name='table[action]']", SelectorType.XPATH);
        UniversalActions.clickSaveAndContinue();
        waitForElementToBePresent("//*[contains(concat(' ', normalize-space(@class), ' '), ' govuk-error-summary ')]");
    }

    public void verifyDirectorRequiredFields(Map<String, String> expectedErrors) {
        assertEquals(expectedErrors.size(),
                findElements(".govuk-error-summary__list a", SelectorType.CSS).size(),
                "The summary should contain each required director field error");
        assertEquals(expectedErrors.size(),
                findElements("#lic-people .govuk-error-message", SelectorType.CSS).size(),
                "Each required director field should show an inline error");
        expectedErrors.forEach((field, expectedError) -> {
            assertEquals(expectedError,
                    getText(".govuk-error-summary__list a[href='#" + field + "']", SelectorType.CSS),
                    "Summary error for " + field);
            assertEquals(expectedError,
                    getText((field.equals("dob_day") ? "dob" : field) + "-error", SelectorType.ID)
                            .replace("Error:", "").trim(),
                    "Inline error for " + field);
        });
    }

    public void verifyFinancialHistoryRequiredFields(List<String> expectedErrors) {
        List<String> summaryErrors = findElements(".govuk-error-summary__list a", SelectorType.CSS)
                .stream().map(WebElement::getText).toList();
        assertEquals(expectedErrors, summaryErrors,
                "The financial history summary should contain each required-field error");

        List<String> inlineErrors = findElements(".govuk-error-message", SelectorType.CSS)
                .stream().map(error -> error.getText().replace("Error:", "").trim()).toList();
        assertEquals(expectedErrors, inlineErrors,
                "The financial history fields should display their inline errors");
    }

    public void verifyInvalidDateOfBirthValidation(String expectedError) {
        List<WebElement> summaryErrors = findElements(
                ".govuk-error-summary__list a[href='#dob_day']", SelectorType.CSS);
        assertEquals(1, summaryErrors.size(), "The error summary should report the invalid date of birth once");
        summaryErrors.forEach(error -> assertEquals(expectedError, error.getText()));

        List<WebElement> inlineErrors = findElements("#dob-error.govuk-error-message", SelectorType.CSS);
        assertEquals(1, inlineErrors.size(), "The date of birth should show one inline error");
        inlineErrors.forEach(error -> assertEquals(expectedError, error.getText().replace("Error:", "").trim()));
    }

    public void addPersonDetails() {
        personDetails();
        UniversalActions.clickSubmit();
    }

    private void personDetails() {
        waitForElementToBePresent(directorTitleDropdown);
        selectValueFromDropDown(directorTitleDropdown, SelectorType.XPATH, "Dr");
        directorFirstName = faker.generateFirstName();
        directorLastName = faker.generateLastName();
        waitAndEnterText(firstNameField, SelectorType.XPATH, directorFirstName);
        waitAndEnterText(lastNameField, SelectorType.XPATH, directorLastName);
        HashMap<String, String> dates = world.globalMethods.date.getDateHashMap(-5, 0, -20);
        enterDateFieldsByPartialId("dob", dates);
    }

    public void removeDirector() {
        click(deleteDirectorButtons, SelectorType.XPATH);
        waitForTextToBePresent(deleteDirectorConfirmationTitle);
        UniversalActions.clickSubmit();
    }

    public boolean isDirectorPresentInDirectorTable(List<WebElement> directors, String director) {
        return directors.stream().distinct().anyMatch(x -> x.getText().contains(director));
    }

    public void answerConvictionsAndPenalties(String convictionsAndPenaltiesAnswer) {
        waitForTextToBePresent(convictionsAndPenaltiesTitle);

        if (convictionsAndPenaltiesAnswer.equals("No")) {
            waitForElementToBeClickable("input[type='radio'][value='N']", SelectorType.CSS);
            clickByXPath("//input[@name='data[question]' and @value='N']");
        } else if (convictionsAndPenaltiesAnswer.equals("Yes")) {
            waitForElementToBeClickable("input[type='radio'][value='Y']", SelectorType.CSS);
            clickByXPath("//input[@name='data[question]' and @value='Y']");
            waitForElementToBeClickable("add", SelectorType.ID);
            waitAndClick("add", SelectorType.ID);
            world.convictionsAndPenaltiesJourney.addPreviousConviction();
        }
    }

    public void answerFinancialHistory(String answerToFinancialQuestions) {
        waitForTextToBePresent(financialHistoryTitle);

        if (answerToFinancialQuestions.equals("No")) {
            waitForElementToBeClickable("input[type='radio'][value='N']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("N");
        } else if (answerToFinancialQuestions.equals("Yes")) {
            waitForElementToBeClickable("input[type='radio'][value='Y']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("Y");
        }
    }

    public void completeLicenceHistory(String licenceHistoryAnswers) {
        waitForTextToBePresent(licenceHistoryTitle);
        if (licenceHistoryAnswers.equals("N")) {
            waitForElementToBeClickable("input[type='radio'][value='N']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("N");
        } else if (licenceHistoryAnswers.equals("Y")) {
            waitForElementToBeClickable("input[type='radio'][value='Y']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("Y");
        }
        UniversalActions.clickSaveAndContinue();
    }

    public void completeDirectorFinancialHistory(String financialHistoryAnswers) {
        waitForTextToBePresent(financialHistoryTitle);

        if (financialHistoryAnswers.equals("N")) {
            waitForElementToBeClickable("input[type='radio'][value='N']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("N");
        } else if (financialHistoryAnswers.equals("Y")) {
            waitForElementToBeClickable("input[type='radio'][value='Y']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("Y");
        }
        UniversalActions.clickSaveAndContinue();
    }

    public void completeConvictionsAndPenalties(String convictionsAndPenaltiesAnswers) {
        waitForTextToBePresent(convictionsAndPenaltiesTitle);
        if (convictionsAndPenaltiesAnswers.equals("N")) {
            waitForElementToBeClickable("input[type='radio'][value='N']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("N");
        } else if (convictionsAndPenaltiesAnswers.equals("Y")) {
            waitForElementToBeClickable("input[type='radio'][value='Y']", SelectorType.CSS);
            findSelectAllRadioButtonsByValue("Y");
        }
        UniversalActions.clickSaveAndContinue();
    }

    public void assertTaskCheckBoxSelected() {
        assertTrue(findElement("details[urgent]", SelectorType.ID, 30).isSelected(),
                "The urgent task checkbox should be selected");
    }

    public void assertTaskCheckBoxUnselected() {
        assertFalse(findElement("details[urgent]", SelectorType.ID, 30).isSelected(),
                "The urgent task checkbox should not be selected");
    }

    public void assertDirectorCount(int count) {
        waitForTitleToBePresent(world.directorJourney.directorsTitle);
        List<WebElement> directors = findElements(world.directorJourney.directorLinks, SelectorType.XPATH);
        long directorCount = directors.size();
        assertEquals(count, directorCount);
    }

    public void assertLastDirectorTaskNotCreated() {
        List<WebElement> directors = world.universalActions.getTableBodyRowList();
        assertFalse(directors.stream().anyMatch(d -> d.getText().contains(lastDirectorRemovedMessage)));
    }

    public void assertLastDirectorTaskCreated() {
        List<WebElement> directors = world.universalActions.getTableBodyRowList();
        assertTrue(directors.stream().anyMatch(d -> d.getText().contains(lastDirectorRemovedMessage)));
    }

    public void assertDirectorChangeInTable() {
        List<WebElement> listOfInternalLicenceDocuments = findElements("//tbody/tr[*]/td[2]", SelectorType.XPATH);
        String documentPrefix = world.licenceCreation.isGoodsLicence() ? GVPeopleChangeSnapshot : PSVPeopleChangeSnapshot;
        String peopleChangeDocument = String.format("//a[contains(text(),'%s')]", documentPrefix);
        assertTrue(listOfInternalLicenceDocuments.stream().anyMatch(d -> d.getText().contains("Application")));
        assertTrue(isElementPresent(peopleChangeDocument, SelectorType.XPATH));
    }

    public void assertNewDirectorExistsAndMultiplePresent(String director) {
        List<WebElement> directorList = findElements("//*[@class='govuk-table__body']/tr", SelectorType.XPATH);
        long directorsCount = directorList.size();
        MatcherAssert.assertThat(directorsCount, greaterThan(1L));
        assertTrue(directorList.stream().anyMatch(d -> d.getText().contains(director)));
    }
}