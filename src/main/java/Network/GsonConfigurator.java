package Network;

import Game.Field;
import Game.FieldTypeAdapter;
import com.google.gson.*;

public class GsonConfigurator {
    public static Gson getConfiguredGson() {
        return new GsonBuilder()
                .registerTypeAdapter(Message.class, new MessageTypeAdapter())
                .create();
    }
}
