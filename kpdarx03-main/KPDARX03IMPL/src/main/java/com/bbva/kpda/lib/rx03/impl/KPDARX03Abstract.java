package com.bbva.kpda.lib.rx03.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.kpda.lib.rx03.KPDARX03;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class KPDARX03Abstract extends AbstractLibrary implements KPDARX03 {

	protected ApplicationConfigurationService applicationConfigurationService;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

}