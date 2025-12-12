package com.bbva.kpda.lib.rx03.impl;

import com.bbva.kpda.dto.account.indicators.Indicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * The KPDARX03Impl class...
 */
public class KPDARX03Impl extends KPDARX03Abstract {

	private static final Logger LOGGER = LoggerFactory.getLogger(KPDARX03Impl.class);

	/**
	 * The execute method...
	 */
	@Override
	public List<Indicator> executeIndicators(String accountId, String customerId) {
		LOGGER.info("Indicators");
		List<Indicator> indicators = new ArrayList<>();
		return indicators;
	}
}
