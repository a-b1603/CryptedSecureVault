package storage;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;



public class AESEncryptionStrategy implements EncryptionStrategy {
	private static final String ALGORITHM = "AES";
	
	@Override
	public byte[] encrypt(byte[] data, byte[] key) throws Exception {
		byte[] keyBytes = new byte[16];
		System.arraycopy(key, 0, keyBytes, 0, Math.min(key.length, 16));
		SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
		
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, secretKey);
		return cipher.doFinal(data);
	}
	
	@Override
	public byte[] decrypt(byte[] data, byte[] key) throws Exception {
		byte[] keyBytes = new byte[16];
		System.arraycopy(key, 0, keyBytes, 0, Math.min(key.length, 16));
		SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
		
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		return cipher.doFinal(data);	
	}


}
