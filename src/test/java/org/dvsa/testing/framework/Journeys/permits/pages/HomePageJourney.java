package org.dvsa.testing.framework.Journeys.permits.pages;

import org.dvsa.testing.framework.Injectors.World;
import org.dvsa.testing.framework.Journeys.permits.BasePermitJourney;
import org.dvsa.testing.framework.pageObjects.enums.SelectorType;
import org.dvsa.testing.framework.pageObjects.enums.Tab;
import org.dvsa.testing.framework.pageObjects.external.pages.HomePage;


public class HomePageJourney extends BasePermitJourney {

    public HomePageJourney(World world) {
        super(world);
    }


    public static void selectPermitTab() {
        refreshPage();
        HomePage.selectTab(Tab.PERMITS);
    }

    public static void beginPermitApplication() {
        HomePageJourney.selectPermitTab();
        HomePage.applyForLicenceButton();
    }

    public static void payAllOutstandingFees() {
        var selectAll = findElement("input[type='checkbox'][name='checkall']", SelectorType.CSS);
        if (!selectAll.isSelected()) {
            String selectAllId = selectAll.getAttribute("id");
            waitAndClick(String.format("//label[@for='%s']", selectAllId), SelectorType.XPATH);
        }
        HomePage.FeesTab.pay();
        HomePage.FeesTab.payNowButton();
    }
}
