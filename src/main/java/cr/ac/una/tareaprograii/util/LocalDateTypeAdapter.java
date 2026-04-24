/*
 * TypeAdapter personalizado para LocalDate con GSON
 */
package cr.ac.una.tareaprograii.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author vicda
 */
public class LocalDateTypeAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
    private static final DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    // Metodo que convierte un LocalDate a texto JSON en formato ISO.
    public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
        return new JsonPrimitive(fmt.format(src));
    }

    @Override
    // Metodo que reconstruye un LocalDate desde su valor en JSON.
    public LocalDate deserialize(JsonElement json, Type typeOfDest, JsonDeserializationContext context)
            throws JsonParseException {
        return LocalDate.parse(json.getAsString(), fmt);
    }
}
