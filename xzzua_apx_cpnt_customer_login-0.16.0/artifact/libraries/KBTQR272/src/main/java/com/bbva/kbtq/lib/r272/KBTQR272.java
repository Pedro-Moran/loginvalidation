package com.bbva.kbtq.lib.r272;

import com.bbva.kbtq.dto.logins.domain.Customer;

import java.util.Optional;

/**
 * The  interface KBTQR272 class...
 */
public interface KBTQR272 {

	/**
	 * The execute method...
	 */
	Optional<Customer> executeGetCustomer(String customerId);

}
