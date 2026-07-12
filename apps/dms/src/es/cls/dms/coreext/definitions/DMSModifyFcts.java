/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.jdom.Element;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActions;
import es.cls.bam.actions.bamActionsDflt;
import es.cls.bam.actions.bamActionsDoc;
import es.cls.bsk.bskMngObjRcd;
import es.cls.core.clsStaticData;
import es.cls.core.db.CheckFields;
import es.cls.core.db.DBConnectionManager;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.IgetDBFromPool;
import es.cls.core.db.KeysSplitter;
import es.cls.core.db.LockManager;
import es.cls.core.db.Record.StructRcd;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.TIJob;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.details.DetailsManager;
import es.cls.core.db.transaction.RecordSet;
import es.cls.core.db.transaction.RecordSetContainer;
import es.cls.core.db.transaction.RecordSetUtils;
import es.cls.core.db.trigger.TriggerDispatcher;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.stdservlet.Resources;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.sysobjects.TableMng;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.pki.SignInfoStore;
import es.cls.prf.prfObject;
import es.cls.prf.prfObjectManager;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfRules;
import es.cls.prf.prfTools;
import es.cls.ras.URIAnnotations;
import es.cls.sis.IncIndexManager;
import es.cls.uri.ESURI;
import es.cls.uri.ESURILinks;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.srv.doc.Doc;

/**
 * <br/>
 * $ Revision: 1.1 $ <br/>
 * $ Date: yyyy/MM/dd HH:mm:ss $
 */
public class DMSModifyFcts implements IgetDBFromPool, AutoCloseable
{
     private Hashtable<String, ClsModifyDB> mHtDB;
     private UpdateLinksAndFT               mOmaj;
     private ArrayList<ArrayList<String>>   mErrorMessages;
     private Vector<StructRcd>              vectrInfos;
     private Vector<ESDoc>                  docsToDelete;
     private Vector<ESDB>                   annotsToDelete;
     private Vector<ESURI>                  rectagsToDelete;
     private Vector<ESURI>                  linksToDelete;
     private Vector<RecordSigner>           recordsSigner;
     private String                         sTansactionKey;
     private boolean                        bClosed     = false;
     /**
      * Logs a certificate of removal for deleting documents (norme : Nf42013)
      **/
     private boolean                        elimNF42013 = false;
     private String                         connMgrId;
     
     /**
      * Creates a new instance of clsModify
      * 
      * param session A HttpSession object
      * 
      * @param errorMessages
      *             The list containing all error messages append during a transactional update
      */
     public DMSModifyFcts(ArrayList<ArrayList<String>> errorMessages)
     {
          vectrInfos = new Vector<StructRcd>();
          mHtDB = new Hashtable<String, ClsModifyDB>();
          mOmaj = new UpdateLinksAndFT();
          mErrorMessages = errorMessages;
          // adding LockManager functionnality
          String strUser = (String) CurrentESSession.getAttribute("usercode");
          if (strUser == null || strUser.equals(""))
          {
               strUser = clsStaticData.getGuestUserCode();
          }
          this.sTansactionKey = LockManager.getInstance().beginTrans(strUser);
          docsToDelete = new Vector<ESDoc>();
          annotsToDelete = new Vector<ESDB>();
          recordsSigner = new Vector<RecordSigner>();
          rectagsToDelete = new Vector<ESURI>();
          linksToDelete = new Vector<ESURI>();
          connMgrId = Integer.toHexString(DBConnectionManager.getInstance().hashCode());
     }
     
     /**
      * Update/insert a records list
      * 
      * @param dbName
      *             The data base name
      * @param tableName
      *             The table name
      * @param bCheck
      *             If true, check the content ok records
      * @param keyTo
      *             The precedent key value
      * @param records
      *             The list of records to modify. This list must contain Hashtable objects representing each record to modify/insert. Each hash table contains fields names to update: a field name must be composed of two parts: 1- table name 2- field name ex. "CSFORMS.FormName" If you want to insert a new record, the hash table does not contains the '#ukvalue#' key
      * @return an int[] containing [0]: 0/1 error/succes [1]: key of first inserted (if key is owned by dportal) [2]: nb inserted
      */
     public String[] modifyOneTable(String dbName, String tableName, boolean bCheck, String keyTo, Vector<Hashtable<String, Object>> records, String version)
               throws Exception
     {
          return modifyOneTable(null , "" , dbName , tableName , bCheck , keyTo , records,version);
     }
     
     /**
      * Update/insert a records list
      * 
      * @param objProfile
      *             Object Profile or null
      * @param sContext
      *             Context Service
      * @param dbName
      *             The data base name
      * @param tableName
      *             The table name
      * @param bCheck
      *             If true, check the content ok records
      * @param keyTo
      *             The precedent key value
      * @param records
      *             The list of records to modify. This list must contain Hashtable objects representing each record to modify/insert. Each hash table contains fields names to update: a field name must be composed of two parts: 1- table name 2- field name ex. "csForms.FormName" If you want to insert a new record, the hash table does not contains the '#ukvalue#' key
      * @return an int[] containing [0]: 0/1 error/succes [1]: key of first inserted (if key is owned by dportal) [2]: nb inserted
      * @throws Exception
      */
     public String[] modifyOneTable(prfProfileAPI objProfile, String sContext, String dbName, String tableName, boolean bCheck, String keyTo,
               Vector<Hashtable<String, Object>> records, String version) throws Exception
     {
          return modifyOneTable(objProfile , sContext , dbName , tableName , bCheck , keyTo , records , false, version);
     }
     
     /**
      * Update/insert a records list
      * 
      * @param objProfile
      *             Object Profile or null
      * @param sContext
      *             Context Service
      * @param dbName
      *             The data base name
      * @param tableName
      *             The table name
      * @param bCheck
      *             If true, check the content ok records
      * @param keyTo
      *             The precedent key value
      * @param records
      *             The list of records to modify. This list must contain Hashtable objects representing each record to modify/insert. Each hash table contains fields names to update: a field name must be composed of two parts: 1- table name 2- field name ex. "csForms.FormName" If you want to insert a new record, the hash table does not contains the '#ukvalue#' key
      * @param checkunicity
      *             if you don't want to check existence content
      * @return an int[] containing [0]: 0/1 error/succes [1]: key of first inserted (if key is owned by dportal) [2]: nb inserted
      * @throws Exception
      */
     public String[] modifyOneTable(prfProfileAPI objProfile, String sContext, String dbName, String tableName, boolean bCheck, String keyTo,
               Vector<Hashtable<String, Object>> records, boolean checkunicity, String version) throws Exception
     {
          String errorMsg = null;
          // efr : Modification du type des éléments
          String sret[] = new String[3];
          sret[0] = "0";
          sret[1] = "";
          sret[2] = "0";
          
          int nbErr = 0;
          if (records.isEmpty())
          {
               // no record to insert : guess it's not an error only do redirect
               sret[0] = "1";
               sret[1] = "";
               sret[2] = "0";
               return sret;
          }
          // check param a été appelé => il y a un paramètre DBName et TableName
          RecordExt clsRec = new RecordExt(dbName , tableName);
          clsRec.setCheckunicity(checkunicity);
          // on passe un clsDBUtil Systeme externe à clsRec pour garder
          // possibilité de commit/rollback
          setDBUtilSys(clsRec);
          
          // on passe un clsDBUtil externe à clsRec pour garder possibilité de
          // commit/rollback
          setDBUtilProc(clsRec , dbName);
          
          // on passe la session pour clsRec puisse insérer dans CSINDEXSRC
          // indexation FullText
          CheckFields chkFields = new CheckFields(dbName , tableName);
          mErrorMessages.addAll(chkFields.getErrorMessagesList());
          for (int g = 0; g < records.size(); g++)
          {
               Hashtable<String, Object> htRecordModified = new Hashtable<String, Object>();
               
               Hashtable<String, Object> htRecordSource = records.elementAt(g);
               if(version != null)
            	   htRecordSource.put("#VersionType#",version);
               if (keyTo != null)
                    if (keyTo.length() > 0)
                         updateUKValueinHash(htRecordSource , keyTo);
               // chkFields ajoute les champs ayant des valeurs par défaut, de type
               // automatique, obligatoires, ...
               if (chkFields.execute(htRecordSource , htRecordModified , bCheck))
               {
                    // CheckFields est OK on ajoute le record dans la liste des
                    // recors à insérer/updater
                    clsRec.addRecord(htRecordModified , htRecordSource , objProfile , sContext , mOmaj);
               }
               else
               {
                    clsStaticData.tra.warn("CheckFieldsError : " + chkFields.getErrorMessages());
                    nbErr++;
               }
          }
          if (nbErr == 0)
          {
               // nb inserted/updated
               int intNbr = 0;
               try
               {
                    intNbr = clsRec.execute(mOmaj);
               }
               catch (Exception e)
               {
                    clsStaticData.tra.debug(e.getMessage());
               }
               sret[2] = intNbr + "";
               // key of first inserted (if key is owned by dportal)
               // iret[1] = clsRec.iFirstDone();
               sret[1] = clsRec.getFirstKey();
               // 0/1 succes/error (succes if count of inserted = count to be
               // inserted
               sret[0] = (clsRec.countRecord() == intNbr) ? "1" : "0";
               // récupère message erreur si existe
               errorMsg = clsRec.getErrorMsg();
               if (errorMsg != null)
               {
                    ArrayList<String> oneMess = new ArrayList<String>();
                    oneMess.add(errorMsg);
                    mErrorMessages.add(oneMess);
               }
               // Profiles Management
               // if (objProfile != null ||
               // prfTools.getPRFService().getPrfRulesMode()) {
               Vector<StructRcd> vectInfos;
               vectInfos = clsRec.getVectInfos();
               for (int i = 0; i < vectInfos.size(); i++)
               {
                    vectrInfos.add(vectInfos.get(i));
               }
               // }
          }
          // iret <= 0 : error
          // iret > 0 : newkey (if one inserted) or count of records inserted
          return sret;
     }
     
     /**
      * Get Vector Records informations in profile mode
      * 
      * @return Vector Records informations
      * @see es.cls.core.db.Record.StructRcd
      */
     public Vector<StructRcd> getVectorRcdProfiles()
     {
          return this.vectrInfos;
     }
     
     /** @deprecated use doJob */
     public int doPrfJob(long lTime) throws Exception
     {
          return doJob(lTime);
     }
     
     /**
      * Call Objects Profile Manager to send object in each Profile/Service Call BIS Call Control details API Clear BSK references
      * 
      * @return Number of Records send to Profiles/Services
      * @throws Exception
      */
     public int doJob(long lTime) throws Exception
     {
          int iReturn , iNbRcds;
          boolean bRulesActivated = prfTools.getPRFService().getPrfRulesMode();
          StructRcd infosRcd;
          prfObjectManager objMng = null;
          ESURI uri;
          iReturn = 0;
          iNbRcds = vectrInfos.size();
          for (int i = 0; i < iNbRcds; i++)
          {
               infosRcd = vectrInfos.get(i);
               if (infosRcd.getUKValue() != null)
               {
                    if (infosRcd.getMode().equals("D"))
                    {
                         bskMngObjRcd.deleteAllReferences(infosRcd.getDBName() , infosRcd.getTBName() , infosRcd.getUKValue());
                    }
                    if (infosRcd.getMode().equals("M"))
                    {
                         try
                         {
                              Resources ress = Resources.getInstance();
                              // remove cache for Code=...
                              ress.clearForRecord(Doc.ETAGSEP + ESDB.toURI(infosRcd.getDBName() , infosRcd.getTBName() , infosRcd.getUKValue())
                                        + Doc.ETAGSEP);
                              // remove cache for Keys contains Code
                              ress.clearForRecord(Doc.ETAGSEP + ESDB.toURI(infosRcd.getDBName() , infosRcd.getTBName() , "") + Doc.ETAGSEP);
                         }
                         catch (Exception e)
                         {
                              es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
                    
                    // Control details
                    if (infosRcd.getHtRcdUnchecked() != null && infosRcd.getHtRcdUnchecked().containsKey(RecordSetUtils.HSH_RECORD))
                    {
                         Element eltRecord = (Element) infosRcd.getHtRcdUnchecked().get(RecordSetUtils.HSH_RECORD);
                         if (eltRecord != null)
                         {
                              RecordSetContainer rc = new RecordSetContainer();
                              RecordSet rs = new RecordSet(infosRcd.getDBName() , infosRcd.getTBName() , infosRcd.getProfile() ,
                                        infosRcd.getContext());
                              rc.addRecordSet(rs);
                              
                              RecordSetUtils rsu = new RecordSetUtils(eltRecord);
                              es.cls.core.db.transaction.RecordSet.Record record = rs.addRecord(infosRcd.getUKValue() ,
                                        new Hashtable<String, Object>());
                              try
                              {
                                   rsu.addRecordSets(eltRecord , record);
                                   rc.save();
                              }
                              catch (Exception e)
                              {
                                   es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                              }
                         }
                    }
                    
                    if (infosRcd.getProfile() != null)
                    {
                         try
                         {
                              if (infosRcd.getMode().equals("I") || infosRcd.getMode().equals("M") || infosRcd.getMode().equals("D"))
                              {
                                   uri = URISolver.resolve(ESDB.toURI(infosRcd.getProfile().profile().getProfileDBName() , infosRcd.getProfile()
                                             .profile().getProfileDBTable() , infosRcd.getUKValue()));
                                   objMng = new prfObjectManager(uri , infosRcd.getProfile());
                                   objMng.attributes(infosRcd.getHtRcd());
                                   if (infosRcd.getMode().equals("I"))
                                   {
                                        objMng.doAction(prfObject.RMActions.CREATE , infosRcd.getContext() , infosRcd.getHtRcd() != null ? infosRcd
                                                  .getHtRcd().toString() : "" , "" , iNbRcds == 1 ? String.valueOf(lTime) : "-1" , "1");
                                   }
                                   else if (infosRcd.getMode().equals("M"))
                                   {
                                        objMng.doAction(prfObject.RMActions.MODIFY , infosRcd.getContext() , infosRcd.getHtRcd() != null ? infosRcd
                                                  .getHtRcd().toString() : "" , "" , iNbRcds == 1 ? String.valueOf(lTime) : "-1" , "1");
                                   }
                                   else if (infosRcd.getMode().equals("D"))
                                   {
                                        objMng.doAction(prfObject.RMActions.REMOVE , infosRcd.getContext() , "" , "" ,
                                                  iNbRcds == 1 ? String.valueOf(lTime) : "-1" , "1");
                                   }
                                   if (objMng != null && objMng.getMessages().size() > 0)
                                   {
                                        throw objMng.getMessages().get(0);
                                   }
                                   iReturn++;
                              }
                         }
                         catch (Exception e)
                         {
                              es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                              throw e;
                         }
                    }
                    else
                    {
                         prfProfileAPI objNewProfile = null;
                         if (bRulesActivated && infosRcd.getMode().equals("I"))
                         {
                              // retrouver le profil dans les règles
                              try
                              {
                                   TableDesc tbDesc = new TableDesc(infosRcd.getDBName() , infosRcd.getTBName());
                                   prfRules objPrfRules = new prfRules();
                                   objNewProfile = objPrfRules.getInsertRuleProfileTarget(tbDesc , infosRcd.getUKValue());
                                   if (objNewProfile != null)
                                   {
                                        uri = URISolver.resolve(ESDB.toURI(infosRcd.getDBName() , infosRcd.getTBName() , infosRcd.getUKValue()));
                                        objMng = new prfObjectManager(uri , objNewProfile);
                                        objMng.attributes(infosRcd.getHtRcd());
                                        String sContext = infosRcd.getContext();
                                        if (sContext == null || sContext.length() == 0)
                                        {
                                             sContext = "PRF,Rules";
                                        }
                                        objMng.doAction(prfObject.RMActions.CREATE , sContext , infosRcd.getHtRcd() != null ? infosRcd.getHtRcd()
                                                  .toString() : "" , "" , iNbRcds == 1 ? String.valueOf(lTime) : "-1" , "1");
                                        iReturn++;
                                   }
                              }
                              catch (Exception e)
                              {
                                   es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                              }
                         }
                         // no profile
                         if (objNewProfile == null)
                         {
                              uri = URISolver.resolve(ESDB.toURI(infosRcd.getDBName() , infosRcd.getTBName() , infosRcd.getUKValue()));
                              if (infosRcd.getMode().equals("I"))
                              {
                                   bamTools.logActionRcdCheckTableName(bamActionsDflt.CREATE , infosRcd.getContext() ,
                                             infosRcd.getHtRcd() != null ? infosRcd.getHtRcd().toString() : "" , "" , uri , null ,
                                             iNbRcds == 1 ? String.valueOf(lTime) : "-1" , String.valueOf(iNbRcds));
                              }
                              else if (infosRcd.getMode().equals("M"))
                              {
                                   bamTools.logActionRcdCheckTableName(bamActionsDflt.MODIFY , infosRcd.getContext() ,
                                             infosRcd.getHtRcd() != null ? infosRcd.getHtRcd().toString() : "" , "" , uri , null ,
                                             iNbRcds == 1 ? String.valueOf(lTime) : "-1" , String.valueOf(iNbRcds));
                              }
                              else if (infosRcd.getMode().equals("D"))
                              {
                                   bamTools.logActionRcdCheckTableName(bamActionsDflt.MODIFY , infosRcd.getContext() , "" , "" , uri , null ,
                                             iNbRcds == 1 ? String.valueOf(lTime) : "-1" , String.valueOf(iNbRcds));
                              }
                         }
                    }
               }
          }
          
          return iReturn;
     }
     
     /**
      * Use the sign infos store associated to the table to store records signature
      * 
      * @throws Exception
      */
     public void doSignJob() throws Exception
     {
          StructRcd infosRcd;
          
          int iNbRcds = vectrInfos.size();
          for (int i = 0; i < iNbRcds; i++)
          {
               infosRcd = vectrInfos.get(i);
               infosRcd.storeSignature(this.getFromDBUtilPool(infosRcd.getDBName()));
          }
     }
     
     /**
      * Set the data base system
      * 
      * @param clsRec
      *             The clsRecord object to init.
      * @return true if all is Ok, else false
      */
     private boolean setDBUtilSys(RecordExt clsRec) throws SQLException, Exception
     {
          boolean bRet = false;
          DBUtil dbSys = getFromDBUtilPool("");
          if (dbSys != null)
          {
               clsRec.setDBUtilSys(dbSys);
               bRet = true;
          }
          return bRet;
     }
     
     /**
      * Set the work data base
      * 
      * @param clsRec
      *             The clsRecord object to init.
      * @return true if all is Ok, else false
      */
     private boolean setDBUtilProc(RecordExt clsRec, String dbname) throws SQLException, Exception
     {
          boolean bRet = false;
          DBUtil dbData = getFromDBUtilPool(dbname);
          if (dbData != null)
          {
               clsRec.setDBUtilProc(dbData);
               bRet = true;
          }
          return bRet;
     }
     
     /**
      * If this parameter is true, logs a certificate of removal for deleting documents
      * 
      * @param elimNF42013
      */
     public void setElimNF42013(boolean elimNF42013)
     {
          this.elimNF42013 = elimNF42013;
     }
     
     /**
      * Get a clsDBUtil object from a data bases pool
      * 
      * @param strDBName
      *             The data base name
      * @return A clsDBUtil corresponding to strDBName
      */
     public DBUtil getFromDBUtilPool(String strDBName) throws SQLException, Exception
     {
          ClsModifyDB modifyDB = mHtDB.get(getDBKey(strDBName));
          if (modifyDB == null)
          {
               DBUtil db = new DBUtil(strDBName);
               modifyDB = new ClsModifyDB(db , db.getAutoCommit());
               mHtDB.put(getDBKey(strDBName) , modifyDB);
               // on positionne la connexion à la base à autocommit=false
               db.setAutoCommit(false);
          }
          return modifyDB.getDB();
     }
     
     private String getDBKey(String strDBName)
     {
          return connMgrId + "|" + strDBName;
     }
     
     public boolean isClosed()
     {
          return this.bClosed;
     }
     
     /**
      * Update '#ukvalue#' hash table key with strKeyVal
      * 
      * @param htRecordSource
      *             The hash table to update
      * @param strKeyVal
      *             The update key value
      */
     private void updateUKValueinHash(Hashtable<String, Object> htRecordSource, String strKeyVal)
     {
          for (Enumeration<String> e = htRecordSource.keys(); e.hasMoreElements();)
          {
               String strKey = e.nextElement();
               String strValue = htRecordSource.get(strKey).toString();
               if (strValue.compareToIgnoreCase("#ukvalue#") == 0)
               {
                    htRecordSource.remove(strKey);
                    htRecordSource.put(strKey , strKeyVal);
               }
          }
     }
     
     /**
      * Commit the databases pool and makes all full text and link job
      */
     public void commitDBUtilPool() throws Exception
     {
          DBUtil dbSys = null;
          try
          {
               for (Enumeration<ClsModifyDB> e = mHtDB.elements(); e.hasMoreElements();)
               {
                    ClsModifyDB modifyDB = e.nextElement();
                    DBUtil db = modifyDB.getDB();
                    db.commit();
               }
               // suppression des signatures
               deleteSignatures();
               // suppression des docs
               deleteDocs();
               // suppression des tags
               deleteTags();
               
               // suppression des liens uri
               deleteLinksURI();
               // on met à jour les liens +indexation TI
               deleteAnnots();
               
               dbSys = new DBUtil();
               mOmaj.doLinksJob();
               mOmaj.doTIJob(dbSys);
               mOmaj.doReverseLinksJob(dbSys);
               
          }
          catch (Exception e)
          {
               throw e;
          }
          finally
          {
               DBUtil.close(dbSys);
          }
          // adding LockManager functionnality
          String strUser = (String) CurrentESSession.getAttribute("usercode");
          if (strUser == null || strUser.equals(""))
          {
               strUser = clsStaticData.getGuestUserCode();
          }
          LockManager.getInstance().commit(strUser , this.sTansactionKey);
     }
     
     private void deleteSignatures()
     {
          try
          {
               SignInfoStore.startBatchForSignatureDelete(1000);
               
               for (int i = 0; i < recordsSigner.size(); i++)
               {
                    RecordSigner recordsigner = recordsSigner.get(i);
                    recordsigner.deleteRecordSignatures();
               }
               
               SignInfoStore.endBatchForSignatureDelete();
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("" , e);
               SignInfoStore.clearBatchForSignatureDelete();
          }
     }
     
     /**
      * Delete (physically) all documents
      */
     public void deleteDocs()
     {
          if (docsToDelete.size() > 0)
          {
               int count = 0;
               Long key = null;
               try
               {
                    if (elimNF42013)
                    {
                         bamActionsDoc ba = new bamActionsDoc(bamActionsDoc.DOCCRTFELIM);
                         ba.setCount(String.valueOf(docsToDelete.size()));
                         bamTools.logAction(ba);
                         key = ba.getLogKey();
                    }
                    for (int i = 0; i < docsToDelete.size(); i++)
                    {
                         ESDoc doc = docsToDelete.get(i);
                         doc.delete(true , key);
                         count++;
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error("" , e);
               }
               finally
               {
                    if (elimNF42013)
                    {
                         try
                         {
                              bamActions ba = new bamActionsDoc(bamActionsDoc.DOCCRTFELIM);
                              ba.setCount(String.valueOf(count));
                              ba.setInfosIn(String.valueOf(key));
                              bamTools.logAction(ba);
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error("" , e);
                         }
                         
                    }
               }
          }
     }
     
     /**
      * Delete all tags
      */
     public void deleteTags()
     {
          if (rectagsToDelete != null && !rectagsToDelete.isEmpty())
          {
               try
               {
                    for (ESURI uri : rectagsToDelete)
                    {
                         uri.getTagManager().untagAll();
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
     }
     
     /**
      * Delete all links
      */
     public void deleteLinksURI()
     {
          if (linksToDelete != null && !linksToDelete.isEmpty())
          {
               try
               {
                    for (ESURI uri : linksToDelete)
                    {
                         ESURILinks esuri = new ESURILinks(uri.toString() , false);
                         esuri.deleteAll();
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
     }
     
     /**
      * Delete all annotations
      */
     public void deleteAnnots()
     {
          if (annotsToDelete != null && !annotsToDelete.isEmpty())
          {
               URIAnnotations annots = new URIAnnotations();
               try
               {
                    for (ESDB esdb : annotsToDelete)
                    {
                         annots.clear(esdb.toString());
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
     }
     
     /**
      * Rollback the data bases pool
      */
     public void rollBackDBUtilPool() throws SQLException
     {
          for (Enumeration<ClsModifyDB> e = mHtDB.elements(); e.hasMoreElements();)
          {
               ClsModifyDB modifyDB = e.nextElement();
               DBUtil db = modifyDB.getDB();
               db.rollback();
          }
          // adding LockManager functionnality
          String strUser = (String) CurrentESSession.getAttribute("usercode");
          if (strUser == null || strUser.equals(""))
          {
               strUser = clsStaticData.getGuestUserCode();
          }
          LockManager.getInstance().rollBack(strUser , this.sTansactionKey);
     }
     
     /**
      * Close the databases pool Reinit the database connection autocommit state
      */
     public void closeDBUtilPool()
     {
          if (!bClosed)
          {
               for (Enumeration<ClsModifyDB> e = mHtDB.elements(); e.hasMoreElements();)
               {
                    DBUtil db;
                    ClsModifyDB modifyDB;
                    boolean autoCom;
                    
                    modifyDB = e.nextElement();
                    db = modifyDB.getDB();
                    autoCom = modifyDB.getAutoCom();
                    db.setAutoCommit(autoCom);
                    DBUtil.close(db);
               }
               if (mHtDB != null)
               {
                    mHtDB.clear();
                    mHtDB = null;
               }
               bClosed = true;
          }
     }
     
     @Override
     protected void finalize() throws Throwable
     {
          try
          {
               if (!bClosed)
               {
                    clsStaticData.tra.warn("Missing ModifyFcts.close() : ");
                    closeDBUtilPool();
               }
          }
          finally
          {
               super.finalize();
          }
     }
     
     private void addDocsTodelete(String strDBName, String strTableName, String strKeys) throws Exception
     {
          ServiceImpl coreService = (ServiceImpl) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_CORE);
          String deleteDocs = coreService.getParamValue("DeleteDocs" , "false");
          if (deleteDocs.equalsIgnoreCase("true"))
          {
               StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
               while (stKeys.hasMoreElements())
               {
                    String strKey = stKeys.nextToken();
                    strKey = strKey.replaceAll("'" , "");
                    ESDoc[] docs = ESDoc.fromRecord(new ESDocRecord(strDBName , strTableName , strKey));
                    for (int i = 0; i < docs.length; i++)
                    {
                         docsToDelete.add(docs[i]);
                    }
               }
          }
     }
     
     private void addAnnotsTodelete(String strDBName, String strTableName, String strKeys) throws Exception
     {
          StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
          while (stKeys.hasMoreElements())
          {
               String strKey = stKeys.nextToken();
               strKey = strKey.replaceAll("'" , "");
               
               ESDB esdb = new ESDB(strDBName , strTableName , strKey);
               annotsToDelete.add(esdb);
          }
     }
     
     /**
      * Fill vector of URI links to be deleted
      * 
      * @param objProfile
      * @param strDBName
      * @param strTableName
      * @param strKeys
      * @throws Exception
      */
     private void addLinksURIsTodelete(prfProfileAPI objProfile, String strDBName, String strTableName, String strKeys) throws Exception
     {
          if (objProfile != null)
          {
               StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
               String prfuri = objProfile.toURI().toString();
               if (!prfuri.endsWith("/"))
               {
                    prfuri += "/";
               }
               while (stKeys.hasMoreElements())
               {
                    String strKey = stKeys.nextToken();
                    strKey = strKey.replaceAll("'" , "");
                    
                    ESPRF esprf = new ESPRF(prfuri + strKey);
                    linksToDelete.add(esprf);
               }
          }
          else
          {
               StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
               while (stKeys.hasMoreElements())
               {
                    String strKey = stKeys.nextToken();
                    strKey = strKey.replaceAll("'" , "");
                    
                    ESDB esdb = new ESDB(strDBName , strTableName , strKey);
                    linksToDelete.add(esdb);
               }
          }
     }
     
     /**
      * Fill vector of tags to be deleted
      * 
      * @param objProfile
      * @param strDBName
      * @param strTableName
      * @param strKeys
      *             suppid of CSTAG_REC table
      * @throws Exception
      */
     private void addTagsTodelete(prfProfileAPI objProfile, String strDBName, String strTableName, String strKeys) throws Exception
     {
          if (objProfile != null)
          {
               StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
               String prfuri = objProfile.toURI().toString();
               if (!prfuri.endsWith("/"))
               {
                    prfuri += "/";
               }
               while (stKeys.hasMoreElements())
               {
                    String strKey = stKeys.nextToken();
                    strKey = strKey.replaceAll("'" , "");
                    
                    ESPRF esprf = new ESPRF(prfuri + strKey);
                    rectagsToDelete.add(esprf);
               }
          }
          else
          {
               StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
               while (stKeys.hasMoreElements())
               {
                    String strKey = stKeys.nextToken();
                    strKey = strKey.replaceAll("'" , "");
                    
                    ESDB esdb = new ESDB(strDBName , strTableName , strKey);
                    rectagsToDelete.add(esdb);
               }
          }
          
     }
     
     private void addRecordsSigner(String strDBName, String strTableName, String strKeys) throws Exception
     {
          StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
          while (stKeys.hasMoreElements())
          {
               String strKey = stKeys.nextToken();
               strKey = strKey.replaceAll("'" , "");
               recordsSigner.add(new RecordSigner(strDBName , strTableName , strKey));
          }
     }
     
     /**
      * Delete a records list
      * 
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param keys
      *             The keys to delete ex: 12, 20, 30, ...
      */
     public void deleteRecords(String dbName, String tableName, String keys) throws Exception
     {
          deleteRecords(null , "" , dbName , tableName , keys);
     }
     
     private void handleDeleteBefore(String strDBName, String strTableName, String strKeys, prfProfileAPI objProfile)
     {
          // handle before delete trigger
          
          StringTokenizer stKeys = new StringTokenizer(strKeys , ", ");
          while (stKeys.hasMoreElements())
          {
               String strKey = stKeys.nextToken();
               // strKey = strKey.replaceAll("'", "");
               TriggerDispatcher triggerManagerbefore = new TriggerDispatcher(strDBName , strTableName , strKey , objProfile);
               
               triggerManagerbefore.setDelete();
               triggerManagerbefore.setSync(true);
               triggerManagerbefore.setBefore(true);
               triggerManagerbefore.run();
          }
          // end handle before trigger
     }
     
     /**
      * Delete a records list
      * 
      * @param objProfile
      *             Object Profile or null
      * @param sContext
      *             Context Service
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param keys
      *             The keys to delete ex: 12, 20, 30, ...
      * @throws Exception
      */
     public void deleteRecords(prfProfileAPI objProfile, String sContext, String dbName, String tableName, String keys) throws Exception
     {
          if (keys != null && !keys.equalsIgnoreCase(""))
          {
               TableDesc tdesc = new TableDesc(dbName , tableName);
               tableName = tdesc.getDBTable();
               
               // in case we're on a table view
               if (tdesc.getCompViewTableName() != null && tdesc.getCompViewTableName().length() > 0)
               {
                    tdesc = new TableDesc(dbName , tdesc.getCompViewTableName());
               }
               
               // control details
               DetailsManager dm = new DetailsManager(tdesc);
               if (dm.hasDetails())
               {
                    StringTokenizer stkKeys = new StringTokenizer(keys , "," , false);
                    String sKey;
                    while (stkKeys.hasMoreTokens())
                    {
                         sKey = stkKeys.nextToken();
                         if (sKey != null)
                         {
                              sKey = sKey.trim();
                         }
                         if (tdesc.isNumeric(tdesc.getUKField()))
                         {
                              if (sKey.startsWith("'"))
                              {
                                   sKey = sKey.substring(1);
                              }
                              if (sKey.endsWith("'"))
                              {
                                   sKey = sKey.substring(0 , sKey.length() - 1);
                              }
                         }
                         dm.removeAllLinks(sKey);
                    }
               }
               
               DBUtil dbData = getFromDBUtilPool(dbName);
               KeysSplitter ks = new KeysSplitter(keys , ',');
               Vector<String> keysBlocks = ks.getKeysBlocks();
               for (int i = 0; i < keysBlocks.size(); i++)
               {
                    String keysToDelete = keysBlocks.get(i);
                    String keysDisplay = dbData.getDisplay(tableName , keysToDelete);
                    
                    if (tableName.equals("CSBAMNFEVT"))
                    {
                         addRecordsSigner(dbName , tableName , keysToDelete);
                         if (tdesc.getInternalInc().equalsIgnoreCase("yes") && !tdesc.getFullTextIndex().equals("no"))
                         {
                              addTIAndLinksJob(dbName , tableName , keysToDelete , keysDisplay , dbData);
                         }
                         if (tdesc.getDocuments().equalsIgnoreCase("yes"))
                         {
                              addDocsTodelete(dbName , tableName , keysToDelete);
                         }
                         handleDeleteBefore(dbName , tableName , keysToDelete , objProfile);
                    }
                    else
                    {
                         mOmaj.addDetails1NAndLinkTiJobs(tdesc , keysToDelete);
                         addTIAndLinksJob(dbName , tableName , keysToDelete , keysDisplay , dbData);
                         addCSCountJob(dbName , tableName , keysToDelete , dbData);
                         addXMLContentJob(dbName , tableName , keysToDelete , dbData);
                         addRecordsSigner(dbName , tableName , keysToDelete);
                         addDocsTodelete(dbName , tableName , keysToDelete);
                         addTagsTodelete(objProfile , dbName , tableName , keysToDelete);
                         addAnnotsTodelete(dbName , tableName , keysToDelete);
                         addLinksURIsTodelete(objProfile , dbName , tableName , keysToDelete);
                         
                         handleDeleteBefore(dbName , tableName , keysToDelete , objProfile);
                    }
               }
               // this call don't need key's block segmentation
               dbData.execDeleteKeysInPrepareStatement(tdesc , MiscTool.stringToVector(keys , ","));
               
               // Profiles Management
               // if (objProfile != null) {
               StringTokenizer stkKeys;
               String sKey;
               StructRcd info;
               stkKeys = new StringTokenizer(keys , "," , false);
               while (stkKeys.hasMoreTokens())
               {
                    sKey = stkKeys.nextToken();
                    if (sKey != null)
                    {
                         sKey = sKey.trim();
                         info = new StructRcd(null , null , objProfile , sContext , dbName , tableName);
                         info.setUKValue(sKey , "D");
                         vectrInfos.add(info);
                    }
               }
               // }
          }
     }
     
     /**
      * Delete a records list
      * 
      * @param objProfile
      *             Object Profile or null
      * @param sContext
      *             Context Service
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param keys
      *             The keys to delete ex: 12, 20, 30, ...
      * @throws Exception
      */
     public void deleteSimpleRecords(String dbName, String tableName, List<Field> fields) throws Exception
     {
          
          TableDesc tdesc = new TableDesc(dbName , tableName);
          tableName = tdesc.getDBTable();
          
          // in case we're on a table view
          if (tdesc.getCompViewTableName() != null && tdesc.getCompViewTableName().length() > 0)
          {
               tdesc = new TableDesc(dbName , tdesc.getCompViewTableName());
          }
          
          // control details

   
          DBUtil dbData = getFromDBUtilPool(dbName);
          dbData.execDeletePrepareStatement(tableName , fields);
          
     }
     
     /**
      * delete documents and indexes
      * 
      * @param dbName
      *             database
      * @param tableName
      *             table name
      * @param keys
      *             record keys separated by comma (ex: 1, 2,..)
      * @param dbData
      *             DButil
      * @throws Exception
      */
     public void deleteDocsAndFT(String dbName, String tableName, String keys, DBUtil dbData) throws Exception
     {
          String keysDisplay = dbData.getDisplay(tableName , keys);
          addTIAndLinksJob(dbName , tableName , keys , keysDisplay , dbData);
          addCSCountJob(dbName , tableName , keys , dbData);
          addXMLContentJob(dbName , tableName , keys , dbData);
          addRecordsSigner(dbName , tableName , keys);
          StringTokenizer stKeys = new StringTokenizer(keys , ", ");
          while (stKeys.hasMoreElements())
          {
               String strKey = stKeys.nextToken();
               strKey = strKey.replaceAll("'" , "");
               ESDoc[] docs = ESDoc.fromRecord(new ESDocRecord(dbName , tableName , strKey));
               for (int i = 0; i < docs.length; i++)
               {
                    docsToDelete.add(docs[i]);
               }
          }
          // addDocsTodelete(dbName, tableName, keys);
     }
     
     /**
      * @param tiJob
      * @throws Exception
      */
     public void addTIJob(TIJob tiJob) throws Exception
     {
          mOmaj.addTIJob(tiJob);
     }
     
     /**
      * @param tiJobList
      * @throws Exception
      */
     public void addTIJobList(List<TIJob> tiJobList) throws Exception
     {
          mOmaj.addTIJobList(tiJobList);
     }
     
     /**
      * Prepare all full text and link job during a transactionnal delete
      * 
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param keys
      *             The keys to delete ex: 12, 20, 30, ...
      */
     private boolean addTIAndLinksJob(String dbName, String tableName, String keys, String keysDisplay, DBUtil pDbData) throws Exception
     {
          boolean bError = false;
          ResultSet rs = null;
          SimpleDateFormat dateFormater = new SimpleDateFormat("yyyyMMdd");
          try
          {
               TableDesc tdesc = new TableDesc(dbName , tableName);
               String ukField = tdesc.getUKField();
               String insertField = tdesc.getInsertionDateField();
               String fields = ukField;
               if (insertField != null)
               {
                    fields += "," + insertField;
               }
               rs = pDbData.execQueryIn("select " + fields + " from " + tableName + " where " + ukField + " in (" + keys + ")" , tdesc , 0);
               while (rs != null && rs.next())
               {
                    String strUKValue = rs.getString(ukField);
                    mOmaj.addLinksJob(tdesc , pDbData , strUKValue);
                    Date insertionDate = null;
                    if (insertField != null)
                    {
                         String insertionDateVal = pDbData.getFieldValue(rs , rs.getMetaData() , rs.findColumn(insertField) , tdesc , dateFormater ,
                                   tdesc.getInternalDateFormat(insertField) , false);
                         try
                         {
                              insertionDate = dateFormater.parse(insertionDateVal);
                         }
                         catch (ParseException e)
                         {}
                    }
                    mOmaj.addTIJob(dbName , tableName , strUKValue , IncIndexManager.Operation.Deletion , insertionDate);
               }
               mOmaj.addReverseLinksJob(dbName , tableName , "Delete" , keys , keysDisplay , "" , "");
          }
          catch (Exception e)
          {
               bError = true;
               throw e;
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return bError;
     }
     
     /**
      * Prepare update cscount during a transactionnal delete
      * 
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param key
      *             The keys to delete ex: 12
      */
     private void addCSCountJob(String dbName, String tableName, String keys, DBUtil pDbData) throws Exception
     {
          ResultSet rs = null;
          String strDBTable = "";
          String strSql = "";
          
          try
          {
               if (dbName.equalsIgnoreCase(clsStaticData.dPortalDBName) && tableName.equalsIgnoreCase("CSTABLES"))
               {
                    StringTokenizer stk = new StringTokenizer(keys , ", ");
                    while (stk.hasMoreTokens())
                    {
                         String strUKValue = stk.nextToken();
                         boolean bCounterES = false;
                         TableDesc tdesc = new TableDesc(dbName , tableName);
                         String ukField = tdesc.getUKField();
                         List<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
                         if (tdesc.isNumeric(ukField))
                         {
                              vFields.add(new DBUtil.Field(ukField , strUKValue , java.sql.Types.NUMERIC));
                         }
                         else
                         {
                              vFields.add(new DBUtil.Field(ukField , strUKValue));
                         }
                         
                         strSql = "select * from " + tableName + " where " + ukField + " = ?";
                         rs = pDbData.execQueryPrepareStatement(tableName , strSql , vFields);
                         if (rs != null && rs.next())
                         {
                              String strDBName;
                              
                              strDBTable = pDbData.getFieldValue(rs , "TABLENAME");
                              strDBName = pDbData.getFieldValue(rs , "DBNAME");
                              try
                              {
                                   TableDesc tdescDBtable = new TableDesc(strDBName , strDBTable);
                                   if (tdescDBtable.getUseCounter() != null)
                                        bCounterES = tdescDBtable.getUseCounter().equalsIgnoreCase("yes");
                              }
                              catch (ESException e)
                              {
                                   // Pour gerer la suppresion de la declaration d'une
                                   // table meme si celle ci n'existe plus
                                   // Si on arrive pas a recuperer la description de la
                                   // table on prefere la tentative de suppresion de
                                   // l'entree dans CSCOUNT
                                   if (e.getErrCode() == ESException.SQL_TABLE_NOT_EXIST_IN_DB)
                                   {
                                        TableAPI t1 = new TableAPI(strDBName , strDBTable);
                                        t1.getTable();
                                        TableMng t = new TableMng();
                                        t.deleteTable(t1);
                                        bCounterES = true;
                                   }
                              }
                              
                         }
                         if (bCounterES)
                              mOmaj.doCSCountJob(pDbData , dbName , strDBTable);
                    }
               }
          }
          catch (Exception e)
          {
               throw e;
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
     }
     
     /**
      * Prepare update XMLContent during a transactional delete
      * 
      * @param dbName
      *             The database name
      * @param tableName
      *             The table name
      * @param key
      *             The keys to delete ex: 12
      */
     private void addXMLContentJob(String dbName, String tableName, String keys, DBUtil pDbData) throws Exception
     {
          PreparedStatement pstmt = null;
          Connection con = null;
          ResultSet rs = null;
          String strSql = "";
          String sXcKey = "";
          
          try
          {
               if (dbName.equalsIgnoreCase(clsStaticData.dPortalDBName) && !keys.startsWith("'"))
               {
                    strSql = "select * from XMLCONTENT where XC_TABLENAME = ? and XC_RECKEY in (" + keys + ")";
                    con = pDbData.getConnection();
                    pstmt = con.prepareStatement(strSql);
                    pstmt.setString(1 , tableName);
                    // pstmt.setString(2, key);
                    rs = pstmt.executeQuery();
                    while (rs != null && rs.next())
                    {
                         sXcKey = pDbData.getFieldValue(rs , "XC_KEY");
                         mOmaj.doXMLContentJob(pDbData , sXcKey);
                    }
               }
          }
          finally
          {
               DBUtil.closeRS(rs);
               // DBUtil.closePrepareStatement(pstmt);
          }
     }
     
     /**
      * do job on commit
      * 
      * @param lTime
      *             time
      * @throws Exception
      */
     public void doJobOnCommit(Long lTime) throws Exception
     {
          doJob(lTime);
          TriggerDispatcher.handleAction(this , vectrInfos);
          vectrInfos.clear();
     }
     
     public ArrayList<ArrayList<String>> getErrorMessages()
     {
          return mErrorMessages;
     }
     
     /**
      * Class clsModifyDB representing a clsDBUtil Object and its autocommit state
      */
     public class ClsModifyDB
     {
          private DBUtil  mDb;
          private boolean mAutoCom;
          
          /**
           * Constructor for the clsModifyDB object
           * 
           * @param db
           *             the database object
           * @param autoCom
           *             the autocommit state of db before Modify
           */
          public ClsModifyDB(DBUtil db, boolean autoCom)
          {
               mDb = db;
               mAutoCom = autoCom;
          }
          
          private DBUtil getDB()
          {
               return mDb;
          }
          
          private boolean getAutoCom()
          {
               return mAutoCom;
          }
     }
     
     @Override
     public void close() throws Exception
     {
          closeDBUtilPool();
     }
     
     /**
      * Update/insert a records list
      * 
      * @param objProfile
      *             Object Profile or null
      * @param sContext
      *             Context Service
      * @param dbName
      *             The data base name
      * @param tableName
      *             The table name
      * @param bCheck
      *             If true, check the content ok records
      * @param keyTo
      *             The precedent key value
      * @param records
      *             The list of records to modify. This list must contain Hashtable objects representing each record to modify/insert. Each hash table contains fields names to update: a field name must be composed of two parts: 1- table name 2- field name ex. "csForms.FormName" If you want to insert a new record, the hash table does not contains the '#ukvalue#' key
      * @param checkunicity
      *             if you don't want to check existence content
      * @return an int[] containing [0]: 0/1 error/succes [1]: key of first inserted (if key is owned by dportal) [2]: nb inserted
      * @throws Exception
      */
     public Map<String, List<String>> modifyBatch(prfProfileAPI objProfile, String sContext, String dbName, String tableName, boolean bCheck,
               String keyTo, Vector<Hashtable<String, Object>> records, boolean checkunicity) throws Exception
     {
          String errorMsg = null;
          Map<String, List<String>> returnMap = new HashMap<String, List<String>>();
          returnMap.put("0" , new ArrayList<String>());
          returnMap.put("1" , new ArrayList<String>());
          returnMap.put("2" , new ArrayList<String>());
          
          // efr : Modification du type des éléments
          returnMap.get("0").add("0");
          returnMap.get("2").add("0");
          returnMap.get("1").add("");
          
          int nbErr = 0;
          if (records.isEmpty())
          {
               // no record to insert : guess it's not an error only do redirect
               returnMap.get("0").clear();
               returnMap.get("1").clear();
               returnMap.get("2").clear();
               returnMap.get("0").add("1");
               returnMap.get("2").add("0");
               returnMap.get("1").add("");
               
               return returnMap;
          }
          // check param a été appelé => il y a un paramètre DBName et TableName
          RecordExt clsRec = new RecordExt(dbName , tableName);
          clsRec.setCheckunicity(checkunicity);
          // on passe un clsDBUtil Systeme externe à clsRec pour garder
          // possibilité de commit/rollback
          setDBUtilSys(clsRec);
          
          // on passe un clsDBUtil externe à clsRec pour garder possibilité de
          // commit/rollback
          setDBUtilProc(clsRec , dbName);
          
          // on passe la session pour clsRec puisse insérer dans CSINDEXSRC
          // indexation FullText
          CheckFields chkFields = new CheckFields(dbName , tableName);
          mErrorMessages.addAll(chkFields.getErrorMessagesList());
          for (int g = 0; g < records.size(); g++)
          {
               Hashtable<String, Object> htRecordModified = new Hashtable<String, Object>();
               Hashtable<String, Object> htRecordSource = records.elementAt(g);
               if (keyTo != null)
                    if (keyTo.length() > 0)
                         updateUKValueinHash(htRecordSource , keyTo);
               // chkFields ajoute les champs ayant des valeurs par défaut, de type
               // automatique, obligatoires, ...
               if (chkFields.execute(htRecordSource , htRecordModified , bCheck))
               {
                    // CheckFields est OK on ajoute le record dans la liste des
                    // recors à insérer/updater
                    clsRec.addRecord(htRecordModified , htRecordSource , objProfile , sContext , mOmaj);
               }
               else
               {
                    clsStaticData.tra.warn("CheckFieldsError : " + chkFields.getErrorMessages());
                    nbErr++;
               }
          }
          if (nbErr == 0)
          {
               // nb inserted/updated
               int intNbr = 0;
               try
               {
                    intNbr = clsRec.execute(mOmaj);
               }
               catch (Exception e)
               {
                    clsStaticData.tra.debug(e.getMessage());
               }
               returnMap.get("2").clear();
               returnMap.get("2").add(intNbr + "");
               // key of first inserted (if key is owned by dportal)
               // iret[1] = clsRec.iFirstDone();
               // 0/1 succes/error (succes if count of inserted = count to be
               // inserted
               returnMap.get("0").clear();
               returnMap.get("0").add((clsRec.countRecord() == intNbr) ? "1" : "0");
               
               // récupère message erreur si existe
               errorMsg = clsRec.getErrorMsg();
               if (errorMsg != null)
               {
                    ArrayList<String> oneMess = new ArrayList<String>();
                    oneMess.add(errorMsg);
                    mErrorMessages.add(oneMess);
               }
               // Profiles Management
               // if (objProfile != null ||
               // prfTools.getPRFService().getPrfRulesMode()) {
               Vector<StructRcd> vectInfos;
               vectInfos = clsRec.getVectInfos();
               returnMap.get("1").clear();
               
               for (int i = 0; i < vectInfos.size(); i++)
               {
                    vectrInfos.add(vectInfos.get(i));
                    returnMap.get("1").add(vectInfos.get(i).getUKValue());
               }
               // }
          }
          // iret <= 0 : error
          // iret > 0 : newkey (if one inserted) or count of records inserted
          return returnMap;
     }
     
}
