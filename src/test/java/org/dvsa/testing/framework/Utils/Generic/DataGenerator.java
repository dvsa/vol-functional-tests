package org.dvsa.testing.framework.Utils.Generic;

import org.dvsa.testing.framework.Injectors.World;
import activesupport.faker.FakerUtils;
import activesupport.number.Int;
import apiCalls.enums.TrafficArea;
import com.thedeanda.lorem.Lorem;
import com.thedeanda.lorem.LoremIpsum;
import org.dvsa.testing.framework.pageObjects.BasePage;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class DataGenerator extends BasePage {

    public static String generateSmsNumber() {
        // Ofcom's reserved mobile drama range is accepted by the application's validator.
        return String.format(Locale.ROOT, "07700900%03d", ThreadLocalRandom.current().nextInt(1000));
    }

    private World world;
    private String operatorUser;
    private String operatorUserEmail;
    private String operatorForeName;
    private String operatorFamilyName;
    private String operatorAddressLine1;
    private String operatorAddressLine2;
    private String operatorTown;
    private String operatorPostCode;
    private String randomWord;
    private String consultantUser;
    private String consultantForeName;
    private String consultantFamilyName;
    private String consultantUserEmail;

    public String getRandomWord() {return randomWord;}
    public void setRandomWord(String randomWord) {
        this.randomWord = randomWord;
    }

    public String getOperatorForeName() {
        return operatorForeName;
    }

    public void setOperatorForeName(String operatorForeName) {
        this.operatorForeName = operatorForeName;
    }

    public String getOperatorFamilyName() {
        return operatorFamilyName;
    }

    public void setOperatorFamilyName(String operatorFamilyName) {
        this.operatorFamilyName = operatorFamilyName;
    }

    public String getOperatorUser() {
        return operatorUser;
    }

    public void setOperatorUser(String operatorUser) {
        this.operatorUser = operatorUser;
    }

    public String getOperatorUserEmail() {
        return operatorUserEmail;
    }

    public void setOperatorUserEmail(String operatorUserEmail) {
        this.operatorUserEmail = operatorUserEmail;
    }

    public String getOperatorAddressLine1() {
        return operatorAddressLine1;
    }

    public void setOperatorAddressLine1(String operatorAddressLine1) {
        this.operatorAddressLine1 = operatorAddressLine1;
    }

    public String getOperatorAddressLine2() {
        return operatorAddressLine2;
    }

    public void setOperatorAddressLine2(String operatorAddressLine2) {
        this.operatorAddressLine2 = operatorAddressLine2;
    }

    public String getOperatorTown() {
        return operatorTown;
    }

    public void setOperatorTown(String operatorTown) {
        this.operatorTown = operatorTown;
    }

    public String getOperatorPostCode() {
        return operatorPostCode;
    }

    public void setOperatorPostCode(String operatorPostCode) {
        this.operatorPostCode = operatorPostCode;
    }

    public String getConsultantUser() {
        return consultantUser;
    }

    public void setConsultantUser(String consultantUser) {this.consultantUser = consultantUser;}

    public String getConsultantFamilyName() {return consultantFamilyName;
    }

    public String getConsultantForeName() {return consultantForeName;
    }

    private void setConsultantFamilyName(String consultantFamilyName) {
        this.consultantFamilyName = consultantFamilyName;
    }

    private void setConsultantForename(String consultantForename) {
        this.consultantForeName = consultantForename;
    }

    private void setConsultantUserEmail(String consultantUserEmail) {
        this.consultantUserEmail = consultantUserEmail;
    }

    public String getConsultantUserEmail() {
        return consultantUserEmail;
    }

    public DataGenerator(World world) {
        FakerUtils faker = new FakerUtils();
        Lorem lorem = LoremIpsum.getInstance();
        setOperatorForeName(faker.generateFirstName());
        setOperatorFamilyName(faker.generateLastName());
        setOperatorUser(String.format("%s%s%s",
                getOperatorForeName(),
                getOperatorFamilyName(), Int.random(1000, 9999))
        );
        setOperatorUserEmail(
                getOperatorUser().concat("@dvsaUser.com")
        );
        setOperatorAddressLine1(faker.generateAddress().get("addressLine1"));
        setOperatorAddressLine2(faker.generateAddress().get("addressLine2"));
        setOperatorTown(faker.generateAddress().get("town"));
        setOperatorPostCode(TrafficArea.getPostCode(TrafficArea.MIDLANDS));
        setConsultantForename(faker.generateFirstName());
        setConsultantFamilyName(faker.generateLastName());
        setConsultantUser(String.format("%s%s%s",
                        getConsultantForeName(),
                        getConsultantFamilyName(), Int.random(1000, 9999))
        );
        setConsultantUserEmail(
                getConsultantUser().concat("@consultantUser.com")
        );
        setRandomWord(lorem.getWords(10, 20));
        this.world = world;
    }

    public void generateAndAddOperatorUser() {
        world.selfServeUIJourney.addUser();
    }
}
