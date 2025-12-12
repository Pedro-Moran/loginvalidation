package com.bbva.pbtq.lib.r017.impl;

import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The PBTQR017Impl class...
 */
public class PBTQR017Impl extends PBTQR017Abstract {

    private static final Logger LOGGER = LoggerFactory.getLogger(PBTQR017Impl.class);

    @Override
    public CustomerIndicatorDTO executeGetListIndicators(String customerId) {
        LOGGER.info("[executeGetListIndicators]: INIT, customerID = {}", customerId);
        CustomerIndicatorDTO dataR034 = pbtqR034.executeGetListIndicators(customerId);
        LOGGER.info("CustomerIndicatorDTO dataR034 = {}", dataR034);
        return dataR034;
    }
}
