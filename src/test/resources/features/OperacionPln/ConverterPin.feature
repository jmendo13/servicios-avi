
@ConvertirPin
Feature: Probar encriptación del PIN

  Scenario Outline: Validar encriptación con diferentes valores
    Given pruebo la encriptación del pin "<pin>"

    Examples:
      | pin   |
      | 1212  |
      | 4321  |
      | 9999  |
