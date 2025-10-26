package com.github.duzeyyt.wl4j.binary;

import com.github.duzeyyt.wl4j.WonderlandLibrary;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor
public class ClientBinary {
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
  private static final Gson GSON = new GsonBuilder().create();

  // The name of the binary, e.g., "Example Binary"
  private final String name;
  private long lastModified;

  // Filled in when, fill() is called
  private Map<String, ClientFile> files;

  /**
   * Fetches and fills in the files map for this binary.
   * @return true if successful, false otherwise
   */
  public boolean fill() {
    try {
      // Example: https://wonderland.ac/api/genlink.php?type=cb&folder=Example%20Binary
      String requestUrl = String.format(WonderlandLibrary.API_URL +
          "genlink.php?type=cb&folder=%s", name.replaceAll(" ", "%20"));
      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(requestUrl))
          .GET()
          .build();

      // Send the request and get the redirect URL from the "location" header
      // The redirect URL contains the files parameter we need
      String redirectUrl = HTTP_CLIENT.send(request, BodyHandlers.discarding())
          .headers()
          .firstValue("location")
          .orElse(null);

      if (redirectUrl == null) {
        System.err.println("Failed to get redirect URL for binary: " + name);
        return false;
      }

      // decode the files parameter
      String encoded = redirectUrl.split("files=")[1].split("&")[0];
      String urlDecoded = URLDecoder.decode(encoded, StandardCharsets.UTF_8);
      byte[] base64Decoded = Base64.getDecoder().decode(urlDecoded);
      String data = new String(base64Decoded, StandardCharsets.UTF_8);

      // Parse the JSON array of files, each object contains name, url, md5, size, dateUploaded
      JsonArray array = GSON.fromJson(data, JsonArray.class);

      if (array.isEmpty()) {
        System.err.println("No files found for binary: " + name);
        return false;
      }

      // Iterate through each object in the array and extract the relevant data
      Map<String, ClientFile> filesMap = new HashMap<>();
      for (int i = 0; i < array.size(); i++) {
        JsonObject obj = array.get(i).getAsJsonObject();

        // Again, Wonderland provides more data, but for now we only care about these.
        String fileName = obj.get("name").getAsString();
        String downloadURL = obj.get("url").getAsString();
        String md5 = obj.get("md5").getAsString();
        long size = obj.get("size").getAsLong();
        long uploadDate = obj.get("dateUploaded").getAsLong();

        filesMap.put(fileName, new ClientFile(fileName, downloadURL, md5, size, uploadDate));
      }

      // Set the files map
      this.files = filesMap;
      return true;
    } catch (Exception e) {
      e.printStackTrace(System.err);
      return false;
    }
  }
}