package storage;

import java.io.*;
import java.util.*;

public class FileStorageManager {
   private final String BASE_DIR = "./SecureVault_Data/";
   private final String PUBLIC_KEY_FILE = BASE_DIR + "vault_public.key";
   private final String MAPPING_FILE = BASE_DIR + "file_mapping.csv";
   public FileStorageManager() {
       File dir = new File(BASE_DIR);
       if (!dir.exists()) {
           dir.mkdirs();
       }
   }
   public boolean hasExistingVault() {
       return new File(PUBLIC_KEY_FILE).exists();
   }
   public void saveEncryptedFile(String aliasName, byte[] data) throws IOException {
       try (FileOutputStream fos = new FileOutputStream(BASE_DIR + aliasName)) {
           fos.write(data);
       }
   }
   public byte[] loadEncryptedFile(String aliasName) throws IOException {
       File file = new File(BASE_DIR + aliasName);
       byte[] data = new byte[(int) file.length()];
       try (FileInputStream fis = new FileInputStream(file)) {
           fis.read(data);
       }
       return data;
   }
   public void addMapping(String originalName, String aliasName) throws IOException {
       try (BufferedWriter writer = new BufferedWriter(new FileWriter(MAPPING_FILE, true))) {
           writer.write(originalName + "," + aliasName);
           writer.newLine();
       }
   }
   public String getAliasByName(String originalName) throws IOException {
       File file = new File(MAPPING_FILE);
       if (!file.exists()) return null;
       try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
           String line;
           while ((line = reader.readLine()) != null) {
               String[] parts = line.split(",");
               if (parts.length == 2 && parts[0].equals(originalName)) {
                   return parts[1];
               }
           }
       }
       return null;
   }
   public List<String> getOriginalFileList() throws IOException {
       List<String> list = new ArrayList<>();
       File file = new File(MAPPING_FILE);
       if (!file.exists()) return list;
       try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
           String line;
           while ((line = reader.readLine()) != null) {
               String[] parts = line.split(",");
               if (parts.length == 2) {
                   list.add(parts[0]);
               }
           }
       }
       return list;
   }
   public void deleteMappingAndFile(String originalName, String aliasName) throws IOException {
       File encryptedFile = new File(BASE_DIR + aliasName);
       if (encryptedFile.exists()) {
           encryptedFile.delete();
       }
       File csvFile = new File(MAPPING_FILE);
       if (!csvFile.exists()) return;
       List<String> remainingLines = new ArrayList<>();
       try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
           String line;
           while ((line = reader.readLine()) != null) {
               String[] parts = line.split(",");
               if (parts.length == 2 && !parts[0].equals(originalName)) {
                   remainingLines.add(line);
               }
           }
       }
       try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile, false))) {
           for (String remainingLine : remainingLines) {
               writer.write(remainingLine);
               writer.newLine();
           }
       }
   }
   public boolean destroyVault() {
       File dir = new File(BASE_DIR);
       if (!dir.exists()) return true;
       File[] files = dir.listFiles();
       if (files != null) {
           for (File f : files) {
               f.delete();
           }
       }
       return dir.delete();
   }
}