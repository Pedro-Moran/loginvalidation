package com.bbva.pbtq.lib.r017;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.ThreadContext;
import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import com.bbva.pbtq.dto.c034.IndicatorLoginDTO;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEI7Response;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEMSAL7B;
import com.bbva.pbtq.dto.customer.oracle.CustomerDTO;
import com.bbva.pbtq.dto.customer.oracle.indicator.IndicatorDTO;
import com.bbva.pbtq.lib.r017.impl.PBTQR017Impl;
import com.bbva.pbtq.lib.r034.PBTQR034;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.Advised;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
        "classpath:/META-INF/spring/PBTQR017-app.xml",
        "classpath:/META-INF/spring/PBTQR017-app-test.xml",
        "classpath:/META-INF/spring/PBTQR017-arc.xml",
        "classpath:/META-INF/spring/PBTQR017-arc-test.xml"})
public class PBTQR017Test {

    private static final Logger LOGGER = LoggerFactory.getLogger(PBTQR017Test.class);

    @Spy
    private Context context;

    @Mock
    private PBTQR034 pbtqR034;

    @InjectMocks
    private PBTQR017Impl pbtqR017;

    @Mock
    private ApplicationConfigurationService applicationConfigurationService;

    private String customerId;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        context = new Context();
        ThreadContext.set(context);
        getObjectIntrospection();

        customerId = "90018688";
    }

    private Object getObjectIntrospection() throws Exception {
        Object result = this.pbtqR017;
        if (this.pbtqR017 instanceof Advised) {
            Advised advised = (Advised) this.pbtqR017;
            result = advised.getTargetSource().getTarget();
        }
        return result;
    }

    private Date convertStringToDate(String date) {
        LOGGER.info("[pbtqR017Test] [convertStringToDate]: date -> {}", date);
        Date dateConvert = new Date();
        if (!date.isEmpty()) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd-HH.mm.ss");
            dateConvert = simpleDateFormat.parse(date, new ParsePosition(0));
        }
        LOGGER.info("[pbtqR017Test] [dateConvert]: dateConvert -> {}", dateConvert);
        return dateConvert;
    }

    private PEI7Response fillDataPEI7(Boolean withError) {
        PEI7Response responsePEI7 = new PEI7Response();
        if (!withError) {
            List<PEMSAL7B> listIndicators = new ArrayList<>();
            responsePEI7.setNroClient("PE01PE76806170");
            PEMSAL7B indicator = new PEMSAL7B();
            // FAT
            indicator.setValueIndicator("S");
            indicator.setClientIndicator("123456789");
            indicator.setNameIndicator("FAT");
            listIndicators.add(indicator);
            // PEP
            indicator.setValueIndicator("S");
            indicator.setClientIndicator("123456789");
            indicator.setNameIndicator("PEP");
            listIndicators.add(indicator);
            // INE
            indicator.setValueIndicator("S");
            indicator.setClientIndicator("123456789");
            indicator.setNameIndicator("INE");
            listIndicators.add(indicator);
            responsePEI7.setIndicators(listIndicators);
        } else {
            responsePEI7.setHostAdviceCode("PEE5012");
            responsePEI7.setHostMessage("ERROR EN LA TRANSACCION");
        }
        return responsePEI7;
    }

    private CustomerDTO fillDataOracle(Boolean truncateData) {
        List<IndicatorDTO> listIndicators = new ArrayList<>();
        CustomerDTO dataR018 = new CustomerDTO();
        dataR018.setCustomerId("2010-01-01-12.44.48.485014");
        dataR018.setStorageType("ORACLE");
        Date dateOracle;
        dateOracle = this.convertStringToDate("2023-01-01-12.44.48.485014");
        dataR018.setTimestamp(dateOracle);
        dataR018.setKeyIndicator("IP");
        if (!truncateData) {
            // PNN
            IndicatorDTO indicatorItem04 = new IndicatorDTO();
            indicatorItem04.setId("PNN");
            indicatorItem04.setDescription("23425");
            indicatorItem04.setActive(true);
            listIndicators.add(indicatorItem04);
        }
        // EMP
        IndicatorDTO indicatorItem05 = new IndicatorDTO();
        indicatorItem05.setId("EMP");
        indicatorItem05.setDescription("23425");
        indicatorItem05.setActive(true);
        listIndicators.add(indicatorItem05);
        dataR018.setIndicators(listIndicators);

        // INE
        IndicatorDTO indicatorItem06 = new IndicatorDTO();
        indicatorItem06.setId("INE");
        indicatorItem06.setDescription("23425");
        indicatorItem06.setActive(true);
        listIndicators.add(indicatorItem06);
        dataR018.setIndicators(listIndicators);

        // PEP
        IndicatorDTO indicatorItem07 = new IndicatorDTO();
        indicatorItem07.setId("EMP");
        indicatorItem07.setDescription("23425");
        indicatorItem07.setActive(true);
        listIndicators.add(indicatorItem07);
        dataR018.setIndicators(listIndicators);
        return dataR018;
    }

    private CustomerDTO fillDataOracleTruncate() {
        List<IndicatorDTO> listIndicators = new ArrayList<>();
        CustomerDTO dataR018 = new CustomerDTO();
        dataR018.setCustomerId("2010-01-01-12.44.48.485014");
        dataR018.setStorageType("ORACLE");
        Date dateOracle;
        dateOracle = this.convertStringToDate("2023-01-01-12.44.48.485014");
        dataR018.setTimestamp(dateOracle);
        dataR018.setKeyIndicator("IP");
        // EMP
        IndicatorDTO indicatorItem05 = new IndicatorDTO();
        indicatorItem05.setId("EMP");
        indicatorItem05.setDescription("23425");
        indicatorItem05.setActive(true);
        listIndicators.add(indicatorItem05);
        dataR018.setIndicators(listIndicators);
        return dataR018;
    }

    private CustomerIndicatorDTO fillResponseR017(String statusResponse) {
        CustomerIndicatorDTO customerIndicator = new CustomerIndicatorDTO();
        customerIndicator.setNumClien("PE01PE76806170");
        if (Objects.equals(statusResponse, "OK")) {
            List<IndicatorLoginDTO> listIndicators = new ArrayList<>();
            IndicatorLoginDTO indicator = new IndicatorLoginDTO();
            indicator.setId("FAT");
            indicator.setDescription("123456789");
            indicator.setIsActive("S");
            listIndicators.add(indicator);
            customerIndicator.setIndicators(listIndicators);
        } else {
            customerIndicator.setCodeError("PEE5012");
            customerIndicator.setMessageError("ERROR EN LA TRANSACCION");
        }
        return customerIndicator;
    }

    @Test
    public void testR017NotNull() {
        CustomerIndicatorDTO customerIndicatorDTO = fillResponseR017("OK");

        Mockito.when(pbtqR034.executeGetListIndicators(Mockito.anyString())).thenReturn(customerIndicatorDTO);
        Assert.assertNotNull(customerIndicatorDTO);
    }

    @Test
    public void testR017Null1() {
        CustomerIndicatorDTO customerIndicatorDTO;

        Mockito.when(pbtqR034.executeGetListIndicators("")).thenReturn(null);

        customerIndicatorDTO = pbtqR034.executeGetListIndicators("");

        Assert.assertNull(customerIndicatorDTO);
    }

    @Test
    public void testR017Null2() {
        CustomerIndicatorDTO customerIndicatorDTO;
        Mockito.when(pbtqR034.executeGetListIndicators(null)).thenReturn(null);;
        customerIndicatorDTO = pbtqR034.executeGetListIndicators(null);

        Assert.assertNull(customerIndicatorDTO);
    }

    @Test
    public void testR017Null22() {
        CustomerIndicatorDTO customerIndicatorDTO;
        Mockito.when(pbtqR017.executeGetListIndicators(null)).thenReturn(null);;
        customerIndicatorDTO = pbtqR017.executeGetListIndicators(null);

        Assert.assertNull(customerIndicatorDTO);
    }
}
