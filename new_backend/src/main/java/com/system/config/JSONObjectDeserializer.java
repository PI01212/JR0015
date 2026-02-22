package com.system.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.codehaus.jettison.json.JSONObject;

import java.io.IOException;

public class JSONObjectDeserializer extends JsonDeserializer<JSONObject> {

    @Override
    public JSONObject deserialize(JsonParser p,
                                  DeserializationContext ctxt) throws IOException {
        String text = p.getText();
        try {
            return new JSONObject(text);
        } catch (Exception e) {
            return new JSONObject();
        }
    }
}