package com.bbva.kbtq;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.RopInfo;
import com.bbva.elara.domain.transaction.TransactionParameter;
import com.bbva.elara.domain.transaction.request.TransactionRequest;
import com.bbva.elara.domain.transaction.request.body.CommonRequestBody;
import com.bbva.elara.domain.transaction.request.header.CommonRequestHeader;
import com.bbva.elara.test.osgi.DummyBundleContext;
import com.bbva.kbtq.dto.logins.domain.BirthData;
import com.bbva.kbtq.dto.logins.domain.Classification;
import com.bbva.kbtq.dto.logins.domain.Customer;
import com.bbva.kbtq.dto.logins.domain.NaturalPersonType;
import com.bbva.kbtq.dto.logins.domain.PersonType;
import com.bbva.kbtq.dto.logins.domain.Questionnaire;
import com.bbva.kbtq.dto.logins.domain.Segment;
import com.bbva.kbtq.dto.logins.domain.Status;
import com.bbva.kbtq.lib.r272.KBTQR272;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.annotation.Resource;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Test for transaction KBTQT27201ZZTransaction
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
		"classpath:/META-INF/spring/elara-test.xml",
		"classpath:/META-INF/spring/KBTQT27201ZZTest.xml" })
public class KBTQT27201ZZTransactionTest {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(KBTQT27201ZZTransactionTest.class);

	@Autowired
	private KBTQT27201ZZTransaction transaction;

	@Resource(name = "dummyBundleContext")
	private DummyBundleContext bundleContext;

	@Mock
	private CommonRequestHeader header;

	@Mock
	private TransactionRequest transactionRequest;

	@Autowired
    private KBTQR272 kbtqR272;


	
	@Before
	public void initializeClass() throws Exception {
		// Initializing mocks
		MockitoAnnotations.initMocks(this);
		// Start BundleContext
		this.transaction.start(bundleContext);
		// Setting Context
		Context context = new Context();
		RopInfo ropInfo = new RopInfo();
		ropInfo.setAppCode("A1");
		context.setRopInfo(ropInfo);
		this.transaction.setContext(context);
		// Set Body
		CommonRequestBody commonRequestBody = new CommonRequestBody();
		commonRequestBody.setTransactionParameters(new ArrayList<>());
		this.transactionRequest.setBody(commonRequestBody);
		// Set Header Mock
		this.transactionRequest.setHeader(header);
		// Set TransactionRequest
		this.transaction.getContext().setTransactionRequest(transactionRequest);
	}
	
	@Test
	public void i_try_to_get_a_customer_but_the_parameters_are_null_an_the_response_is_null(){
	    // Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		//Mockito.doReturn(Optional.empty()).when(kbtqR272).executeGetPerson(Mockito.any());
		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_get_a_customer_but_the_parameters_are_null_an_the_response_is_empty(){
	    // Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);

		Mockito.doReturn(Optional.empty()).when(kbtqR272).executeGetCustomer(Matchers.any());
		
		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_get_a_customer_but_the_parameters_are_null_an_the_response_is_advice(){
	    // Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();

		transaction.getAdviceList().add(advice);
		Mockito.doReturn(Optional.empty()).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}

	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully(){
	    // Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429036");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.of(new Customer());
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully1(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429105");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.of(new Customer());
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}

	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully2(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429036");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully3(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429105");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully4(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429127");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully5(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429128");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully6(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429140");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void i_try_to_retrieve_a_customer_and_i_get_it_successfully7(){
		// Example to Mock the Header
		// Mockito.doReturn("ES").when(header).getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE);
		Assert.assertNotNull(this.transaction);
		Advice advice = new Advice();
		advice.setCode("KBTQ01429000");
		transaction.getAdviceList().add(advice);
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void test_succeed_timezone_adjust(){
		Customer customer;
		PersonType personType;
		List <Classification> classifications;
		List<Questionnaire> questionnaires;
		NaturalPersonType naturalPersonType;
		Classification classification;
		Questionnaire questionnaire;
		BirthData birthData;
		List<Segment> segments;
		Status status;
		Segment segment;
		
		//test 1
		customer = new Customer();
		personType = new PersonType();
		customer.setPersonType(personType);
		
		questionnaires= new ArrayList<>();
		customer.setQuestionnaires(questionnaires);
		
		classifications = new ArrayList<>();
		customer.setClassifications(classifications);
		
		Mockito.doReturn(Optional.ofNullable(customer)).when(kbtqR272).executeGetCustomer(Matchers.any());
		this.transaction.execute();
		
		
		//test 2
		customer = new Customer();
		personType = new PersonType();
		naturalPersonType = new NaturalPersonType();
		personType.setNaturalPersonType(naturalPersonType);
		customer.setPersonType(personType);
		
		questionnaires= new ArrayList<>();
		questionnaire = new Questionnaire();
		questionnaires.add(questionnaire);
		customer.setQuestionnaires(questionnaires);

		classifications = new ArrayList<>();
		classification = new Classification();
		classifications.add(classification);
		customer.setClassifications(classifications);
		
		Mockito.doReturn(Optional.ofNullable(customer)).when(kbtqR272).executeGetCustomer(Matchers.any());
		this.transaction.execute();
		
		//test 3
		customer = new Customer();
		personType = new PersonType();
		naturalPersonType = new NaturalPersonType();
		personType.setNaturalPersonType(naturalPersonType);
		birthData = new BirthData();
		naturalPersonType.setBirthData(birthData);
		customer.setPersonType(personType);
		
		questionnaires= new ArrayList<>();
		questionnaire = new Questionnaire();
		status = new com.bbva.kbtq.dto.logins.domain.Status();
		questionnaire.setStatus(status);
		questionnaires.add(questionnaire);
		customer.setQuestionnaires(questionnaires);
		
		classifications = new ArrayList<>();
		classification = new Classification();
		segments = new ArrayList<>();
		classification.setSegments(segments);
		classifications.add(classification);
		customer.setClassifications(classifications);
		
		Mockito.doReturn(Optional.ofNullable(customer)).when(kbtqR272).executeGetCustomer(Matchers.any());
		this.transaction.execute();
		
		
		//test 4
		customer = new Customer();
		personType = new PersonType();
		naturalPersonType = new NaturalPersonType();
		personType.setNaturalPersonType(naturalPersonType);
		birthData = new BirthData();
		birthData.setBirthDate(new Date());
		naturalPersonType.setBirthData(birthData);
		customer.setPersonType(personType);
		
		questionnaires= new ArrayList<>();
		questionnaire = new Questionnaire();
		status = new Status();
		status.setCalculationDate(new Date());
		questionnaire.setStatus(status);
		questionnaires.add(questionnaire);
		customer.setQuestionnaires(questionnaires);
		
		classifications = new ArrayList<>();
		classification = new Classification();
		segments = new ArrayList<>();
		segment = new Segment();
		segments.add(segment);
		classification.setSegments(segments);
		classifications.add(classification);
		customer.setClassifications(classifications);
		
		Mockito.doReturn(Optional.ofNullable(customer)).when(kbtqR272).executeGetCustomer(Matchers.any());
		this.transaction.execute();
		
		
		//test 5
		customer = new Customer();
		
		classifications = new ArrayList<>();
		classification = new Classification();
		segments = new ArrayList<>();
		segment = new Segment();
		segment.setCreationDate(new Date());
		segments.add(segment);
		classification.setSegments(segments);
		classifications.add(classification);
		customer.setClassifications(classifications);
		
		Mockito.doReturn(Optional.ofNullable(customer)).when(kbtqR272).executeGetCustomer(Matchers.any());
		this.transaction.execute();
		Assert.assertNotNull(this.transaction);
	}
	
	@Test
	public void rop_return_OK(){

		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void rop_retrieve_empty(){

		this.transaction.setContext(new Context());
		
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	
	@Test
	public void rop_return_advice(){
		Advice advice = new Advice();
		advice.setCode("KBTQ01429160");
		transaction.getAdviceList().add(advice);
		
		Optional<Customer> customerOptional = Optional.empty();
		Mockito.doReturn(customerOptional).when(kbtqR272).executeGetCustomer(Mockito.any());

		this.transaction.execute();
	}
	

	// Add Parameter to Transaction
	private void addParameter(final String parameter, final Object value) {
		final TransactionParameter tParameter = new TransactionParameter(parameter, value);
		transaction.getContext().getParameterList().put(parameter, tParameter);
	}

	// Get Parameter from Transaction
	private Object getParameter(final String parameter) {
		final TransactionParameter param = transaction.getContext().getParameterList().get(parameter);
		return param != null ? param.getValue() : null;
	}
	
}
