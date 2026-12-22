package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import com.samskivert.mustache.Mustache;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringWriter;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;

public class Templates {
    private final Mustache.Compiler compiler = Mustache.compiler().defaultValue("").emptyStringIsFalse(true).zeroIsFalse(true).withLoader(Templates::load);

    public String render(String name, Object page, Object frame) {
        StringWriter writer = new StringWriter();
        compiler.loadTemplate(name).execute(page, frame, writer);
        return writer.toString();
    }

    private static Reader load(String name) {
        InputStream template = Templates.class.getResourceAsStream("/templates/" + name + ".html");
        return new InputStreamReader(Objects.requireNonNull(template, "Missing template " + name), UTF_8);
    }
}
