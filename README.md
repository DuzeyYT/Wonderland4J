# Wonderland4J

This is a Java implementation of the Wonderland API, which can be found at<br>
[Wonderland Central](https://wonderland.ac/).

I made this library as I need to interact with their API in my other Java projects on CodeBerg.<br>
It is pretty minimalistic at the moment, but it implements all the features that I personally need for my projects.

Feel free to contribute, open issues or suggest features.

## Basic usage
```java
// Initialize the WonderlandLibrary instance, which will fetch the list of available binaries.
WonderlandLibrary wonderlandLibrary = new WonderlandLibrary();

// Iterate through all available binaries
for (String binaryName : wonderlandLibrary.getBinaries().keySet()) {
    ClientBinary clientBinary = wonderlandLibrary.getBinaries().get(binaryName);
    System.out.println("Binary Name: " + clientBinary.getName());
    System.out.println("Filling binary data...");
    System.out.println();
    
    // Fill the binary data (files, metadata, etc.)
    if (clientBinary.fill()) {
        System.out.println("Files in binary:");
        
        // Iterate through all files in the binary
        for (String fileName : clientBinary.getFiles().keySet()) {
            ClientFile clientFile = clientBinary.getFiles().get(fileName);
            System.out.println("- " + fileName + " (" + clientFile.getMd5() + " md5)");
            
            // Download the file to the current working directory
            Path path = Path.of(fileName);
            boolean downloaded = clientFile.downloadTo(path);
            
            // Print the result of the download
            if (downloaded) {
              System.out.println("  -> Downloaded to " + path.toAbsolutePath());
            } else {
              System.out.println("  -> Failed to download file.");
            }
        }
    } else { // Failed to fill binary data
      System.out.println("Failed to fill binary data.");
    }
    
    // Just for demonstration, we only process the first binary
    // Removing this without implementing a wait may cause rate limiting issues.
    break;
}
```

## Adding to Gradle
```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.duzeyyt:wonderland4j:1.0.0'
}
```