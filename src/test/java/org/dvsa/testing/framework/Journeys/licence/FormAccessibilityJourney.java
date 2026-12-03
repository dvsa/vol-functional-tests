package org.dvsa.testing.framework.Journeys.licence;

import apiCalls.Utils.http.RestUtils;
import apiCalls.Utils.volBuilders.PersonBuilder;
import activesupport.driver.Browser;
import com.deque.html.axecore.selenium.AxeBuilder;
import io.qameta.allure.Allure;
import org.apache.hc.core5.http.HttpException;
import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.Utils.Generic.UniversalActions;
import org.dvsa.testing.framework.axe.AXEScanner;
import org.dvsa.testing.framework.enums.SelfServeSection;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.dvsa.testing.lib.url.api.ApiUrl;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class FormAccessibilityJourney extends BasePage {
    private final World world;
    private String savedAnswerName;
    private String savedAnswerValue;
    private String reportedPageFingerprint;

    public FormAccessibilityJourney(World world) {
        this.world = world;
    }

    public void openApplicationSection(String section) {
        UniversalActions.clickHome();
        if ("People".equals(section)) {
            waitAndClickByLinkText(world.createApplication.getApplicationId());
            waitAndClick("main a[href$='/people/']", SelectorType.CSS);
        } else {
            world.selfServeNavigation.navigateToPage("application", Arrays.stream(SelfServeSection.values())
                    .filter(value -> value.toString().equals(section)).findFirst().orElseThrow());
        }
        waitForForm();
    }

    public void openDirectorEntry() {
        openPersonEntry("Directors");
    }

    public void openPersonEntry(String section) {
        openApplicationSection(section);
        waitAndClick("//button[@id='add' or @name='table[action]']", SelectorType.XPATH);
        waitForForm();
        waitForElementToBePresent("//*[@id='dob_day']");
    }

    public void openOwnTransportManagerDetails() {
        world.TMJourney.nominateOperatorUserAsTransportManager(
                world.registerUser.getForeName() + " " + world.registerUser.getFamilyName(), true);
        waitForElementToBePresent("//*[@id='dob_day']");
    }

    public void openOtherConsumerSection(String context, String section) {
        UniversalActions.clickHome();
        if ("variation".equals(context)) {
            world.generalVariationJourney.beginOperatingCentreVariation();
            UniversalActions.clickHome();
        }
        world.selfServeNavigation.navigateToPage(context, Arrays.stream(SelfServeSection.values())
                .filter(value -> value.toString().equals(section)).findFirst().orElseThrow());
        waitForForm();
    }

    public void openRegistrationDetails() {
        for (int question = 0; question < 2; question++) {
            if (!getDriver().findElements(By.id("username")).isEmpty()) {
                break;
            }
            WebElement no = getDriver().findElements(By.cssSelector("main input[type=radio][value=N]"))
                    .stream().filter(input -> (Boolean) js(
                            "return [...arguments[0].labels].some(label => label.getClientRects().length > 0)", input))
                    .findFirst().orElseThrow();
            chooseAnswer(no.getDomAttribute("name"), "N");
            UniversalActions.clickSubmit();
        }
        new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                ExpectedConditions.visibilityOfElementLocated(By.id("username")));
    }

    public void submitVehicleManagementWithoutChoice() {
        world.dvlaJourney.navigateToManageVehiclesPage("licence");
        waitAndClick("next", SelectorType.ID);
        waitForSummary();
    }

    public void openOperatingCentreEntry() {
        openApplicationSection("Operating centres and authorisation");
        waitAndClick("add", SelectorType.ID);
        waitForElementToBePresent("//input[@name='address[searchPostcode][postcode]']");
    }

    public void submitInvalidField(String name, String value, String action) {
        WebElement input = getDriver().findElement(By.name(name));
        input.clear();
        if (!value.isEmpty()) {
            input.sendKeys(value);
        }
        submit(action);
    }

    public void submit(String action) {
        waitAndClick(action, SelectorType.NAME);
        waitForSummary();
    }

    public void changeLanguage(String language) {
        waitAndClick("a.govuk-language-navigation__link[lang='" + language + "']", SelectorType.CSS);
        new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                driver -> language.equals(driver.findElement(By.tagName("html")).getDomAttribute("lang")));
    }

    public void scanCurrentForm() {
        recordPageViolations();
        // The library accumulates the report; a separate result prevents parallel scenarios sharing assertion state.
        var rules = List.of(
                "label", "select-name", "button-name", "input-button-name", "link-name",
                "aria-valid-attr-value", "autocomplete-valid", "heading-order");
        var result = new AxeBuilder().withRules(rules).analyze(getDriver());
        String violations = result.getViolations().stream()
                .filter(rule -> rules.contains(rule.getId()))
                .map(rule -> rule.getId() + ": " + rule.getDescription() + " " + rule.getNodes())
                .collect(Collectors.joining("\n"));
        Allure.addAttachment("VOL-7352 form accessibility violations", "text/plain",
                violations.isEmpty() ? "No violations of the targeted form rules" : violations);
        assertTrue(violations.isEmpty(), "Targeted axe form violations:\n" + violations);
    }

    public void recordPageViolations() {
        if (Browser.isBrowserOpen()) {
            String fingerprint = getDriver().getCurrentUrl() + getDriver().getPageSource().hashCode();
            if (!fingerprint.equals(reportedPageFingerprint)) {
                AXEScanner.scan(getDriver());
                reportedPageFingerprint = fingerprint;
            }
        }
    }

    public void verifyFormSemantics() {
        List<?> problems = (List<?>) js("""
                const problems = [];
                const visible = el => !!(el.getClientRects().length) &&
                    getComputedStyle(el).visibility !== 'hidden';
                const controls = 'input:not([type=hidden]):not([type=submit]), select, textarea';
                const ids = new Map();
                document.querySelectorAll('[id]').forEach(el => {
                    if (!el.id) return;
                    if (ids.has(el.id)) problems.push('Duplicate id: ' + el.id);
                    ids.set(el.id, el);
                });
                const forms = [...document.querySelectorAll(':is(main, [role=main]) form')].filter(visible);
                if (!forms.length) problems.push('No visible form was audited');
                forms.forEach(form => {
                    form.querySelectorAll('[data-group="form-actions"]').forEach(actions => {
                        if (actions.tagName !== 'DIV' || !actions.classList.contains('govuk-button-group'))
                            problems.push('Form actions must be a GOV.UK button group, not a fieldset');
                    });
                    form.querySelectorAll('fieldset [name^="form-actions["]').forEach(button =>
                        problems.push('Form action is inside a fieldset: ' + button.name));
                    form.querySelectorAll('fieldset').forEach(group => {
                        if (!visible(group)) return;
                        if (group.hasAttribute('name')) problems.push('Fieldset has a name attribute');
                        const legend = group.querySelector(':scope > legend');
                        if (!legend || !legend.textContent.trim()) problems.push('Fieldset has no question');
                        const answers = [...group.querySelectorAll(controls)];
                        if (answers.length < 2) problems.push('Fieldset does not group answers: ' + group.outerHTML.slice(0, 180));
                        if (group.querySelector(':scope > legend legend')) problems.push('Nested legend');
                    });
                    form.querySelectorAll('label').forEach(label => {
                        if (visible(label) && !label.control)
                            problems.push('Label is not associated with an input: ' + label.textContent.trim());
                    });
                    form.querySelectorAll('legend[aria-describedby]').forEach(legend =>
                        problems.push('Descriptions belong on the fieldset, not its legend: ' + legend.textContent.trim()));
                    form.querySelectorAll('label, legend, .govuk-hint, .govuk-error-message').forEach(el => {
                        if (visible(el) && /^(application_|lva-|postcode\\.|user-registration\\.|checkbox\\.error\\.)/i.test(el.textContent.trim()))
                            problems.push('Untranslated form wording: ' + el.textContent.trim());
                    });
                    form.querySelectorAll('[aria-describedby]').forEach(el => {
                        el.getAttribute('aria-describedby').split(/\\s+/).filter(Boolean).forEach(id => {
                            if (!document.getElementById(id)) problems.push('Unresolved description: ' + id);
                        });
                    });
                    form.querySelectorAll('.govuk-hint, .hint, .govuk-error-message').forEach(description => {
                        if (!visible(description) || description.classList.contains('govuk-visually-hidden')) return;
                        if (!description.id) {
                            problems.push('Hint or error has no id: ' + description.textContent.trim());
                            return;
                        }
                        const owners = [...form.querySelectorAll('[aria-describedby]')].filter(el =>
                            el.getAttribute('aria-describedby').split(/\\s+/).includes(description.id));
                        if (!owners.some(el => el.matches(controls + ', fieldset, [role=group], [role=radiogroup]')))
                            problems.push('Description not associated with a field: ' + description.id);
                    });
                    const radioGroups = new Map();
                    form.querySelectorAll('input[type=radio]').forEach(input => {
                        if (!visible(input)) return;
                        const group = radioGroups.get(input.name) || [];
                        group.push(input);
                        radioGroups.set(input.name, group);
                    });
                    radioGroups.forEach((inputs, name) => {
                        const group = inputs[0].closest('fieldset');
                        const legend = group && group.querySelector(':scope > legend');
                        if (!legend || !legend.textContent.trim() || !inputs.every(input => group.contains(input)))
                            problems.push('Radio group lacks one shared question: ' + name);
                        const radios = inputs[0].closest('.govuk-radios');
                        if (!radios || !inputs.every(input => radios.contains(input)))
                            problems.push('Radio options do not share one GOV.UK component: ' + name);
                    });
                    form.querySelectorAll('input[type=checkbox]').forEach(input => {
                        if (!visible(input)) return;
                        const labels = [...(input.labels || [])];
                        if (!labels.length || labels.some(label => label.contains(input)))
                            problems.push('Checkbox must precede an associated external label: ' + input.name);
                        if (!labels.some(label => !!(input.compareDocumentPosition(label) & Node.DOCUMENT_POSITION_FOLLOWING)))
                            problems.push('Checkbox label must follow its input: ' + input.name);
                        const rect = input.getBoundingClientRect();
                        if (rect.width < 24 || rect.height < 24)
                            problems.push('Checkbox target smaller than 24px: ' + input.name);
                    });
                });
                const headings = [...document.querySelectorAll(':is(main, [role=main]) :is(h1, h2, h3, h4, h5, h6)')]
                    .filter(el => visible(el) && !el.closest('.govuk-error-summary'));
                if (headings.filter(el => el.tagName === 'H1').length !== 1)
                    problems.push('Main content must have exactly one h1');
                headings.forEach((heading, i) => {
                    if (i && +heading.tagName[1] > +headings[i - 1].tagName[1] + 1)
                        problems.push('Skipped heading level: ' + heading.textContent.trim());
                });
                return problems;
                """);
        assertTrue(problems.isEmpty(), "VOL-7352 form semantics:\n" + problems.stream()
                .map(Object::toString).collect(Collectors.joining("\n")));
        List<WebElement> inputs = getDriver().findElements(By.cssSelector(
                ":is(main, [role=main]) form :is(input:not([type=hidden]):not([type=submit]), select, textarea)"));
        assertFalse(inputs.isEmpty(), "The form must contain answer fields");
        inputs.stream().filter(WebElement::isDisplayed).forEach(input ->
                assertFalse(input.getAccessibleName().isBlank(),
                        "Unlabelled input: " + input.getDomAttribute("name")));
    }

    public void verifyErrorSummary(String prefix, boolean keyboardFocus) {
        WebElement summary = waitForSummary();
        assertTrue(getDriver().getTitle().startsWith(prefix), "The failed form title must start " + prefix);
        assertEquals("govuk-error-summary", summary.getDomAttribute("data-module"));
        assertTrue((Boolean) js("""
                const summary = arguments[0], heading = document.querySelector(':is(main, [role=main]) h1');
                return !!heading && !!(summary.compareDocumentPosition(heading) & Node.DOCUMENT_POSITION_FOLLOWING);
                """, summary), "The error summary must precede the page h1 in DOM order");
        List<WebElement> links = summary.findElements(By.cssSelector(".govuk-error-summary__list li a"));
        assertFalse(links.isEmpty(), "The summary must list the errors");
        assertEquals(links.size(), links.stream().map(link -> link.getDomAttribute("href")).distinct().count(),
                "Each mistaken field must have one specific error, not duplicate messages");
        assertTrue(summary.findElements(By.tagName("ol")).isEmpty(), "The error list must not be numbered");
        for (int i = 0; i < links.size(); i++) {
            WebElement link = waitForSummary().findElements(By.cssSelector(".govuk-error-summary__list li a")).get(i);
            assertFalse(link.getText().isBlank(), "Every error needs a specific message");
            String href = link.getDomAttribute("href");
            assertNotNull(href, "Every summary link needs a target");
            assertTrue(href.startsWith("#") && href.length() > 1, "Error link must reference this page's field");
            List<WebElement> targets = getDriver().findElements(By.id(href.substring(1)));
            assertEquals(1, targets.size(), "Error target must exist exactly once: " + href);
            WebElement target = targets.getFirst();
            if (!List.of("input", "select", "textarea", "button").contains(target.getTagName())) {
                List<WebElement> answers = target.findElements(By.cssSelector(
                        "input:not([type=hidden]), select, textarea, button"));
                assertFalse(answers.isEmpty(), "Error target must identify an answer or answer group: " + href);
                target = answers.getFirst();
            }
            if (keyboardFocus) {
                WebElement focusTarget = target;
                link.click();
                assertDoesNotThrow(() -> new WebDriverWait(getDriver(), Duration.ofSeconds(5)).until(
                        driver -> driver.switchTo().activeElement().equals(focusTarget)),
                        "Error-summary link " + href + " must move focus to its field");
            }
        }
    }

    public void verifyInlineErrorPrefix(String prefix) {
        List<WebElement> errors = getDriver().findElements(By.cssSelector(":is(main, [role=main]) .govuk-error-message"));
        assertFalse(errors.isEmpty(), "The failed submission must show inline errors");
        errors.stream().filter(WebElement::isDisplayed).forEach(error ->
                assertTrue(error.getText().strip().startsWith(prefix),
                        "Inline errors must use the translated prefix: " + error.getText()));
    }

    public void verifyNoAnswersSelected() {
        List<WebElement> answers = getDriver().findElements(By.cssSelector(
                ":is(main, [role=main]) form :is(input[type=radio], input[type=checkbox])"));
        assertFalse(answers.isEmpty(), "This scenario must exercise a choice question");
        answers.forEach(answer -> assertFalse(answer.isSelected(),
                "A fresh question must not preselect " + answer.getDomAttribute("name")));
    }

    public void chooseAnswerAndSubmit(String name, String value, String action) {
        savedAnswerName = name;
        savedAnswerValue = value;
        chooseAnswer(name, value);
        waitAndClick(action, SelectorType.NAME);
    }

    public void verifySavedAnswer() {
        assertNotNull(savedAnswerName, "An answer must first be saved by this scenario");
        assertTrue(answer(savedAnswerName, savedAnswerValue).isSelected(), "The user's own earlier answer must be restored");
    }

    public void verifyCheckboxLabelAndKeyboard(String name) {
        WebElement input = getDriver().findElements(By.name(name)).stream()
                .filter(el -> "checkbox".equals(el.getDomAttribute("type"))).findFirst().orElseThrow();
        boolean original = input.isSelected();
        WebElement label = getDriver().findElement(By.xpath("//label[@for="
                + org.openqa.selenium.support.ui.Quotes.escape(input.getDomAttribute("id")) + "]"));
        label.click();
        assertNotEquals(original, input.isSelected(), "Clicking the spoken label must toggle the checkbox");
        input.sendKeys(Keys.SPACE);
        assertEquals(input, getDriver().switchTo().activeElement(), "Keyboard focus must remain on the input");
        assertEquals(original, input.isSelected(), "Space must toggle the checkbox back");
        Allure.addAttachment("Checkbox keyboard focus", new java.io.ByteArrayInputStream(
                ((org.openqa.selenium.TakesScreenshot) getDriver()).getScreenshotAs(org.openqa.selenium.OutputType.BYTES)));
    }

    public void verifySurrenderCheckboxGroup(String question) {
        List<WebElement> checkboxes = getDriver().findElements(By.cssSelector("main form input[type=checkbox]"))
                .stream().filter(input -> (Boolean) js(
                        "return [...arguments[0].labels].some(label => label.getClientRects().length > 0)", input)).toList();
        assertEquals(3, checkboxes.size(), "The surrender page must offer the three current-disc choices");
        WebElement group = checkboxes.getFirst().findElement(By.xpath("ancestor::fieldset[1]"));
        assertEquals(question, group.findElement(By.xpath("./legend")).getText().trim());
        checkboxes.forEach(input -> assertTrue(group.findElements(By.cssSelector("input[type=checkbox]")).contains(input),
                "The three disc answers must share the same question"));
    }

    public void submitDateOfBirth(String day, String month, String year, String action) {
        if ("tomorrow".equals(year)) {
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            day = String.valueOf(tomorrow.getDayOfMonth());
            month = String.valueOf(tomorrow.getMonthValue());
            year = String.valueOf(tomorrow.getYear());
        }
        setDate("dob", day, month, year);
        waitAndClick(action, SelectorType.NAME);
        waitForSummary();
    }

    public void verifyDateError(String message, String target, String highlighted) {
        WebElement link = getDriver().findElement(By.cssSelector(
                ".govuk-error-summary__list a[href='#" + target + "']"));
        assertEquals(message, link.getText(), "The date mistake must have its specific GOV.UK message");
        List<WebElement> dateErrors = getDriver().findElements(By.cssSelector("#dob-error.govuk-error-message"));
        assertEquals(1, dateErrors.size(), "The date must produce one inline error, not duplicate component errors");
        assertEquals(message, dateErrors.getFirst().getText().replaceFirst("^Error:\\s*", "").trim());
        List<String> invalidParts = getDriver().findElements(By.cssSelector("input[id^='dob_'].govuk-input--error"))
                .stream().map(input -> input.getDomAttribute("id").substring(4)).sorted().toList();
        assertEquals(Arrays.stream(highlighted.split(",")).sorted().toList(), invalidParts,
                "Only incorrect date components should be highlighted");
        verifyErrorSummary("Error:", true);
    }

    public void verifyDateInputNames(List<String> labels) {
        for (int i = 0; i < labels.size(); i++) {
            WebElement input = getDriver().findElement(By.id("dob_" + List.of("day", "month", "year").get(i)));
            assertEquals("text", input.getDomAttribute("type"));
            assertEquals("numeric", input.getDomAttribute("inputmode"));
            assertEquals(labels.get(i), input.getAccessibleName(), "Voice control needs the date-part label");
            assertFalse(input.findElements(By.xpath("ancestor::*[contains(@class,'govuk-date-input__item')]")).isEmpty(),
                    "Date fields must use GOV.UK date-input markup");
        }
    }

    public void verifyAutocomplete(Map<String, String> tokens) {
        tokens.forEach((name, token) -> assertEquals(token,
                getDriver().findElement(By.name(name)).getDomAttribute("autocomplete"),
                "Autocomplete for the user's own " + name));
    }

    public void verifySectionHeadings(List<String> headings) {
        List<String> actual = getDriver().findElements(By.cssSelector("main h1, main h2, main h3"))
                .stream().filter(WebElement::isDisplayed).map(WebElement::getText).map(String::trim).toList();
        headings.forEach(heading -> assertTrue(actual.contains(heading),
                "The section must expose a real heading for: " + heading));
    }

    public void verifyFinancialHistoryQuestions(String introduction) {
        List<WebElement> questions = getDriver().findElements(By.cssSelector("main .govuk-radios"));
        assertFalse(questions.isEmpty(), "Financial history must contain choice questions");
        questions.forEach(question -> assertTrue(
                question.findElement(By.xpath("ancestor::fieldset[1]/legend")).getText().startsWith(introduction),
                "Each financial-history question must include its shared introduction"));
    }

    public void submitAdvertWithoutNewspaperAndDate() {
        chooseAnswer("advertisements[radio]", "adPlaced");
        waitAndClick("[data-group='address[searchPostcode]'] p.hint a", SelectorType.CSS);
        waitAndEnterText("address[addressLine1]", SelectorType.NAME, "1 Test Street");
        waitAndEnterText("address[town]", SelectorType.NAME, "Nottingham");
        waitAndEnterText("address[postcode]", SelectorType.NAME, "NG2 3HX");
        new org.openqa.selenium.support.ui.Select(getDriver().findElement(By.name("address[countryCode]")))
                .selectByValue("GB");
        waitAndEnterText("data[noOfVehiclesRequired]", SelectorType.NAME, "2");
        waitAndEnterText("data[noOfTrailersRequired]", SelectorType.NAME, "0");
        chooseAnswer("data[permission][permission]", "Y");
        submit("form-actions[submit]");
    }

    public void verifyFieldErrors(Map<String, String> expected) {
        expected.forEach((id, message) -> {
            WebElement link = getDriver().findElement(By.xpath(
                    "//*[contains(@class,'govuk-error-summary__list')]//a[@href="
                            + org.openqa.selenium.support.ui.Quotes.escape("#" + id) + "]"));
            assertEquals(message, link.getText(), "Specific validation message for " + id);
        });
    }

    public void verifyMistakenFields(List<String> fields) {
        fields.forEach(id -> {
            List<WebElement> links = getDriver().findElements(By.xpath(
                    "//*[contains(@class,'govuk-error-summary__list')]//a[@href="
                            + org.openqa.selenium.support.ui.Quotes.escape("#" + id) + "]"));
            assertEquals(1, links.size(), "The summary must identify " + id + " exactly once");
            assertFalse(links.getFirst().getText().isBlank(), "The field error must be specific");
        });
    }

    public void verifyIncompleteAdvertDate() {
        String question = getDriver().findElement(By.id("adPlacedDate_month"))
                .findElement(By.xpath("ancestor::fieldset[1]/legend")).getText().trim();
        assertFalse(question.isBlank(), "The advert date must have a question");
        verifyFieldErrors(Map.of("adPlacedDate_month", question + " must include a month"));
    }

    public void submitPartFilledAdvertDate() {
        chooseAnswer("advertisements[radio]", "adPlaced");
        setDate("adPlacedDate", "1", "", "2020");
        submit("form-actions[submit]");
    }

    public void verifyDistinctAddressSearches() {
        for (String part : List.of("input", "button", "a")) {
            WebElement home = addressSearchPart("homeAddress", part);
            WebElement work = addressSearchPart("workAddress", part);
            assertFalse(home.getAccessibleName().isBlank());
            assertFalse(work.getAccessibleName().isBlank());
            assertNotEquals(home.getAccessibleName(), work.getAccessibleName(),
                    "Home and work " + part + " must have distinct accessible names");
        }
        for (String group : List.of("homeAddress", "workAddress")) {
            addressSearchPart(group, "a").click();
            assertTrue(getDriver().findElement(By.name(group + "[addressLine1]")).isDisplayed(),
                    "The correctly named manual-entry link must reveal its own address");
        }
    }

    public void disableJavaScriptAndReload() {
        assertInstanceOf(HasCdp.class, getDriver(), "Run @vol7352-nojs with a Chromium driver supporting CDP");
        ((HasCdp) getDriver()).executeCdpCommand("Emulation.setScriptExecutionDisabled", Map.of("value", true));
        getDriver().navigate().refresh();
        waitForForm();
    }

    public void saveBusinessDetailsWithoutJavaScript(String value) {
        WebElement nature = getDriver().findElement(By.name("data[natureOfBusiness]"));
        nature.clear();
        nature.sendKeys(value);
        waitAndClick("form-actions[save]", SelectorType.NAME);
        openApplicationSection("Business details");
        assertEquals(value, getDriver().findElement(By.name("data[natureOfBusiness]")).getDomProperty("value"),
                "A valid form must persist with JavaScript disabled");
    }

    public void openSurrenderDiscs() throws Exception {
        world.surrenderJourney.navigateToSurrendersStartPage();
        world.surrenderJourney.startSurrender();
        UniversalActions.clickSubmit();
        waitForForm();
    }

    public void openInternalSection(String context, String section) throws HttpException {
        world.internalNavigation.navigateToPage(context, Arrays.stream(SelfServeSection.values())
                .filter(value -> value.toString().equals(section)).findFirst().orElseThrow());
        new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#main .js-body")));
    }

    public void openInternalCompetencePopup() {
        world.internalNavigation.captureFirstTransportManagerIdFromLicence();
        world.internalNavigation.getTmCompetences();
        waitAndClick("add", SelectorType.ID);
        new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                ExpectedConditions.visibilityOfElementLocated(By.name("qualification-details[serialNo]")));
        assertFalse(getDriver().findElements(By.cssSelector(".modal, [role=dialog]")).stream()
                .filter(WebElement::isDisplayed).toList().isEmpty(), "This scenario must exercise a real popup");
    }

    public void submitPopupTwiceAndVerify(String prefix) {
        for (int attempt = 0; attempt < 2; attempt++) {
            WebElement popup = getDriver().findElements(By.cssSelector(".modal, [role=dialog]")).stream()
                    .filter(WebElement::isDisplayed).findFirst().orElseThrow();
            WebElement submit = popup.findElement(By.cssSelector("button[name='form-actions[submit]']"));
            submit.click();
            new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(ExpectedConditions.stalenessOf(submit));
            WebElement summary = new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal .govuk-error-summary, [role=dialog] .govuk-error-summary")));
            assertEquals("govuk-error-summary", summary.getDomAttribute("data-module"));
            assertTrue(getDriver().getTitle().startsWith(prefix), "AJAX errors must update the title");
            List<WebElement> links = summary.findElements(By.cssSelector("li a"));
            assertFalse(links.isEmpty(), "The popup must reject empty qualification details");
            for (WebElement link : links) {
                String id = link.getDomAttribute("href").substring(1);
                WebElement target = getDriver().findElement(By.id(id));
                link.click();
                new WebDriverWait(getDriver(), Duration.ofSeconds(5)).until(
                        driver -> driver.switchTo().activeElement().equals(target));
            }
        }
    }

    public void verifyFutureDateRejectedByApi() {
        String endpoint = ApiUrl.build(world.configuration.env,
                "application/" + world.createApplication.getApplicationId() + "/people/").toString();
        var valid = new PersonBuilder().withId(world.createApplication.getApplicationId())
                .withTitle("title_mr").withForename("Accessibility")
                .withFamilyName("Date control").withBirthDate("1980-01-01");
        assertEquals(201, RestUtils.post(valid, endpoint, world.createApplication.apiHeaders.getApiHeader())
                .extract().statusCode(), "A valid control request must succeed before testing API date rejection");
        var future = new PersonBuilder().withId(world.createApplication.getApplicationId())
                .withTitle("title_mr").withForename("Accessibility")
                .withFamilyName("Future date").withBirthDate(LocalDate.now().plusDays(1).toString());
        var response = RestUtils.post(future, endpoint, world.createApplication.apiHeaders.getApiHeader()).extract();
        assertTrue(List.of(400, 422).contains(response.statusCode()),
                "The API must reject a future date of birth with a validation error, but returned " + response.statusCode());
        assertTrue(response.body().asString().contains("birthDate"),
                "The API rejection must identify birthDate, not an unrelated validation failure");
    }

    private void chooseAnswer(String name, String value) {
        WebElement input = answer(name, value);
        if (!input.isSelected()) {
            getDriver().findElement(By.xpath("//label[@for="
                    + org.openqa.selenium.support.ui.Quotes.escape(input.getDomAttribute("id")) + "]")).click();
        }
        new WebDriverWait(getDriver(), Duration.ofSeconds(5)).until(driver -> answer(name, value).isSelected());
    }

    private WebElement answer(String name, String value) {
        return getDriver().findElements(By.name(name)).stream()
                .filter(el -> List.of("radio", "checkbox").contains(el.getDomAttribute("type")))
                .filter(el -> value.equals(el.getDomAttribute("value"))).findFirst().orElseThrow();
    }

    private WebElement addressSearchPart(String group, String part) {
        return getDriver().findElement(By.cssSelector("[data-group='" + group + "[searchPostcode]'] " + part));
    }

    private void setDate(String id, String day, String month, String year) {
        List<String> values = List.of(day, month, year);
        for (int i = 0; i < values.size(); i++) {
            WebElement input = getDriver().findElement(By.id(id + "_" + List.of("day", "month", "year").get(i)));
            input.clear();
            input.sendKeys(values.get(i));
        }
    }

    private void waitForForm() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                ExpectedConditions.refreshed(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(":is(main, [role=main]) form"))));
    }

    private WebElement waitForSummary() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(15)).until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(":is(main, [role=main]) .govuk-error-summary")));
    }

    private Object js(String script, Object... args) {
        return ((JavascriptExecutor) getDriver()).executeScript(script, args);
    }
}
