package org.dvsa.testing.framework.stepdefs.permits.shorttermecmt;

import io.cucumber.java.en.And;
import org.dvsa.testing.framework.Injectors.World;


public class CancelApplicationPageSteps {
    private final World world;

    public CancelApplicationPageSteps(World world) {
        this.world = world;
    }

    @And("the cancel application page displays the correct text")
    public void theCancelApplicationPageDisplaysTheCorrectText() {
        world.basePermitJourney.verifyCancellationPageDetails();
    }
}