package de.cronn.liquibase.ext.postgres.diff;

import liquibase.database.Database;
import liquibase.diff.output.changelog.AbstractChangeGenerator;
import liquibase.structure.DatabaseObject;

/**
 * Base class of the change generators for {@link PostgresEnumType}. It only applies to Postgres
 * enum types and declares no ordering constraints relative to other object types.
 */
public abstract class AbstractPostgresEnumTypeChangeGenerator extends AbstractChangeGenerator {

  /** Creates the generator; Liquibase instantiates it through the service loader. */
  public AbstractPostgresEnumTypeChangeGenerator() {}

  @Override
  public int getPriority(Class<? extends DatabaseObject> objectType, Database database) {
    if (PostgresEnumType.class.isAssignableFrom(objectType)) {
      return PRIORITY_DEFAULT;
    }
    return PRIORITY_NONE;
  }

  @Override
  @SuppressWarnings({"rawtypes", "unchecked"})
  public Class<? extends DatabaseObject>[] runAfterTypes() {
    return new Class[0];
  }

  @Override
  @SuppressWarnings({"rawtypes", "unchecked"})
  public Class<? extends DatabaseObject>[] runBeforeTypes() {
    return new Class[0];
  }
}
