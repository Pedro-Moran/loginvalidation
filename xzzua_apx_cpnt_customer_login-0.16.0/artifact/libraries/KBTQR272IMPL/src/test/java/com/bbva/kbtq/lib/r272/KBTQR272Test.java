package com.bbva.kbtq.lib.r272;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.ThreadContext;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.annotation.Resource;

import com.bbva.kbtq.dto.c400.KbtqAdvices;
import com.bbva.kbtq.dto.c400.coexistence.CoexistenceInformation;
import com.bbva.kbtq.dto.logins.domain.Bank;
import com.bbva.kbtq.dto.logins.domain.Branch;
import com.bbva.kbtq.dto.logins.domain.Customer;
import com.bbva.kbtq.dto.logins.domain.PersonType;
import com.bbva.kbtq.dto.logins.infraestructure.entities.CustomerEntity;
import com.bbva.kbtq.dto.segmentations.entities.CustomerSegmentationsEntity;
import com.bbva.kbtq.lib.r152.KBTQR152;
import com.bbva.kbtq.lib.r176.KBTQR176;
import com.bbva.kbtq.lib.r274.KBTQR274;
import com.bbva.kbtq.lib.r278.KBTQR278;
import com.bbva.kbtq.lib.r407.KBTQR407;
import com.bbva.kbtq.lib.r704.KBTQR704;

import com.bbva.kbtq.lib.r743.KBTQR743;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.aop.framework.Advised;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
        "classpath:/META-INF/spring/KBTQR272-app.xml",
        "classpath:/META-INF/spring/KBTQR272-app-test.xml",
        "classpath:/META-INF/spring/KBTQR272-arc.xml",
        "classpath:/META-INF/spring/KBTQR272-arc-test.xml"})
public class KBTQR272Test {

    @Spy
    private Context context;

    @Resource(name = "kbtqR272")
    private KBTQR272 kbtqR272;

    @Resource(name = "kbtqR152")
    private KBTQR152 kbtqR152;

    @Resource(name = "kbtqR407")
    private KBTQR407 kbtqR407;

    @Resource(name = "kbtqR704")
    private KBTQR704 kbtqR704;

    @Resource(name = "kbtqR274")
    private KBTQR274 kbtqR274;

    @Resource(name = "kbtqR278")
    private KBTQR278 kbtqR278;

    @Resource(name = "kbtqR176")
    private KBTQR176 kbtqR176;
    @Resource(name = "kbtqR743")
    private KBTQR743 kbtqR743;

    @Resource(name = "applicationConfigurationService")
    private ApplicationConfigurationService applicationConfigurationService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        context = new Context();
        ThreadContext.set(context);
        getObjectIntrospection();
    }

    private Object getObjectIntrospection() throws Exception {
        Object result = this.kbtqR272;
        if (this.kbtqR272 instanceof Advised) {
            Advised advised = (Advised) this.kbtqR272;
            result = advised.getTargetSource().getTarget();
        }
        return result;
    }

    @Test
    public void i_try_to_get_a_customer_with_null_parameters() {

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer(null);

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429000.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertFalse(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_empty_parameters() {

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429000.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertFalse(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_not_exist_the_customer() {

        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        coexistenceInformation.setCutOffDate(null);
        CustomerEntity customer = new CustomerEntity();

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(false).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetCustomer(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR152).executeReadCustomer(Mockito.any());
        Mockito.when(kbtqR176.executeQueryCustomerSegmentations(Mockito.any())).thenReturn(generateCustomerSegmentationsEntitiesWithEmpty());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429036.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertFalse(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_with_correct_parameters_with_distributed_system_and_the_customer_exist() {
        CustomerEntity customerEntity = new CustomerEntity();
        customerEntity.setCustomerType("y");
        Mockito.doReturn(Optional.of(customerEntity)).when(kbtqR152).executeReadCustomer(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn("legal").when(applicationConfigurationService).getProperty(Mockito.any());


        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_with_correct_parameters_with_distributed_system_and_the_customer_exist_and_its_complete() {

        Mockito.doReturn(Optional.of(generateCustomerEntity())).when(kbtqR152).executeReadCustomer(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn("natural").when(applicationConfigurationService).getProperty(Mockito.any());


        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_there_not_validation_date() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        Customer customer = new Customer();
        coexistenceInformation.setMasterIndType(false);
        coexistenceInformation.setCutOffDate(null);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(false).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test1 with Fatca All Data Natural Person
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_Natural_Person() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();
        PersonType personType = new PersonType();
        personType.setId("NATURAL");
        customer.setPersonType(personType);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        //mocking return of Questionnaires (FATCA)
        Mockito.doReturn(getQuestionnaireListAllNatural()).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test2 with Fatca All Data Legal Person
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_Legal_Person() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();
        PersonType personType = new PersonType();
        personType.setId("LEGAL");
        customer.setPersonType(personType);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        //mocking return of Questionnaires (FATCA)

        Mockito.doAnswer(
                new Answer() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        context.getAdviceList().add(new Advice("KGPE0000","KGPE0000", null,null));
                        return getQuestionnaireListAllLegal();
                    }
                }
        ).when(kbtqR278).executeListBusinessQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }
    //Test2 with Fatca All Data Legal Person
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_Legal_Person_withEmptyAdvice() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();
        PersonType personType = new PersonType();
        personType.setId("LEGAL");
        customer.setPersonType(personType);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        //mocking return of Questionnaires (FATCA)
        Mockito.doAnswer(
                new Answer() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        context.getAdviceList().add(new Advice("KGPE0000","KGPE0000", null,null));
                        return getQuestionnaireListAllLegal();
                    }
                }
                ).when(kbtqR278).executeListBusinessQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test3 with Fatca All Data Wrong PersonType
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_Wrong_PersonType() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();
        PersonType personType = new PersonType();
        personType.setId("WRONG");
        customer.setPersonType(personType);

        Bank bank = new Bank();
        Branch branch = new Branch();
        branch.setId("GL1235");
        bank.setBranch(branch);
        customer.setBank(bank);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test4 with Fatca All Data No PersonType
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_No_PersonType() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();

        Bank bank = new Bank();
        Branch branch = new Branch();
        branch.setId("");
        bank.setBranch(branch);
        customer.setBank(bank);


        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test5 with Fatca All Data No personType id
    @Test
    public void get_fatca_when_i_try_to_get_a_customer_and_the_date_host_is_more_current_with_Fatca_No_PersonType_id() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();
        PersonType personType = new PersonType();
        customer.setPersonType(personType);

        Bank bank = new Bank();
        bank.setBranch(new Branch());
        customer.setBank(bank);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test6 with Fatca Incomplete Data
    @Test
    public void get_fatca_incomplete_when_i_try_to_get_a_customer_and_the_date_host_is_more_current() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customers = new Customer();
        customers.setBank(new Bank());
        PersonType personType = new PersonType();
        personType.setId("NATURAL");
        customers.setPersonType(personType);
        Optional<Customer> customerOptional;
        List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires;
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire1;

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customers)).when(kbtqR704).executeGetCustomer(Mockito.any());


        //mocking return of Questionnaires (FATCA)

        questionnaires = new ArrayList<>();

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaire1 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        questionnaire1.setQuestionnaireType("a");
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        questionnaire1.setCustomerId("a");
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.BasicData indicatorType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        indicatorType.setId("a");
        questionnaire1.setIndicatorType(indicatorType);
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.BasicData residenceCountry = new com.bbva.kbtq.dto.c109.publ.BasicData();
        residenceCountry.setId("a");
        questionnaire1.setResidenceCountry(residenceCountry);
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.BasicData country = new com.bbva.kbtq.dto.c109.publ.BasicData();
        country.setId("a");
        questionnaire1.setCountry(country);
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");


        questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.BasicData bank = new com.bbva.kbtq.dto.c109.publ.BasicData();
        bank.setId("a");
        questionnaire1.setBank(bank);
        questionnaires.add(questionnaire1);

        Mockito.doReturn(questionnaires).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());
        customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    //Test7 with Fatca Only Mandatory Data
    @Test
    public void get_fatca_mandatory_data_when_i_try_to_get_a_customer_and_the_date_host_is_more_current() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customers = new Customer();
        PersonType personType = new PersonType();
        personType.setId("NATURAL");
        customers.setPersonType(personType);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customers)).when(kbtqR704).executeGetCustomer(Mockito.any());

        //mocking return of Questionnaires (FATCA)
        Mockito.doReturn(getQuestionnaireListMandatory()).when(kbtqR274).executeListCustomerQuestionnaires(Mockito.any(), Mockito.any(), Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_host_not_return_date_and_not_return_distribuited() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        coexistenceInformation.setCutOffDate(fecha);

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetCustomer(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR152).executeReadCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429036.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertFalse(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_there_are_errors_in_the_timestamp() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        coexistenceInformation.setCutOffDate(null);
        CustomerEntity customer = new CustomerEntity();

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetCustomer(Mockito.any());
        Mockito.doReturn(Optional.of(customer)).when(kbtqR152).executeReadCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429036.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertFalse(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_distribuited_not_return_date() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customer = new Customer();

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(Optional.of(customer)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_but_host_not_return_date() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        coexistenceInformation.setCutOffDate(fecha);

        Mockito.doReturn("legal").when(applicationConfigurationService).getProperty(Mockito.any());
        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetCustomer(Mockito.any());

        CustomerEntity customer = generateCustomerEntity();
        customer.setPersonMainBranchId("");
        customer.setCustomerstatusType("E");

        Mockito.doReturn(Optional.of(customer)).when(kbtqR152).executeReadCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429105.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_and_the_date_distribuited_is_more_current() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);

        Mockito.doReturn("legal").when(applicationConfigurationService).getProperty(Mockito.any());
        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(false).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);

        CustomerEntity customer = generateCustomerEntity();
        customer.setPersonMainBranchId("XXXX");

        Mockito.doReturn(Optional.of(customer)).when(kbtqR152).executeReadCustomer(Mockito.any());
        Mockito.when(kbtqR176.executeQueryCustomerSegmentations(Mockito.any())).thenReturn(generateCustomerSegmentationsEntities());
        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_and_the_date_host_is_more_current() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customers = new Customer();

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.of(customers)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_and_the_host_not_return_the_datas() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);


        Mockito.doReturn("legal").when(applicationConfigurationService).getProperty(Mockito.any());
        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.empty()).when(kbtqR704).executeGetCustomer(Mockito.any());
        Mockito.doReturn(Optional.of(generateCustomerEntity())).when(kbtqR152).executeReadCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertEquals(1, context.getAdviceList().size());
        Assert.assertEquals(KbtqAdvices.KBTQ01429105.getId(), context.getAdviceList().get(0).getCode());
        Assert.assertTrue(customerOptional.isPresent());
    }

    @Test
    public void i_try_to_get_a_customer_and_distribuited_not_return_the_datas() {
        String functionalName = "XXXXX";
        CoexistenceInformation coexistenceInformation = new CoexistenceInformation();
        coexistenceInformation.setMasterIndType(false);
        Date fecha = new Date();
        Date timeStampFromCoexistence = new Date();
        Date timeStampFromDist = new Date();
        Date timeStampFromCoexistenceOptional = new Date();
        coexistenceInformation.setCutOffDate(fecha);
        Customer customers = new Customer();

        Mockito.doReturn(Optional.of(functionalName)).when(kbtqR407).executeGetProperty(Mockito.any());
        Mockito.doReturn(Optional.of(coexistenceInformation)).when(kbtqR407).executeGetFunctionalObject(Mockito.any());
        Mockito.doReturn(true).when(kbtqR407).executeCheckPropertyIsActive(Mockito.any());
        Mockito.doReturn(Optional.of(timeStampFromCoexistenceOptional)).when(kbtqR704).executeGetLastUpdateDate(Mockito.any());
        Mockito.doReturn(false).when(kbtqR407).executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist);
        Mockito.doReturn(Optional.empty()).when(kbtqR152).executeReadCustomer(Mockito.any());
        Mockito.doReturn(Optional.of(customers)).when(kbtqR704).executeGetCustomer(Mockito.any());

        Optional<Customer> customerOptional = kbtqR272.executeGetCustomer("xxxx");

        Assert.assertTrue(customerOptional.isPresent());
    }


    private CustomerEntity generateCustomerEntity() {
        CustomerEntity customerEntity = new CustomerEntity();
        customerEntity.setId("XXXX");
        customerEntity.setEntityId("XXXX");
        customerEntity.setCustomerType("XXXX");
        customerEntity.setPersonalType("XXXX");
        customerEntity.setPersonalId("XXXX");


        customerEntity.setFirstName("XXXX");

        customerEntity.setMiddleName("XXXX");
        customerEntity.setLastName("XXXX");
        customerEntity.setSecondLastName("XXXX");

        customerEntity.setGenderType("XXXX");
        customerEntity.setBirthDate(new Date());
        customerEntity.setAccountingSectorId("XXXX");
        customerEntity.setAccountingSubSectorId("XXXX");


        customerEntity.setSegmentId("XXXX");


        customerEntity.setAccountRegisterBranchId("XXXX");
        customerEntity.setTaxpayerId("XXXX");

        customerEntity.setPersonMainBranchId("GL1234");


        return customerEntity;
    }

    private List<com.bbva.kbtq.dto.c109.publ.Questionnaire> getQuestionnaireListAllNatural() {
        List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire1 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire2 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();

        questionnaire1.setQuestionnaireType("a");
        questionnaire2.setQuestionnaireType("a");

        questionnaire1.setCustomerId("a");
        questionnaire2.setCustomerId("a");

        com.bbva.kbtq.dto.c109.publ.BasicData indicatorType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        indicatorType.setId("a");
        questionnaire1.setIndicatorType(indicatorType);
        questionnaire2.setIndicatorType(indicatorType);

        com.bbva.kbtq.dto.c109.publ.BasicData residenceCountry = new com.bbva.kbtq.dto.c109.publ.BasicData();
        residenceCountry.setId("a");
        questionnaire1.setResidenceCountry(residenceCountry);
        questionnaire2.setResidenceCountry(residenceCountry);

        com.bbva.kbtq.dto.c109.publ.BasicData country = new com.bbva.kbtq.dto.c109.publ.BasicData();
        country.setId("a");
        questionnaire1.setCountry(country);
        questionnaire2.setCountry(country);

        com.bbva.kbtq.dto.c109.publ.BasicData bank = new com.bbva.kbtq.dto.c109.publ.BasicData();
        bank.setId("a");
        questionnaire1.setBank(bank);
        questionnaire2.setBank(bank);

        //optional data
        com.bbva.kbtq.dto.c109.publ.Status status = new com.bbva.kbtq.dto.c109.publ.Status();
        status.setId("a");
        status.setCalculationDate(new Date());
        questionnaire1.setStatus(status);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData classificationType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        classificationType.setId("a");
        questionnaire1.setClassificationType(classificationType);

        questionnaires.add(questionnaire1);
        questionnaires.add(questionnaire2);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData disclaimerType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        disclaimerType.setId("a");
        questionnaire1.setDisclaimerType(disclaimerType);

        questionnaires.add(questionnaire1);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData evidenceType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        evidenceType.setId("a");
        questionnaire1.setEvidenceType(evidenceType);

        questionnaires.add(questionnaire1);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData disclaimerType2 = new com.bbva.kbtq.dto.c109.publ.BasicData();
        //missing id
        questionnaire2.setDisclaimerType(disclaimerType2);

        questionnaires.add(questionnaire2);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData evidenceType2 = new com.bbva.kbtq.dto.c109.publ.BasicData();
        //missing id
        questionnaire2.setEvidenceType(evidenceType2);

        questionnaires.add(questionnaire2);

        return questionnaires;
    }

    private List<com.bbva.kbtq.dto.c109.publ.Questionnaire> getQuestionnaireListAllLegal() {
        List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire1 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire2 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();

        questionnaire1.setQuestionnaireType("a");
        questionnaire2.setQuestionnaireType("a");

        questionnaire1.setBusinessId("a");
        questionnaire2.setBusinessId("a");

        com.bbva.kbtq.dto.c109.publ.BasicData indicatorType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        indicatorType.setId("a");
        questionnaire1.setIndicatorType(indicatorType);
        questionnaire2.setIndicatorType(indicatorType);

        com.bbva.kbtq.dto.c109.publ.BasicData residenceCountry = new com.bbva.kbtq.dto.c109.publ.BasicData();
        residenceCountry.setId("a");
        questionnaire1.setResidenceCountry(residenceCountry);
        questionnaire2.setResidenceCountry(residenceCountry);

        com.bbva.kbtq.dto.c109.publ.BasicData country = new com.bbva.kbtq.dto.c109.publ.BasicData();
        country.setId("a");
        questionnaire1.setCountry(country);
        questionnaire2.setCountry(country);

        com.bbva.kbtq.dto.c109.publ.BasicData bank = new com.bbva.kbtq.dto.c109.publ.BasicData();
        bank.setId("a");
        questionnaire1.setBank(bank);
        questionnaire2.setBank(bank);

        //optional data
        com.bbva.kbtq.dto.c109.publ.Status status = new com.bbva.kbtq.dto.c109.publ.Status();
        status.setId("a");
        status.setCalculationDate(new Date());
        questionnaire1.setStatus(status);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData classificationType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        classificationType.setId("a");
        questionnaire1.setClassificationType(classificationType);

        questionnaires.add(questionnaire1);
        questionnaires.add(questionnaire2);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData disclaimerType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        disclaimerType.setId("a");
        questionnaire1.setDisclaimerType(disclaimerType);

        questionnaires.add(questionnaire1);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData evidenceType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        evidenceType.setId("a");
        questionnaire1.setEvidenceType(evidenceType);

        questionnaires.add(questionnaire1);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData disclaimerType2 = new com.bbva.kbtq.dto.c109.publ.BasicData();
        //missing id
        questionnaire2.setDisclaimerType(disclaimerType2);

        questionnaires.add(questionnaire2);

        //optional data
        com.bbva.kbtq.dto.c109.publ.BasicData evidenceType2 = new com.bbva.kbtq.dto.c109.publ.BasicData();
        //missing id
        questionnaire2.setEvidenceType(evidenceType2);

        questionnaires.add(questionnaire2);

        return questionnaires;
    }

    private List<com.bbva.kbtq.dto.c109.publ.Questionnaire> getQuestionnaireListMandatory() {
        List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires = new ArrayList<>();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire1 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();
        com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire2 = new com.bbva.kbtq.dto.c109.publ.Questionnaire();

        questionnaire1.setQuestionnaireType("a");
        questionnaire2.setQuestionnaireType("a");

        questionnaire1.setCustomerId("a");
        questionnaire2.setCustomerId("a");

        com.bbva.kbtq.dto.c109.publ.BasicData indicatorType = new com.bbva.kbtq.dto.c109.publ.BasicData();
        indicatorType.setId("a");
        questionnaire1.setIndicatorType(indicatorType);
        questionnaire2.setIndicatorType(indicatorType);

        com.bbva.kbtq.dto.c109.publ.BasicData residenceCountry = new com.bbva.kbtq.dto.c109.publ.BasicData();
        residenceCountry.setId("a");
        questionnaire1.setResidenceCountry(residenceCountry);
        questionnaire2.setResidenceCountry(residenceCountry);

        com.bbva.kbtq.dto.c109.publ.BasicData country = new com.bbva.kbtq.dto.c109.publ.BasicData();
        country.setId("a");
        questionnaire1.setCountry(country);
        questionnaire2.setCountry(country);

        com.bbva.kbtq.dto.c109.publ.BasicData bank = new com.bbva.kbtq.dto.c109.publ.BasicData();
        bank.setId("a");
        questionnaire1.setBank(bank);
        questionnaire2.setBank(bank);

        return questionnaires;
    }

    private List<CustomerSegmentationsEntity> generateCustomerSegmentationsEntities() {
        List<CustomerSegmentationsEntity> customerSegmentationsEntities = new ArrayList<>();
        CustomerSegmentationsEntity customerSegmentationsEntity = new CustomerSegmentationsEntity();
        customerSegmentationsEntity.setCustomerId("XXX");
        customerSegmentationsEntity.setSegmentId("XXX");
        customerSegmentationsEntity.setSegmentCritierionId("XXX");
        customerSegmentationsEntities.add(customerSegmentationsEntity);
        return customerSegmentationsEntities;
    }


    private List<CustomerSegmentationsEntity> generateCustomerSegmentationsEntitiesWithEmpty() {
        List<CustomerSegmentationsEntity> customerSegmentationsEntities = new ArrayList<>();
        CustomerSegmentationsEntity customerSegmentationsEntity = new CustomerSegmentationsEntity();
        customerSegmentationsEntity.setCustomerId("XXX");
        customerSegmentationsEntity.setSegmentId("");
        customerSegmentationsEntity.setSegmentCritierionId("");
        customerSegmentationsEntities.add(customerSegmentationsEntity);
        return customerSegmentationsEntities;
    }
}
