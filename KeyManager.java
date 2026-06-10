package storage;
import java.io.*;
import java.security.*;
import java.security.spec.*;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
public class KeyManager {
   private static final String KEY_DIR = "./SecureVault_Data/";
   private static final String PUBLIC_KEY_FILE = KEY_DIR + "vault_public.key";
   private static final String ALGORITHM = "RSA";
  
   public static String generateAndSaveKeyPair(File targetTxtFile) throws Exception {
       File dir = new File(KEY_DIR);
       if (!dir.exists()) dir.mkdirs();
       KeyPairGenerator keyGen = KeyPairGenerator.getInstance(ALGORITHM);
       keyGen.initialize(1024);
       KeyPair pair = keyGen.generateKeyPair();
       //  공개키 파일은 시스템 내부 고정 저장
       try (FileOutputStream fos = new FileOutputStream(PUBLIC_KEY_FILE)) {
           fos.write(pair.getPublic().getEncoded());
       }
       //개인키를 Base64 문자열로 변환
       String privateKeyStr = Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
       // [원하는 위치 저장] 사용자가 대화창에서 정한 파일 경로에 백업 저장
       try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetTxtFile))) {
           writer.write("===================================================================\n");
           writer.write("[경고] 이 파일은 이 컴퓨터의 단 하나뿐인 저장소 키입니다.\n");
           writer.write("이 파일이 삭제되거나 유출되면 내부 암호화 파일을 영구히 찾을 수 없습니다.\n");
           writer.write("로그인 시 아래의 키 문자열을 '전체 복사(Ctrl+A -> Ctrl+C)'하여 입력창에 넣으세요.\n");
           writer.write("===================================================================\n\n");
           writer.write(privateKeyStr);
       }
       return privateKeyStr;
   }
   public static PublicKey loadPublicKey() throws Exception {
       File file = new File(PUBLIC_KEY_FILE);
       byte[] keyBytes = new byte[(int) file.length()];
       try (FileInputStream fis = new FileInputStream(file)) {
           fis.read(keyBytes);
       }
       X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
       KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
       return kf.generatePublic(spec);
   }
   public static PrivateKey parsePrivateKey(String keyStr) throws Exception {
       byte[] keyBytes = Base64.getDecoder().decode(keyStr.trim());
       PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
       KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
       return kf.generatePrivate(spec);
   }
   public static byte[] encryptWithRSA(String plainText, PublicKey publicKey) throws Exception {
       Cipher cipher = Cipher.getInstance(ALGORITHM);
       cipher.init(Cipher.ENCRYPT_MODE, publicKey);
       return cipher.doFinal(plainText.getBytes("UTF-8"));
   }
   public static String decryptWithRSA(byte[] encryptedData, PrivateKey privateKey) throws Exception {
       Cipher cipher = Cipher.getInstance(ALGORITHM);
       cipher.init(Cipher.DECRYPT_MODE, privateKey);
       return new String(cipher.doFinal(encryptedData), "UTF-8");
   }
   public static byte[] deriveKey(String seed) {
       try {
           MessageDigest digest = MessageDigest.getInstance("SHA-256");
           return Arrays.copyOf(digest.digest(seed.getBytes("UTF-8")), 16);
       } catch (Exception e) {
           throw new RuntimeException(e);
       }
   }
}
