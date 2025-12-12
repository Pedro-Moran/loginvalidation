package com.bbva.kbtq.lib.r272.impl.mapper;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.kbtq.dto.logins.domain.Bank;
import com.bbva.kbtq.dto.logins.domain.BirthData;
import com.bbva.kbtq.dto.logins.domain.Branch;
import com.bbva.kbtq.dto.logins.domain.Classification;
import com.bbva.kbtq.dto.logins.domain.Customer;
import com.bbva.kbtq.dto.logins.domain.DocumentType;
import com.bbva.kbtq.dto.logins.domain.Gender;
import com.bbva.kbtq.dto.logins.domain.IdentityDocument;
import com.bbva.kbtq.dto.logins.domain.LegalPersonType;
import com.bbva.kbtq.dto.logins.domain.NaturalPersonType;
import com.bbva.kbtq.dto.logins.domain.PersonType;
import com.bbva.kbtq.dto.logins.domain.Segment;
import com.bbva.kbtq.dto.logins.domain.Segments;
import com.bbva.kbtq.dto.logins.domain.TaxpayerIdentification;
import com.bbva.kbtq.dto.logins.domain.Sector;
import com.bbva.kbtq.dto.logins.domain.SubSector;
import com.bbva.kbtq.dto.logins.domain.Status;
import com.bbva.kbtq.dto.logins.infraestructure.entities.CustomerEntity;
import com.bbva.kbtq.dto.segmentations.entities.CustomerSegmentationsEntity;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class MapperCustomer {
    private static final Logger LOGGER = LoggerFactory.getLogger(MapperCustomer.class);
    private static final String NATURAL = "NATURAL";
    private static final String LEGAL = "LEGAL";
    
    private final ApplicationConfigurationService applicationConfigurationService;
    
    public MapperCustomer(ApplicationConfigurationService applicationConfigurationService) {
        this.applicationConfigurationService=applicationConfigurationService;
    }

    public CustomerSegmentationsEntity generateCustomerSegmentationsEntity(CustomerEntity customerEntity){
        CustomerSegmentationsEntity customerSegmentationsEntity = new CustomerSegmentationsEntity();
        customerSegmentationsEntity.setCustomerId(customerEntity.getId());
        return customerSegmentationsEntity;
    }

    public Optional<Customer> toDomain(CustomerEntity customerEntity, List<CustomerSegmentationsEntity> customerSegmentationsEntities) {
        return generateCustomer(customerEntity, customerSegmentationsEntities);
    }
    private Optional<Customer> generateCustomer(CustomerEntity customerEntity, List<CustomerSegmentationsEntity> customerSegmentationsEntities) {
        Optional<PersonType> personType=generatePersonType(customerEntity);
        if (personType.isPresent()) {
            Customer customer = new Customer();
            customer.setPersonType(personType.get());
            generateIdentityDocument(customerEntity).ifPresent(customer::setIdentityDocument);
            generateBank(customerEntity).ifPresent(customer::setBank);
            generateSegments(customerEntity).ifPresent(customer::setSegments);
            generateTaxpayerid(customerEntity).ifPresent(customer::setTaxpayerIdentification);
            customer.setClassifications(generateClassifications(customerEntity, customerSegmentationsEntities));
            generateStatus(customerEntity).ifPresent(customer::setStatus);
            return Optional.of(customer);
        }else{
            LOGGER.info("PERSON TYPE IS NOT DEFINED");
        }
        return Optional.empty();


    }
    private Optional<Status> generateStatus(CustomerEntity customerEntity) {
        if (StringUtils.isNotBlank(customerEntity.getCustomerstatusType())){
            Status status = new Status();
            status.setId(customerEntity.getCustomerstatusType());
            return Optional.of(status);
        }
        return Optional.empty();
    }
    private Optional<TaxpayerIdentification> generateTaxpayerid(CustomerEntity customerEntity) {
        TaxpayerIdentification taxpayerIdentification = null;
        if(customerEntity.getTaxpayerId() !=null && !customerEntity.getTaxpayerId().isEmpty()){
            taxpayerIdentification = new TaxpayerIdentification();
            taxpayerIdentification.setDocumentNumber(customerEntity.getTaxpayerId());
        }
        return Optional.ofNullable(taxpayerIdentification);
    }

    private  Optional<List<Segments>> generateSegments(CustomerEntity customerEntity) {
        if (customerEntity.getSegmentId()!= null && !customerEntity.getSegmentId().isEmpty()){
            Segments segments = new Segments();
            segments.setId(customerEntity.getSegmentId());
            return Optional.of(Collections.singletonList(segments));
        }
        return Optional.empty();
    }

    private Optional<Bank> generateBank(CustomerEntity customerEntity) {
        if (customerEntity.getEntityId() != null && !customerEntity.getEntityId().isEmpty()){
            Bank bank = new Bank();
            bank.setId(customerEntity.getEntityId());
            generateBranch(customerEntity).ifPresent(bank::setBranch);
            return Optional.of(bank);
        }else{
            LOGGER.info("ENTITYID IS NOT PRESENT IN ENTITY");
        }
        return Optional.empty();
    }

    private Optional<Branch> generateBranch(CustomerEntity customerEntity) {
        if (StringUtils.isNotBlank(customerEntity.getPersonMainBranchId())){
            Branch branch = new Branch();
            if (customerEntity.getPersonMainBranchId().length() == 6) {
                branch.setId(customerEntity.getPersonMainBranchId().substring(2, 6));
            } else {
                branch.setId(customerEntity.getPersonMainBranchId());
            }
            return Optional.of(branch);
        }else{
            LOGGER.info("Accoount register branch id is not present in entity");
        }
        return Optional.empty();
    }

    private Optional<IdentityDocument> generateIdentityDocument(CustomerEntity customerEntity) {
        if (customerEntity.getPersonalId() != null && !customerEntity.getPersonalId().isEmpty()){
            IdentityDocument identityDocument = new IdentityDocument();
            identityDocument.setDocumentNumber(customerEntity.getPersonalId());
            generateDocumentType(customerEntity).ifPresent(identityDocument::setDocumentType);
            return Optional.of(identityDocument);
        }else {
            LOGGER.info("PERSONAL ID IS NOT DEFINED IN ENTITY");
        }

        return Optional.empty();
    }

    private Optional<DocumentType> generateDocumentType(CustomerEntity customerEntity) {
        if (customerEntity.getPersonalType() != null && !customerEntity.getPersonalType().isEmpty()){
            DocumentType documentType = new DocumentType();
            documentType.setId(customerEntity.getPersonalType());
            return Optional.of(documentType);
        }else {
            LOGGER.info("DOCUMENT TYPE IS NOT DEFINED IN ENTITY");
        }
        return Optional.empty();
    }

    private Optional<PersonType> generatePersonType(CustomerEntity customerEntity) {
        if (customerEntity.getCustomerType()!=null) {

            LOGGER.info("GETTING DATA FOR: {}", "kbtq.enum.customerlogin.persontype."+customerEntity.getCustomerType());
            String personTypeId=applicationConfigurationService.getProperty("kbtq.enum.customerlogin.persontype."+customerEntity.getCustomerType());

            if (personTypeId!= null && !personTypeId.isEmpty()) {

                PersonType personType = new PersonType();
                personType.setId(personTypeId.toUpperCase());
                LOGGER.info("PERSON TYPE: {}",personType);

                if (personTypeId.equalsIgnoreCase("legal")){
                    generateLegalPersonType(customerEntity).ifPresent(personType::setLegalPersonType);
                }

                if (personTypeId.equalsIgnoreCase("natural")){
                    generateNaturalPersonType(customerEntity).ifPresent(personType::setNaturalPersonType);
                }

                return Optional.of(personType);
            }else {
                LOGGER.info("PERSON TYPE IS NOT DEFINED IN CONSOLE");
            }
        }else{
            LOGGER.info("PERSON TYPE IS NOT DEFINED IN ENTITY");
        }
        return Optional.empty();
    }

    private Optional<NaturalPersonType> generateNaturalPersonType(CustomerEntity customerEntity) {
        if (customerEntity.getFirstName()!=null && !customerEntity.getFirstName().isEmpty()
                && customerEntity.getLastName()!=null && !customerEntity.getLastName().isEmpty()){
            NaturalPersonType naturalPersonType = new NaturalPersonType();
            naturalPersonType.setFirstName(customerEntity.getFirstName());
            naturalPersonType.setLastName(customerEntity.getLastName());
            naturalPersonType.setMiddleName(customerEntity.getMiddleName());
            naturalPersonType.setSecondLastName(customerEntity.getSecondLastName());
            generateBirthData(customerEntity).ifPresent(naturalPersonType::setBirthData);
            generateGender(customerEntity).ifPresent(naturalPersonType::setGender);
            return Optional.of(naturalPersonType);
        }else{
            LOGGER.info("FIRST NAME OR LAST NAME ARE NOT DEFINED IN ENTITY");
        }
        return Optional.empty();
    }

    private Optional<BirthData> generateBirthData(CustomerEntity customerEntity) {
        if (customerEntity.getBirthDate()!=null){
            BirthData birthData = new BirthData();
            birthData.setBirthDate(customerEntity.getBirthDate());
            return Optional.of(birthData);
        }
        return Optional.empty();
    }

    private Optional<Gender> generateGender(CustomerEntity customerEntity) {
        LOGGER.info("GETTING DATA FOR: {}", customerEntity.getGenderType());
        String genderId=customerEntity.getGenderType();
        if (genderId != null && !genderId.isEmpty()){
            Gender gender = new Gender();
            gender.setId(genderId);
            return Optional.of(gender);
        }else{
            LOGGER.info("GENDER IS NOT DEFINED IN CONSOLE");
        }
        return Optional.empty();
    }

    private Optional<LegalPersonType> generateLegalPersonType(CustomerEntity customerEntity) {
        if (customerEntity.getFirstName() != null && !customerEntity.getFirstName().isEmpty()) {
            LegalPersonType legalPersonType = new LegalPersonType();
            legalPersonType.setLegalName(customerEntity.getFirstName());
            return Optional.of(legalPersonType);
        }else {
            LOGGER.info("FIRST NAME IS NOT DEFINED IN ENTITY");
        }
        return Optional.empty();
    }
    
    public static void mapQuestionnairesOut(Customer customer, List<com.bbva.kbtq.dto.c109.publ.Questionnaire> questionnaires){ 
    	
    	List<com.bbva.kbtq.dto.logins.domain.Questionnaire> loginQuestionnaires = new ArrayList<>();
		
		for (com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire : questionnaires){
			
			if (questionnaire != null && StringUtils.isNotBlank(questionnaire.getQuestionnaireType())
					&& (StringUtils.isNotBlank(questionnaire.getCustomerId()) || StringUtils.isNotBlank(questionnaire.getBusinessId()))
				&& questionnaire.getIndicatorType() != null && StringUtils.isNotBlank(questionnaire.getIndicatorType().getId())
				&& questionnaire.getResidenceCountry() != null && StringUtils.isNotBlank(questionnaire.getResidenceCountry().getId())
				&& questionnaire.getCountry() != null && StringUtils.isNotBlank(questionnaire.getCountry().getId())
				&& questionnaire.getBank() != null && StringUtils.isNotBlank(questionnaire.getBank().getId())
				) {
				
				com.bbva.kbtq.dto.logins.domain.Questionnaire loginQuestionnaire = new com.bbva.kbtq.dto.logins.domain.Questionnaire();
				
				loginQuestionnaire.setQuestionnaireType(questionnaire.getQuestionnaireType());
				
				if (NATURAL.equals(customer.getPersonType().getId())){
					loginQuestionnaire.setCustomerId(questionnaire.getCustomerId());
				} else {
					loginQuestionnaire.setBusinessId(questionnaire.getBusinessId());
				}
				
				com.bbva.kbtq.dto.logins.domain.BasicData indicatorType = new com.bbva.kbtq.dto.logins.domain.BasicData();
				indicatorType.setId(questionnaire.getIndicatorType().getId());
				loginQuestionnaire.setIndicatorType(indicatorType);
				
				com.bbva.kbtq.dto.logins.domain.BasicData residenceCountry = new com.bbva.kbtq.dto.logins.domain.BasicData();
				residenceCountry.setId(questionnaire.getResidenceCountry().getId());
				loginQuestionnaire.setResidenceCountry(residenceCountry);
				
				com.bbva.kbtq.dto.logins.domain.BasicData country = new com.bbva.kbtq.dto.logins.domain.BasicData();
				country.setId(questionnaire.getCountry().getId());
				loginQuestionnaire.setCountry(country);
				
				com.bbva.kbtq.dto.logins.domain.BasicData bank = new com.bbva.kbtq.dto.logins.domain.BasicData();
				bank.setId(questionnaire.getBank().getId());
				loginQuestionnaire.setBank(bank);
				
				assignQuestionnaireNonMandatoryInfo(questionnaire, loginQuestionnaire);
				
				loginQuestionnaires.add(loginQuestionnaire);
	    		
			}
			
    	}
		if (!loginQuestionnaires.isEmpty()){
			customer.setQuestionnaires(loginQuestionnaires);
		}
		
    }
    
    private static void assignQuestionnaireNonMandatoryInfo(com.bbva.kbtq.dto.c109.publ.Questionnaire questionnaire, com.bbva.kbtq.dto.logins.domain.Questionnaire loginQuestionnaire){
    	
    	if (questionnaire.getStatus() != null && StringUtils.isNotBlank(questionnaire.getStatus().getId())
			&& questionnaire.getStatus().getCalculationDate() != null
			) {
			
				com.bbva.kbtq.dto.logins.domain.Status status = new com.bbva.kbtq.dto.logins.domain.Status();
				status.setId(questionnaire.getStatus().getId());
				status.setCalculationDate(questionnaire.getStatus().getCalculationDate());
				loginQuestionnaire.setStatus(status);
		}
    	
    	if (questionnaire.getClassificationType() != null && StringUtils.isNotBlank(questionnaire.getClassificationType().getId())){
			
			com.bbva.kbtq.dto.logins.domain.BasicData classificationType = new com.bbva.kbtq.dto.logins.domain.BasicData();
			classificationType.setId(questionnaire.getClassificationType().getId());
			loginQuestionnaire.setClassificationType(classificationType);
			
		}
		
		if (questionnaire.getDisclaimerType() != null && StringUtils.isNotBlank(questionnaire.getDisclaimerType().getId())){
			
			com.bbva.kbtq.dto.logins.domain.BasicData disclaimerType = new com.bbva.kbtq.dto.logins.domain.BasicData();
			disclaimerType.setId(questionnaire.getDisclaimerType().getId());
			loginQuestionnaire.setDisclaimerType(disclaimerType);
			
		}

		if (questionnaire.getEvidenceType() != null && StringUtils.isNotBlank(questionnaire.getEvidenceType().getId())){
			
			com.bbva.kbtq.dto.logins.domain.BasicData evidenceType = new com.bbva.kbtq.dto.logins.domain.BasicData();
			evidenceType.setId(questionnaire.getEvidenceType().getId());
			loginQuestionnaire.setEvidenceType(evidenceType);
			
		}
		
    }

    public static List<Classification> generateClassifications(CustomerEntity customerEntity, List<CustomerSegmentationsEntity> customerSegmentationsEntities) {
        List<Classification> classifications = new ArrayList<>();

        if (customerSegmentationsEntities != null && !customerSegmentationsEntities.isEmpty()) {
            classifications = customerSegmentationsEntities.stream()
                    .map(MapperCustomer::generateClassification)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        if (StringUtils.isNotBlank(customerEntity.getAccountingSectorId())) {
            Classification classificationSector = new Classification();
            classificationSector.setId("ECONOMIC_SECTOR");
            Sector sector = new Sector();
            sector.setId(customerEntity.getAccountingSectorId());
            if (StringUtils.isNotBlank(customerEntity.getAccountingSubSectorId())) {
                SubSector subSector = new SubSector();
                subSector.setId(customerEntity.getAccountingSubSectorId());
                sector.setSubSector(subSector);
            }
            classificationSector.setSector(sector);
            classifications.add(classificationSector);
        }

        return classifications;
    }

    public static List<Classification> generateClassifications(List<CustomerSegmentationsEntity> customerSegmentationsEntities) {
        List<Classification> classifications = new ArrayList<>();

        if (customerSegmentationsEntities != null && !customerSegmentationsEntities.isEmpty()) {
            classifications = customerSegmentationsEntities.stream()
                    .map(MapperCustomer::generateClassification)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        return classifications;
    }

    public static Classification generateClassification(CustomerSegmentationsEntity customerSegmentationsEntity) {
        if (customerSegmentationsEntity != null && StringUtils.isNotBlank(customerSegmentationsEntity.getSegmentCritierionId())) {

            Classification classification = new Classification();
            classification.setId(customerSegmentationsEntity.getSegmentCritierionId());

            if (StringUtils.isNotBlank(customerSegmentationsEntity.getSegmentId())) {
                Segment segment = new Segment();
                segment.setId(customerSegmentationsEntity.getSegmentId());
                segment.setCreationDate(customerSegmentationsEntity.getCustSegmentationDate());
                classification.setSegments(Collections.singletonList(segment));
            }

            return classification;
        }
        return null;
    }


    //Este metodo solo se usa cuando se devuelve el objeto desde convivencia
    public static Optional<Customer> repairBranch(Optional<Customer> customer){
        if (customer.isPresent() && customer.get().getBank() != null && customer.get().getBank().getBranch() != null){
            String branchId = customer.get().getBank().getBranch().getId();
            if (StringUtils.isNotBlank(branchId)) {
                if (branchId.length() == 6) {
                    customer.get().getBank().getBranch().setId(branchId.substring(2, 6));
                }
            }
            return customer;
        }
        return customer;
    }
}