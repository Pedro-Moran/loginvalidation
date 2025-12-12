package com.bbva.pbtq.lib.r034.impl;

import com.bbva.apx.exception.business.BusinessException;
import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.AdviceType;
import com.bbva.klne.dto.c003.publ.CustCeaseRelation;
import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import com.bbva.pbtq.dto.c034.IndicatorLoginDTO;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEI7Response;
import com.bbva.pbtq.dto.customer.host.indicatorslogin.PEMSAL7B;
import com.bbva.pbtq.dto.customer.oracle.CustomerDTO;
import com.bbva.pbtq.dto.customer.oracle.indicator.IndicatorDTO;
import com.bbva.pbtq.lib.r034.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The PBTQR034Impl class...
 */
public class PBTQR034Impl extends PBTQR034Abstract {

    private static final Logger LOGGER = LoggerFactory.getLogger(PBTQR034Impl.class);
    private static final String BASE_ENUM = "pbtq.enum.customerlogin.indicators.";
    private static final String GLOBAL_COD = "PE00110";

    /**
     * The execute method...
     */
    @Override
    public CustomerIndicatorDTO executeGetListIndicators(String customerId) {
        LOGGER.info("[executeGetListIndicators]: INIT, customerID = {}", customerId);
        String isActiveOracle = this.applicationConfigurationService.getDefaultProperty(BASE_ENUM + "ACTIVE_ORACLE", "true");
        String customerIdHost = GLOBAL_COD.concat(customerId);

        if (Objects.equals(isActiveOracle, "true")) {
            try {
                CustomerDTO dataR018 = pbtqR018.executeGetAllDataIndicators(customerId);
                if (Objects.equals(dataR018.getStorageType(), "ORACLE")) {
                    LOGGER.info("[pbtqR018] [executeGetlDataIndicators]: FIN - response = {}", dataR018);
                    CustomerIndicatorDTO responseMapper = executeMapperResponse(dataR018, customerIdHost);

                    if (responseMapper != null) {
                        LOGGER.info("[PBTQR017 - executeGetListIndicators]: List Advices after KLNER204 = {}", getAdviceList());
                        return getAdviceList().isEmpty() ? responseMapper : null;
                    }
                }
            } catch (BusinessException e) {
                LOGGER.info("[pbtqR018] [executeGetlDataIndicators]: Error en la consulta con Oracle -> {0}", e);
            }
        }

        CustomerIndicatorDTO responsePEI7Indicators = executeMapperAllHOST(customerIdHost);
        LOGGER.info("[PBTQR017 - executeGetListIndicators]: Return = {}", responsePEI7Indicators);
        return responsePEI7Indicators;
    }

    private CustomerIndicatorDTO executeMapperResponse(CustomerDTO r018, String customerId) {
        if (this.getAdviceList().isEmpty() && r018.getCustomerId() != null
                && r018.getIndicators() != null && !r018.getIndicators().isEmpty()) {
            calculateIndicatorINE(customerId, r018);

            if (hasCodeError(Constants.WARNING_KLNE00000012)) {
                removeWarningAdvices(Constants.WARNING_KLNE00000012);
                LOGGER.info("[executeGetListIndicators]: Se elimina el warning KLNE00000012 de la lista de advices");
                return null;
            }

            CustomerIndicatorDTO customerResponse = new CustomerIndicatorDTO();
            // Mapper Indicator Oracle
            List<IndicatorLoginDTO> listCustomerIndicators = mapperIndicatorsOracle(r018);
            customerResponse.setIndicators(listCustomerIndicators);
            customerResponse.setNumClien(customerId.substring(7));
            return customerResponse;
        }

        return null;
    }

    private boolean hasCodeError(String codeError) {
        return this.getAdviceList().stream()
                .anyMatch(advice -> advice.getCode().equals(codeError));
    }

    private void removeWarningAdvices(String codeError) {
        this.getAdviceList().removeIf(advice -> advice.getCode().equals(codeError));
    }

    private void calculateIndicatorINE(String customerId, CustomerDTO r018) {
        if (isActiveIndicatorIBF(r018)) {
            setIndicatorINE(r018, true);
        } else {
            CustCeaseRelation custCeaseRelation = new CustCeaseRelation();
            custCeaseRelation.setCustomerId(customerId);

            List<CustCeaseRelation> custCeaseRelationList = klneR204.executeListCustCeaseRelation(
                    custCeaseRelation
            );

            boolean isINE = custCeaseRelationList != null && !custCeaseRelationList.isEmpty();
            addErrors();

            if (hasCodeError(Constants.WARNING_KLNE00000011)) {
                removeWarningAdvices(Constants.WARNING_KLNE00000011);
                isINE = false;
                LOGGER.info("[executeGetListIndicators]: Se elimina el warning KLNE00000011 de la lista de advices");
            }

            setIndicatorINE(r018, isINE);
        }
    }

    private boolean isActiveIndicatorIBF(CustomerDTO r018) {
        String descriptionIBF = this.applicationConfigurationService.getDefaultProperty(BASE_ENUM + "IBF", "HAS_INELEGIBLES_BENEFICIARIES");

        for (IndicatorDTO x : r018.getIndicators()) {
            if (x.getDescription().equals(descriptionIBF)) {
                return x.isActive();
            }
        }
        return false;
    }

    private void setIndicatorINE(CustomerDTO r018, boolean isActive) {
        String descriptionINE = this.applicationConfigurationService.getDefaultProperty(BASE_ENUM + "INE", "INE");
        String descriptionIBF = this.applicationConfigurationService.getDefaultProperty(BASE_ENUM + "IBF", "HAS_INELEGIBLES_BENEFICIARIES");

        r018.getIndicators().forEach(x -> {
            if (x.getDescription().equals(descriptionIBF)) {
                x.setId(descriptionINE);
                x.setDescription(descriptionINE);
                x.setActive(isActive);
            }
        });
    }

    private CustomerIndicatorDTO executeMapperAllHOST(String customerId) {
        CustomerIndicatorDTO customer = new CustomerIndicatorDTO();
        LOGGER.info("[executeGetCustomerLogin]: INIT PEI7");
        PEI7Response r019 = pbtqR019.executeGetAllCustomerIndicators(customerId);
        if (r019.getHostMessage() == null) {
            customer.setNumClien(r019.getNroClient().substring(7));
            List<IndicatorLoginDTO> indicators = new ArrayList<>();
            for (PEMSAL7B item : r019.getIndicators()) {
                String indicatorId = this.applicationConfigurationService.getProperty(BASE_ENUM + item.getClientIndicator());
                IndicatorLoginDTO indicator = new IndicatorLoginDTO();
                indicator.setId(indicatorId);
                indicator.setDescription(item.getNameIndicator());
                indicator.setIsActive(item.getValueIndicator());
                indicators.add(indicator);
            }
            customer.setIndicators(indicators);
        } else {
            if (r019.getHostAdviceCode().equals("PEE0001")) customer.setCodeError("PBTQ00014006");
            if (r019.getHostAdviceCode().equals("PEE4703")) customer.setCodeError("PBTQ12000001");
            if (r019.getHostAdviceCode().equals("PEE5012")) customer.setCodeError("PBTQ00014006");
            if (r019.getHostAdviceCode().equals("PEE5054")) customer.setCodeError("PBTQ12000002");
            if (r019.getHostAdviceCode().equals("PEE5055")) customer.setCodeError("PBTQ12000003");
        }
        LOGGER.info("[pbtqR019] [executeGetCustomerLogin]: FIN - response = {}", r019);
        LOGGER.info("[PBTQR019 - executeMapperAllHOST]: Return = {}", customer);
        return customer;
    }

    private List<IndicatorLoginDTO> mapperIndicatorsOracle(CustomerDTO r018) {
        List<IndicatorLoginDTO> listIndicators = new ArrayList<>(Collections.emptyList());
        for (IndicatorDTO item : r018.getIndicators()) {
            LOGGER.info("Mapeo de ITEM Oracle = {}", item);
            IndicatorLoginDTO itemIndicator = new IndicatorLoginDTO();
            itemIndicator.setId(item.getId());
            itemIndicator.setDescription(item.getDescription());
            itemIndicator.setIsActive(item.isActive() ? "S" : "N");
            listIndicators.add(itemIndicator);
        }
        LOGGER.info("List Indicators ORACLE = {}", listIndicators);
        return listIndicators;
    }

    private void addErrors(){
        if(getAdviceList().isEmpty()){
            LOGGER.info("[executeGetListIndicators]: La lista de advices está vacía después de usar la KLNER204.");
            String advice = this.applicationConfigurationService.getDefaultProperty(BASE_ENUM + "addAdvice", "-");

            if(advice == null){
                return;
            }

            switch (advice){
                case "-":
                    break;
                case "KLNE00000011":
                    this.getAdviceList().add(new Advice(Constants.WARNING_KLNE00000011, Constants.WARNING_KLNE00000011, AdviceType.E, new Object[]{}));
                    LOGGER.info("[executeGetListIndicators]: Se agrega el error KLNE00000011 a la lista de advices.");
                    break;
                case "KLNE00000012":
                    this.getAdviceList().add(new Advice(Constants.WARNING_KLNE00000012, Constants.WARNING_KLNE00000012, AdviceType.E, new Object[]{}));
                    LOGGER.info("[executeGetListIndicators]: Se agrega el error KLNE00000012 a la lista de advices.");
                    break;
                default:
                    this.getAdviceList().add(new Advice(advice, advice, AdviceType.E, new Object[]{}));
                    LOGGER.info("[executeGetListIndicators]: Se agrega nuevo error no mapeado a la lista de advices.");
                    break;
            }
        }
    }
}
