package org.openapitools.openapidiff.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openapitools.openapidiff.core.TestUtils.assertOpenApiAreEquals;
import static org.openapitools.openapidiff.core.TestUtils.assertOpenApiBackwardIncompatible;
import static org.openapitools.openapidiff.core.TestUtils.assertSpecUnchanged;

import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.openapitools.openapidiff.core.model.ChangedOpenApi;
import org.openapitools.openapidiff.core.output.ConsoleRender;

public class CyclicComposedSchemaTest {
  private final String CYCLIC_OLD = "cyclic_composed_1.yaml";
  private final String CYCLIC_NEW = "cyclic_composed_2.yaml";
  private final String DEEP_OLD = "cyclic_composed_deep_1.yaml";
  private final String DEEP_NEW = "cyclic_composed_deep_2.yaml";
  private final String SIBLINGS_OLD = "cyclic_composed_siblings_1.yaml";
  private final String SIBLINGS_NEW = "cyclic_composed_siblings_2.yaml";

  @Test
  public void testCyclicComposedSchemaAgainstItself() {
    assertOpenApiAreEquals(CYCLIC_OLD, CYCLIC_OLD);
  }

  @Test
  public void testChangeInsideCyclicComposedSchema() {
    assertOpenApiBackwardIncompatible(CYCLIC_OLD, CYCLIC_NEW);
  }

  @Test
  public void testDeepAcyclicComposedChainUnchanged() {
    assertSpecUnchanged(DEEP_OLD, DEEP_OLD);
  }

  @Test
  public void testChangeAtBottomOfDeepAcyclicComposedChain() {
    assertOpenApiBackwardIncompatible(DEEP_OLD, DEEP_NEW);
  }

  @Test
  public void testSiblingBranchesRevisitingSameMergedPair() {
    assertOpenApiBackwardIncompatible(SIBLINGS_OLD, SIBLINGS_NEW);
  }

  @Test
  public void testChangeDetectedInSecondSiblingBranch() {
    ChangedOpenApi diff = OpenApiCompare.fromLocations(SIBLINGS_OLD, SIBLINGS_NEW);
    assertThat(diff.isCompatible()).isFalse();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    new ConsoleRender().render(diff, new java.io.OutputStreamWriter(outputStream));
    // The same merged pair is revisited by the `second` sibling property; a
    // globally retained pair cache would suppress the change reported there.
    assertThat(outputStream.toString())
        .contains("Changed property type: first.")
        .contains("Changed property type: second.")
        .contains("Changed property type");
  }
}
