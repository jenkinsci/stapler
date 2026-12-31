package org.kohsuke.stapler.jsr269;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.karuslabs.elementary.Results;
import com.karuslabs.elementary.junit.JavacExtension;
import com.karuslabs.elementary.junit.annotations.Inline;
import com.karuslabs.elementary.junit.annotations.Options;
import com.karuslabs.elementary.junit.annotations.Processors;
import java.io.IOException;
import java.io.Writer;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JavacExtension.class)
@Options("-Werror")
@Processors(QueryParameterAnnotationProcessor.class)
class QueryParameterAnnotationProcessorTest {

    @Inline(
            name = "some.pkg.Stuff",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "public class Stuff {",
                "  public void doOneThing(@QueryParameter String key) {}",
                "  public void doAnother(@QueryParameter(\"ignoredHere\") String name, @QueryParameter String address) {}",
                "}"
            })
    @Test
    void basicOutput(Results results) {
        Set<String> diagnostics = results.diagnostics.stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .collect(Collectors.toSet());
        assertEquals(
                Set.of("Generating some/pkg/Stuff/doOneThing.stapler", "Generating some/pkg/Stuff/doAnother.stapler"),
                diagnostics);
        assertEquals("key", Utils.getGeneratedResource(results.sources, "some/pkg/Stuff/doOneThing.stapler"));
        assertEquals("name,address", Utils.getGeneratedResource(results.sources, "some/pkg/Stuff/doAnother.stapler"));
    }

    @Inline(
            name = "some.pkg.Stuff",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "import org.kohsuke.stapler.StaplerRequest;",
                "import org.kohsuke.stapler.StaplerResponse;",
                "import org.kohsuke.stapler.StaplerRequest2;",
                "import org.kohsuke.stapler.StaplerResponse2;",
                "public class Stuff {",
                "  public void doBuild(StaplerRequest2 req, StaplerResponse2 rsp, @QueryParameter int delay) {}",
                "  @Deprecated",
                "  public void doBuild(StaplerRequest req, StaplerResponse rsp, @QueryParameter int delay) {}",
                "}"
            })
    @Test
    void deprecated(Results results) {
        Set<String> diagnostics = results.diagnostics.stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .collect(Collectors.toSet());
        assertEquals(Set.of("Generating some/pkg/Stuff/doBuild.stapler"), diagnostics);
        assertEquals("req,rsp,delay", Utils.getGeneratedResource(results.sources, "some/pkg/Stuff/doBuild.stapler"));
    }

    @Inline(
            name = "some.pkg.Api",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "public class Api {",
                "  public void doXml(@QueryParameter String xpath, @QueryParameter String wrapper) {}",
                "}"
            })
    @Inline(
            name = "some.pkg.RestrictedApi",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "public class RestrictedApi {",
                "  public void doXml(@QueryParameter String xpath, @QueryParameter String wrapper) {}",
                "}"
            })
    @Test
    void sameMethodNameInDifferentClasses(Results results) {
        Set<String> diagnostics = results.diagnostics.stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .collect(Collectors.toSet());
        assertEquals(
                Set.of("Generating some/pkg/Api/doXml.stapler", "Generating some/pkg/RestrictedApi/doXml.stapler"),
                diagnostics);
        assertEquals("xpath,wrapper", Utils.getGeneratedResource(results.sources, "some/pkg/Api/doXml.stapler"));
        assertEquals(
                "xpath,wrapper", Utils.getGeneratedResource(results.sources, "some/pkg/RestrictedApi/doXml.stapler"));
    }

    @Inline(
            name = "some.pkg.First",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "import org.kohsuke.stapler.StaplerRequest;",
                "import org.kohsuke.stapler.StaplerResponse;",
                "import org.kohsuke.stapler.StaplerRequest2;",
                "import org.kohsuke.stapler.StaplerResponse2;",
                "public class First {",
                "  public void doBuild(StaplerRequest2 req, StaplerResponse2 rsp, @QueryParameter int delay) {}",
                "  @Deprecated",
                "  public void doBuild(StaplerRequest req, StaplerResponse rsp, @QueryParameter int delay) {}",
                "}"
            })
    @Inline(
            name = "some.pkg.Second",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "import org.kohsuke.stapler.StaplerRequest;",
                "import org.kohsuke.stapler.StaplerResponse;",
                "import org.kohsuke.stapler.StaplerRequest2;",
                "import org.kohsuke.stapler.StaplerResponse2;",
                "public class Second {",
                "  public void doBuild(StaplerRequest2 req, StaplerResponse2 rsp, @QueryParameter int delay) {}",
                "  @Deprecated",
                "  public void doBuild(StaplerRequest req, StaplerResponse rsp, @QueryParameter int delay) {}",
                "}"
            })
    @Test
    void overloadedMethodsInMultipleClasses(Results results) {
        Set<String> diagnostics = results.diagnostics.stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .collect(Collectors.toSet());
        assertEquals(
                Set.of("Generating some/pkg/First/doBuild.stapler", "Generating some/pkg/Second/doBuild.stapler"),
                diagnostics);
        assertEquals("req,rsp,delay", Utils.getGeneratedResource(results.sources, "some/pkg/First/doBuild.stapler"));
        assertEquals("req,rsp,delay", Utils.getGeneratedResource(results.sources, "some/pkg/Second/doBuild.stapler"));
    }

    @Inline(
            name = "some.pkg.Stuff",
            source = {
                "package some.pkg;",
                "import org.kohsuke.stapler.QueryParameter;",
                "@org.kohsuke.stapler.jsr269.SourceGeneratingAnnotation",
                "public class Stuff {",
                "  public void doGraph(@QueryParameter int width, @QueryParameter int height) {}",
                "}"
            })
    @Processors(QueryParameterGeneratingProcessor.class)
    @Test
    void multipleRounds(Results results) {
        Set<String> diagnostics = results.diagnostics.stream()
                .map(d -> d.getMessage(Locale.ENGLISH))
                .collect(Collectors.toSet());
        assertEquals(
                Set.of("Generating some/pkg/Stuff/doGraph.stapler", "Generating some/pkg/StuffGen/doGraph.stapler"),
                diagnostics);
        assertEquals("width,height", Utils.getGeneratedResource(results.sources, "some/pkg/Stuff/doGraph.stapler"));
        assertEquals("width,height", Utils.getGeneratedResource(results.sources, "some/pkg/StuffGen/doGraph.stapler"));
    }

    @SupportedAnnotationTypes("org.kohsuke.stapler.jsr269.SourceGeneratingAnnotation")
    public static class QueryParameterGeneratingProcessor extends AbstractProcessor {
        @Override
        public SourceVersion getSupportedSourceVersion() {
            return SourceVersion.latest();
        }

        @Override
        public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
            if (roundEnv.processingOver()) {
                return false;
            }
            for (Element e : roundEnv.getElementsAnnotatedWith(SourceGeneratingAnnotation.class)) {
                TypeElement te = (TypeElement) e;
                try {
                    JavaFileObject f = processingEnv.getFiler().createSourceFile(te.getQualifiedName() + "Gen", te);
                    try (Writer w = f.openWriter()) {
                        w.write("package "
                                + processingEnv
                                        .getElementUtils()
                                        .getPackageOf(te)
                                        .getQualifiedName() + ";\n");
                        w.write("import org.kohsuke.stapler.QueryParameter;\n");
                        w.write("public class " + te.getSimpleName() + "Gen {\n");
                        w.write("  public void doGraph(@QueryParameter int width, @QueryParameter int height) {}\n");
                        w.write("}\n");
                    }
                } catch (IOException x) {
                    processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, x.toString());
                }
            }
            return true;
        }
    }

    // TODO nested classes use qualified rather than binary name

}
