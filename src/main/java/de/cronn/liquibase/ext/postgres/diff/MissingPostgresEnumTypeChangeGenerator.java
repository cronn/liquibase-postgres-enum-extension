package de.cronn.liquibase.ext.postgres.diff;

import de.cronn.liquibase.ext.postgres.CreatePostgresEnumTypeChange;
import java.util.List;
import liquibase.change.Change;
import liquibase.database.Database;
import liquibase.diff.output.DiffOutputControl;
import liquibase.diff.output.changelog.ChangeGeneratorChain;
import liquibase.diff.output.changelog.MissingObjectChangeGenerator;
import liquibase.structure.DatabaseObject;

/**
 * Generates a {@link CreatePostgresEnumTypeChange} for an enum type that exists only in the
 * reference database.
 */
public class MissingPostgresEnumTypeChangeGenerator extends AbstractPostgresEnumTypeChangeGenerator
    implements MissingObjectChangeGenerator {

  /** Creates the generator; Liquibase instantiates it through the service loader. */
  public MissingPostgresEnumTypeChangeGenerator() {}

  @Override
  public Change[] fixMissing(
      DatabaseObject missingObject,
      DiffOutputControl control,
      Database referenceDatabase,
      Database comparisonDatabase,
      ChangeGeneratorChain chain) {
    String name = missingObject.getName();
    @SuppressWarnings("unchecked")
    List<String> values = missingObject.getAttribute("values", List.class);
    return new Change[] {new CreatePostgresEnumTypeChange(name, values)};
  }
}
