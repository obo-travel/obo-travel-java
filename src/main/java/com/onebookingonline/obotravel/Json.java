package com.onebookingonline.obotravel;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.InjectableValues;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;

/** The JSON settings of this client. */
final class Json {
    /** The key under which a result record receives its raw object. */
    static final String RAW = "obo-travel.raw";

    static final ObjectMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .addHandler(new Lenient())
            .build();

    private Json() {
    }

    /**
     * Reads a structured result into a result record. Unknown fields are
     * ignored, missing ones are null, and a field whose JSON type does not
     * match is left null instead of failing the whole result. {@code raw}
     * is handed to the record's {@code raw} component.
     */
    static <T> T decode(JsonNode node, JsonNode raw, Class<T> type) throws IOException {
        return MAPPER.readerFor(type)
                .with(new InjectableValues.Std().addValue(RAW, raw))
                .readValue(MAPPER.treeAsTokens(node));
    }

    /** Leaves a field null when the server sent a value of another JSON type. */
    private static final class Lenient extends DeserializationProblemHandler {
        @Override
        public Object handleUnexpectedToken(DeserializationContext ctxt, JavaType targetType, JsonToken t,
                                            JsonParser p, String failureMsg) throws IOException {
            p.skipChildren();
            return null;
        }

        @Override
        public Object handleMissingInstantiator(DeserializationContext ctxt, Class<?> instClass,
                                                ValueInstantiator valueInsta, JsonParser p,
                                                String msg) throws IOException {
            p.skipChildren();
            return null;
        }

        @Override
        public Object handleWeirdStringValue(DeserializationContext ctxt, Class<?> targetType,
                                             String valueToConvert, String failureMsg) {
            return null;
        }

        @Override
        public Object handleWeirdNumberValue(DeserializationContext ctxt, Class<?> targetType,
                                             Number valueToConvert, String failureMsg) {
            return null;
        }
    }
}
