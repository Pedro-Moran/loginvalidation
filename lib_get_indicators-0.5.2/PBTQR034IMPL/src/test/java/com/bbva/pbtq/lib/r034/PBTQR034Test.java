package com.bbva.pbtq.lib.r034;

import com.bbva.apx.exception.business.BusinessException;
import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.AdviceType;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.ThreadContext;
import com.bbva.klne.dto.c003.publ.CustCeaseRelation;
import com.bbva.klne.lib.r204.KLNER204;
import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import com.bbva.pbtq.dto.c034.IndicatorLoginDTO;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEI7Response;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEMSAL7B;
import com.bbva.pbtq.dto.customer.oracle.CustomerDTO;
import com.bbva.pbtq.dto.customer.oracle.indicator.IndicatorDTO;
import com.bbva.pbtq.lib.r018.PBTQR018;
import com.bbva.pbtq.lib.r019.PBTQR019;
import com.bbva.pbtq.lib.r034.impl.PBTQR034Impl;
import com.bbva.pbtq.lib.r034.impl.utils.Constants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        "classpath:/META-INF/spring/PBTQR034-app.xml",
        "classpath:/META-INF/spring/PBTQR034-app-test.xml",
        "classpath:/META-INF/spring/PBTQR034-arc.xml",
        "classpath:/META-INF/spring/PBTQR034-arc-test.xml"})
public class PBTQR034Test {

    private static final Logger LOGGER = LoggerFactory.getLogger(PBTQR034Test.class);

    @Spy
    private Context context;

    @Mock
    private PBTQR034 pbtqR034;

    @InjectMocks
    private PBTQR034Impl pbtqR034Impl;

    @Mock
    private PBTQR019 pbtqR019;

    @Mock
    private PBTQR018 pbtqR018;

    @Mock
    private KLNER204 klneR204;

    @Mock
    private ApplicationConfigurationService applicationConfigurationService;

    private String customerId;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        context = new Context();
        ThreadContext.set(context);

        customerId = "90018688";
    }

    @Test
    public void executeTestByAllMapperDataPEI7() {
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracle(true));
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));
        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7() {
        // Cease Relation
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");
        // Mocks
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleTruncate());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));
        Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenReturn(fillResultKLNER204(custCeaseRelation.getCustomerId()));
        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7Empty() {
        // Cease Relation
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");
        // Mocks
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));
        Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenReturn(fillResultKLNER204(custCeaseRelation.getCustomerId()));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7NoIbf() {
        // Cease Relation
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");
        // Mocks
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithOutIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));
        Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenReturn(fillResultKLNER204(custCeaseRelation.getCustomerId()));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_WARNING_KLNE00000011() {
        try {
            CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
            custCeaseRelation.setCustomerId("PE0011076806170");

            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
            Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
            Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
            Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

            Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenAnswer(invocation -> {
                context.getAdviceList().add(new Advice(Constants.WARNING_KLNE00000011, "DESCRIPTION ".concat(Constants.WARNING_KLNE00000011), AdviceType.E, new Object[]{}));
                return new ArrayList<>();
            });

            CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
            Assert.assertNotNull(response);
        } catch (BusinessException e) {
            Assert.assertEquals("KLNE00000011", e.getAdviceCode());
        }
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_WARNING_KLNE00000012() {
        try {
            CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
            custCeaseRelation.setCustomerId("PE0011076806170");

            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
            Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
            Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
            Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

            Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenAnswer(invocation -> {
                context.getAdviceList().add(new Advice(Constants.WARNING_KLNE00000012, "DESCRIPTION ".concat(Constants.WARNING_KLNE00000012), AdviceType.E, new Object[]{}));
                List<CustCeaseRelation> data = new ArrayList<>();
                data.add(new CustCeaseRelation());
                return data;
            });

            CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
            Assert.assertNotNull(response);
        } catch (BusinessException e) {
            Assert.assertEquals("KLNE00000011", e.getAdviceCode());
        }
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_WARNING_KLNE00000010() {
        try {
            CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
            custCeaseRelation.setCustomerId("PE0011076806170");

            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
            Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");
            Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
            Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
            Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

            Mockito.when(klneR204.executeListCustCeaseRelation(custCeaseRelation)).thenAnswer(invocation -> {
                context.getAdviceList().add(new Advice(Constants.ERROR_KLNE00000010, "DESCRIPTION ".concat(Constants.ERROR_KLNE00000010), AdviceType.E, new Object[]{}));
                List<CustCeaseRelation> data = new ArrayList<>();
                data.add(new CustCeaseRelation());
                return data;
            });

            CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
            Assert.assertNull(response);
        } catch (BusinessException e) {
            Assert.assertEquals("KLNE00000010", e.getAdviceCode());
        }
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_addError1() {
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.addAdvice", "-")).thenReturn("KLNE00000000");

        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_addError2() {
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.addAdvice", "-")).thenReturn("KLNE00000010");

        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_addError3() {
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.addAdvice", "-")).thenReturn("KLNE00000011");

        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByTruncateDataOracleAndPEI7_addError4() {
        CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
        custCeaseRelation.setCustomerId("PE0011076806170");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.INE", "INE")).thenReturn("INE");
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.IBF", "HAS_INELEGIBLES_BENEFICIARIES")).thenReturn("HAS_INELEGIBLES_BENEFICIARIES");

        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.addAdvice", "-")).thenReturn("KLNE00000012");

        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleWithIbf());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));

        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByNullDataOracleAndPEI7() {
        // Mocks
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7(false, "1"));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracleByNull());
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("OK"));
        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeTestByMapperPEI7Error01() {
        // Mocks
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(fillDataPEI7WithErrors(true));
        Mockito.when(pbtqR018.executeGetAllDataIndicators("76806170")).thenReturn(fillDataOracle(true));
        Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(fillResponseR017("ERROR"));
        CustomerIndicatorDTO response = pbtqR034Impl.executeGetListIndicators("76806170");
        Assert.assertNotNull(response);
    }

    @Test
    public void executeIndicatorsMapperNull() {
        // Data for R019 - executeGetCustomerLogin **************************************
        PEI7Response res = fillDataPEI7(false, "1");
        // Data for R017 *******************************************************
        CustomerIndicatorDTO customerIndicator = fillResponseR017("OK");
        // Mocks
        Mockito.when(applicationConfigurationService.getDefaultProperty("pbtq.enum.customerlogin.indicators.ACTIVE_ORACLE", "true")).thenReturn("true");
        Mockito.when(pbtqR019.executeGetAllCustomerIndicators("PE0011076806170")).thenReturn(res);
        try {
            Mockito.when(pbtqR018.executeGetAllDataIndicators(Mockito.anyString())).thenThrow(new BusinessException("PBTQ0001", true, "CODE='PBTQ0001'"));
            Mockito.when(pbtqR034.executeGetListIndicators("76806170")).thenReturn(customerIndicator);
            pbtqR034Impl.executeGetListIndicators("76806170");
        } catch (BusinessException e) {
            Assert.assertEquals("PBTQ0001", e.getAdviceCode());
        }
    }

    @Test
    public void executeIndicatorsMapperNull02() {
        try {
            Mockito.when(pbtqR018.executeGetAllDataIndicators(Mockito.anyString())).thenThrow(new BusinessException("PBTQ0001", true, "CODE='PBTQ0001'"));
            pbtqR034.executeGetListIndicators(customerId);
        } catch (BusinessException e) {
            Assert.assertEquals("PBTQ0001", e.getAdviceCode());
        }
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

    private PEI7Response fillDataPEI7(Boolean withError, String optionAdvice) {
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
            if (Objects.equals(optionAdvice, "1")) {
                responsePEI7.setHostAdviceCode("PEE0001");
            }
            if (Objects.equals(optionAdvice, "2")) {
                responsePEI7.setHostAdviceCode("PEE4703");
            }
            if (Objects.equals(optionAdvice, "3")) {
                responsePEI7.setHostAdviceCode("PEE5012");
            }
            if (Objects.equals(optionAdvice, "4")) {
                responsePEI7.setHostAdviceCode("PEE5054");
            }
            if (Objects.equals(optionAdvice, "5")) {
                responsePEI7.setHostAdviceCode("PEE5055");
            }
            responsePEI7.setHostMessage("ERROR EN LA TRANSACCION");
        }
        return responsePEI7;
    }

    private PEI7Response fillDataPEI7WithErrors(Boolean withError) {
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
            responsePEI7.setHostAdviceCode("PEE0001");
            responsePEI7.setHostAdviceCode("PEE4703");
            responsePEI7.setHostAdviceCode("PEE5012");
            responsePEI7.setHostAdviceCode("PEE5054");
            responsePEI7.setHostAdviceCode("PEE5055");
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

        IndicatorDTO indicatorIbf = new IndicatorDTO();
        indicatorIbf.setId("HAS_INELEGIBLES_BENEFICIARIES");
        indicatorIbf.setDescription("HAS_INELEGIBLES_BENEFICIARIES");
        indicatorIbf.setActive(true);

        listIndicators.add(indicatorItem05);
        listIndicators.add(indicatorIbf);
        dataR018.setIndicators(listIndicators);
        return dataR018;
    }

    private CustomerDTO fillDataOracleWithIbf() {
        List<IndicatorDTO> listIndicators = new ArrayList<>();
        CustomerDTO dataR018 = new CustomerDTO();
        dataR018.setCustomerId("2010-01-01-12.44.48.485014");
        dataR018.setStorageType("ORACLE");
        Date dateOracle;
        dateOracle = this.convertStringToDate("2023-01-01-12.44.48.485014");
        dataR018.setTimestamp(dateOracle);
        dataR018.setKeyIndicator("IP");

        IndicatorDTO indicatorIbf = new IndicatorDTO();
        indicatorIbf.setId("HAS_INELEGIBLES_BENEFICIARIES");
        indicatorIbf.setDescription("HAS_INELEGIBLES_BENEFICIARIES");
        indicatorIbf.setActive(false);

        listIndicators.add(indicatorIbf);

        dataR018.setIndicators(listIndicators);
        return dataR018;
    }

    private CustomerDTO fillDataOracleWithOutIbf() {
        List<IndicatorDTO> listIndicators = new ArrayList<>();
        CustomerDTO dataR018 = new CustomerDTO();
        dataR018.setCustomerId("2010-01-01-12.44.48.485014");
        dataR018.setStorageType("ORACLE");
        Date dateOracle;
        dateOracle = this.convertStringToDate("2023-01-01-12.44.48.485014");
        dataR018.setTimestamp(dateOracle);
        dataR018.setKeyIndicator("IP");

        IndicatorDTO indicatorIbf = new IndicatorDTO();
        indicatorIbf.setId("HAS_INELEGIBLES_BENEFICIARIESX");
        indicatorIbf.setDescription("HAS_INELEGIBLES_BENEFICIARIESX");
        indicatorIbf.setActive(false);

        listIndicators.add(indicatorIbf);

        dataR018.setIndicators(listIndicators);
        return dataR018;
    }

    private CustomerDTO fillDataOracleByNull() {
        CustomerDTO dataR018 = new CustomerDTO();
        dataR018.setCustomerId("2010-01-01-12.44.48.485014");
        dataR018.setStorageType("ORACLE");
        Date dateOracle;
        dateOracle = this.convertStringToDate("2023-01-01-12.44.48.485014");
        dataR018.setTimestamp(dateOracle);
        dataR018.setKeyIndicator("IP");
        dataR018.setIndicators(new ArrayList<>());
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

    private List<CustCeaseRelation> fillResultKLNER204(String customerId) {
        List<CustCeaseRelation> listCeaseRelation = new ArrayList<>();

        CustCeaseRelation o1 = new CustCeaseRelation();
        o1.setCustomerId(customerId);
        o1.setRelationCeaseOrderId("1");
        o1.setRelationCeaseReasonId("409");
        o1.setRelationCeaseInitDate(new Date());

        return listCeaseRelation;
    }

}
