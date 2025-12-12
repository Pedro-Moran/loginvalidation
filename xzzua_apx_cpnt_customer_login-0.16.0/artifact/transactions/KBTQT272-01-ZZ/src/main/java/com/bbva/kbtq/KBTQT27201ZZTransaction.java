package com.bbva.kbtq;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.Severity;
import com.bbva.elara.domain.transaction.response.HttpResponseCode;
import com.bbva.kbtq.dto.logins.domain.Classification;
import com.bbva.kbtq.dto.logins.domain.Customer;
import com.bbva.kbtq.dto.logins.domain.Questionnaire;
import com.bbva.kbtq.dto.logins.domain.Segment;
import com.bbva.kbtq.lib.r272.KBTQR272;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * It manages the contextual data from a logged customer. For example, personal data, economic information…
 *
 */
public class KBTQT27201ZZTransaction extends AbstractKBTQT27201ZZTransaction {

	private static final Logger LOGGER = LoggerFactory.getLogger(KBTQT27201ZZTransaction.class);

	/**
	 * The execute method...
	 */
	@Override
	public void execute() {
		KBTQR272 kbtqR272 = this.getServiceLibrary(KBTQR272.class);

		String customerId = this.getCustomerid();
		LOGGER.info("PARAMETERS IN: {}",customerId);
		Optional<Customer> customerOptional=kbtqR272.executeGetCustomer(customerId);
		if (customerOptional!=null && customerOptional.isPresent()){
			Customer customer=customerOptional.get();
			LOGGER.info("Response before time zone adjust: {}",customer);
			adjustCalculationOutputDate(customer);
			LOGGER.info("PARAMETERS OUT: {}",customer);
			this.setCustomer(customer);
		}else{
			if (!this.getAdviceList().isEmpty()) {
				if(checkWarningAdvices(this.getAdviceList())){
					this.setSeverity(Severity.WARN);
				}
				if(this.getAdviceList().stream().anyMatch(q-> "KBTQ01429036".equals(q.getCode()))
					|| this.getAdviceList().stream().anyMatch(q-> "KBTQ01429140".equals(q.getCode()))
						) {
					this.setHttpResponseCode(HttpResponseCode.HTTP_CODE_204);
					this.setSeverity(Severity.ENR);
				}
				if(this.getAdviceList().stream().anyMatch(q-> "KBTQ01429000".equals(q.getCode()))){
					this.setSeverity(Severity.ENR);
				}
				LOGGER.debug("Set severity");
			}
		}
	}
	
	private boolean checkWarningAdvices(List<Advice> adviceList){
		return(adviceList.stream().anyMatch(q-> "KBTQ01429105".equals(q.getCode()))
				|| adviceList.stream().anyMatch(q-> "KBTQ01429127".equals(q.getCode()))
				|| adviceList.stream().anyMatch(q-> "KBTQ01429128".equals(q.getCode())));
	}

	//Adjusting date to local timezone
	
	private void adjustCalculationOutputDate(Customer customer){
		
		if (customer.getPersonType() != null 
				&& customer.getPersonType().getNaturalPersonType() != null 
				&& customer.getPersonType().getNaturalPersonType().getBirthData() != null 
				&& customer.getPersonType().getNaturalPersonType().getBirthData().getBirthDate() != null){
			
			customer.getPersonType().getNaturalPersonType().getBirthData().setBirthDate(executeOutputClearTimeZone(customer.getPersonType().getNaturalPersonType().getBirthData().getBirthDate()));
		}
		
		if (customer.getQuestionnaires() != null && !customer.getQuestionnaires().isEmpty()){
			for(Questionnaire questionnaire : customer.getQuestionnaires()){
				if (questionnaire != null && questionnaire.getStatus() != null && questionnaire.getStatus().getCalculationDate() != null){
					questionnaire.getStatus().setCalculationDate(executeOutputClearTimeZone(questionnaire.getStatus().getCalculationDate()));
				}
			}
		}
		
		adjustClassification(customer);
	}
	
	private void adjustClassification(Customer customer){
		if (checkClassifications(customer)){
			for(Classification classification : customer.getClassifications()){
				if (checkSegments(classification)){
					for(Segment segment : classification.getSegments()){
						if (segment.getCreationDate() != null){
							segment.setCreationDate(executeOutputClearTimeZone(segment.getCreationDate()));
						}
					}
				}
			}
		}
	}
	
	private Date executeOutputClearTimeZone(Date date) {
	    if (null == date) {
	        return null;
	    }
	    LocalDateTime localDateTime = Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
	    return Date.from(localDateTime.atZone(ZoneOffset.UTC).toInstant());
	}
	
	private boolean checkClassifications(Customer customer){
		return (customer.getClassifications() != null && !customer.getClassifications().isEmpty());
	}
	
	private boolean checkSegments(Classification classification){
		return (classification != null && classification.getSegments() != null && !classification.getSegments().isEmpty());
	}

}
