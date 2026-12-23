package dev.foundation.userservice.domain.pattern;

import java.util.regex.Pattern;

public class WRNPattern {
    public static final Pattern PATTERN = Pattern.compile(
        "^[a-zA-Z]+(?:-[a-zA-Z]+)*@[a-zA-Z]+(?:[-/][a-zA-Z]+)*:[a-zA-Z]+(?:-[a-zA-Z]+)*$");
}
