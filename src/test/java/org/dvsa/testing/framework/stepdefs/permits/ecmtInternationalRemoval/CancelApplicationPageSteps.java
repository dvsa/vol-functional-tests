package org.dvsa.testing.framework.stepdefs.permits.ecmtInternationalRemoval;

import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.pageObjects.BasePage;
import org.dvsa.testing.framework.pageObjects.external.pages.CancellationPage;

public class CancelApplicationPageSteps extends BasePage {
    private final World world;

    public CancelApplicationPageSteps(World world) {
        this.world = world;
    }

    @And("the correct text is displayed next to the checkbox in ECMT Removal cancellation page")
    public void theCorrectTextIsDisplayedNextToTheCheckbox() {
        world.basePermitJourney.verifyCancellationCheckboxText();
    }

    @When("the ECMT International Removal cancel application button is selected without checkbox ticked")
    public void theECMTInternationalRemovalCancel() {
        CancellationPage.clickCancelButton();
    }
}