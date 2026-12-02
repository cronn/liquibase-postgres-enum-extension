package de.cronn.liquibase.ext.postgres;

import liquibase.change.ChangeMetaData;
import liquibase.change.DatabaseChange;
import liquibase.change.DatabaseChangeProperty;
import liquibase.database.Database;
import liquibase.exception.ValidationErrors;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawParameterizedSqlStatement;

/**
 * Drops a Postgres enum type together with the implicit {@code varchar} casts created by {@link
 * CreatePostgresEnumTypeChange}.
 *
 * <p>Fails if columns still use the type. The name is inserted into the SQL verbatim and is not
 * escaped.
 *
 * {@snippet lang="xml" :
 * <ext:dropPostgresEnumType name="color"/>
 * }
 */
@DatabaseChange(
    name = "dropPostgresEnumType",
    description = "Drops a Postgres enum type",
    priority = ChangeMetaData.PRIORITY_DEFAULT)
public class DropPostgresEnumTypeChange extends AbstractPostgresEnumChange {

  private String name;

  /**
   * Creates an empty change, e.g. for the Liquibase changelog parser. {@link #setName} must be
   * called before the change is valid.
   */
  public DropPostgresEnumTypeChange() {}

  /**
   * Creates a change that is ready to be applied.
   *
   * @param name the name of the enum type to drop
   */
  public DropPostgresEnumTypeChange(String name) {
    this.name = name;
  }

  @Override
  public ValidationErrors validate(Database database) {
    ValidationErrors validationErrors = super.validate(database);
    validationErrors.checkRequiredField("name", name);
    return validationErrors;
  }

  /**
   * Sets the name of the enum type to drop.
   *
   * @param name the name of the enum type to drop
   */
  public void setName(String name) {
    this.name = name;
  }

  /** {@return the name of the enum type to drop, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The name of the enum type", exampleValue = "color")
  public String getName() {
    return name;
  }

  @Override
  public String getConfirmationMessage() {
    return "Dropped enum type %s".formatted(getName());
  }

  @Override
  public SqlStatement[] generateStatements(Database database) {
    return new SqlStatement[] {
      new RawParameterizedSqlStatement("drop cast (varchar as %s)".formatted(name)),
      new RawParameterizedSqlStatement("drop cast (%s as varchar)".formatted(name)),
      new RawParameterizedSqlStatement("drop type %s".formatted(name))
    };
  }
}
