package jp.skypencil.findbugs.slf4j;

import java.util.Collections;
import org.junit.jupiter.api.Test;

public class Issue37Test {
  @Test
  public void testToFindIllegalArgumentException() {
    // SpotBugs dropped SBSC_USE_STRINGBUFFER_CONCATENATION. This still checks that
    // analyzing a string-concatenation loop does not abort the build (issue 37).
    new XmlParser().expect(pkg.Issue37.class, Collections.emptyMap());
  }
}
