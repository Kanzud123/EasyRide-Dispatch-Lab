package easyride;


import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import org.junit.jupiter.api.Test;
import javax.tools.*;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureTest {
    /** Parse Java syntax: comments, SQL strings and Optional.ifPresent are not false positives. */
    private List<String> forbiddenBranches(Iterable<? extends JavaFileObject> sources) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Run with a JDK 17+, not a JRE.");
        JavacTask task = (JavacTask) compiler.getTask(null, null, null, List.of("-proc:none"), null, sources);
        List<String> violations = new ArrayList<>();
        for (CompilationUnitTree unit : task.parse()) {
            new TreeScanner<Void, Void>() {
                private void reject(String kind) { violations.add(unit.getSourceFile().getName() + ": " + kind); }
                @Override public Void visitIf(IfTree node, Void unused) { reject("conditional statement"); return super.visitIf(node, unused); }
                @Override public Void visitConditionalExpression(ConditionalExpressionTree node, Void unused) { reject("ternary"); return super.visitConditionalExpression(node, unused); }
                @Override public Void visitSwitch(SwitchTree node, Void unused) { reject("switch statement"); return super.visitSwitch(node, unused); }
                @Override public Void visitSwitchExpression(SwitchExpressionTree node, Void unused) { reject("switch expression"); return super.visitSwitchExpression(node, unused); }
            }.scan(unit, null);
        }
        return violations;
    }
    @Test void allProjectJavaSourcesContainNoConditionalStatementsTernariesOrSwitches() throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler(); assertNotNull(compiler);
        try (var paths = Files.walk(Path.of("src")); var manager = compiler.getStandardFileManager(null, null, null)) {
            var files = paths.filter(p -> p.toString().endsWith(".java")).toList();
            assertFalse(files.isEmpty(), "Run tests from the project root.");
            assertEquals(List.of(), forbiddenBranches(manager.getJavaFileObjectsFromPaths(files)));
        }
    }
    @Test void architectureGuardActuallyDetectsForbiddenSyntax() throws Exception {
        var fixture = new SimpleJavaFileObject(java.net.URI.create("string:///Example.java"), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return "class Example { int f(int x) { if(x>0) return x>1?1:2; else return switch(x){default -> 0;}; } }";
            }
        };
        assertEquals(3, forbiddenBranches(List.of(fixture)).size());
    }
    @Test void dependencyDirectionKeepsCoreIndependentOfSwingAndJdbc() throws Exception {
        for (String layer : List.of("domain", "matching", "fare", "state", "port", "application", "auth")) {
            try (var files = Files.walk(Path.of("src/main/java/easyride", layer))) {
                for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String source = Files.readString(file);
                    assertFalse(source.contains("import javax.swing") || source.contains("import java.sql")
                            || source.contains("import easyride.storage") || source.contains("import easyride.ui"), file.toString());
                }
            }
        }
    }
}
