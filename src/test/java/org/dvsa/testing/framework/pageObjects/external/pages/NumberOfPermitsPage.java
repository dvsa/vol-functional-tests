package org.dvsa.testing.framework.pageObjects.external.pages;

import activesupport.number.Int;
import activesupport.string.Str;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class NumberOfPermitsPage extends BasePage {

    public final static String FIELD = "(//*[contains(@class, 'field')]//input[@type='number'])";

    public static void untilOnPage() {
        untilElementIsPresent("//h1[contains(text(),'How many permits do you')]", SelectorType.XPATH, 10L, TimeUnit.SECONDS);
    }

    public static String getPageHeading() {
        return getText("//h1[contains(text(),'How many permits do you')]", SelectorType.XPATH).trim();
    }

    public static String getPermitLabel() {
        return getText("//div[contains(@class,'field')]//label", SelectorType.XPATH);
    }

    public static String getStandardLabel() {
        return getText("//label[contains(text(),'Standard multiple journey permit')]", SelectorType.XPATH);
    }

    public static String getCabotageLabel() {
        return getText("//label[contains(text(),'Cabotage multiple journey permit')]", SelectorType.XPATH);
    }

    public static boolean isAdvisoryTextPresent() {
        return isTextPresent("There is a £10 non-refundable application fee per permit.") &&
                isTextPresent("If your application is successful, you will need to pay an additional");
    }

    public static boolean isTurkeyAndUkraineBilateralStandardSingleInformationPresent() {
        return isElementPresent("//label[contains(text(),'Standard single journey permit')]", SelectorType.XPATH) &&
                isElementPresent("//p[@class='hint']", SelectorType.XPATH);
    }

    public static String getBilateralErrorMessage() {
        return getText("//a[contains(text(),'Enter the number of permits you require')]",SelectorType.XPATH);
    }

    public static boolean isFeeTextPresent() {
        return isElementPresent("//div[@class='govuk-inset-text']", SelectorType.XPATH) &&
                isElementPresent("//strong[contains(text(),'£18')]", SelectorType.XPATH);
    }

    public static void enterNumberOfPermits(int numberOfPermits) {
        scrollAndEnterField("//input[@type='text']", SelectorType.XPATH, String.valueOf(numberOfPermits), false);
    }

    public static void enterRandomValidNumber() {
        int maxVehicles = getMaximumAuthorisedVehicles();
        int randomNumber = Int.random(1, maxVehicles);
        enterNumberOfPermits(randomNumber);
    }

    public static void enterInvalidNumber() {
        int maxVehicles = getMaximumAuthorisedVehicles();
        enterNumberOfPermits(maxVehicles + 1);
    }

    public static void enterAuthorisedVehicles() {
        scrollAndEnterField("//input[@type ='text']", SelectorType.XPATH, String.valueOf(Int.random(1, getMaximumAuthorisedVehicles())), false);
    }

    public static void exceedAuthorisedVehicle() {
        scrollAndEnterField("//input[@type ='text']", SelectorType.XPATH, String.valueOf(getMaximumAuthorisedVehicles() + 1), false);
    }

    public static int getMaximumAuthorisedVehicles() {
        String regex = new WebDriverWait(getDriver(), Duration.ofSeconds(WAIT_TIME_SECONDS))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(driver -> {
                    String hint = driver.findElement(By.xpath("//p[contains(@class,'hint')]")).getText();
                    return hint.isBlank() ? null : hint;
                });
        return Integer.parseInt(Str.find("\\d+", regex).get());
    }

    public static boolean isShortTermECMTEmissionErrorTextPresent() {
        return isElementPresent("//a[contains(text(),'Select one euro emission standard')]", SelectorType.XPATH);
    }

    public static boolean isEnterNumberOfPermitsErrorTextPresent() {
        return isElementPresent("//*[contains(text(),'How many permits do you require for this licence?')]", SelectorType.XPATH);
    }

    public static boolean isShortTermEnterNumberOfPermitsErrorTextPresent() {
        return isElementPresent("//a[contains(text(),'Enter how many permits you need')]", SelectorType.XPATH);
    }

    public static boolean isMaximumNumberOfPermitsExceededErrorTextPresent() {
        return isElementPresent("//a[contains(text(),'You have exceeded the maximum you can apply for')]", SelectorType.XPATH);
    }

    public static boolean isEnterNumberErrorPresent() {
        return isElementPresent("//a[contains(text(),'Enter')]", SelectorType.XPATH);
    }

    public static boolean isMaximumExceededErrorPresent() {
        return isElementPresent("//a[contains(text(),'You have exceeded the maximum you can apply for')]", SelectorType.XPATH);
    }

    public static void enterEuro5OrEuro6permitsValue() {
        if (numberOfRadioButtons() > 1) {
            euro5OrEuro6Select();
            scrollAndEnterField("//input[@type ='text']", SelectorType.XPATH, "1");
        }
        scrollAndEnterField("//input[@type ='text']", SelectorType.XPATH, "1");
    }

    private static int numberOfRadioButtons() {
        return size("//input[@type='radio']", SelectorType.XPATH);
    }

    public static void euro5OrEuro6Select() {
        scrollAndClick("//input[@type='radio']", SelectorType.XPATH);
    }
}