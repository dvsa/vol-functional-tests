package org.dvsa.testing.framework.Journeys.licence;

import apiCalls.actions.CreateApplication;
import apiCalls.actions.RegisterUser;
import apiCalls.actions.UserDetails;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApplicationAddressSetupTest {
    @Test
    public void includesSmsAlongsideExistingApplicationAddressDetails() {
        CreateApplication application = new CreateApplication(new RegisterUser(), new UserDetails());
        application.setApplicationId("123");
        application.setPostCodeByTrafficArea("BT1 1DN");

        JsonNode payload = new ObjectMapper().valueToTree(ApplicationAddressSetup.payload(application));

        assertEquals("123", payload.path("id").asText());
        assertEquals("07700 900123", payload.path("contact").path("phone_sms").asText());
        assertEquals(application.getPhoneNumber(), payload.path("contact").path("phone_primary").asText());
        assertEquals("BT1 1DN", payload.path("correspondenceAddress").path("postcode").asText());
        assertEquals("BT1 1DN", payload.path("establishmentAddress").path("postcode").asText());
        assertEquals(application.getTransportConsultantName(), payload.path("consultant").path("transportConsultantName").asText());
    }
}
