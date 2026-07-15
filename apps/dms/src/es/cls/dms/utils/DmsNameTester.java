package es.cls.dms.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DmsNameTester
{
     
     public static boolean testNameObject(String nameObject)
     {
          Pattern p = Pattern.compile("[_][\\d]+");
          Matcher m = p.matcher(nameObject);
          return m.matches();
          
     }
     
     public static boolean getnumberInNameObject(String nameObject)
     {
          Pattern p = Pattern.compile("[_][\\d]+");
          Matcher m = p.matcher(nameObject);
          return m.matches();
          
     }
}
