package org.dvsa.testing.framework.Journeys.permits;

import activesupport.number.Int;
import org.apache.hc.core5.http.HttpException;
import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.Journeys.permits.pages.LicenceDetailsPageJourney;
import org.dvsa.testing.framework.Journeys.permits.pages.NumberOfPermitsPageJourney;
import org.dvsa.testing.framework.enums.Duration;
import org.dvsa.testing.framework.enums.PermitType;
import org.dvsa.testing.framework.enums.SelfServeSection;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.dvsa.testing.framework.pageObjects.internal.irhp.IrhpPermitsApplyPage;
import org.dvsa.testing.framework.pageObjects.internal.irhp.IrhpPermitsPage;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IRHPPageJourney extends BasePermitJourney {

    public IRHPPageJourney(World world) {
        super(world);
    }

    public void completeModal(PermitType permitType) {
        IrhpPermitsApplyPage.applyForPermit();
        IrhpPermitsPage.Model.untilModalIsPresent(Duration.LONG, TimeUnit.SECONDS);
        IrhpPermitsPage.Model.permitType(permitType);
        if (permitType == PermitType.ECMT_ANNUAL || permitType == PermitType.SHORT_TERM_ECMT) {
            waitAndSelectByIndex("//select[@id='yearList']", SelectorType.XPATH,1);
        }
        IrhpPermitsPage.Model.waitForContinueToBeClickable();
        IrhpPermitsPage.Model.continueButton();
        IrhpPermitsPage.Model.untilModalIsGone();
    }

    public void completeInternalEcmtApplication(PermitType permitType, boolean euro6Compliance) {
        completeInternalEcmtApplicationUntilDeclaration(permitType, euro6Compliance);
        setLabeledControlSelected("declaration", SelectorType.ID, true);
        waitAndClick("saveIrhpPermitApplication", SelectorType.ID);
        new WebDriverWait(getDriver(), java.time.Duration.ofSeconds(30)).until(driver ->
                isElementPresent("#menu-irhp-application-decisions-submit", SelectorType.CSS)
                        || isElementPresent(".govuk-error-summary", SelectorType.CSS));
        if (euro6Compliance) {
            assertFalse(isElementPresent(".govuk-error-summary", SelectorType.CSS),
                    "The ECMT application should save without validation errors");
        }
    }

    public void completeInternalEcmtApplicationUntilDeclaration(PermitType permitType, boolean euro6Compliance) {
        LicenceDetailsPageJourney.clickIRHPTab();
        untilVisible("//button[@id='Apply']", SelectorType.XPATH, 30, TimeUnit.SECONDS);
        completeModal(permitType);
        waitForTextToBePresent("Edit");
        assertTrue(isPath("/licence/\\d+/irhp-application/edit/\\d+/"),
                "The internal permit application edit page should be displayed");

        setEcmtConfirmation("I confirm that I need to apply for an ECMT permit", true);
        setEcmtConfirmation("I confirm that I will not undertake cabotage journ", true);
        setEcmtConfirmation("I understand that I must obtain and carry the appr", true);
        setLabeledControlSelected("//input[contains(@name,'[restrictedCountries]') and @value='N']",
                SelectorType.XPATH, true);
        setEcmtConfirmation("I confirm that I will only use my ECMT permits wit", euro6Compliance);

        int numberOfPermits = Int.random(1, 5);
        if (permitType == PermitType.ECMT_ANNUAL) {
            setLabeledControlSelected("(//input[@name='qa[fieldset172][emissionsCategory]'])[1]",
                    SelectorType.XPATH, true);
            waitAndEnterText("qa[fieldset172][permitsRequired]", SelectorType.NAME,
                    String.valueOf(numberOfPermits));
        } else if (permitType == PermitType.SHORT_TERM_ECMT) {
            setLabeledControlSelected("//input[@value='euro6']", SelectorType.XPATH, true);
            waitAndEnterText("qa[fieldset203][permitsRequired]", SelectorType.NAME,
                    String.valueOf(numberOfPermits));
            LocalDate today = LocalDate.now();
            waitAndEnterText("qaDateSelect_day", SelectorType.ID, String.valueOf(today.getDayOfMonth()));
            waitAndEnterText("qaDateSelect_month", SelectorType.ID, String.valueOf(today.getMonthValue()));
            waitAndEnterText("qaDateSelect_year", SelectorType.ID, String.valueOf(today.getYear()));
        }
        NumberOfPermitsPageJourney.setNumberOfPermits(numberOfPermits);
    }

    public void leaveCabotageUnconfirmed() {
        setEcmtConfirmation("I confirm that I will not undertake cabotage journ", false);
    }

    private void setEcmtConfirmation(String labelPrefix, boolean selected) {
        String input = "//form[@id='irhpApplication']//label[starts-with(normalize-space(),'"
                + labelPrefix + "')]/preceding-sibling::input[@type='checkbox']";
        // These inputs share an id, so clicking their labels would toggle the first checkbox.
        new WebDriverWait(getDriver(), java.time.Duration.ofSeconds(30))
                .ignoring(StaleElementReferenceException.class)
                .until(driver -> {
                    if (findElement(input, SelectorType.XPATH).isSelected() != selected) {
                        scrollAndClick(input, SelectorType.XPATH);
                    }
                    return findElement(input, SelectorType.XPATH).isSelected() == selected;
                });
    }

    public void grantApplicationAndPayIssueFee() {
        waitAndClick("//tbody/tr/td/a", SelectorType.XPATH);
        waitAndClick("//a[contains(text(), 'Grant application')]", SelectorType.XPATH);
        waitAndClick("form-actions[confirm]", SelectorType.ID);
        waitAndClick("//tbody/tr/td/a", SelectorType.XPATH);
        waitAndClick("menu-licence_irhp_applications-fees", SelectorType.ID);
        world.feeAndPaymentJourney.selectOutstandingFeesForPayment();
        world.feeAndPaymentJourney.paySelectedFeesByCard();
    }

    public void applyForEcmtRemovalApplication() {
        LicenceDetailsPageJourney.clickIRHPTab();
        completeModal(PermitType.ECMT_INTERNATIONAL_REMOVAL);
        waitForElementToBePresent("//form[@id='irhpApplication']");
        setEcmtConfirmation("I confirm that I will only use an ECMT international removal permit", true);
        setEcmtConfirmation("I confirm that I will not undertake cabotage journ", true);
        setEcmtConfirmation("I understand that I must obtain and carry the appr", true);

        LocalDate today = LocalDate.now();
        waitAndEnterText("qa[fieldset37][qaElement][day]", SelectorType.NAME,
                String.valueOf(today.getDayOfMonth()));
        waitAndEnterText("qa[fieldset37][qaElement][month]", SelectorType.NAME,
                String.valueOf(today.getMonthValue()));
        waitAndEnterText("qa[fieldset37][qaElement][year]", SelectorType.NAME,
                String.valueOf(today.getYear()));
        waitAndEnterText("qa[fieldset35][qaElement]", SelectorType.NAME, "1");
        setLabeledControlSelected("declaration", SelectorType.ID, true);
        waitAndClick("saveIrhpPermitApplication", SelectorType.ID);
        assertFalse(isElementPresent(".govuk-error-summary", SelectorType.CSS),
                "The ECMT removal application should save without validation errors");
    }

    public void payEcmtRemovalApplicationFee() {
        LicenceDetailsPageJourney.clickFeesTab();
        world.feeAndPaymentJourney.selectOutstandingFeesForPayment();
        world.feeAndPaymentJourney.paySelectedFeesByCard();
        waitForTextToBePresent("The fee(s) have been paid successfully");
    }

    public void logInToInternalAndIRHPGrantApplication() throws HttpException {
        world.internalNavigation.navigateToPage("licence", SelfServeSection.VIEW);
        String browser = String.valueOf(getURL());
        get(browser+"irhp-application/");
        IrhpPermitsApplyPage.viewApplication();
        IrhpPermitsApplyPage.grantApplication();
        IrhpPermitsApplyPage.continueButton();
    }
}
