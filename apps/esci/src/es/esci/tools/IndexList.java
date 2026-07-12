/*
 * Created on 19 juin 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.util.List;

import es.esci.admin.CollectionName;
import es.esci.admin.SolrCloudAdmin;

public class IndexList {

    public IndexList() {
    }
    
    public String getFirstIndexName() {
        String name = null;
        SolrCloudAdmin admin = new SolrCloudAdmin();
        List<CollectionName> list = admin.getCollectionList();
        if (list.size() > 0) {
            name = list.get(0).getName();
        } else {
            name = "_none_";
        }
        return name;
    }

}
