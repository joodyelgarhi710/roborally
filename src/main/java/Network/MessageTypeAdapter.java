package Network;

import Game.Field;
import Game.FieldTypeAdapter;
import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

public class MessageTypeAdapter extends TypeAdapter<Message<MessageBody>> {
    private final Gson gson;

    public MessageTypeAdapter() {
        this.gson = new GsonBuilder().registerTypeAdapter(Field.class, new FieldTypeAdapter()).create();
    }

    @Override
    public void write(JsonWriter out, Message<MessageBody> value) throws IOException {
        gson.toJson(value, Message.class, out);
    }

    @Override
    public Message<MessageBody> read(JsonReader in) throws IOException {
        JsonObject jsonObject = JsonParser.parseReader(in).getAsJsonObject();
        String messageType = jsonObject.get("messageType").getAsString();

        MessageBody messageBody;
        switch (messageType) {
            case "HelloServer":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), HelloServerBody.class);
                break;
            case "HelloClient":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), HelloClientBody.class);
                break;
            case "Welcome":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), WelcomeBody.class);
                break;
            case "Alive":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), AliveBody.class);
                break;
            case "PlayerValues":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PlayerValuesBody.class);
                break;
            case "PlayerAdded":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PlayerAddedBody.class);
                break;
            case "Error":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ErrorBody.class);
                break;
            case "SetStatus":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SetStatusBody.class);
                break;
            case "PlayerStatus":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PlayerStatusBody.class);
                break;
            case "SelectMap":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SelectMapBody.class);
                break;
            case "MapSelected":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), MapSelectedBody.class);
                break;
            case "GameStarted":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), GameStartedBody.class);
                break;
            case "SendChat":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SendChatBody.class);
                break;
            case "ReceivedChat":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ReceivedChatBody.class);
                break;
            case "ConnectionUpdate":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ConnectionUpdateBody.class);
                break;
            case "PlayCard":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PlayCardBody.class);
                break;
            case "CardPlayed":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CardPlayedBody.class);
                break;
            case "CurrentPlayer":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CurrentPlayerBody.class);
                break;
            case "ActivePhase":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ActivePhaseBody.class);
                break;
            case "SetStartingPoint":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SetStartingPointBody.class);
                break;
            case "StartingPointTaken":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), StartingPointTakenBody.class);
                break;
            case "YourCards":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), YourCardsBody.class);
                break;
            case "NotYourCards":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), NotYourCardsBody.class);
                break;
            case "ShuffleCoding":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ShuffleCodingBody.class);
                break;
            case "SelectedCard":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SelectedCardBody.class);
                break;
            case "CardSelected":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CardSelectedBody.class);
                break;
            case "SelectionFinished":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SelectionFinishedBody.class);
                break;
            case "TimerStarted":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), TimerStartedBody.class);
                break;
            case "TimerEnded":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), TimerEndedBody.class);
                break;
            case "CardsYouGotNow":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CardsYouGotNowBody.class);
                break;
            case "CurrentCards":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CurrentCardsBody.class);
                break;
            case "Movement":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), MovementBody.class);
                break;
            case "PlayerTurning":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PlayerTurningBody.class);
                break;
            case "DrawDamage":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), DrawDamageBody.class);
                break;
            case "PickDamage":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), PickDamageBody.class);
                break;
            case "SelectedDamage":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), SelectedDamageBody.class);
                break;
            case "Animation":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), AnimationBody.class);
                break;
            case "Reboot":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), RebootBody.class);
                break;
            case "RebootDirection":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), RebootDirectionBody.class);
                break;
            case "Energy":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), EnergyBody.class);
                break;
            case "CheckPointReached":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), CheckPointReachedBody.class);
                break;
            case "GameFinished":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), GameFinishedBody.class);
                break;
            case "ReplaceCard":
                messageBody = gson.fromJson(jsonObject.get("messageBody"), ReplaceCardBody.class);
                break;

            // Add other cases for all subclasses of MessageBody toDO
            default:
                throw new JsonParseException("Unknown message type: " + messageType);
        }

        return new Message<MessageBody>(messageType, messageBody);
    }
}
