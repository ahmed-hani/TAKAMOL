package es.cls.dms.dbo.mappings;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.json.JSONException;
import org.json.JSONObject;

public class ContentType
{
     private String dKey;
     private String name;
     private String description;
     private String csTableId;
     private String type;
     private String csTableName;
     
     public String getCsTableName()
     {
          return csTableName;
     }
     
     public void setCsTableName(String csTableName)
     {
          this.csTableName = csTableName;
     }
     
     public String getDKey()
     {
          return dKey;
     }
     
     public void setDKey(String dKey)
     {
          this.dKey = dKey;
     }
     
     public String getName()
     {
          return name;
     }
     
     public void setName(String name)
     {
          this.name = name;
     }
     
     public String getDescription()
     {
          return description;
     }
     
     public void setDescription(String description)
     {
          this.description = description;
     }
     
     public String getCsTableId()
     {
          return csTableId;
     }
     
     public void setCsTableId(String csTableId)
     {
          this.csTableId = csTableId;
     }
     
     public String getType()
     {
          return type;
     }
     
     public void setType(String type)
     {
          this.type = type;
     }
     
     public JSONObject mapToJson() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException, JSONException,
               NoSuchMethodException, SecurityException
     {
          JSONObject retVal = new JSONObject();
          
          Field[] fields = this.getClass().getDeclaredFields();
          Method m = null;
          
          String fieldName = "";
          for (Field field : fields)
          {
               fieldName = field.getName();
               m = this.getClass().getMethod("get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1));
               retVal.put(field.getName() , m.invoke(this));
          }
          
          return retVal;
          
     }
     
}
