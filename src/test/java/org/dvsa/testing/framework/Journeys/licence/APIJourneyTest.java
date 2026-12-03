package org.dvsa.testing.framework.Journeys.licence;

import apiCalls.actions.UpdateLicence;
import apiCalls.actions.CreateApplication;
import apiCalls.actions.RegisterUser;
import apiCalls.actions.UserDetails;
import apiCalls.enums.UserRoles;
import apiCalls.enums.UserType;
import org.dvsa.testing.framework.Injectors.World;
import org.junit.Test;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.ValidatableResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class APIJourneyTest {
    @Test
    public void completesKnowledgeAndExperienceUsingTheLatestApplicationVersion() throws Exception {
        RecordingKnowledgeExperienceJourney journey = knowledgeExperienceJourney("17", 200);

        journey.completeKnowledgeAndExperience();

        assertEquals(Map.of("id", "123", "version", 17, "knowledgeExperienceOlat", "Y"), journey.payload);
    }

    @Test
    public void stopsSubmissionWhenKnowledgeAndExperienceUpdateFails() {
        RecordingKnowledgeExperienceJourney journey = knowledgeExperienceJourney("17", 409);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                journey::completeKnowledgeAndExperience);

        assertTrue(failure.getMessage().contains("application 123"));
        assertTrue(failure.getMessage().contains("status 409"));
        assertTrue(failure.getMessage().contains("Version conflict"));
    }

    @Test
    public void doesNotUpdateKnowledgeAndExperienceWithoutAnApplicationVersion() {
        RecordingKnowledgeExperienceJourney journey = knowledgeExperienceJourney(null, 200);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                journey::completeKnowledgeAndExperience);

        assertEquals("No version returned for application 123", failure.getMessage());
        assertTrue("Should not send an update without a version", journey.payload == null);
    }

    private RecordingKnowledgeExperienceJourney knowledgeExperienceJourney(String version, int status) {
        World world = new World();
        world.createApplication = new CreateApplication(new RegisterUser(), new UserDetails()) {
            @Override
            public synchronized String fetchApplicationInformation(String applicationId, String jsonPath,
                                                                   String defaultReturn) {
                assertEquals("123", applicationId);
                assertEquals("version", jsonPath);
                return version;
            }
        };
        world.createApplication.setApplicationId("123");
        return new RecordingKnowledgeExperienceJourney(world, status);
    }

    @Test
    public void createsAdminsWithDistinctLoginsAndMatchingEmails() throws Exception {
        RecordingUpdateLicence updateLicence = new RecordingUpdateLicence();
        updateLicence.setInternalUserLogin("already-used");
        updateLicence.setInternalUserEmailAddress("already-used@example.test");
        World world = new World();
        world.updateLicence = updateLicence;
        APIJourney journey = new APIJourney(world);

        journey.createAdminUser();
        journey.createAdminUser();

        assertEquals(2, updateLicence.logins.size());
        assertNotEquals("already-used", updateLicence.logins.get(0));
        assertNotEquals(updateLicence.logins.get(0), updateLicence.logins.get(1));
        for (int index = 0; index < updateLicence.logins.size(); index++) {
            assertEquals(updateLicence.logins.get(index) + "@example.test", updateLicence.emails.get(index));
        }
        assertEquals(updateLicence.logins.get(1), updateLicence.getInternalUserLogin());
        assertEquals(updateLicence.emails.get(1), updateLicence.getInternalUserEmailAddress());
    }

    private static class RecordingKnowledgeExperienceJourney extends APIJourney {
        private final int status;
        private Map<String, Object> payload;

        private RecordingKnowledgeExperienceJourney(World world, int status) {
            super(world);
            this.status = status;
        }

        @Override
        protected ValidatableResponse updateKnowledgeAndExperience(Map<String, Object> payload) {
            this.payload = payload;
            return new ResponseBuilder().setStatusCode(status).setBody("Version conflict").build().then();
        }
    }

    private static class RecordingUpdateLicence extends UpdateLicence {
        private final List<String> logins = new ArrayList<>();
        private final List<String> emails = new ArrayList<>();

        private RecordingUpdateLicence() {
            super(null);
        }

        @Override
        public synchronized String createInternalUser(String role, String userType) {
            assertEquals(UserRoles.SYSTEM_ADMIN.asString(), role);
            assertEquals(UserType.INTERNAL.asString(), userType);
            logins.add(getInternalUserLogin());
            emails.add(getInternalUserEmailAddress());
            return "created-user";
        }
    }
}
