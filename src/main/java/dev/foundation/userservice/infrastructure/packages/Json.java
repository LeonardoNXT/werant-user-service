package dev.foundation.userservice.infrastructure.packages;

import dev.foundation.userservice.application.ports.JsonPort;
import tools.jackson.databind.ObjectMapper;

public class Json implements JsonPort {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String stringfy(Object o) {
        return mapper.writeValueAsString(o);
    }

    @Override
    public <T> T toClass(String content, Class<T> type) {
        return mapper.readValue(content, type);
    }

}
