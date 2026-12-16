import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.DocTrees;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePathScanner;

/** Checks source API coverage without resolving Minecraft classes or adding build tools to the mod JAR. */
public final class VerifyApiDocumentation {

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath();
        List<Path> sources;

        try (var paths = Files.walk(root)) {
            sources = paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<String> missing = new ArrayList<>();
        int[] declarations = {0};

        try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, files, diagnostics,
                List.of("-proc:none", "-source", "8", "-Xlint:-options"), null,
                files.getJavaFileObjectsFromPaths(sources));
            DocTrees docs = DocTrees.instance(task);

            for (CompilationUnitTree unit : task.parse()) {
                new TreePathScanner<Void, Boolean>() {
                    @Override
                    public Void visitClass(ClassTree type, Boolean parentVisible) {
                        boolean visible = !Boolean.FALSE.equals(parentVisible)
                            && !type.getSimpleName().toString().isEmpty()
                            && exposed(type.getModifiers().getFlags());

                        if (visible) check(type);
                        return super.visitClass(type, visible);
                    }

                    @Override
                    public Void visitMethod(MethodTree method, Boolean visible) {
                        boolean inherited = method.getModifiers().getAnnotations().stream()
                            .anyMatch(annotation -> annotation.getAnnotationType().toString().equals("Override"));

                        if (Boolean.TRUE.equals(visible) && !inherited && (exposed(method.getModifiers().getFlags()) || inInterface())) {
                            check(method);
                        }

                        // Local/anonymous implementation details are not exported API.
                        return null;
                    }

                    @Override
                    public Void visitVariable(VariableTree field, Boolean visible) {
                        if (Boolean.TRUE.equals(visible) && (exposed(field.getModifiers().getFlags()) || inInterface())) {
                            check(field);
                        }

                        return null;
                    }

                    private boolean inInterface() {
                        return getCurrentPath().getParentPath().getLeaf().getKind() == Tree.Kind.INTERFACE;
                    }

                    private void check(Tree declaration) {
                        declarations[0]++;

                        if (docs.getDocCommentTree(getCurrentPath()) == null
                                || docs.getDocCommentTree(getCurrentPath()).toString().trim().isEmpty()) {
                            long line = unit.getLineMap().getLineNumber(docs.getSourcePositions().getStartPosition(unit, declaration));
                            missing.add(root.relativize(Path.of(unit.getSourceFile().toUri())) + ":" + line);
                        }
                    }
                }.scan(unit, null);
            }
        }

        for (Diagnostic<?> diagnostic : diagnostics.getDiagnostics()) {
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) throw new IllegalStateException(diagnostic.toString());
        }

        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing API Javadocs:\n" + String.join("\n", missing));
        }

        System.out.println("Documented " + declarations[0] + " public/protected declarations in " + sources.size()
            + " sources. Overrides inherit their parent contracts; Javadoc validates links and markup.");
    }

    private static boolean exposed(java.util.Set<Modifier> modifiers) {
        return modifiers.contains(Modifier.PUBLIC) || modifiers.contains(Modifier.PROTECTED);
    }
}
