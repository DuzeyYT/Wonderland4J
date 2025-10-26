package com.github.duzeyyt.wl4j;

import com.github.duzeyyt.wl4j.binary.ClientBinary;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter @Setter
public class WonderlandLibrary {
  public static final String API_URL = "https://wonderland.ac/api/";

  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
  private static final Gson GSON = new GsonBuilder().create();

  // Map of all available client binaries, key is the name of the binary (e.g., "Example Client")
  private Map<String, ClientBinary> binaries;

  // Fetch the list of client binaries from the Wonderland API
  public WonderlandLibrary() {
    try {
      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(API_URL + "/list.php?type=cb")) // cb = client binaries
          .GET()
          .build();

      // Response is a JSON array of JSON objects
      String response = HTTP_CLIENT.send(request,
          HttpResponse.BodyHandlers.ofString()).body();

      Map<String, ClientBinary> binaries = new HashMap<>();
      JsonArray jsonArray = GSON.fromJson(response, JsonArray.class);

      // Iterate through each object in the array and extract the name and lastModified
      for (int i = 0; i < jsonArray.size(); i++) {
        JsonObject obj = jsonArray.get(i).getAsJsonObject();

        // Wonderland provides more data, such as infected, runnable, etc... but as of now,
        // they aren't complete, as they all return "unknown" for every binary.
        String name = obj.get("name").getAsString();
        long lastModified = obj.get("lastModified").getAsLong();

        binaries.put(name, new ClientBinary(name, lastModified, new HashMap<>()));
      }

      // Set the binaries map
      this.binaries = binaries;
    } catch (Exception e) {
      e.printStackTrace(System.err);
    }
  }
}