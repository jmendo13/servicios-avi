
@TransferPlin
Feature: Flujo completo con token y transferencia Plin


  Scenario Outline: Ejecutar transferencia Plin con PIN encriptado
    Given que configuro los headers y body para la autenticación
    When hago un POST al endpoint "/security/v1/oauth/token"
    Then el status code debe ser 200
    And el response debe contener "access_token"
    When hago un POST al endpoint de transferencia Plin con origen "<origin>", destino "<value>", nombre "<firstName>", apellido "<lastName>", monto <amount> y pin "<pin>"
    Then el status code debe ser 200
    And imprimo el response de la transferencia

    Examples:
      | origin      | value        | firstName | lastName | amount | pin   |
      | 51998678485 | 5199999991   | GABRIELA  | MORALES  | 7      | 1597  |

