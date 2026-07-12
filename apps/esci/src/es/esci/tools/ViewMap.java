/*
 * Created on 26 févr. 2013
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.sql.ResultSet;
import java.util.List;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import es.cls.core.ESClass;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.dynapi.annot.Description;
import es.cls.dynapi.annot.Module;
import es.cls.dynapi.annot.ModuleObject;

@Module(name = "esca", title = "Content Analytics")
@ModuleObject(name = "escaTools", desc = "ES-CA Tools", module = "esca")
@Path("/tools")
public class ViewMap extends ESClass {

    @GET
    @Path("{viewmap}")
    @Produces(MediaType.TEXT_PLAIN)
    @Description("Get the view map")
    public String getViewMap() {
        StringBuffer sbf = new StringBuffer(128);
        sbf.append("es.viewMap = {};");
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select TABLENAME, COMPVIEW From CSTABLES Where COMPVIEW IS NULL or COMPVIEW = ''";
            rs = db.execQueryPrepareStatement("CSTABLES", sql, (List<DBUtil.Field>)null);
            while (rs != null && rs.next()) {
                String table = db.getFieldValue(rs, "TABLENAME");
                String view = db.getFieldValue(rs, "COMPVIEW");
                String[] parts = view.split(":");
                if (parts.length == 2 && parts[0].equals("TableName")) {
                    sbf.append("es.viewMap['" + parts[1] + "'] = '" + table + "';");
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return sbf.toString();
    }

}
