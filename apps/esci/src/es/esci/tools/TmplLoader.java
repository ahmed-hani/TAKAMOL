/*
 * Created on 15 oct. 2012
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import es.cls.core.ESClass;
import es.cls.core.HashtableParams;

public class TmplLoader extends ESClass {

    public TmplLoader() {
    }

    public TmplLoader(HashtableParams htParams) {
        super(htParams);
    }
    
    public void execute() {
        String indexName = getParamString("IndexName");
        MultiTmplLoader mtl = new MultiTmplLoader(indexName);
        String resp = mtl.loadAll();
        setParamValue("StringResp", resp);
    }
    
}
