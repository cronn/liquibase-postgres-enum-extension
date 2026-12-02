package de.cronn.liquibase.ext.postgres;

import java.util.Arrays;
import java.util.List;
import liquibase.change.AbstractChange;
import liquibase.database.Database;
import liquibase.database.core.PostgresDatabase;

/** Common base of the Postgres enum changes: restricts them to PostgreSQL databases. */
abstract class AbstractPostgresEnumChange extends AbstractChange {

  /**
   * Splits a comma-separated value list as used in the changelog attributes.
   *
   * @param valuesToAdd comma-separated values; surrounding whitespace of each value is removed
   * @return the trimmed values in their original order
   */
  protected static List<String> splitListOfValues(String valuesToAdd) {
    return Arrays.stream(valuesToAdd.split(",")).map(String::trim).toList();
  }

  @Override
  public boolean supports(Database database) {
    return database instanceof PostgresDatabase && super.supports(database);
  }
}
