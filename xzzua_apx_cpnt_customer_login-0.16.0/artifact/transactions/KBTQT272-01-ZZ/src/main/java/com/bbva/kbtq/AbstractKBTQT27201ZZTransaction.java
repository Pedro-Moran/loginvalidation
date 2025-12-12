package com.bbva.kbtq;

import com.bbva.elara.transaction.AbstractTransaction;
import com.bbva.kbtq.dto.logins.domain.Customer;

/**
 * In this class, the input and output data is defined automatically through the setters and getters.
 */
public abstract class AbstractKBTQT27201ZZTransaction extends AbstractTransaction {

	public AbstractKBTQT27201ZZTransaction(){
	}


	/**
	 * Return value for input parameter customerId
	 */
	protected String getCustomerid(){
		return (String)this.getParameter("customerId");
	}

	/**
	 * Set value for Customer output parameter customer
	 */
	protected void setCustomer(final Customer field){
		this.addParameter("customer", field);
	}
}
