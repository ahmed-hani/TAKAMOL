/*
 * Created on 5 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.qry;


import es.cls.qry.Query;
import es.cls.qry.QueryManagerImpl;

public class EscaQueryManager extends QueryManagerImpl {
    
    @Override
    public String getQueryText(int id) throws Exception {
        Query query = new EscaQuery(id);
        query.read();
        return query.getQueryText();
    }

}
