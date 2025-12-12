package com.bbva.pbtq.lib.r034.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.klne.lib.r204.KLNER204;
import com.bbva.pbtq.lib.r018.PBTQR018;
import com.bbva.pbtq.lib.r019.PBTQR019;
import com.bbva.pbtq.lib.r034.PBTQR034;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class PBTQR034Abstract extends AbstractLibrary implements PBTQR034 {

	protected ApplicationConfigurationService applicationConfigurationService;

	protected PBTQR018 pbtqR018;

	protected PBTQR019 pbtqR019;

	protected KLNER204 klneR204;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

	/**
	* @param pbtqR018 the this.pbtqR018 to set
	*/
	public void setPbtqR018(PBTQR018 pbtqR018) {
		this.pbtqR018 = pbtqR018;
	}

	/**
	* @param pbtqR019 the this.pbtqR019 to set
	*/
	public void setPbtqR019(PBTQR019 pbtqR019) {
		this.pbtqR019 = pbtqR019;
	}

	public void setKlneR204(KLNER204 klneR204) {
		this.klneR204 = klneR204;
	}
}