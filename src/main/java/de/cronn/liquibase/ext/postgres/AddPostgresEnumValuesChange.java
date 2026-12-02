package de.cronn.liquibase.ext.postgres;

import java.util.List;
import liquibase.change.ChangeMetaData;
import liquibase.change.DatabaseChange;
import liquibase.change.DatabaseChangeProperty;
import liquibase.database.Database;
import liquibase.exception.ValidationErrors;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawParameterizedSqlStatement;

/**
 * Adds values to an existing Postgres enum type using {@code alter type ... add value}.
 *
 * <p>Values can only be appended, existing values are never removed or reordered. Use {@link
 * ModifyPostgresEnumTypeChange} to remove values. The names are inserted into the SQL verbatim and
 * are not escaped.
 *
 * {@snippet lang="xml" :
 * <ext:addPostgresEnumValues enumTypeName="color" valuesToAdd="BLACK, WHITE"/>
 * }
 */
@DatabaseChange(
    name = "addPostgresEnumValues",
    description = "Adds enum values to an existing Postgres enum type",
    priority = ChangeMetaData.PRIORITY_DEFAULT)
public class AddPostgresEnumValuesChange extends AbstractPostgresEnumChange {

  private String enumTypeName;
  private List<String> valuesToAdd;

  /**
   * Creates an empty change, e.g. for the Liquibase changelog parser. {@link #setEnumTypeName} and
   * {@link #setValuesToAdd} must be called before the change is valid.
   */
  public AddPostgresEnumValuesChange() {}

  /**
   * Creates a change that is ready to be applied.
   *
   * @param enumTypeName the name of the existing enum type
   * @param valuesToAdd the values to add, in the order they are added
   */
  public AddPostgresEnumValuesChange(String enumTypeName, List<String> valuesToAdd) {
    this.enumTypeName = enumTypeName;
    this.valuesToAdd = valuesToAdd;
  }

  @Override
  public ValidationErrors validate(Database database) {
    ValidationErrors validationErrors = super.validate(database);
    validationErrors.checkRequiredField("enumTypeName", enumTypeName);
    validationErrors.checkRequiredField("valuesToAdd", valuesToAdd);
    return validationErrors;
  }

  /** {@return the name of the enum type to extend, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The name of the enum type", exampleValue = "color")
  public String getEnumTypeName() {
    return enumTypeName;
  }

  /**
   * Sets the name of the enum type to extend.
   *
   * @param enumTypeName the name of the enum type to extend
   */
  public void setEnumTypeName(String enumTypeName) {
    this.enumTypeName = enumTypeName;
  }

  /**
   * {@return the values to add as a comma-separated string}
   *
   * @throws NullPointerException if no values have been set
   */
  @DatabaseChangeProperty(
      description = "The comma-separated list of new values of the enum type",
      exampleValue = "RED, GREEN")
  public String getValuesToAdd() {
    return String.join(", ", valuesToAdd);
  }

  /**
   * Sets the values to add from a comma-separated string.
   *
   * @param valuesToAdd comma-separated values to add; whitespace around each value is ignored
   */
  public void setValuesToAdd(String valuesToAdd) {
    this.valuesToAdd = splitListOfValues(valuesToAdd);
  }

  @Override
  public String getConfirmationMessage() {
    return "Added value %s to enum %s".formatted(getValuesToAdd(), getEnumTypeName());
  }

  @Override
  public SqlStatement[] generateStatements(Database database) {
    return valuesToAdd.stream()
        .map(valueToAdd ->
            new RawParameterizedSqlStatement(
                "alter type %s add value '%s'".formatted(enumTypeName, valueToAdd)))
        .toArray(SqlStatement[]::new);
  }
}
