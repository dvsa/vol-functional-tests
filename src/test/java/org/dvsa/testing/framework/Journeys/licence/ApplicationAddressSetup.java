package org.dvsa.testing.framework.Journeys.licence;

import apiCalls.Utils.generic.Headers;
import apiCalls.Utils.generic.Utils;
import apiCalls.Utils.http.RestUtils;
import apiCalls.Utils.volBuilders.AddressBuilder;
import apiCalls.Utils.volBuilders.ApplicationAddressBuilder;
import apiCalls.Utils.volBuilders.ContactDetailsBuilder;
import apiCalls.Utils.volBuilders.TransportConsultantBuilder;
import apiCalls.actions.CreateApplication;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpStatus;
import org.dvsa.testing.framework.Utils.Generic.DataGenerator;
import org.dvsa.testing.lib.url.api.ApiUrl;
import org.dvsa.testing.lib.url.utils.EnvironmentType;

final class ApplicationAddressSetup {
    private ApplicationAddressSetup() {
    }

    static void save(CreateApplication application, EnvironmentType env) throws HttpException {
        String endpoint = ApiUrl.build(env, "application/%s/addresses/".formatted(application.getApplicationId())).toString();
        Utils.checkHTTPStatusCode(
                RestUtils.put(payload(application), endpoint, new Headers().getApiHeader()), HttpStatus.SC_OK);
    }

    static ApplicationAddressBuilder payload(CreateApplication application) {
        ContactDetailsBuilder contact = new SmsContactDetails(DataGenerator.generateSmsNumber())
                .withPhoneNumber(application.getPhoneNumber())
                .withEmailAddress(application.getOrganisationEmailAddress());
        AddressBuilder correspondence = new AddressBuilder()
                .withAddressLine1(application.getCorrespondenceAddressLine1())
                .withAddressLine2(application.getCorrespondenceAddressLine2())
                .withAddressLine3(application.getCorrespondenceAddressLine3())
                .withAddressLine4(application.getCorrespondenceAddressLine4())
                .withTown(application.getCorrespondenceTown())
                .withPostcode(application.getPostCodeByTrafficArea())
                .withCountryCode(application.getCountryCode());
        AddressBuilder establishment = new AddressBuilder()
                .withAddressLine1(application.getEstablishmentAddressLine1())
                .withAddressLine2(application.getEstablishmentAddressLine2())
                .withAddressLine3(application.getEstablishmentAddressLine3())
                .withAddressLine4(application.getEstablishmentAddressLine4())
                .withTown(application.getEstablishmentTown())
                .withPostcode(application.getPostCodeByTrafficArea())
                .withCountryCode(application.getCountryCode());
        AddressBuilder consultantAddress = new AddressBuilder()
                .withAddressLine1(application.getTransportConsultantAddressLine1())
                .withAddressLine2(application.getTransportConsultantAddressLine2())
                .withAddressLine3(application.getTransportConsultantAddressLine3())
                .withAddressLine4(application.getTransportConsultantAddressLine4())
                .withTown(application.getTransportConsultantTown())
                .withPostcode(application.getTransportConsultantPostCode())
                .withCountryCode(application.getCountryCode());
        ContactDetailsBuilder consultantContact = new ContactDetailsBuilder()
                .withPhoneNumber(application.getTransportConsultantPhone())
                .withEmailAddress(application.getTransportConsultantEmailAddress());
        TransportConsultantBuilder consultant = new TransportConsultantBuilder()
                .withConfirmation("Y")
                .withAddress(consultantAddress)
                .withName(application.getTransportConsultantName())
                .withWrittenPermissionToEngage("Y")
                .withContact(consultantContact);
        return new ApplicationAddressBuilder().withId(application.getApplicationId())
                .withContact(contact)
                .withCorrespondenceAddress(correspondence)
                .withEstablishmentAddress(establishment)
                .withConsultant(consultant);
    }

    private static class SmsContactDetails extends ContactDetailsBuilder {
        private final String smsNumber;

        private SmsContactDetails(String smsNumber) {
            this.smsNumber = smsNumber;
        }

        @JsonProperty("phone_sms")
        public String getSmsNumber() {
            return smsNumber;
        }
    }
}
