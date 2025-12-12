package com.bbva.kpda.lib.rx03.impl;

import com.bbva.kpda.dto.account.indicators.Indicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The KPDARX03Impl class...
 */
public class KPDARX03Impl extends KPDARX03Abstract {

	private static final Logger LOGGER = LoggerFactory.getLogger(KPDARX03Impl.class);
	private static final String IS_STAND_IN = "isStandIn";

	@Override
	public List<Indicator> executeIndicators(String accountId, String customerId) {
		LOGGER.info("KPDARX03Impl Indicators {} , {}",accountId ,customerId);
		if(isStandInActive()) return Collections.emptyList();
		List<Indicator> indicators = new ArrayList<>();
		com.bbva.pbgh.dto.accountindicators.Indicator indicatorPBGH = pbghRX3T.executeGetAccountIndicators(accountId);
		if(indicatorPBGH != null) {
			Indicator indicatorKPDA  = new Indicator();
			indicatorKPDA.setId(indicatorPBGH.getIdetang());
			indicatorKPDA.setIsActive("Y".equalsIgnoreCase(indicatorPBGH.getIndtang()));
			indicators.add(indicatorKPDA);
		}
		
		return indicators;
	}

	private boolean isStandInActive() {
		Boolean standIn = Boolean.parseBoolean(
			applicationConfigurationService.getDefaultProperty(IS_STAND_IN, "false")
		);
		LOGGER.info("StandIn mode {}", standIn);
		return standIn;
	}
}
