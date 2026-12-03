package org.dvsa.testing.framework.stepdefs.vol;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.hc.core5.http.HttpException;
import org.dvsa.testing.framework.Injectors.World;

public class FormAccessibility {
    private final World world;

    public FormAccessibility(World world) {
        this.world = world;
    }

    @After(value = "@vol7352", order = 11000)
    public void recordViolationsBeforeBrowserCloses() {
        world.formAccessibilityJourney.recordPageViolations();
    }

    @When("I open the VOL7352 application section {string}")
    public void openSection(String section) {
        world.formAccessibilityJourney.openApplicationSection(section);
    }

    @When("I open the VOL7352 {string} section {string}")
    public void openOtherSection(String context, String section) {
        world.formAccessibilityJourney.openOtherConsumerSection(context, section);
    }

    @When("I open the VOL7352 registration details")
    public void openRegistration() {
        world.formAccessibilityJourney.openRegistrationDetails();
    }

    @When("I submit VOL7352 vehicle management without choosing an action")
    public void submitVehicleChoices() {
        world.formAccessibilityJourney.submitVehicleManagementWithoutChoice();
    }

    @When("I open a new VOL7352 director entry")
    public void openDirector() {
        world.formAccessibilityJourney.openDirectorEntry();
    }

    @When("I open a new VOL7352 partner entry")
    public void openPartner() {
        world.formAccessibilityJourney.openPersonEntry("People");
    }

    @When("I open my own VOL7352 transport manager details")
    public void openTransportManager() {
        world.formAccessibilityJourney.openOwnTransportManagerDetails();
    }

    @When("I open a new VOL7352 operating centre")
    public void openOperatingCentre() {
        world.formAccessibilityJourney.openOperatingCentreEntry();
    }

    @When("I submit VOL7352 field {string} as {string} using {string}")
    public void submitInvalidField(String field, String value, String action) {
        world.formAccessibilityJourney.submitInvalidField(field, value, action);
    }

    @When("I submit the VOL7352 form using {string}")
    public void submit(String action) {
        world.formAccessibilityJourney.submit(action);
    }

    @When("I change the VOL7352 form language to {string}")
    public void changeLanguage(String language) {
        world.formAccessibilityJourney.changeLanguage(language);
    }

    @Then("I audit this VOL7352 page with the DVSA accessibility library")
    public void scan() {
        world.formAccessibilityJourney.scanCurrentForm();
    }

    @Then("the VOL7352 form has accessible groups descriptions labels and headings")
    public void verifySemantics() {
        world.formAccessibilityJourney.verifyFormSemantics();
    }

    @Then("the VOL7352 error summary starts with {string} and each link focuses its field")
    public void verifySummary(String prefix) {
        world.formAccessibilityJourney.verifyErrorSummary(prefix, true);
    }

    @Then("the VOL7352 inline errors use prefix {string}")
    public void verifyPrefix(String prefix) {
        world.formAccessibilityJourney.verifyInlineErrorPrefix(prefix);
    }

    @Then("the fresh VOL7352 questions have no selected answers")
    public void verifyNoDefaults() {
        world.formAccessibilityJourney.verifyNoAnswersSelected();
    }

    @When("I choose VOL7352 answer {string} value {string} and save using {string}")
    public void saveAnswer(String name, String value, String action) {
        world.formAccessibilityJourney.chooseAnswerAndSubmit(name, value, action);
    }

    @Then("my saved VOL7352 answer is restored")
    public void verifyAnswer() {
        world.formAccessibilityJourney.verifySavedAnswer();
    }

    @Then("the VOL7352 checkbox {string} works through its label and keyboard")
    public void verifyCheckbox(String name) {
        world.formAccessibilityJourney.verifyCheckboxLabelAndKeyboard(name);
    }

    @Then("the VOL7352 surrender checkboxes share the question {string}")
    public void verifySurrenderGroup(String question) {
        world.formAccessibilityJourney.verifySurrenderCheckboxGroup(question);
    }

    @When("I submit VOL7352 date of birth {string} {string} {string} using {string}")
    public void submitDate(String day, String month, String year, String action) {
        world.formAccessibilityJourney.submitDateOfBirth(day, month, year, action);
    }

    @Then("the VOL7352 date error is {string} targeting {string} and highlighting {string}")
    public void verifyDate(String message, String target, String highlighted) {
        world.formAccessibilityJourney.verifyDateError(message, target, highlighted);
    }

    @Then("the VOL7352 date inputs have these accessible names")
    public void verifyDateNames(DataTable labels) {
        world.formAccessibilityJourney.verifyDateInputNames(labels.asList());
    }

    @Then("my VOL7352 personal fields have autocomplete")
    public void verifyAutocomplete(DataTable tokens) {
        world.formAccessibilityJourney.verifyAutocomplete(tokens.asMap());
    }

    @Then("the VOL7352 section has these real headings")
    public void verifyHeadings(DataTable headings) {
        world.formAccessibilityJourney.verifySectionHeadings(headings.asList());
    }

    @Then("each VOL7352 financial history question starts with {string}")
    public void verifyFinancialHistoryQuestions(String introduction) {
        world.formAccessibilityJourney.verifyFinancialHistoryQuestions(introduction);
    }

    @When("I submit a VOL7352 advert without its newspaper and publication date")
    public void submitAdvert() {
        world.formAccessibilityJourney.submitAdvertWithoutNewspaperAndDate();
    }

    @When("I submit a VOL7352 partially completed advert date")
    public void submitPartialDate() {
        world.formAccessibilityJourney.submitPartFilledAdvertDate();
    }

    @Then("the VOL7352 summary has these specific field errors")
    public void verifyFieldErrors(DataTable errors) {
        world.formAccessibilityJourney.verifyFieldErrors(errors.asMap());
    }

    @Then("the VOL7352 summary identifies these mistaken fields")
    public void verifyMistakenFields(DataTable fields) {
        world.formAccessibilityJourney.verifyMistakenFields(fields.asList());
    }

    @Then("the VOL7352 advert date error identifies its missing month")
    public void verifyIncompleteAdvertDate() {
        world.formAccessibilityJourney.verifyIncompleteAdvertDate();
    }

    @Then("the VOL7352 home and work postcode controls have different names and reveal their own address")
    public void verifyAddressSearches() {
        world.formAccessibilityJourney.verifyDistinctAddressSearches();
    }

    @When("I disable JavaScript and reload the VOL7352 form")
    public void disableJavaScript() {
        world.formAccessibilityJourney.disableJavaScriptAndReload();
    }

    @Then("the VOL7352 server-rendered error summary starts with {string}")
    public void verifyNoJsSummary(String prefix) {
        world.formAccessibilityJourney.verifyErrorSummary(prefix, false);
    }

    @Then("the VOL7352 business details can be saved without JavaScript as {string}")
    public void saveWithoutJavaScript(String value) {
        world.formAccessibilityJourney.saveBusinessDetailsWithoutJavaScript(value);
    }

    @When("I open the VOL7352 surrender current discs page")
    public void openDiscs() throws Exception {
        world.formAccessibilityJourney.openSurrenderDiscs();
    }

    @When("I open the VOL7352 internal {word} section {string}")
    public void openInternalSection(String context, String section) throws HttpException {
        world.formAccessibilityJourney.openInternalSection(context, section);
    }

    @When("I open the VOL7352 internal TM competence popup")
    public void openPopup() {
        world.formAccessibilityJourney.openInternalCompetencePopup();
    }

    @Then("two invalid VOL7352 popup submissions keep working error links and title prefix {string}")
    public void verifyPopup(String prefix) {
        world.formAccessibilityJourney.submitPopupTwiceAndVerify(prefix);
    }

    @Then("the VOL7352 people API rejects a future date of birth after accepting a valid control")
    public void verifyApi() {
        world.formAccessibilityJourney.verifyFutureDateRejectedByApi();
    }
}
