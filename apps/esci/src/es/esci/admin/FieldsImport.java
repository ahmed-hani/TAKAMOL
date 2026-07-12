package es.esci.admin;


import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.sis.FTFactory;
import es.cls.sis.FTPar;
import es.cls.sis.SisService;
//import es.esci.admin.schema.ESSolrField;

public class FieldsImport  {
//    List<ESSolrField> fields;
    
//    public FieldsImport(JSONObject jsonobject) throws Exception {
//        super(jsonobject);
//    }

    public FieldsImport() {
        
    }
    
    public List<TableField> getFields(String core) {
        List<TableField> list = new ArrayList<>();
        
        String indexName = getIndexName(core);
        
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select DBNAME, TABLENAME From CSTABLES Where FULLTEXTINDEX = ?";
            List<Field> lField = new ArrayList<Field>();
            lField.add(new Field("FULLTEXTINDEX", indexName));
            rs = db.execQueryPrepareStatement("CSTABLES", sql, lField);
            
            while (rs != null && rs.next()) {
                TableDesc tdesc = new TableDesc(rs.getString("DBNAME"), rs.getString("TABLENAME"));
                String[] flds = tdesc.getAllFTSearchableFields(false).split(",");
                for (String field : flds) {
                    field = field.trim();
                    String label = tdesc.getFieldProp(field, "desc");
                    String type = tdesc.getFieldProp(field, "type");
                    if (type.equals("datetime")) {
                        type = "date";
                    } else if (type.equals("numeric")) {
                        type = "long";
                    } else {
                        type = "string";
                    }
                    String min = tdesc.getFieldProp(field, "min");
                    String ft = tdesc.getFieldProp(field, "fttype");
                    boolean stored = min.length() > 0 || ft.indexOf("s") > -1;
                    boolean multi = tdesc.getFieldProp(field, "multi").equalsIgnoreCase("checked");
                    
                    TableField tableField = new TableField(field, type, label, true, stored, multi);
                    
                    list.add(tableField);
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
        
        return list;

    }
    
    private String getIndexName(String core) {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        return ftPar.getIndexNameByPath("core:" + core);
    }
}
