package org.dvsa.testing.framework.Journeys.permits.pages;

import activesupport.driver.Browser;
import org.junit.After;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertThrows;

public class DeclarationPageJourneyTest {
    @After
    public void clearDriver() {
        Browser.removeLocalDriverThread();
    }

    @Test
    public void verifiesDeclarationTextUsingTheAssociatedGovukLabel() throws Exception {
        useDeclarationForm("I confirm that I understand the conditions and that the information I have provided is true and correct to the best of my knowledge.");

        DeclarationPageJourney.hasCheckboxText();
    }

    @Test
    public void rejectsIncorrectDeclarationText() throws Exception {
        useDeclarationForm("Incorrect declaration");

        assertThrows(AssertionError.class, DeclarationPageJourney::hasCheckboxText);
    }

    private void useDeclarationForm(String declarationText) throws Exception {
        var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream("""
                        <form>
                          <label class="govuk-label govuk-checkboxes__label" for="other">Another checkbox</label>
                          <div class="govuk-checkboxes__item">
                            <input type="checkbox" id="declaration" name="fields[declaration]"
                                   class="input--declaration govuk-checkboxes__input" value="1"/>
                            <label class="govuk-label govuk-checkboxes__label" for="declaration">%s</label>
                          </div>
                        </form>
                        """.formatted(declarationText).getBytes(StandardCharsets.UTF_8)));
        var xpath = XPathFactory.newInstance().newXPath();
        TestBrowser.use((WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(), new Class<?>[]{WebDriver.class},
                (proxy, method, args) -> {
                    if (!method.getName().equals("findElement")) {
                        throw new UnsupportedOperationException(method.getName());
                    }
                    var locator = (By.Remotable) args[0];
                    var parameters = locator.getRemoteParameters();
                    if (!parameters.using().equals("xpath")) {
                        throw new UnsupportedOperationException(parameters.using());
                    }
                    Node node = (Node) xpath.evaluate(
                            parameters.value().toString(), document, XPathConstants.NODE);
                    if (node == null) {
                        throw new NoSuchElementException(parameters.toString());
                    }
                    return Proxy.newProxyInstance(
                            WebElement.class.getClassLoader(), new Class<?>[]{WebElement.class},
                            (element, elementMethod, elementArgs) -> {
                                if (elementMethod.getName().equals("getText")) {
                                    return node.getTextContent();
                                }
                                throw new UnsupportedOperationException(elementMethod.getName());
                            });
                }));
    }

    private static class TestBrowser extends Browser {
        static void use(WebDriver driver) {
            threadLocalDriver.set(driver);
        }
    }
}
