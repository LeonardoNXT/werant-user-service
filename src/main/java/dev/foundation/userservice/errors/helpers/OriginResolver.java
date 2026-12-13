package dev.foundation.userservice.errors.helpers;

public final class OriginResolver {
    private static final StackWalker STACK_WALKER = StackWalker.getInstance();

    private OriginResolver() {
    }

    public static String currentMethod() {
        return resolve(0);
    }

    public static String callerMethod() {
        return resolve(1);
    }

    private static String resolve(int callerOffset) {
        String resolverClassName = OriginResolver.class.getName();

        return STACK_WALKER.walk(frames -> frames
            .dropWhile(frame -> frame.getClassName().equals(resolverClassName))
            .skip(callerOffset)
            .findFirst()
            .map(OriginResolver::formatFrame)
            .orElse("unknown")
        );
    }

    private static String formatFrame(StackWalker.StackFrame frame) {
        String simpleClassName = extractSimpleClassName(frame.getClassName());
        String methodName = normalizeMethodName(frame.getMethodName());
        int lineNumber = frame.getLineNumber();

        if (lineNumber > 0) {
            return "%s.%s:%d".formatted(simpleClassName, methodName, lineNumber);
        }

        return "%s.%s".formatted(simpleClassName, methodName);
    }

    private static String extractSimpleClassName(String fullClassName) {
        int lastDot = fullClassName.lastIndexOf('.');
        return lastDot >= 0 ? fullClassName.substring(lastDot + 1) : fullClassName;
    }

    private static String normalizeMethodName(String methodName) {
        if (methodName.startsWith("lambda$")) {
            int prefixLength = "lambda$".length();
            int end = methodName.indexOf('$', prefixLength);
            if (end > prefixLength) {
                return methodName.substring(prefixLength, end);
            }
        }
        return methodName;
    }
}
