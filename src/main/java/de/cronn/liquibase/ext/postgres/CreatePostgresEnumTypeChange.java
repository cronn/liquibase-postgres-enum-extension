package de.cronn.liquibase.ext.postgres;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import liquibase.change.ChangeMetaData;
import liquibase.change.DatabaseChange;
import liquibase.change.DatabaseChangeProperty;
import liquibase.database.Database;
import liquibase.exception.ValidationErrors;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawParameterizedSqlStatement;

/**
 * Creates a Postgres enum type.
 *
 * <p>Besides the type itself, implicit casts from and to {@code varchar} are created, so that enum
 * columns can be used with string parameters and comparisons without explicit casts. The names are
 * inserted into the SQL verbatim and are not escaped.
 *
 * {@snippet lang="xml" :
 * <ext:createPostgresEnumType name="color" values="RED, GREEN, BLUE"/>
 * }
 */
@DatabaseChange(
    name = "createPostgresEnumType",
    description = "Creates a Postgres enum type",
    priority = ChangeMetaData.PRIORITY_DEFAULT)
public class CreatePostgresEnumTypeChange extends AbstractPostgresEnumChange {

  private String name;
  private List<String> values = new ArrayList<>();

  /**
   * Creates an empty change, e.g. for the Liquibase changelog parser. {@link #setName} and {@link
   * #setValues} must be called before the change is valid.
   */
  public CreatePostgresEnumTypeChange() {}

  /**
   * Creates a change that is ready to be applied.
   *
   * @param name the name of the enum type to create
   * @param values the enum values; their order defines the sort order of the type
   */
  public CreatePostgresEnumTypeChange(String name, List<String> values) {
    this.name = name;
    this.values = values;
  }

  @Override
  public ValidationErrors validate(Database database) {
    ValidationErrors validationErrors = super.validate(database);
    validationErrors.checkRequiredField("name", name);
    validationErrors.checkRequiredField("values", values);
    return validationErrors;
  }

  /** {@return the name of the enum type, {@code null} if not set} */
  @DatabaseChangeProperty(description = "The name of the enum type", exampleValue = "color")
  public String getName() {
    return name;
  }

  /**
   * Sets the name of the enum type to create.
   *
   * @param name the name of the enum type to create
   */
  public void setName(String name) {
    this.name = name;
  }

  /** {@return the enum values as a comma-separated string} */
  @DatabaseChangeProperty(
      description = "The comma-separated list of values of the enum type",
      exampleValue = "red, green, blue")
  public String getValues() {
    return String.join(", ", values);
  }

  /**
   * Sets the enum values from a comma-separated string.
   *
   * @param values comma-separated enum values; whitespace around each value is ignored
   */
  public void setValues(String values) {
    this.values = splitListOfValues(values);
  }

  @Override
  public String getConfirmationMessage() {
    return "Created enum type %s".formatted(getName());
  }

  @Override
  public SqlStatement[] generateStatements(Database database) {
    String valuesForSql =
        values.stream().map(value -> "'" + value + "'").collect(Collectors.joining(", "));
    return new SqlStatement[] {
      new RawParameterizedSqlStatement("create type %s as enum (%s)".formatted(name, valuesForSql)),
      new RawParameterizedSqlStatement(
          "create cast (varchar as %s) with inout as implicit".formatted(name)),
      new RawParameterizedSqlStatement(
          "create cast (%s as varchar) with inout as implicit".formatted(name))
    };
  }
}
