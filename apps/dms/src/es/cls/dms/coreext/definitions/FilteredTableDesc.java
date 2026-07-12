/**
 * 
 */
package es.cls.dms.coreext.definitions;

import es.cls.core.db.TableDesc;
import es.cls.prf.prfProfileAPI;

/**
 * @author ara
 *
 */
public class FilteredTableDesc
{
     
     private TableDesc     _tdesc;
     private prfProfileAPI _profileObject;
     
     public FilteredTableDesc(TableDesc _tdesc, prfProfileAPI _profileObject)
     {
          super();
          this._tdesc = _tdesc;
          this._profileObject = _profileObject;
     }
     
     public TableDesc getTdesc()
     {
          return _tdesc;
     }
     
     public void setTdesc(TableDesc _tdesc)
     {
          this._tdesc = _tdesc;
     }
     
     public prfProfileAPI getProfileObject()
     {
          return _profileObject;
     }
     
     public void setProfileObject(prfProfileAPI _profileObject)
     {
          this._profileObject = _profileObject;
     }
     
}
