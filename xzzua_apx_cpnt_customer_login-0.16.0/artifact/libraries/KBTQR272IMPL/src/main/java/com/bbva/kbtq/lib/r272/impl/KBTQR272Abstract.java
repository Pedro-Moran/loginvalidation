package com.bbva.kbtq.lib.r272.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.kbtq.lib.r152.KBTQR152;
import com.bbva.kbtq.lib.r176.KBTQR176;
import com.bbva.kbtq.lib.r272.KBTQR272;
import com.bbva.kbtq.lib.r274.KBTQR274;
import com.bbva.kbtq.lib.r278.KBTQR278;
import com.bbva.kbtq.lib.r407.KBTQR407;
import com.bbva.kbtq.lib.r704.KBTQR704;
import com.bbva.kbtq.lib.r743.KBTQR743;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class KBTQR272Abstract extends AbstractLibrary implements KBTQR272 {

	protected ApplicationConfigurationService applicationConfigurationService;

	protected KBTQR152 kbtqR152;

	protected KBTQR407 kbtqR407;

	protected KBTQR704 kbtqR704;

	protected KBTQR274 kbtqR274;

	protected KBTQR176 kbtqR176;

	protected KBTQR278 kbtqR278;
	protected KBTQR743 kbtqR743;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

	/**
	* @param kbtqR152 the this.kbtqR152 to set
	*/
	public void setKbtqR152(KBTQR152 kbtqR152) {
		this.kbtqR152 = kbtqR152;
	}

	/**
	* @param kbtqR407 the this.kbtqR407 to set
	*/
	public void setKbtqR407(KBTQR407 kbtqR407) {
		this.kbtqR407 = kbtqR407;
	}

	/**
	* @param kbtqR704 the this.kbtqR704 to set
	*/
	public void setKbtqR704(KBTQR704 kbtqR704) {
		this.kbtqR704 = kbtqR704;
	}

	/**
	* @param kbtqR274 the this.kbtqR274 to set
	*/
	public void setKbtqR274(KBTQR274 kbtqR274) {
		this.kbtqR274 = kbtqR274;
	}

	/**
	* @param kbtqR176 the this.kbtqR176 to set
	*/
	public void setKbtqR176(KBTQR176 kbtqR176) {
		this.kbtqR176 = kbtqR176;
	}

	/**
	* @param kbtqR278 the this.kbtqR278 to set
	*/
	public void setKbtqR278(KBTQR278 kbtqR278) {
		this.kbtqR278 = kbtqR278;
	}

	public void setKbtqR743(KBTQR743 kbtqR743) {
		this.kbtqR743 = kbtqR743;
	}
}