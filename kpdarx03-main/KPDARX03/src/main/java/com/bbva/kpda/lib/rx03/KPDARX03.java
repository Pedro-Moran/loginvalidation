package com.bbva.kpda.lib.rx03;

import com.bbva.kpda.dto.account.indicators.Indicator;

import java.util.List;

/**
 * The  interface KPDARX03 class...
 */
public interface KPDARX03 {

	/**
	 * The execute method...
	 */
	List<Indicator> executeIndicators(String accountId, String customerId);

}
