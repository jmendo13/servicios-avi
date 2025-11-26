
@TokenPlin
Feature: Autenticación API
  Scenario: Obtener token de autenticación
    Given que configuro los headers y body para la autenticación
    When hago un POST al endpoint "/security/v1/oauth/token"
    Then el status code debe ser 200
    And el response debe contener "access_token"
