package es.cls.dms.dbo.mappings;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.json.JSONException;
import org.json.JSONObject;

public class DmsDocInfo
{
     String contentTypeTableName;
     String contentTypeRecordKey;
     String contentTypeId;
     
     public String getContentTypeId()
     {
          return contentTypeId;
     }

     public void setContentTypeId(String contentTypeId)
     {
          this.contentTypeId = contentTypeId;
     }

     public String getContentTypeTableName()
     {
          return contentTypeTableName;
     }
     
     public void setContentTypeTableName(String contentTypeTableName)
     {
          this.contentTypeTableName = contentTypeTableName;
     }
     
     public String getContentTypeRecordKey()
     {
          return contentTypeRecordKey;
     }
     
     public void setContentTypeRecordKey(String contentTypeRecordKey)
     {
          this.contentTypeRecordKey = contentTypeRecordKey;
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
