package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;

import java.security.MessageDigest;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public class TerminalEndPoint implements Handler {
    public static final String HEADER = "Terminal-Key";
    private final String key;
    private final Handler endPoint;

    public TerminalEndPoint(String key, Handler endPoint) {
        this.key = key;
        this.endPoint = endPoint;
    }

    @Override
    public void handle(Context context) throws Exception {
        if (!isValid(context.header(HEADER))) throw new InvalidTerminalKeyException();
        endPoint.handle(context);
    }

    private boolean isValid(String received) {
        return Optional.ofNullable(received)
                .map(value -> MessageDigest.isEqual(value.getBytes(UTF_8), key.getBytes(UTF_8)))
                .orElse(false);
    }
}
