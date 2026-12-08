package org.dvsa.testing.framework.stepdefs.permits.internal.ecmtremoval;

import org.dvsa.testing.framework.Injectors.World;
import io.cucumber.java.en.And;
public class ECMTRemovalInternalApplicationSteps{
    private final World world;
    public ECMTRemovalInternalApplicationSteps(World world) {
        this.world = world;
    }
    @And("the case worker apply for an ECMT Removal application")
    public void theCaseWorkerApplyForAnECMT() {
        world.irhpPageJourney.applyForEcmtRemovalApplication();
    }

    @And("I pay fee for the ECMT removal application")
    public void iPayFeeForTheECMT() {
        world.irhpPageJourney.payEcmtRemovalApplicationFee();
    }

    @And("the application goes to valid status")
    public void theApplicationGoesToValid() {
        world.basePermitJourney.waitUntilPermitHasStatus();
    }
}