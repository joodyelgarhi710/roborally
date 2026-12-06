package Game;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
/**
 * The {@code FieldTypeAdapter} class is a custom Gson {@code TypeAdapter} for serializing
 * and deserializing {@code Field} objects and their subclasses.
 * This adapter ensures that the correct subclass of {@code Field} is instantiated
 * based on the "type" field in the JSON representation.
 */
public class FieldTypeAdapter extends TypeAdapter<Field> {
    private final Gson gson = new Gson();

    @Override
    public void write(JsonWriter out, Field field) throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", field.getType()); // Ensure 'type' comes first

        if (field instanceof Belt) {
            Belt belt = (Belt) field;
            jsonObject.addProperty("isOnBoard", belt.getIsOnBoard());
            jsonObject.addProperty("speed", belt.getSpeed());
            JsonArray orientationsArray = new JsonArray();
            for (String orientation : belt.getOrientations()) {
                orientationsArray.add(orientation);
            }
            jsonObject.add("orientations", orientationsArray);
        } else {
            gson.toJson(field, Field.class, out);
        }// Serialize the object as a Field
    }

    @Override
    public Field read(JsonReader in) throws IOException {
        JsonObject jsonObject = JsonParser.parseReader(in).getAsJsonObject();

        // Read the "type" field to determine which subclass to instantiate
        String fieldType = jsonObject.get("type").getAsString();

        switch (fieldType) {
            case "Wall":
                return gson.fromJson(jsonObject, Wall.class);
            case "ConveyorBelt":
                return gson.fromJson(jsonObject, Belt.class);
            case "OrientatedField":
                return gson.fromJson(jsonObject, OrientatedField.class);
            case "CounterField":
                return gson.fromJson(jsonObject, CounterField.class);
            case "DefaultField":
                return gson.fromJson(jsonObject, DefaultField.class);
            case "Empty":
                return gson.fromJson(jsonObject, DefaultField.class);
            case "StartPoint":
                return gson.fromJson(jsonObject, DefaultField.class);
            case "Antenna":
                return gson.fromJson(jsonObject, OrientatedField.class);
            case "RestartPoint":
                return gson.fromJson(jsonObject, OrientatedField.class);
            case "PushPanel":
                return gson.fromJson(jsonObject, OrientatedField.class);
            case "Gear":
                return gson.fromJson(jsonObject, OrientatedField.class);
            case "Pit":
                return gson.fromJson(jsonObject, DefaultField.class);
            case "Laser":
                return gson.fromJson(jsonObject, Laser.class);
            case "CheckPoint":
                return gson.fromJson(jsonObject, CounterField.class);
            case "EnergySpace":
                return gson.fromJson(jsonObject, CounterField.class);
            default:
                throw new JsonParseException("Unknown field type: " + fieldType);
        }
    }
}