package es.cls.core.tools.xml;

import java.nio.charset.StandardCharsets;
import java.security.Key;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;

import es.ipadCts.baseAction.AdvancedEncryptionStandard;

public class Test {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String sUserCode = "testuser";
		String sPassword = "123456";
		
		try {
			System.out.println("user==> "+encrypt(sUserCode));
			System.out.println("password==> "+encrypt(sPassword));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	public static String decrypt(String message) throws Exception 
	{
	   byte[] encryptionKey = "xxxYYYxxxZZZxxxE".getBytes(StandardCharsets.UTF_8);
	   AdvancedEncryptionStandard advancedEncryptionStandard = new AdvancedEncryptionStandard(encryptionKey);
	   String password = advancedEncryptionStandard.decrypt(message); 
	   return  advancedEncryptionStandard.decrypt(message);
	}
	
	//Mortada Encrypt
	public static String encrypt(String message) throws Exception
	{
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte [] iv    = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte [] str   = "xxxYYYxxxZZZxxxE".getBytes();
        Key sKey      = new SecretKeySpec(str, "AES");
        cipher.init(Cipher.ENCRYPT_MODE, sKey, new IvParameterSpec(iv));
        byte [] ciphertext = cipher.doFinal(message.getBytes());
//        return Base64.encodeBase64String(ciphertext);// Base64.getEncoder().encodeToString(ciphertext) ;//
        return "";
    }
}
