package de.cronn.liquibase.ext.postgres;

import liquibase.change.ChangeMetaData;
import liquibase.change.DatabaseChange;
import liquibase.change.DatabaseChangeProperty;
import liquibase.database.Database;
import liquibase.exception.ValidationErrors;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawParameterizedSqlStatement;

/**
 * Renames a Postgres enum type. The names are inserted into the SQL verbatim and are not escaped.
 *
 * <p>The implicit {@code varchar} casts created by {@link CreatePostgresEnumTypeChange} are not
 * touched.
 *
 * {@snippet lang="xml" :
 * <ext:renamePostgresEnumType oldName="colour" newName="color"/>
 * }
 */
@DatabaseChange(
    name = "renamePostgresEnumType",
    description = "Renames a Postgres enum type",
    priority = ChangeMetaData.PRIORITY_DEFAULT)
public class RenamePostgresEnumTypeChange extends AbstractPostgresEnumChange {

  private String oldName;
  private String newName;

  /**
   * Creates an empty change, e.g. for the Liquibase changelog parser. {@link #setOldName} and
   * {@link #setNewName} must be called before the change is valid.
   */
  public RenamePostgresEnumTypeChange() {}

  @Override
  public ValidationErrors validate(Database database) {
    ValidationErrors validationErrors = super.validate(database);
    validationErrors.checkRequiredField("oldName", oldName);
    validationErrors.checkRequiredField("newName", newName);
    return validationErrors;
  }

  /** {@return the current name of the enum type, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The old name of the enum type", exampleValue = "colour")
  public String getOldName() {
    return oldName;
  }

  /**
   * Sets the current name of the enum type.
   *
   * @param oldName the current name of the enum type
   */
  public void setOldName(String oldName) {
    this.oldName = oldName;
  }

  /** {@return the name the enum type is renamed to, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The new name of the enum type", exampleValue = "color")
  public String getNewName() {
    return newName;
  }

  /**
   * Sets the name the enum type is renamed to.
   *
   * @param newName the name the enum type is renamed to
   */
  public void setNewName(String newName) {
    this.newName = newName;
  }

  @Override
  public String getConfirmationMessage() {
    return "Renamed enum type from %s to %s".formatted(getOldName(), getNewName());
  }

  @Override
  public SqlStatement[] generateStatements(Database database) {
    return new SqlStatement[] {
      new RawParameterizedSqlStatement("alter type %s rename to %s".formatted(oldName, newName))
    };
  }
}
