@BilleteraPlin
Feature: Flujo completo con token y afiliación
  Scenario Outline: Obtener token y usarlo en servicio de billetera
    Given que configuro los headers y body para la autenticación
    When hago un POST al endpoint "/security/v1/oauth/token"
    Then el status code debe ser 200
    And el response debe contener "access_token"
    When hago un POST al endpoint de billetera plin con cel origen "<origin>" y valor de cel destino "<value>"
    Then el status code debe ser 200

    Examples:
      | origin      | value       |
      | 51995000052 | 51974646632 |
