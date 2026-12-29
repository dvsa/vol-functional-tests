package org.dvsa.testing.framework.Journeys.licence;

import activesupport.driver.Browser;
import org.dvsa.testing.framework.Injectors.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InternalUIJourneyTest {
    @AfterEach
    public void clearDriver() {
        Browser.removeLocalDriverThread();
    }

    @Test
    public void acceptsAnAlreadyGrantedApplicationWithoutClickingHiddenFields() {
        GrantPage page = new GrantPage(true, true);

        new InternalUIJourney(new World()).finishApplicationGrant();

        assertEquals(0, page.grantClicks.get());
        assertEquals(0, page.noClicks.get());
    }

    @Test
    public void submitsGrantWithoutAnInspectionQuestion() {
        GrantPage page = new GrantPage(false, false);

        new InternalUIJourney(new World()).finishApplicationGrant();

        assertEquals(1, page.grantClicks.get());
        assertEquals(0, page.noClicks.get());
    }

    @Test
    public void choosesVisibleNoBeforeSubmittingGrant() {
        GrantPage page = new GrantPage(false, true);

        new InternalUIJourney(new World()).finishApplicationGrant();

        assertEquals(1, page.grantClicks.get());
        assertEquals(1, page.noClicks.get());
    }

    private static class GrantPage {
        private final AtomicBoolean granted;
        private final AtomicInteger grantClicks = new AtomicInteger();
        private final AtomicInteger noClicks = new AtomicInteger();
        private final WebElement success;
        private final WebElement grantButton;
        private final WebElement hiddenNo;
        private final WebElement visibleNo;
        private final boolean hasVisibleNo;

        GrantPage(boolean initiallyGranted, boolean hasVisibleNo) {
            granted = new AtomicBoolean(initiallyGranted);
            this.hasVisibleNo = hasVisibleNo;
            success = element(true, () -> {});
            hiddenNo = element(false, () -> {
                throw new AssertionError("Hidden field must not be clicked");
            });
            visibleNo = element(true, noClicks::incrementAndGet);
            grantButton = element(true, () -> {
                grantClicks.incrementAndGet();
                granted.set(true);
            });
            TestBrowser.use((WebDriver) Proxy.newProxyInstance(
                    WebDriver.class.getClassLoader(), new Class<?>[]{WebDriver.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("findElements")) {
                            String selector = args[0].toString();
                            if (selector.contains("The application has been granted")) {
                                return granted.get() ? List.of(success) : List.of();
                            }
                            if (selector.equals(By.id("form-actions[grant]").toString())) {
                                return granted.get() ? List.of() : List.of(grantButton);
                            }
                            if (selector.equals(By.xpath("//*[@value='N']").toString())) {
                                return hasVisibleNo ? List.of(hiddenNo, visibleNo) : List.of(hiddenNo);
                            }
                        }
                        if (method.getName().equals("findElement")) {
                            String selector = args[0].toString();
                            if (selector.equals(By.id("form-actions[grant]").toString()) && !granted.get()) {
                                return grantButton;
                            }
                            if (selector.contains("The application has been granted") && granted.get()) {
                                return success;
                            }
                            throw new NoSuchElementException(selector);
                        }
                        throw new UnsupportedOperationException(method.getName());
                    }));
        }

        private static WebElement element(boolean displayed, Runnable click) {
            return (WebElement) Proxy.newProxyInstance(
                    WebElement.class.getClassLoader(), new Class<?>[]{WebElement.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "isDisplayed" -> displayed;
                        case "isEnabled" -> true;
                        case "click" -> {
                            click.run();
                            yield null;
                        }
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }
    }

    private static class TestBrowser extends Browser {
        static void use(WebDriver driver) {
            threadLocalDriver.set(driver);
        }
    }
}
