package de.cronn.liquibase.ext.postgres;

import liquibase.change.ChangeMetaData;
import liquibase.change.DatabaseChange;
import liquibase.change.DatabaseChangeProperty;
import liquibase.database.Database;
import liquibase.exception.ValidationErrors;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawParameterizedSqlStatement;

/**
 * Renames a single value of an existing Postgres enum type using {@code alter type ... rename
 * value}. The names are inserted into the SQL verbatim and are not escaped.
 *
 * {@snippet lang="xml" :
 * <ext:renamePostgresEnumValue enumTypeName="color" oldValue="BLACK" newValue="KEY"/>
 * }
 */
@DatabaseChange(
    name = "renamePostgresEnumValue",
    description = "Renames an enum value of an existing Postgres enum type",
    priority = ChangeMetaData.PRIORITY_DEFAULT)
public class RenamePostgresEnumValueChange extends AbstractPostgresEnumChange {

  private String enumTypeName;
  private String oldValue;
  private String newValue;

  /**
   * Creates an empty change, e.g. for the Liquibase changelog parser. {@link #setEnumTypeName},
   * {@link #setOldValue} and {@link #setNewValue} must be called before the change is valid.
   */
  public RenamePostgresEnumValueChange() {}

  @Override
  public ValidationErrors validate(Database database) {
    ValidationErrors validationErrors = super.validate(database);
    validationErrors.checkRequiredField("enumTypeName", enumTypeName);
    validationErrors.checkRequiredField("oldValue", oldValue);
    validationErrors.checkRequiredField("newValue", newValue);
    return validationErrors;
  }

  /** {@return the name of the enum type that contains the value, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The name of the enum type", exampleValue = "color")
  public String getEnumTypeName() {
    return enumTypeName;
  }

  /**
   * Sets the name of the enum type that contains the value.
   *
   * @param enumTypeName the name of the enum type that contains the value
   */
  public void setEnumTypeName(String enumTypeName) {
    this.enumTypeName = enumTypeName;
  }

  /** {@return the current value, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The old value of the enum type", exampleValue = "REED")
  public String getOldValue() {
    return oldValue;
  }

  /**
   * Sets the current value.
   *
   * @param oldValue the current value; it must exist in the enum type
   */
  public void setOldValue(String oldValue) {
    this.oldValue = oldValue;
  }

  /** {@return the value the old value is renamed to, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The new value of the enum type", exampleValue = "RED")
  public String getNewValue() {
    return newValue;
  }

  /**
   * Sets the new value.
   *
   * @param newValue the new value; it must not exist in the enum type yet
   */
  public void setNewValue(String newValue) {
    this.newValue = newValue;
  }

  @Override
  public String getConfirmationMessage() {
    return "Renamed value of enum type %s from %s to %s"
        .formatted(getEnumTypeName(), getOldValue(), getNewValue());
  }

  @Override
  public SqlStatement[] generateStatements(Database database) {
    return new SqlStatement[] {
      new RawParameterizedSqlStatement(
          "alter type %s rename value '%s' to '%s'".formatted(enumTypeName, oldValue, newValue))
    };
  }
}
