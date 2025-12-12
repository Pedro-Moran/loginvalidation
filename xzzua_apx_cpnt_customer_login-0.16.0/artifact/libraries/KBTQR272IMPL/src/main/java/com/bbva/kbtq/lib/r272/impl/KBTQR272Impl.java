package com.bbva.kbtq.lib.r272.impl;

import com.bbva.kbtq.dto.c400.KbtqAdvices;
import com.bbva.kbtq.dto.c400.coexistence.CoexistenceInformation;
import com.bbva.kbtq.dto.logins.domain.Customer;
import com.bbva.kbtq.dto.logins.infraestructure.entities.CustomerEntity;
import com.bbva.kbtq.dto.ruirop.RuiRopInfo;
import com.bbva.kbtq.dto.segmentations.entities.CustomerSegmentationsEntity;
import com.bbva.kbtq.lib.r272.impl.mapper.MapperCustomer;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The KBTQR272Impl class...
 */
public class KBTQR272Impl extends KBTQR272Abstract {

	private static final Logger LOGGER = LoggerFactory.getLogger(KBTQR272Impl.class);
	private static final String PROPERTY_FUNCTIONAL_NAME = "kbtq.lib.kbtqr272.coexistence.functionalName";
    private static final String PROPERTY_CHECK_TIMESTAMP = "kbtq.lib.kbtqr272.coexistence.timestamp.active";
    private static final String NATURAL = "NATURAL";
    private static final String LEGAL = "LEGAL";

	/**
	 * The execute method...
	 */
	@Override
	public Optional<Customer> executeGetCustomer(String customerId) {
		LOGGER.info("[KBTQR272IMPL - DATA IN] customerId: {}", customerId);
		Optional<com.bbva.kbtq.dto.logins.domain.Customer> customer = Optional.empty();
		
		if (customerId != null && !customerId.isEmpty()) {
            // get from console APX property to get if is necesary use coexistence or distributed
            // if property is active it will use coexistence
            Optional<String> functionalName = this.kbtqR407.executeGetProperty(PROPERTY_FUNCTIONAL_NAME);
            LOGGER.info("Return from kbtqR407.executeGetProperty: {}", functionalName);
    		
            if (functionalName.isPresent()) {
                Optional<CoexistenceInformation> coexistenceInformation = this.kbtqR407.executeGetFunctionalObject(functionalName.get());
                LOGGER.info("Return from kbtqR407.executeGetFunctionalObject: {}", coexistenceInformation);
                //we clear the advices of w1b
                this.getAdviceList().clear();
                if (coexistenceInformation.isPresent()
                        && Boolean.TRUE.equals(!coexistenceInformation.get().getMasterIndType())) {
                	customer = this.executeGetPersonFromCoexistence(customerId, coexistenceInformation.get().getCutOffDate());
                	executeGetAccessoryData(customerId, customer);
                	LOGGER.info("[KBTQR272IMPL - DATA OUT] after executeGetPersonFromCoexistence: {}", customer);
                    propagateRop(customerId);
            		return customer;
                }
            }
            // if property is not active or is not defined it will use distributed
            customer = this.executeGetPersonFromDistributed(customerId);
            executeGetAccessoryData(customerId, customer);
            LOGGER.info("[KBTQR272IMPL - DATA OUT] after executeGetPersonFromDistributed: {}", customer);
            propagateRop(customerId);
    		return customer;
        }

        this.addAdvice(KbtqAdvices.KBTQ01429000.getId());
		return Optional.empty();
	}
	
	private void executeGetAccessoryData(String customerId, Optional<Customer> customer) {
		
		if (customer.isPresent() && customer.get().getPersonType() != null && StringUtils.isNotBlank(customer.get().getPersonType().getId())){
			List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires = new ArrayList<>();
			
			if (NATURAL.equals(customer.get().getPersonType().getId())){
				LOGGER.info("Natural person type, go to kbtqr274 to get Fatca information");
				questionnaires = this.kbtqR274.executeListCustomerQuestionnaires(customerId, null, null);
				LOGGER.info("Response from kbtqr274 questionnaires: {}", questionnaires);
				
			} else if (LEGAL.equals(customer.get().getPersonType().getId())){
				LOGGER.info("Legal person type, go to kbtqr278 to get Fatca information");
				questionnaires = this.kbtqR278.executeListBusinessQuestionnaires(customerId, null, null);
				LOGGER.info("Response from kbtqr278 questionnaires: {}", questionnaires);
			}
			
			if (questionnaires != null && !questionnaires.isEmpty()){
	    		MapperCustomer.mapQuestionnairesOut(customer.get(), questionnaires);
	    	}
			LOGGER.info("Customer out after adding Fatca information: {}", customer);
		}
	}

	private Optional<Customer> executeGetPersonFromCoexistence(String customerId, Date timeStampFromDist) {
		 // ¿la validacion de timestamp esta activa?
        if (this.kbtqR407.executeCheckPropertyIsActive(PROPERTY_CHECK_TIMESTAMP)) {
            LOGGER.info("timestamps dist: {}", timeStampFromDist);
            LOGGER.info("timestamps: active, now start get timestamps from host and dist");
            //Obtengo el timestamp desde la convivencia
            Optional<Date> timeStampFromCoexistenceOptional = this.getTimestampFromCoexistence(customerId);

            //compruebo que no exista ningun error a la hora de obtener los timestamp
            if (this.checkIfAnyErrorObtainingTimestamp(timeStampFromDist, timeStampFromCoexistenceOptional)) return Optional.empty();

            //si no he conseguido el timestamp de host intento primero recuperar el dato de host por si es un error temporal
            if (!timeStampFromCoexistenceOptional.isPresent()){
                return obtainingFromCoexistenceOrGetFromDistribuitedWithAdvice(customerId);
            }else {
                Date timeStampFromCoexistence = timeStampFromCoexistenceOptional.get();
                //Como tengo las dos fechas las comparo
                // si la fecha de distribuido es mas actual que la fecha de host obtengo los datos de distribuido
                if (!this.kbtqR407.executeCompareDatesFromCoexistenceAndDistributed(timeStampFromCoexistence, timeStampFromDist)) {
                    return obtainingCustomerFromDistributedOrGetFromHost(customerId);
                }
            }
        }
        else {
            LOGGER.info("validate timestamps: not active");
            LOGGER.info("get data from host");
        }
        //No hay validacion de timestamps se devuelve el dato desde host
        //Intento recuperar la informacion desde host
        Optional<Customer> customer = obtainingFromCoexistenceOrGetFromDistribuitedWithAdvice(customerId);

		if (!customer.isPresent()) {
			if (this.getAdviceList() != null && this.getAdviceList().stream().noneMatch(a -> KbtqAdvices.KBTQ01429036.getId().equals(a.getCode()))) {
				this.addAdvice(KbtqAdvices.KBTQ01429036.getId());
			}
		}

        return customer;
	}

    private Optional<Customer> obtainingFromCoexistenceOrGetFromDistribuitedWithAdvice(String customerId) {
        Optional<Customer> customer= getCustomerFromCoexistence(customerId);
        LOGGER.info("Return from getCustomerFromCoexistence: {}", customer);
        //en caso de no recuperarlo lo busco en distribuido añadiendo el aviso de que puede que los datos esten desactualizados
        if (!customer.isPresent()){
            customer=executeGetPersonFromDistributed(customerId);
            if(customer.isPresent()){
                this.getAdviceList().removeIf(advice -> KbtqAdvices.KBTQ01429104.getId().equals(advice.getCode()));
                this.addAdvice(KbtqAdvices.KBTQ01429105.getId());
            }
        }
        return customer;
    }

    private Optional<Customer> getCustomerFromCoexistence(String customerId) {
        Optional<Customer> customerOptional = MapperCustomer.repairBranch(this.kbtqR704.executeGetCustomer(customerId));
        LOGGER.info("Return after kbtqR704.executeGetCustomer: {}", customerOptional);

        if (customerOptional.isPresent()) {
            Customer customer = customerOptional.get();

            if (customer.getClassifications() == null || customer.getClassifications().isEmpty()) {
                CustomerSegmentationsEntity customerSegmentationsEntity = new CustomerSegmentationsEntity();
                customerSegmentationsEntity.setCustomerId(customerId);
                List<CustomerSegmentationsEntity> customerSegmentationsEntities = this.kbtqR176.executeQueryCustomerSegmentations(customerSegmentationsEntity);
                LOGGER.info("Return after kbtqR176.executeQueryCustomerSegmentations: {}", customerSegmentationsEntities);
                customer.setClassifications(MapperCustomer.generateClassifications(customerSegmentationsEntities));
            }
            return Optional.of(customer);
        }
        return Optional.empty();
    }

    private boolean checkIfAnyErrorObtainingTimestamp(Date timeStampFromDist, Optional<Date> timeStampFromCoexistenceOptional) {
        if ((timeStampFromDist == null || !timeStampFromCoexistenceOptional.isPresent()) && this.getAdviceList().stream().anyMatch(a-> KbtqAdvices.KBTQ01429036.getId().equals(a.getCode()))){
        	LOGGER.info("Exit after checkIfAnyErrorObtainingTimestamp.");
        	return true;
        }
        return false;
    }

    private Optional<Date> getTimestampFromCoexistence(String customerId) {
        Optional<Date> timeStampFromCoexistenceOptional = this.kbtqR704.executeGetLastUpdateDate(customerId);
        LOGGER.info("timestamps host: {}", timeStampFromCoexistenceOptional);
        return timeStampFromCoexistenceOptional;
    }

    private Optional<Customer> executeGetPersonFromDistributed(String customerId) {
		  Optional<CustomerEntity> customerEntityOptional = this.kbtqR152.executeReadCustomer(customerId);
		  LOGGER.info("Return after kbtqR152.executeReadCustomer: {}", customerEntityOptional);
	       if (customerEntityOptional.isPresent()) {
               List<CustomerSegmentationsEntity> customerSegmentationsEntities =
                       this.kbtqR176.executeQueryCustomerSegmentations(new MapperCustomer(applicationConfigurationService).generateCustomerSegmentationsEntity(customerEntityOptional.get()));
                LOGGER.info("Return after kbtqR176.executeQueryCustomerSegmentations: {}", customerSegmentationsEntities);
	            Optional<Customer> customer = new MapperCustomer(applicationConfigurationService).toDomain(customerEntityOptional.get(), customerSegmentationsEntities);
	            if (customer.isPresent()) {
	                return customer;
	            }
	        }
	        if (this.getAdviceList() != null && this.getAdviceList().stream().noneMatch(a -> KbtqAdvices.KBTQ01429036.getId().equals(a.getCode()))) {
				this.addAdvice(KbtqAdvices.KBTQ01429036.getId());
			}
	        return Optional.empty();
	}

    private Optional<Customer> obtainingCustomerFromDistributedOrGetFromHost(String customerId) {
        Optional<Customer> customer = this.executeGetPersonFromDistributed(customerId);
        LOGGER.info("Return from executeGetPersonFromDistributed: {}", customer);
        if(!customer.isPresent()) {
            customer = this.getCustomerFromCoexistence(customerId);
            LOGGER.info("Resul from getCustomerFromCoexistence after access to Oracle with empty return: {}", customer);
        }
        return customer;
    }
    private void propagateRop(String customerId){
        RuiRopInfo ruiRopInfo = new RuiRopInfo();
        ruiRopInfo.setCustomerId(customerId);
        Set<String> setAdvices = getAdvices();
        kbtqR743.executeCallRop(ruiRopInfo);
        if (setAdvices.isEmpty() || setAdvices.size()<this.getAdviceList().size()){
            this.getAdviceList().removeIf(advice -> !setAdvices.contains(advice.getCode()));
        }
    }

    private Set<String> getAdvices() {
        Set<String> setAdvices = new HashSet<>();
        if (!this.getAdviceList().isEmpty()){
            this.getAdviceList().forEach(advice -> setAdvices.add(advice.getCode()));
        }
        return setAdvices;
    }
}
