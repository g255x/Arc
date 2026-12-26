package me.g255.arc.client.api;

import com.google.gson.JsonObject;

public interface JsonConfigCodec {
   JsonObject encodeConfigValue(int config8, int config9, char config10);

   Object decodeConfigValue(JsonObject config11);
}
