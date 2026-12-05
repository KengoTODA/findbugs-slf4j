package jp.skypencil.findbugs.slf4j;

import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.umd.cs.findbugs.classfile.CheckedAnalysisException;
import edu.umd.cs.findbugs.classfile.ClassDescriptor;
import edu.umd.cs.findbugs.classfile.Global;
import edu.umd.cs.findbugs.classfile.IAnalysisCache;
import java.lang.reflect.Proxy;
import org.apache.bcel.classfile.ClassFormatException;
import org.junit.jupiter.api.Test;

public class IllegalPassedClassDetectorTest {
  @Test
  public void testFindClass() {
    // SpotBugs 4.10 loads classes through the thread-local analysis cache. Other tests in this
    // JVM clear that cache, and Repository.lookupClass then throws NullPointerException instead of
    // ClassNotFoundException. Install a cache that reports the class as missing so this assertion
    // does not depend on test order.
    IAnalysisCache previous = Global.getAnalysisCache();
    Global.setAnalysisCacheForCurrentThread(missingClassCache());
    try {
      IllegalPassedClassDetector detector = new IllegalPassedClassDetector(null);
      assertThrows(
          ClassFormatException.class,
          () -> {
            detector.findClass("pkg/ClassThatDoesNotExist");
          });
    } finally {
      if (previous == null) {
        Global.removeAnalysisCacheForCurrentThread();
      } else {
        Global.setAnalysisCacheForCurrentThread(previous);
      }
    }
  }

  private static IAnalysisCache missingClassCache() {
    return (IAnalysisCache)
        Proxy.newProxyInstance(
            IAnalysisCache.class.getClassLoader(),
            new Class<?>[] {IAnalysisCache.class},
            (proxy, method, args) -> {
              if ("getClassAnalysis".equals(method.getName()) && args != null && args.length == 2) {
                ClassDescriptor descriptor = (ClassDescriptor) args[1];
                throw new CheckedAnalysisException(descriptor.toString());
              }
              return defaultValue(method.getReturnType());
            });
  }

  private static Object defaultValue(Class<?> returnType) {
    if (returnType == boolean.class) {
      return false;
    }
    if (returnType == int.class) {
      return 0;
    }
    if (returnType == long.class) {
      return 0L;
    }
    return null;
  }
}
