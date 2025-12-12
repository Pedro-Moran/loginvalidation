Feature: KBTQT272-01-ZZ

  @HappyPath @Without_Fatca
  Scenario: [200] 01 - Basic information customer NaturalPerson
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT210-01-ZZ" with data "config/KBTQT210.json" and "id" with value "GL0182000009002" and "customerTypeId" with value "F"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "GL0182000009002"
    Then TRX return 200 errorCode
    And I check that "data" is not null
    And I check that "data.customer" is not null
    And I check that "data.customer.personType" is not null
    And I check that "data.customer.personType.id" is not null
    And I check that "data.customer.personType.id" is "NATURAL"
    And I check that "data.customer.questionnaires" is null
    And I check that "data.customer.status" is not null
    When Execute TRX "KBTQT215-01-ZZ" with data "config/KBTQT215.json" and "customerId" with value "GL0182000009002"
    Then TRX return 200 errorCode
    
  @HappyPath @Without_Fatca
  Scenario: [200] 02 - Basic information customer LegalPerson
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT210-01-ZZ" with data "config/KBTQT210.json" and "id" with value "XX0101000000001" and "customerTypeId" with value "J"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "XX0101000000001"
    Then TRX return 200 errorCode
    And I check that "data" is not null
    And I check that "data.customer" is not null
    And I check that "data.customer.personType" is not null
    And I check that "data.customer.personType.id" is not null
    And I check that "data.customer.personType.id" is "LEGAL"
    And I check that "data.customer.questionnaires" is null
    And I check that "data.customer.status" is not null
    When Execute TRX "KBTQT215-01-ZZ" with data "config/KBTQT215.json" and "customerId" with value "XX0101000000001"
    Then TRX return 200 errorCode
    
  @HappyPath @With_Fatca
  Scenario: [200] 03 - Basic information customer NaturalPerson with FATCA (All Fields in Fatca)
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT210-01-ZZ" with data "config/KBTQT210.json" and "id" with value "GL1000000000001" and "customerTypeId" with value "F"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_create.json" and "customerTaxIndicatorsEntity.customerId" with value "GL1000000000001"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "GL1000000000001"
    Then TRX return 200 errorCode
    And I check that "data" is not null
    And I check that "data.customer" is not null
    And I check that "data.customer.personType" is not null
    And I check that "data.customer.personType.id" is not null
    And I check that "data.customer.personType.id" is "NATURAL"
    And I check that "data.customer.questionnaires[0].questionnaireType" is not null
    And I check that "data.customer.questionnaires[0].residenceCountry.id" is not null
    And I check that "data.customer.questionnaires[0].indicatorType.id" is not null
    And I check that "data.customer.questionnaires[0].country.id" is not null
    And I check that "data.customer.questionnaires[0].bank.id" is not null
    And I check that "data.customer.questionnaires[0].status.id" is not null
    And I check that "data.customer.questionnaires[0].status.calculationDate" is not null
    And I check that "data.customer.questionnaires[0].classificationType.id" is not null
    And I check that "data.customer.questionnaires[0].evidenceType.id" is not null
    And I check that "data.customer.questionnaires[0].disclaimerType.id" is not null
    And I check that "data.customer.questionnaires" is a non empty list
    And I check that "data.customer.status" is not null
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_delete.json" and "customerId" with value "GL1000000000001"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT215-01-ZZ" with data "config/KBTQT215.json" and "customerId" with value "GL1000000000001"
    Then TRX return 200 errorCode
    
  @HappyPath @With_Fatca
  Scenario: [200] 04 - Basic information customer LegalPerson with FATCA
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT210-01-ZZ" with data "config/KBTQT210.json" and "id" with value "GL1000000000002" and "customerTypeId" with value "J"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_create.json" and "customerTaxIndicatorsEntity.customerId" with value "GL1000000000002"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "GL1000000000002"
    Then TRX return 200 errorCode
    And I check that "data" is not null
    And I check that "data.customer" is not null
    And I check that "data.customer.personType" is not null
    And I check that "data.customer.personType.id" is not null
    And I check that "data.customer.personType.id" is "LEGAL"
    And I check that "data.customer.questionnaires[0].questionnaireType" is not null
    And I check that "data.customer.questionnaires[0].residenceCountry.id" is not null
    And I check that "data.customer.questionnaires[0].indicatorType.id" is not null
    And I check that "data.customer.questionnaires[0].country.id" is not null
    And I check that "data.customer.questionnaires[0].bank.id" is not null
    And I check that "data.customer.questionnaires" is a non empty list
    And I check that "data.customer.status" is not null
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_delete.json" and "customerId" with value "GL1000000000002"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT215-01-ZZ" with data "config/KBTQT215.json" and "customerId" with value "GL1000000000002"
    Then TRX return 200 errorCode
    
  @HappyPath @With_Fatca
  Scenario: [200] 05 - Basic information customer with FATCA (only mandatory fields in FATCA)
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT210-01-ZZ" with data "config/KBTQT210.json" and "id" with value "GL1000000000003" and "customerTypeId" with value "J"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_create_only_mandatory.json" and "customerTaxIndicatorsEntity.customerId" with value "GL1000000000003"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "GL1000000000003"
    Then TRX return 200 errorCode
    And I check that "data" is not null
    And I check that "data.customer" is not null
    And I check that "data.customer.personType" is not null
    And I check that "data.customer.personType.id" is not null
    And I check that "data.customer.questionnaires[0].questionnaireType" is not null
    And I check that "data.customer.questionnaires[0].residenceCountry.id" is not null
    And I check that "data.customer.questionnaires[0].indicatorType.id" is not null
    And I check that "data.customer.questionnaires[0].country.id" is not null
    And I check that "data.customer.questionnaires[0].bank.id" is not null
    And I check that "data.customer.questionnaires" is a non empty list
    And I check that "data.customer.status" is not null
    When Execute TRX "KBTQT155-01-ZZ" with data "config/KBTQT155_Fatca_delete.json" and "customerId" with value "GL1000000000003"
    Then TRX return 200 errorCode
    When Execute TRX "KBTQT215-01-ZZ" with data "config/KBTQT215.json" and "customerId" with value "GL1000000000003"
    Then TRX return 200 errorCode

  @MANDATORY_PARAMETERS @Without_Fatca
  Scenario: [409-01429000] 06 - Error in input parameters
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value ""
    Then TRX return 409 errorCode
    And I check that "messages[0].code" is "01429000"
    And I check that "messages[0].type" is "ERROR"

  @NO_DATA_FOUND @Without_Fatca
  Scenario: [409-01429036] 07 - Error customer does not exist
  	When Use tag "kbtq_customerLogin" into data manager
    When Execute TRX "KBTQT272-01-ZZ" with data "config/KBTQT272.json" and "customerId" with value "NOEXISTE"
    Then TRX return 409 errorCode
    And I check that "messages[0].code" is "01429036"
    And I check that "messages[0].type" is "ERROR"
