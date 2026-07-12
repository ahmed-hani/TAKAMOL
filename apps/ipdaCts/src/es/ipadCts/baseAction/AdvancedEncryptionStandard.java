package es.ipadCts.baseAction;


import java.nio.charset.StandardCharsets;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
public class AdvancedEncryptionStandard
{
    private byte[] key;

    private static final String ALGORITHM = "AES";

    public AdvancedEncryptionStandard(byte[] key)
    {
        this.key = key;
    }

    /**
     * Encrypts the given plain text
     *
     * @param plainText The plain text to encrypt
     */
    public byte[] encrypt(byte[] plainText) throws Exception
    {
        SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        return cipher.doFinal(plainText);
    }

    /**
     * Decrypts the given byte array
     *
     * @param cipherText The data to decrypt
     */
    public byte[] decrypt(byte[] cipherText) throws Exception
    {
        SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);

        return cipher.doFinal(cipherText);
    }

    public byte[] hexStringToByteArray(String hex){

        int l = hex.length();
        byte[] data = new byte[l/2];
        for (int i = 0; i < l; i += 2) {
            data[i/2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }

    public String decrypt(String encryptedText){
        byte[] decryptedCipherText = null;

        try {
            byte[] encryptionKey = "xxxYYYxxxZZZxxxE".getBytes(StandardCharsets.UTF_8);
            AdvancedEncryptionStandard advancedEncryptionStandard = new AdvancedEncryptionStandard(
                    encryptionKey);
            byte[] bytes = hexStringToByteArray(encryptedText);
            decryptedCipherText = advancedEncryptionStandard.decrypt(bytes);

        }catch (Exception e){
            e.printStackTrace();
        }

        return new String(decryptedCipherText);
    }
}
