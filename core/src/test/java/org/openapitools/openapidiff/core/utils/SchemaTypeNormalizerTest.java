package org.openapitools.openapidiff.core.utils;

import static org.openapitools.openapidiff.core.TestUtils.assertSpecUnchanged;

import org.junit.jupiter.api.Test;

/**
 * Header Objects may carry their schema under {@code content} instead of {@code schema}. The two
 * specs below are identical except for the {@code openapi} version field (3.0.1 vs 3.1.0); the
 * parser represents the {@code type} keyword differently for the two versions, so content-backed
 * header schemas must be normalized as well or the identical headers are reported as type changes.
 */
public class SchemaTypeNormalizerTest {

  private final String OAS_30_SPEC = "issue-858-header-content-1.json";
  private final String OAS_31_SPEC = "issue-858-header-content-2.json";

  @Test
  public void headerSchemaAndHeaderContentSchemasAreNormalized30To31() {
    assertSpecUnchanged(OAS_30_SPEC, OAS_31_SPEC);
  }

  @Test
  public void headerSchemaAndHeaderContentSchemasAreNormalized31To30() {
    assertSpecUnchanged(OAS_31_SPEC, OAS_30_SPEC);
  }
}
