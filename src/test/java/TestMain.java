import com.github.duzeyyt.wl4j.WonderlandLibrary;
import com.github.duzeyyt.wl4j.binary.ClientBinary;
import com.github.duzeyyt.wl4j.binary.ClientFile;
import java.nio.file.Path;

public class TestMain {

  public static void main(String[] args) {
    WonderlandLibrary wonderlandLibrary = new WonderlandLibrary();

    for (String binaryName : wonderlandLibrary.getBinaries().keySet()) {
      ClientBinary clientBinary = wonderlandLibrary.getBinaries().get(binaryName);

      System.out.println("Binary Name: " + clientBinary.getName());
      System.out.println("Filling binary data...");
      System.out.println();

      if (clientBinary.fill()) {
        System.out.println("Files in binary:");

        for (String fileName : clientBinary.getFiles().keySet()) {
          ClientFile clientFile = clientBinary.getFiles().get(fileName);
          System.out.println("- " + fileName + " (" + clientFile.getMd5() + " md5)");

          Path path = Path.of(fileName);
          boolean downloaded = clientFile.downloadTo(path);
          if (downloaded) {
            System.out.println("  -> Downloaded to " + path.toAbsolutePath());
          } else {
            System.out.println("  -> Failed to download file.");
          }
        }
      } else {
        System.out.println("Failed to fill binary data.");
      }

      break; // Just test one binary
    }
  }
}