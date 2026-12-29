package org.dvsa.testing.framework.Journeys.licence;

import apiCalls.actions.CreateApplication;
import apiCalls.actions.RegisterUser;
import apiCalls.actions.UserDetails;
import org.dvsa.testing.framework.Injectors.World;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LicenceCreationTest {
    @Test
    public void usesNorthernIrelandPostcodeWhenCreatingNiApplication() throws Exception {
        World world = world();
        RecordingAPIJourney apiJourney = (RecordingAPIJourney) world.APIJourney;

        new LicenceCreation(world).createApplicationsInTrafficAreas(
                "goods", "standard_international", "ni", List.of("northern_ireland"));

        assertEquals("Y", apiJourney.niFlagAtCreation);
        assertEquals("BT1 1DN", apiJourney.postcodeAtCreation);
    }

    @Test
    public void leavesGbPostcodeUnchanged() throws Exception {
        World world = world();
        world.createApplication.setPostCodeByTrafficArea("M11 1DF");
        RecordingAPIJourney apiJourney = (RecordingAPIJourney) world.APIJourney;

        new LicenceCreation(world).createApplicationsInTrafficAreas(
                "goods", "standard_international", "GB", List.of("north_west"));

        assertEquals("N", apiJourney.niFlagAtCreation);
        assertEquals("M11 1DF", apiJourney.postcodeAtCreation);
    }

    private World world() {
        World world = new World();
        world.createApplication = new CreateApplication(new RegisterUser(), new UserDetails());
        world.APIJourney = new RecordingAPIJourney(world);
        return world;
    }

    private static class RecordingAPIJourney extends APIJourney {
        private final World world;
        private String niFlagAtCreation;
        private String postcodeAtCreation;

        RecordingAPIJourney(World world) {
            super(world);
            this.world = world;
        }

        @Override
        public void registerAndGetUserDetails(String userType) {
        }

        @Override
        public void createApplication() {
            niFlagAtCreation = world.createApplication.getNiFlag();
            postcodeAtCreation = world.createApplication.getPostCodeByTrafficArea();
        }

        @Override
        public void completeKnowledgeAndExperience() {
        }
    }
}
