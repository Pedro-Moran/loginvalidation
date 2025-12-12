package com.bbva.pbtq.lib.r017.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.pbtq.lib.r017.PBTQR017;
import com.bbva.pbtq.lib.r034.PBTQR034;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class PBTQR017Abstract extends AbstractLibrary implements PBTQR017 {

	protected ApplicationConfigurationService applicationConfigurationService;

	protected PBTQR034 pbtqR034;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

	/**
	* @param pbtqR034 the this.pbtqR034 to set
	*/
	public void setPbtqR034(PBTQR034 pbtqR034) {
		this.pbtqR034 = pbtqR034;
	}

}