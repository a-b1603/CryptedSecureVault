package storage;

public class XORSimpleStrategy implements EncryptionStrategy {
	@Override
	public byte[] encrypt(byte[] data, byte[] key) throws Exception {
		byte[] result = new byte[data.length];
		if (key.length == 0) return data;
		for (int i = 0; i < data.length; i++) {
			result[i] = (byte) (data[i] ^ key[i % key.length]);
		}
		return result;
	}
	
	@Override
	public byte[] decrypt(byte[] data, byte[] key) throws Exception {
		return encrypt(data, key);
	}
}
