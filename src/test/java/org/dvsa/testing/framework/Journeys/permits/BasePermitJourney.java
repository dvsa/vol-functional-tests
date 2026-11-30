package org.dvsa.testing.framework.Journeys.permits;

import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.Journeys.permits.pages.HomePageJourney;
import org.dvsa.testing.framework.enums.Duration;
import org.dvsa.testing.framework.enums.PermitStatus;
import org.dvsa.testing.framework.enums.PermitType;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.dvsa.testing.framework.pageObjects.external.pages.HomePage;
import org.dvsa.testing.framework.pageObjects.external.pages.OverviewPage;
import org.dvsa.testing.framework.pageObjects.external.pages.PermitTypePage;
import org.dvsa.testing.framework.pageObjects.external.pages.SelectALicencePage;
import org.dvsa.testing.framework.pageObjects.external.pages.baseClasses.BasePermitPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BasePermitJourney extends BasePermitPage {
    public static PermitType permitType;
    public static String yearChoice;
    public static String fullReferenceNumber;
    public static Boolean countriesWithLimitedPermitsChoice;

    World world;
    public BasePermitJourney(World world) {
        this.world = world;
    }

    public void setPermitType(PermitType permitType) {
        BasePermitJourney.permitType = permitType;
    }

    public PermitType getPermitType() {
        return permitType;
    }

    public void setYearChoice(String yearChoice) {
        BasePermitJourney.yearChoice = yearChoice;
    }

    public String getYearChoice() {
        return yearChoice;
    }

    public void setFullReferenceNumber(String fullReferenceNumber) {
        BasePermitJourney.fullReferenceNumber = fullReferenceNumber;
    }

    public String getFullReferenceNumber() {
        return fullReferenceNumber;
    }

    public void setCountriesWithLimitedPermitsChoice(boolean choice) {
        BasePermitJourney.countriesWithLimitedPermitsChoice = choice;
    }

    public boolean getCountriesWithLimitedPermitsChoice() {
        return BasePermitJourney.countriesWithLimitedPermitsChoice;
    }

    public void permitType(PermitType type) {
        setPermitType(type);
        PermitTypePage.selectType(type);
        PermitTypePage.clickContinue();
    }

    public void licencePage() {
        // Note not ready for MLH but not needed.
        SelectALicencePage.clickLicence(world.applicationDetails.getLicenceNumber());
        SelectALicencePage.saveAndContinue();
        new WebDriverWait(getDriver(), java.time.Duration.ofSeconds(WAIT_TIME_SECONDS))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("span.govuk-caption-xl, .govuk-warning-text__text")));
        if (!isElementPresent("//*[contains(@class,'govuk-warning-text__text')]", SelectorType.XPATH)) {
            setFullReferenceNumber(OverviewPage.getReferenceFromPage());
        }
    }

    public void verifyCancellationPageDetails() {
        getText(PAGE_HEADING, SelectorType.XPATH);
        assertTrue(isElementPresent("//p[contains(text(),'By cancelling you understand that:')]", SelectorType.XPATH)
                && isElementPresent("//li[contains(text(),'this application will be cancelled permanently')]", SelectorType.XPATH)
                && isElementPresent("//li[contains(text(),'the information you have entered will be deleted')]", SelectorType.XPATH)
                && isElementPresent("//li[contains(text(),'you will not be able to access it again and must make a new application in the future')]", SelectorType.XPATH));
        verifyCancellationCheckboxText();
    }

    public void verifyCancellationCheckboxText() {
        assertEquals("I confirm that I would like to cancel my application.",
                getText("//label[@for='ConfirmCancel']", SelectorType.XPATH).trim());
    }

    public void selectCancellationCheckbox() {
        if (!findElement("ConfirmCancel", SelectorType.ID).isSelected()) {
            scrollAndClick("//label[@for='ConfirmCancel']", SelectorType.XPATH);
        }
    }

    public void clickToPermitTypePage() {
        HomePageJourney.beginPermitApplication();
    }

    public void waitUntilPermitHasStatus() {
        HomePage.PermitsTab.untilPermitHasStatus(
                world.applicationDetails.getLicenceNumber(),
                PermitStatus.VALID,
                Duration.LONG,
                TimeUnit.MINUTES);
    }

    public void assertHeadingPresentInSubmissionPanel() {
        assertEquals("Application submitted", BasePage.waitAndGetElementValueByText("//h1[@class='govuk-panel__title']", SelectorType.XPATH));
    }

    public void assertReferenceNumberPresentInPanelBody() {
        String referenceNumber = BasePage.waitAndGetElementValueByText("//div[@class='govuk-panel__body']", SelectorType.XPATH);
        assertTrue(referenceNumber.contains("Your reference number"));
        String actualReferenceNumber = BasePage.waitAndGetElementValueByText("//div/strong", SelectorType.XPATH);
        assertTrue(actualReferenceNumber.contains(world.applicationDetails.getLicenceNumber()));
    }
}
