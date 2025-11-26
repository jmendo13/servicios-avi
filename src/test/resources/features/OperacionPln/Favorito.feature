@FavoriteContacto
Feature: Flujo completo con token y afiliación Plin
  Scenario Outline: Obtener token y validar afiliación Plin por alias
    Given que configuro los headers y body para la autenticación
    When hago un POST al endpoint "/security/v1/oauth/token"
    Then el status code debe ser 200
    And el response debe contener "access_token"
    When hago un POST al endpoint de afiliación Plin con origen "<origin>", tipo "<type>" y valor "<value>"
    Then el status code debe ser 200
    And imprimo y capturo el response completo

    Examples:
      | origin      | type           | value    |
      | 51998678485 | FAVORITE_ALIAS | jose     |
      | 51998678485 | FAVORITE_ALIAS | José ibk |
