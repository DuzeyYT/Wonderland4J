package com.github.duzeyyt.wl4j.binary;

import com.github.duzeyyt.wl4j.WonderlandLibrary;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter @Setter
public class ClientFile {
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

  // Attributes of the file
  private String fileName, downloadURL, md5;
  private long uploadDate, size;

  /**
   * Downloads the file to the specified path.
   * @param path The path to download the file to.
   * @return true if successful, false otherwise.
   */
  public boolean downloadTo(Path path) {
    try {
      // Construct the full download URL (e.g. https://wonderland.ac/api/download.php?type=cb&folder=folderName&file=exampleJar.jar)
      String url = WonderlandLibrary.API_URL.replace("api", downloadURL);
      url = url.substring(0, url.length() - 1); // from .jar/ to .jar

      HttpRequest request = HttpRequest.newBuilder()
              .uri(URI.create(url))
              .GET()
              .build();

      // If the file already exists, overwrite
      Files.deleteIfExists(path);

      // Send the request and write the response body to the file
      byte[] response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray()).body();
      Files.write(path, response, StandardOpenOption.CREATE_NEW);

      return true;
    } catch (Exception e) {
      e.printStackTrace(System.err);
    }
    return false;
  }
}