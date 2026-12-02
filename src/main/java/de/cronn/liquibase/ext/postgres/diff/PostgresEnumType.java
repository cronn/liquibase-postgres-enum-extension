package de.cronn.liquibase.ext.postgres.diff;

import java.util.List;
import liquibase.structure.AbstractDatabaseObject;
import liquibase.structure.DatabaseObject;
import liquibase.structure.core.Schema;

/**
 * Database object representing a Postgres enum type in a snapshot or diff. The attributes {@code
 * name}, {@code schema} and {@code values} are filled by {@link PostgresEnumTypeSnapshotGenerator}.
 */
public class PostgresEnumType extends AbstractDatabaseObject {

  /** Creates an empty object; the attributes are set by the snapshot generator. */
  public PostgresEnumType() {}

  @Override
  public DatabaseObject[] getContainingObjects() {
    return null;
  }

  @Override
  public String getName() {
    return this.getAttribute("name", String.class);
  }

  @Override
  public DatabaseObject setName(String name) {
    this.setAttribute("name", name);
    return this;
  }

  /**
   * Sets the schema that contains the enum type.
   *
   * @param schema the schema that contains the enum type
   */
  public void setSchema(Schema schema) {
    this.setAttribute("schema", schema);
  }

  @Override
  public Schema getSchema() {
    return this.getAttribute("schema", Schema.class);
  }

  void setValues(List<String> values) {
    this.setAttribute("values", values);
  }
}
