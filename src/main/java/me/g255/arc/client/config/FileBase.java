package me.g255.arc.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import me.g255.arc.client.Bootstrap;
import java.io.BufferedReader;

public abstract class FileBase {
   protected static final Gson nextConfig = (new GsonBuilder()).setLenient().setPrettyPrinting().create();
   private final String text;
   private final Path path;

   public FileBase(Path config27, String str) {
      LinkOption[] linkOptions = new LinkOption[0];
      if (!Files.exists(config27, linkOptions)) {
         Path config28 = config27;
         byte config29 = 0;

         try {
            FileAttribute[] fileAttributes = new FileAttribute[config29];
            Files.createDirectory(config28, fileAttributes);
         } catch (IOException ioException) {
            Object[] file7 = new Object[]{config27};
            Bootstrap.createFile2("Could not create {} dir", file7);
            ioException.printStackTrace();
         }
      }

      this.text = config27.getFileName().toString();
      String file8 = this.toJsonFileName(str);
      this.path = config27.resolve(file8);
   }

   // restored with Procyon (compiles, call/field/constant fingerprint equals the deobf jar)
   public String createFile6(final Path path) throws IOException {
       final StringBuilder file9 = new StringBuilder();
       final BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
       while (true) {
           final BufferedReader bufferedReader2 = bufferedReader;
           try {
               final String line;
               if ((line = bufferedReader2.readLine()) != null) {
                   file9.append(line).append("\n");
                   continue;
               }
           }
           catch (final Throwable otherException) {
               Label_0085: {
                   if (bufferedReader == null) {
                       break Label_0085;
                   }
                   final BufferedReader bufferedReader3 = bufferedReader;
                   try {
                       bufferedReader3.close();
                       throw otherException;
                   }
                   catch (final Throwable nextException) {
                       otherException.addSuppressed(nextException);
                   }
               }
           }
           break;
       }
       if (bufferedReader != null) {
           bufferedReader.close();
       }
       return file9.toString();
   }

   public String getConfig2(Object config30) {
      return nextConfig.toJson(config30);
   }

   public JsonObject getConfig3(String str) {
      return (JsonObject)this.createConfig18(str, JsonObject.class);
   }

   public JsonArray getConfig4(String str) {
      return (JsonArray)this.createConfig18(str, JsonArray.class);
   }

   protected Object createConfig18(String str, Class classValue) {
      try {
         return nextConfig.fromJson(str, classValue);
      } catch (JsonSyntaxException jsonSyntaxException) {
         Bootstrap.logError("Invalid json syntax!");
         jsonSyntaxException.printStackTrace();
         return null;
      }
   }

   public void createIndex9(Path index26, String str) throws IOException {
      OpenOption[] openOptions = new OpenOption[0];
      OutputStream outputStream = Files.newOutputStream(index26, openOptions);
      Charset charset2 = StandardCharsets.UTF_8;
      byte[] index27 = str.getBytes(charset2);
      OutputStream index28 = outputStream;
      int index29 = index27.length;
      index28.write(index27, 0, index29);
      outputStream.close();
   }

   public String getText() {
      return this.text;
   }

   public Path getPath() {
      return this.path;
   }

   public abstract void load();

   public abstract void save();

   private String toJsonFileName(String str) {
      Object[] file10 = new Object[]{str};
      return String.format("%s.json", file10).toLowerCase();
   }
}
