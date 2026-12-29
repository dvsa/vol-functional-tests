package org.dvsa.testing.framework.Journeys.licence;

import activesupport.driver.Browser;
import org.dvsa.testing.framework.Injectors.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AddressesJourneyTest {
    @AfterEach
    public void clearDriver() {
        Browser.removeLocalDriverThread();
    }

    @Test
    public void fillsAnEmptySmsField() {
        AtomicReference<String> value = useSmsField("");

        new AddressesJourney(new World()).provideSmsNumberIfMissing("07700 900123");

        assertEquals("07700 900123", value.get());
    }

    @Test
    public void leavesAnExistingSmsNumberUnchanged() {
        AtomicReference<String> value = useSmsField("07700 900456");

        new AddressesJourney(new World()).provideSmsNumberIfMissing("07700 900123");

        assertEquals("07700 900456", value.get());
    }

    @Test
    public void allowsEnvironmentsWithoutTheSmsField() {
        TestBrowser.use((WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(), new Class<?>[]{WebDriver.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findElement")) {
                        throw new NoSuchElementException("SMS field is not enabled");
                    }
                    throw new UnsupportedOperationException(method.getName());
                }));

        new AddressesJourney(new World()).provideSmsNumberIfMissing("07700 900123");
    }

    private AtomicReference<String> useSmsField(String initialValue) {
        AtomicReference<String> value = new AtomicReference<>(initialValue);
        WebElement element = (WebElement) Proxy.newProxyInstance(
                WebElement.class.getClassLoader(), new Class<?>[]{WebElement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> value.get();
                    case "clear" -> {
                        value.set("");
                        yield null;
                    }
                    case "sendKeys" -> {
                        value.set(value.get() + ((CharSequence[]) args[0])[0]);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        TestBrowser.use((WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(), new Class<?>[]{WebDriver.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findElement")) {
                        return element;
                    }
                    throw new UnsupportedOperationException(method.getName());
                }));
        return value;
    }

    private static class TestBrowser extends Browser {
        static void use(WebDriver driver) {
            threadLocalDriver.set(driver);
        }
    }
}
