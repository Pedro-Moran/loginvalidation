package com.bbva.pbtq;

import com.bbva.elara.transaction.AbstractTransaction;
import com.bbva.pbtq.dto.c034.IndicatorLoginDTO;
import com.bbva.pbtq.dto.c034.NationalityDTO;
import java.util.List;

/**
 * In this class, the input and output data is defined automatically through the setters and getters.
 */
public abstract class AbstractPBTQT00701PETransaction extends AbstractTransaction {

	public AbstractPBTQT00701PETransaction(){
	}


	/**
	 * Return value for input parameter customerId
	 */
	protected String getCustomerid(){
		return (String)this.getParameter("customerId");
	}

	/**
	 * Set value for String output parameter customerId
	 */
	protected void setCustomerid(final String field){
		this.addParameter("customerId", field);
	}

	/**
	 * Set value for List<IndicatorLoginDTO> output parameter indicators
	 */
	protected void setIndicators(final List<IndicatorLoginDTO> field){
		this.addParameter("indicators", field);
	}

	/**
	 * Set value for List<NationalityDTO> output parameter nationalities
	 */
	protected void setNationalities(final List<NationalityDTO> field){
		this.addParameter("nationalities", field);
	}

	/**
	 * Set value for String output parameter notificationTotal
	 */
	protected void setNotificationtotal(final String field){
		this.addParameter("notificationTotal", field);
	}
}
