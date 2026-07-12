package es.cls.dms.utils;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;

public class DmsJavaUtils
{
     
     public static String getMD5(String input)
     {
          try
          {
               MessageDigest md = MessageDigest.getInstance("MD5");
               byte[] messageDigest = md.digest(input.getBytes());
               BigInteger number = new BigInteger(1 , messageDigest);
               String hashtext = number.toString(16);
               // Now we need to zero pad it if you actually want the full 32 chars.
               while (hashtext.length() < 32)
               {
                    hashtext = "0" + hashtext;
               }
               return hashtext;
          }
          catch (NoSuchAlgorithmException e)
          {
               throw new RuntimeException(e);
          }
     }
     
     public static String readableFileSize(long size) {
          if(size <= 0) return "0";
          final String[] units = new String[] { "B", "KB", "MB", "GB", "TB" };
          int digitGroups = (int) (Math.log10(size)/Math.log10(1024));
          return new DecimalFormat("#,##0.#").format(size/Math.pow(1024, digitGroups)) + " " + units[digitGroups];
      }
}
