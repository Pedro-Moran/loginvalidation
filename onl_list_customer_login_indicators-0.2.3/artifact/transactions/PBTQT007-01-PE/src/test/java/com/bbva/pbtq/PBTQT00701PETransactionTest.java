package com.bbva.pbtq;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.AdviceType;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.TransactionParameter;
import com.bbva.elara.domain.transaction.request.TransactionRequest;
import com.bbva.elara.domain.transaction.request.body.CommonRequestBody;
import com.bbva.elara.domain.transaction.request.header.CommonRequestHeader;
import com.bbva.elara.test.osgi.DummyBundleContext;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import com.bbva.pbtq.dto.c034.IndicatorLoginDTO;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.bbva.pbtq.lib.r017.PBTQR017;

/**
 * Test for transaction PBTQT00701PETransaction
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
        "classpath:/META-INF/spring/elara-test.xml",
        "classpath:/META-INF/spring/PBTQT00701PETest.xml"})
public class PBTQT00701PETransactionTest {

    @Autowired
    private PBTQT00701PETransaction transaction;

    @Resource(name = "dummyBundleContext")
    private DummyBundleContext bundleContext;

    @Mock
    private PBTQR017 pbtqr017;

    @Mock
    private CommonRequestHeader header;

    @Mock
    private TransactionRequest transactionRequest;

    @Before
    public void initializeClass() throws Exception {
        // Initializing mocks
        MockitoAnnotations.initMocks(this);
        // Start BundleContext
        this.transaction.start(bundleContext);
        // Setting Context
        this.transaction.setContext(new Context());
        // Set Body
        CommonRequestBody commonRequestBody = new CommonRequestBody();
        commonRequestBody.setTransactionParameters(new ArrayList<>());
        this.transactionRequest.setBody(commonRequestBody);
        // Set Header Mock
        this.transactionRequest.setHeader(header);
        // Set TransactionRequest
        this.transaction.getContext().setTransactionRequest(transactionRequest);

        this.transaction = new PBTQT00701PETransaction() {
            @Override
            protected <T> T getServiceLibrary(Class<T> serviceInterface) {
                if (PBTQR017.class.equals(serviceInterface)) {
                    return (T) pbtqr017;
                }
                return null;
            }
        };
    }


    @Test
    public void testNullAdvice() {
        CustomerIndicatorDTO res = new CustomerIndicatorDTO();
        res.setNumClien("PE01PE00000001");
        IndicatorLoginDTO indicator = new IndicatorLoginDTO();
        indicator.setId("S");
        indicator.setDescription("123456789");
        indicator.setIsActive("FAT");
        List<IndicatorLoginDTO> indicators = new ArrayList<>();
        indicators.add(indicator);
        res.setIndicators(indicators);
        res.setCodeError("200");
        res.setMessageError("Response ok");
        this.addParameter("customerId", "12345678");
        Mockito.when(pbtqr017.executeGetListIndicators(Mockito.anyString())).thenReturn(res);
        Assert.assertNotNull(this.transaction);
        this.transaction.execute();
    }

    @Test
    public void testNotNull() {
        CustomerIndicatorDTO res = new CustomerIndicatorDTO();
        res.setNumClien("000001");
        IndicatorLoginDTO indicator = new IndicatorLoginDTO();
        indicator.setId("S");
        indicator.setDescription("123456789");
        indicator.setIsActive("FAT");
        List<IndicatorLoginDTO> indicators = new ArrayList<>();
        indicators.add(indicator);
        res.setIndicators(indicators);
        res.setCodeError("200");
        res.setMessageError("Response ok");
        this.addParameter("customerId", "345678");
        Mockito.when(pbtqr017.executeGetListIndicators(Mockito.anyString())).thenReturn(res);
        Assert.assertNotNull(this.transaction);
        this.transaction.setNotificationtotal("");
        this.transaction.execute();
    }

    @Test
    public void executeTestTransactionWithAdvice() {
        CustomerIndicatorDTO res = new CustomerIndicatorDTO();
        res.setCodeError("PBTQ10000020");

        Mockito.doAnswer(invocation -> {
            Advice advice = new Advice("PBTQ10000020", null, AdviceType.D, null);
            this.transaction.getAdviceList().add(advice);
            return null;
        }).when(pbtqr017).executeGetListIndicators(Mockito.anyString());
        Assert.assertNotNull(this.transaction);
        Mockito.when(pbtqr017.executeGetListIndicators(Mockito.anyString())).thenReturn(res);
        this.addParameter("customerId", "12345678");
        this.transaction.execute();
        Assert.assertEquals("PBTQ10000020", this.transaction.getAdviceList().get(0).getCode());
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
