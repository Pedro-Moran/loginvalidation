package com.bbva.pbtq;

import com.bbva.pbtq.dto.c034.CustomerIndicatorDTO;
import com.bbva.pbtq.lib.r017.PBTQR017;
import com.bbva.elara.domain.transaction.Severity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transaccion encargada de devolver los ultimos indicadores del cliente
 *
 */
public class PBTQT00701PETransaction extends AbstractPBTQT00701PETransaction {

	private static final Logger LOGGER = LoggerFactory.getLogger(PBTQT00701PETransaction.class);


	@Override
	public void execute() {
		PBTQR017 pbtqR017 = this.getServiceLibrary(PBTQR017.class);
		if(getCustomerid().length() == 8){
			LOGGER.info("[execute PBTQT00701PETransaction] Inicio");
			CustomerIndicatorDTO response = pbtqR017.executeGetListIndicators(getCustomerid());
			LOGGER.info("[execute] Response -> {}", response.toString());
			if (response.getIndicators() != null) {
				this.setCustomerid(response.getNumClien());

				this.setIndicators(response.getIndicators());
				this.setNationalities(null);
				this.setSeverity(Severity.OK);
				LOGGER.info("[execute] severity OK");
			} else {
				addAdvice(response.getCodeError());
				this.setSeverity(Severity.ENR);
				LOGGER.info("[execute] severity ENR");
			}
			LOGGER.info("[execute PBTQT00701PETransaction] Fin");
		}else{
			LOGGER.info("[execute PBTQT00701PETransaction] customerId -> {}", getCustomerid());
			addAdvice("PBTQ12000001");
			this.setSeverity(Severity.ENR);
			LOGGER.info("[execute] severity ENR");
		}
	}

}
