package storage;
import java.io.File;
import java.io.IOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
public class VaultController {
   private final FileStorageManager storageManager;
   private EncryptionStrategy encryptionStrategy;
   public VaultController() {
       this.storageManager = new FileStorageManager();
       this.encryptionStrategy = null;
   }
   public boolean isVaultInitialized() {
       return storageManager.hasExistingVault();
   }


   public String setupNewVault(File targetTxtFile) {
       try {
           return KeyManager.generateAndSaveKeyPair(targetTxtFile);
       } catch (Exception e) {
           e.printStackTrace();
           return null;
       }
   }
   public boolean authenticateWithUserPrivateKey(String inputPrivateKeyStr) {
       if (inputPrivateKeyStr == null || inputPrivateKeyStr.trim().isEmpty()) return false;
       try {
           PublicKey publicKey = KeyManager.loadPublicKey();
           PrivateKey privateKey = KeyManager.parsePrivateKey(inputPrivateKeyStr);
           String challenge = "VaultAuthToken-" + UUID.randomUUID().toString().substring(0, 8);
           byte[] encryptedChallenge = KeyManager.encryptWithRSA(challenge, publicKey);
           String decryptedResult = KeyManager.decryptWithRSA(encryptedChallenge, privateKey);
           return challenge.equals(decryptedResult);
       } catch (Exception e) {
           return false;
       }
   }
   public boolean encryptAndStoreFile(File targetFile, String securityLevel) {
       if (targetFile == null || !targetFile.exists()) return false;
       try {
           if ("HIGH".equalsIgnoreCase(securityLevel)) {
               this.encryptionStrategy = new AESEncryptionStrategy();
           } else {
               this.encryptionStrategy = new XORSimpleStrategy();
           }
           byte[] fileData = new byte[(int) targetFile.length()];
           try (java.io.FileInputStream fis = new java.io.FileInputStream(targetFile)) {
               fis.read(fileData);
           }
           byte[] cryptoKey = KeyManager.deriveKey("VaultSecretKeyRSA");
           byte[] encryptedData = this.encryptionStrategy.encrypt(fileData, cryptoKey);
           String originalName = targetFile.getName();
           String aliasName = "ENC_" + UUID.randomUUID().toString().substring(0, 8) + ".dat";
           storageManager.saveEncryptedFile(aliasName, encryptedData);
           storageManager.addMapping(originalName, aliasName);
           return true;
       } catch (Exception e) {
           e.printStackTrace();
           return false;
       }
   }
   public boolean decryptAndExtractFile(String originalFileName, File destinationFile) {
       if (originalFileName == null || destinationFile == null) return false;
       try {
           String aliasName = storageManager.getAliasByName(originalFileName);
           if (aliasName == null) return false;
           byte[] encryptedData = storageManager.loadEncryptedFile(aliasName);
           byte[] cryptoKey = KeyManager.deriveKey("VaultSecretKeyRSA");
           byte[] decryptedData;
           try {
               this.encryptionStrategy = new AESEncryptionStrategy();
               decryptedData = this.encryptionStrategy.decrypt(encryptedData, cryptoKey);
           } catch (Exception e) {
               this.encryptionStrategy = new XORSimpleStrategy();
               decryptedData = this.encryptionStrategy.decrypt(encryptedData, cryptoKey);
           }


           try (java.io.FileOutputStream fos = new java.io.FileOutputStream(destinationFile)) {
               fos.write(decryptedData);
           }
           storageManager.deleteMappingAndFile(originalFileName, aliasName);
           return true;
       } catch (Exception e) {
           e.printStackTrace();
           return false;
       }
   }
   public List<String> getStoredFileNames() {
       try {
           return storageManager.getOriginalFileList();
       } catch (Exception e) {
           e.printStackTrace();
           return new ArrayList<>();
       }
   }
   public boolean deleteCurrentVault() {
       return storageManager.destroyVault();
   }
}
