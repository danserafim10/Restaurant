package org.example.laandrei;

import com.google.gson.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviciu pentru import/export de produse în format JSON.
 */
public class JsonService {

    private final Gson gson;

    public JsonService() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Produs.class, new ProdusAdapter())
                .create();
    }

    /**
     * Exportă o listă de produse într-un fișier JSON.
     */
    public void exportToJson(List<Produs> produse, String filePath) throws IOException {
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(produse, writer);
        }
    }

    /**
     * Importă o listă de produse dintr-un fișier JSON.
     */
    public List<Produs> importFromJson(String filePath) throws IOException {
        String json = new String(Files.readAllBytes(Paths.get(filePath)));
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();

        List<Produs> produse = new ArrayList<>();
        for (JsonElement element : jsonArray) {
            Produs produs = gson.fromJson(element, Produs.class);
            produse.add(produs);
        }
        return produse;
    }

    /**
     * Adapter custom pentru serializarea/deserializarea produselor cu suport pentru ierarhie.
     */
    private static class ProdusAdapter implements JsonSerializer<Produs>, JsonDeserializer<Produs> {

        @Override
        public JsonElement serialize(Produs src, java.lang.reflect.Type typeOfSrc, JsonSerializationContext context) {
            JsonObject result = new JsonObject();

            // Determină tipul produsului
            String type;
            if (src instanceof Mancare) {
                type = "MANCARE";
                result.addProperty("gramaj", ((Mancare) src).getGramaj());
            } else if (src instanceof Bautura) {
                type = "BAUTURA";
                result.addProperty("volum", ((Bautura) src).getVolum());
            } else {
                type = "PRODUS";
            }

            result.addProperty("type", type);
            result.addProperty("nume", src.getNume());
            result.addProperty("pret", src.getPret());
            result.addProperty("categorie", src.getCategorie());
            result.addProperty("gramajVolum", src.getGramajVolum());

            return result;
        }

        @Override
        public Produs deserialize(JsonElement json, java.lang.reflect.Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonObject = json.getAsJsonObject();

            String type = jsonObject.has("type") ? jsonObject.get("type").getAsString() : "PRODUS";
            String nume = jsonObject.get("nume").getAsString();
            double pret = jsonObject.get("pret").getAsDouble();
            String categorie = jsonObject.get("categorie").getAsString();

            Produs produs;
            switch (type) {
                case "MANCARE":
                    Integer gramaj = jsonObject.has("gramaj") ? jsonObject.get("gramaj").getAsInt() : 100;
                    produs = new Mancare(nume, pret, categorie, gramaj);
                    break;
                case "BAUTURA":
                    Integer volum = jsonObject.has("volum") ? jsonObject.get("volum").getAsInt() : 250;
                    produs = new Bautura(nume, pret, categorie, volum);
                    break;
                default:
                    String gramajVolum = jsonObject.get("gramajVolum").getAsString();
                    produs = new Produs(nume, pret, categorie, gramajVolum);
                    break;
            }

            return produs;
        }
    }
}

