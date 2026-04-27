package com.hotelArtichaut.back.adapter.in.web.booking;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.hotelArtichaut.back.domain.model.GenderClient;

import java.io.IOException;

public class GenderClientDeserializer extends StdDeserializer<GenderClient> {

    public GenderClientDeserializer() {
        super(GenderClient.class);
    }

    @Override
    public GenderClient deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        String value = p.getText();
        if (value == null || value.isBlank()) {
            return null;
        }
        return GenderClient.valueOf(value);
    }
}
