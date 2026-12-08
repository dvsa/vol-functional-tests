package org.dvsa.testing.framework.Journeys.licence;

import activesupport.IllegalBrowserException;
import org.apache.hc.core5.http.HttpException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.Utils.Generic.UniversalActions;
import org.dvsa.testing.framework.enums.SelfServeSection;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.util.List;

import static org.dvsa.testing.framework.Utils.Generic.UniversalActions.clickContinue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SubmitApplicationJourney extends BasePage {
    public World world;
    private String licence;
    List<WebElement> applications;

    private static final Logger LOGGER = LogManager.getLogger(SubmitApplicationJourney.class);

    public SubmitApplicationJourney(World world) {
        this.world = world;
    }

    public void cancelAndWithdrawExistingApplications() {
        if (isElementPresent("//table", SelectorType.XPATH)) {
            applications = findElements("//table/tbody/tr", SelectorType.XPATH);
            int attempts = 0;

            while (attempts < applications.size()) {
                try {
                    //Need to repopulate list after removing values
                    applications = findElements("//table/tbody/tr", SelectorType.XPATH);
                    String applicationId = applications.get(applications.size() - 1).getText().split(" ")[0];

                    if (applications.get(applications.size() - 1).getText().contains("Not Yet Submitted")) {
                        waitAndClickByLinkText(applicationId);
                        waitAndClick("Cancel application", SelectorType.LINKTEXT);
                        UniversalActions.clickSubmit();
                    } else if (applications.get(applications.size() - 1).getText().contains("Under Consideration")) {
                        waitAndClickByLinkText(applicationId);
                        waitAndClick("Withdraw application", SelectorType.LINKTEXT);
                        UniversalActions.clickSubmit();
                    }
                } catch (StaleElementReferenceException e) {
                    LOGGER.error(e.getMessage(), e);
                }
                if (applications.isEmpty()) {
                    break;
                }
                waitForTitleToBePresent("Licences");
                attempts++;
            }
        }
    }

    public void startANewLicenceApplication(String licenceType) throws IllegalBrowserException, IOException {
        setLicence(licenceType);
        waitForTitleToBePresent("Licences");
        waitAndClick("//*[contains(text(),'Apply for a new licence')]", SelectorType.XPATH);
        chooseLicenceType(licenceType);
        UniversalActions.clickSaveAndContinue();
        //business details
        world.businessDetailsJourney.addBusinessDetails(true);
        if (isTitlePresent("Directors", 2) || isTitlePresent("Responsible people", 2)) {
            if (isElementPresent("add", SelectorType.ID)) {
                world.directorJourney.addDirectorWithNoFinancialHistoryConvictionsOrPenalties(true);
            }
            UniversalActions.clickSaveAndContinue();
        }
        //operating centre
        String authority = "2";
        String trailers = "4";
        if (licenceType.equals("Goods")) {
            //      world.createApplication.setOperatorType(OperatorType.GOODS.name());
            world.operatingCentreJourney.updateOperatingCentreTotalVehicleAuthority(authority, "0", trailers);
        } else {
            //     world.createApplication.setOperatorType(OperatorType.PUBLIC.name());
            world.operatingCentreJourney.updateOperatingCentreTotalVehicleAuthority(authority, "0", "0");
        }
        world.operatingCentreJourney.addNewOperatingCentre(authority, trailers);
        if (isElementPresent("trafficArea", SelectorType.ID)) {
            waitAndSelectValueFromDropDown("//*[@id='trafficArea']", SelectorType.XPATH, "Wales");
        }
        UniversalActions.clickSaveAndContinue();
        waitForTitleToBePresent("Financial evidence");
        waitAndClick("//*[@id='uploadLaterRadio']", SelectorType.XPATH);
        UniversalActions.clickSaveAndContinue();

        //transport manager
        waitAndClick("add", SelectorType.ID);
        waitForTextToBePresent("Add Transport Manager");
        selectValueFromDropDownByIndex("data[registeredUser]", SelectorType.ID, 1);
        clickContinue();

        //transport manager details
        if (isTextPresent("An online form will now be sent to the following email address for the Transport Manager to complete.")) {
            UniversalActions.clickSend();
        } else {
            world.transportManagerJourney.submitTMApplicationPrintAndSign();
        }
        if(isTitlePresent("Transport Managers", 2)){
            UniversalActions.clickSaveAndContinue();
        }
        //vehicleDetails
        boolean vehicleType = licenceType.equals("Goods");
        world.vehicleDetailsJourney.addAVehicle(vehicleType);
        if (licenceType.equals("Public")) {
            world.psvJourney.completeVehicleDeclarationsPage();
            waitAndClick("overview-item__safety", SelectorType.ID);
        }
        world.safetyComplianceJourney.addSafetyAndComplianceData();
        world.safetyInspectorJourney.addASafetyInspector();
        clickAllCheckboxes();
        UniversalActions.clickSaveAndContinue();
        //Financial History
        world.financialHistoryJourney.answerNoToAllQuestionsAndSubmit("application");
        //Licence details
        world.licenceDetailsJourney.answerNoToAllQuestionsAndSubmit();
        //Convictions
        world.convictionsAndPenaltiesJourney.answerNoToAllQuestionsAndSubmit("application");
    }

    public void submitAndPayForApplication() {
        waitAndClick("//*[contains(text(),'Print')]", SelectorType.XPATH);
        clickById("submitAndPay");
        UniversalActions.clickPay();
        world.feeAndPaymentJourney.customerPaymentModule();
        waitForTitleToBePresent("Application overview");
    }

    public void submitApplicationWithInterim() throws HttpException {
        world.APIJourney.completeKnowledgeAndExperience();
        world.selfServeNavigation.navigateToPage("application", SelfServeSection.REVIEW_AND_DECLARATIONS);
        setLabeledControlSelected(
                "//input[@name='interim[goodsApplicationInterim]' and @value='Y']", SelectorType.XPATH, true);
        enterText("applicationInterimReason", SelectorType.ID, "Sample Text For Interim");
        click("//label[@for='declarationsAndUndertakings[signatureVerifyMandate]']", SelectorType.XPATH);
        waitAndClick("//*[@name='form-actions[sign]']", SelectorType.XPATH);
        world.govSignInJourney.navigateToGovUkSignIn();
        world.govSignInJourney.signInGovAccount();
        waitAndClick("submitAndPay", SelectorType.ID);
        UniversalActions.clickPay();
        world.feeAndPaymentJourney.customerPaymentModule();
        if (isElementPresent("confirm", SelectorType.ID)) {
            waitAndClick("confirm", SelectorType.ID);
        }
        waitForTitleToBePresent("Application overview");
    }

    public void requestInterimAuthority(String applicationType, String reason) {
        world.selfServeNavigation.navigateToPage(applicationType, SelfServeSection.REVIEW_AND_DECLARATIONS);
        setLabeledControlSelected(
                "declarationsAndUndertakings[declarationConfirmation]", SelectorType.ID, true);
        setLabeledControlSelected(
                "//input[@name='interim[goodsApplicationInterim]' and @value='Y']", SelectorType.XPATH, true);
        if (isElementPresent(
                "//input[@type='radio' and @value='N' and contains(@name, 'noTmConfirmation')]", SelectorType.XPATH)) {
            setLabeledControlSelected(
                    "//input[@type='radio' and @value='N' and contains(@name, 'noTmConfirmation')]",
                    SelectorType.XPATH, true);
        }
        waitAndEnterText("applicationInterimReason", SelectorType.ID, reason);
        waitAndClick("submit", SelectorType.ID);
    }

    public void verifyInterimAuthorityAvailability(String applicationType, String offerText, boolean expected) {
        world.selfServeNavigation.navigateToPage(applicationType, SelfServeSection.REVIEW_AND_DECLARATIONS);
        assertEquals(expected, isTextPresent(offerText), "The interim offer should match the application eligibility");
        assertEquals(expected,
                isElementPresent("//input[@name='interim[goodsApplicationInterim]' and @value='Y']", SelectorType.XPATH),
                "The interim Yes option should match the application eligibility");
    }

    private void chooseLicenceType(String licenceType) {
        waitForTitleToBePresent("Type of licence");
        String radioBtnDisabled = getAttribute("//*[@id='type-of-licence[operator-location]']", SelectorType.XPATH, "disabled");
        if (!"true".equals(radioBtnDisabled)) {
            waitAndClick("//*[contains(text(),'Great Britain')]", SelectorType.XPATH);
        }
        waitAndClick("//*[contains(text(),'" + licenceType + "')]", SelectorType.XPATH);
        waitAndClick("//*[contains(text(),'Goods vehicles')]", SelectorType.XPATH);
        waitAndClick("//*[contains(text(),'Standard National')]", SelectorType.XPATH);
        waitAndClick("//*[contains(text(),'Save')]", SelectorType.XPATH);
        waitAndClick("//*[contains(text(),'Business type')]", SelectorType.XPATH);
        waitAndClick("//*[contains(text(),'Limited Company')]", SelectorType.XPATH);
    }

    public String getLicence() {
        return licence;
    }

    public void setLicence(String licence) {
        this.licence = licence;
    }
}
