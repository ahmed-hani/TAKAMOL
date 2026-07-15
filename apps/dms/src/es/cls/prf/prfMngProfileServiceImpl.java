package es.cls.prf;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;
import org.jdom.CDATA;
import org.jdom.Element;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.ESException;
import es.cls.prf.prfProfileAPI.ProfileFieldsLabel;
import es.cls.prf.prfProfileServiceAPI.ProfileServiceFields;

public class prfMngProfileServiceImpl implements prfMngProfileService {
	/**
	 * </br>$Revision: 1.27 $
	 * </br>$Date: 2015/08/10 12:24:49 $
	 */
    /** Vector of profile fields for create */
    protected Vector<DBUtil.Field>       _vectInsFields;
    /** Profile service DBName */
    protected String _sPrfDBName;
    /** Profile service DBName */
    protected String _sServiceName;
    /**
     * Constructor
     * @param sPrfDBName Profile database name
     * @param sServiceName Service name
     * @throws ESException
     */
    public prfMngProfileServiceImpl(String sPrfDBName,String sServiceName) throws ESException {
        doFirst(sPrfDBName,sServiceName);
    }
    /**
     * Constructor
     * @param sServiceName Service name
     * @throws ESException
     */
    public prfMngProfileServiceImpl(String sServiceName) throws ESException {
        doFirst(null,sServiceName);
    }
    /**
     * First method to call in constructor
     * @param sPrfDBName Profile service DBName
     * @param sServiceName Service name
     * @throws ESException
     */
    private void doFirst(String sPrfDBName,String sServiceName) throws ESException {
        _sPrfDBName = prfTools.verifyPRFDBName(sPrfDBName);
        if (sServiceName == null || sServiceName.equals("")) {
            _sServiceName = null;
            throw new ESException("BadServiceName", new String[] { sServiceName });
        } else {
            _sServiceName = sServiceName;
        }
        _vectInsFields = new Vector<DBUtil.Field>();
    }
    /**
     * Create a minimum profile/Service
     * @param sProfileCode Profile Code
     * @param sTableName Table name (EverSuite view)
     * @return prfProfileServiceAPI
     * @throws SQLException
     * @throws Exception
     * @throws ESException
     */
    public prfProfileServiceAPI createProfileService(String sProfileCode,String sTableName) throws SQLException, Exception, ESException {
        _vectInsFields.clear();

        prepareInsertProfileService(prfProfileServiceAPI.ProfileServiceFields._sPRFCODE,sProfileCode);
        prepareInsertProfileService(prfProfileServiceAPI.ProfileServiceFields._sTBNAME,sTableName);
        return doInsertProfileService();
    }
    /**
     * Create a minimum profile/Service
     * @param lProfileId Profile Identifier
     * @param sTableName Table name (EverSuite view)
     * @return prfProfileServiceAPI
     * @throws SQLException
     * @throws Exception
     * @throws ESException
     */
    public prfProfileServiceAPI createProfileService(long lProfileId,String sTableName) throws SQLException, Exception, ESException {
        _vectInsFields.clear();
        // Verify if Profile exists
        prfProfileAPI objProfile;
        objProfile = new prfProfileAPI(_sPrfDBName,lProfileId);

        prepareInsertProfileService(prfProfileServiceAPI.ProfileServiceFields._sPRFCODE,objProfile.profile().getProfileCode());
        prepareInsertProfileService(prfProfileServiceAPI.ProfileServiceFields._sTBNAME,sTableName);
        return doInsertProfileService();
    }
    /**
     * Prepare insert Profile/Service
     * PLKPRFCODE is mandatory (Profile code Identifier)
     * @param sFieldName Profile/Service field name
     * @param sFieldValue Profile/Service field value
     * @see es.cls.prf.prfProfileServiceAPI.ProfileServiceFields for Profile/Service field name
     */
    public void prepareInsertProfileService(String sFieldName, String sFieldValue) {
        if (sFieldName != null && sFieldValue != null) {
            if (!sFieldName.equals(ProfileServiceFields._sDKEY)) {
                _vectInsFields.add( new DBUtil.Field( sFieldName, sFieldValue ) );
            }
        }
    }
    /**
     * verify if a profile field is prepared in vector
     * @param sFieldName Field name
     * @return true / false
     * @see prfProfileServiceAPI.ProfileFields
     */
    private String getFieldValue(String sFieldName) {
        String sReturn;
        sReturn = null;
        if (_vectInsFields.size() > 0) {
            DBUtil.Field objField;
            for (int i = 0; i < _vectInsFields.size(); i++) {
                objField = _vectInsFields.get(i);
                if (objField.getName().equalsIgnoreCase(sFieldName)) {
                    sReturn = (String)objField.getValue();
                    break;
                }
            }
        }
        return sReturn;
    }
    /**
     * Verify if Profile exist
     * @param sProfileCode Profile code Identifier
     * @throws SQLException
     * @throws Exception
     */
    private void isProfileExist(String sProfileCode) throws SQLException, Exception {
        try {
            prfProfileAPI objProfile;
            objProfile = new prfProfileAPI(_sPrfDBName,sProfileCode);
            if (objProfile.profile().getProfileId() != -1) {
                clsStaticData.tra.debug(objProfile.profile().getProfileCode());
            }
        } catch (ESException ese) {
            throw ese;
        } catch (SQLException sqle) {
            throw sqle;
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * Verify if Profile/Service already exist
     * @param sProfileCode Profile code Identifier
     * @return true / false
     * @throws SQLException
     * @throws Exception
     */
    private boolean isProfileServiceExist(String sProfileCode) throws SQLException, Exception {
        boolean bReturn;
        bReturn = false;
        try {
            prfProfileServiceAPI objProfileService;
            objProfileService = prfFactory.getProfileServiceAPIInstance(_sPrfDBName,_sServiceName,sProfileCode);
            if (objProfileService.profileService().getId() != -1) {
                bReturn = true;
            }
        } catch (ESException ese) {
            // Profile/Service does not exist
            bReturn = false;
        } catch (SQLException sqle) {
            throw sqle;
        } catch (Exception e) {
            throw e;
        }
        return bReturn;
    }
    /**
     * do create profile
     * PLKPRFCODE is mandatory (Profile Identifier)
     * call prepareInsertProfileService before
     * @return true / false
     * @throws SQLException
     * @throws Exception
     * @throws ESException
     */
    public prfProfileServiceAPI doInsertProfileService() throws SQLException, Exception, ESException {
        prfProfileServiceAPI prfServiceReturn;
        prfServiceReturn = null;

        String sProfileCode;
        sProfileCode = getFieldValue(prfProfileServiceAPI.ProfileServiceFields._sPRFCODE);
        if (sProfileCode != null && !sProfileCode.equals("")) {
            isProfileExist(sProfileCode); // verify if profile exist
            if (!isProfileServiceExist(sProfileCode)) {
                DBUtil dbPrf;
                dbPrf = null;
                try {
                    dbPrf = new DBUtil(_sPrfDBName);
                    dbPrf.execInsertPrepareStatement(ProfileServiceFields.getTableName(_sServiceName),_vectInsFields);
                    _vectInsFields.clear();
                    prfServiceReturn = prfFactory.getProfileServiceAPIInstance(_sPrfDBName,_sServiceName,sProfileCode);
                    if (prfServiceReturn.verifyDBNameTbName()) {
                        prfServiceReturn.createPRFProfileServiceTable();
                    }
                } catch (ESException ese) {
                    throw ese;
                } catch (SQLException sqle) {
                    throw sqle;
                } catch (Exception e) {
                    throw e;
                } finally {
                    DBUtil.close(dbPrf);
                }
            } else {
                throw new ESException("ProfileServiceAlreadyExist", new String[] { sProfileCode });
            }
        } else {
            throw new ESException("MandatoryField", new String[] { ProfileServiceFields._sPRFCODE });
        }
        return prfServiceReturn;
    }
    /**
     * Delete a profile
     * @param objProfileService Profile/service Object
     * @param bForce Force drop
     * @return true / false
     * @throws Exception
     * @see prfProfileServiceAPI
     */
    public boolean deleteProfileService(prfProfileServiceAPI objProfileService, boolean bForce) throws Exception {
        boolean bReturn,bDelete;
        DBUtil dbPrf;
        dbPrf = null;
        bReturn = false;

        bDelete = true;
        if (objProfileService.existPRFProfileServiceTable()) {
            bDelete = objProfileService.dropPRFServiceProfileTable(bForce);
        }
        if (bDelete) {
            objProfileService.clearFromCache();
            objProfileService.removeAllActions();
            try {
                dbPrf = new DBUtil(_sPrfDBName);
                String sQry = "DELETE FROM "
                            + prfProfileServiceAPI.ProfileServiceFields.getTableName(_sServiceName)
                            +  " WHERE "
                            + prfProfileServiceAPI.ProfileServiceFields._sDKEY
                            + " = "
                            + String.valueOf(objProfileService.profileService().getId());
                if (dbPrf.execModify(sQry) > 0) {
                   bReturn = true;
                }
            } catch (Exception e) {
                throw e;
            } finally {
                DBUtil.close(dbPrf);
            }
        }
        return bReturn;
    }
    /**
     * Obtain profiles/Service list
     * @return Vector of Profiles/Service
     * @see prfProfileServiceAPI
     */
    public Vector<prfProfileServiceAPI> getProfilesService() {
        return getProfilesService("DMS");
    }
    /**
     * Obtain profiles/Service list
     * @param sDBName Database Name Filter
     * @return Vector of Profiles/Service
     * @see prfProfileServiceAPI
     */
    public Vector<prfProfileServiceAPI> getProfilesService(String sDBName) {
        Vector<prfProfileServiceAPI> vectReturn;
        DBUtil dbPrf;
        ResultSet rs;
        dbPrf = null;
        rs = null;
        vectReturn = new Vector<prfProfileServiceAPI>();

        String sQry;
        try {
            List<DBUtil.Field> vFieldsWhere= new Vector<DBUtil.Field>();
            dbPrf = new DBUtil(_sPrfDBName);
            sQry = "SELECT " + prfProfileServiceAPI.ProfileServiceFields._sDKEY
                 + ", " + prfProfileServiceAPI.ProfileServiceFields._sTYPE
                 + ", " + prfProfileServiceAPI.ProfileServiceFields._sTBNAME
                 + ", " + prfProfileAPI.ProfileFields._sLABEL
                 + " FROM " + prfProfileServiceAPI.ProfileServiceFields.getTableName(_sServiceName)
                 + ", "     + prfProfileAPI.ProfileFields._sTableName
                 + " WHERE " + prfProfileAPI.ProfileFields._sCODE
                 +     " = " + prfProfileServiceAPI.ProfileServiceFields._sPRFCODE;
            if (sDBName != null) {
                sQry += " AND " + prfProfileAPI.ProfileFields._sDBNAME + " = ?";
                vFieldsWhere.add(new DBUtil.Field(prfProfileAPI.ProfileFields._sDBNAME,sDBName));
            }
            sQry += " ORDER BY " + prfProfileServiceAPI.ProfileServiceFields._sTYPE
                 + ", " + prfProfileAPI.ProfileFields._sLABEL
                 + ", " + prfProfileServiceAPI.ProfileServiceFields._sTBNAME;
            rs = dbPrf.execQueryPrepareStatement(prfProfileAPI.ProfileFields._sTableName, sQry, vFieldsWhere);
            if (rs != null) {
                prfProfileServiceAPI objProfileService;
                while(rs.next()) {
                    try 
                    {
                        objProfileService = prfFactory.getProfileServiceAPIInstance(_sPrfDBName,
                                    rs.getLong(prfProfileServiceAPI.ProfileServiceFields._sDKEY), _sServiceName);
//                        if (objProfileService.hasRightOnTable()) {
                            vectReturn.add(objProfileService);
//                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbPrf);
        }
        return vectReturn;
    }
    /**
     * Obtain JDOM profiles/Service list
     * <XMP>
     *   <ProfilesServiceList>
     *     <ProfileService>
     *       <Profile>
     *         <ProfileId><![CDATA[]]></ProfileId>
     *         <ProfileCode><![CDATA[]]></ProfileCode>
     *         <ProfileLabel><![CDATA[]]></ProfileLabel>
     *         <ProfileDBName><![CDATA[]]></ProfileDBName>
     *         <ProfileDBTable><![CDATA[]]></ProfileDBTable>
     *       </Profile>
     *       <PrfServiceId><![CDATA[]]></PrfServiceId>
     *       <PrfServProfileCode><![CDATA[]]></PrfServProfileCode>
     *       <PrfServTableName><![CDATA[]]></PrfServTableName>
     *       <PrfServType><![CDATA[]]></PrfServType>
     *       <PrfServInfos><![CDATA[]]></PrfServInfos>
     *       <PrfServPurgDelay><![CDATA[]]></PrfServPurgDelay>
     *       <PrfServPurgSQL><![CDATA[]]></PrfServPurgSQL>
     *       <PrfServPurgComb><![CDATA[]]></PrfServPurgComb>
     *       <PrfServWkfPsCreate><![CDATA[]]></PrfServWkfPsCreate>
     *       <PrfServWkfPsModif><![CDATA[]]></PrfServWkfPsModif>
     *       <PrfServWkfPsStore><![CDATA[]]></PrfServWkfPsStore>
     *       <PrfServWkfPsDel><![CDATA[]]></PrfServWkfPsDel>
     *       <PrfServArgsStore><![CDATA[]]></PrfServArgsStore>
     *       <PrfServStoreTodo><![CDATA[]]></PrfServStoreTodo>
     *       <PrfServArgsRm><![CDATA[]]></PrfServArgsRm>
     *       <PrfServClassRm><![CDATA[]]></PrfServClassRm>
     *       <Actions>
     *         <Action><![CDATA[]]></Action>
     *         ...
     *       </Actions>
     *     </ProfileService>
     *   </ProfilesServiceList>
     * </XMP>
     * @param bFullPrfSrv get full Profile/Service description (min : Id,ProfileCode,TableName)
     * @param bFullPrf get full Profile description
     * @return JDOM Element
     */
    public Element getXmlProfilesService(boolean bFullPrfSrv,boolean bFullPrf) {
        Element eltReturn;
        Vector<prfProfileServiceAPI> vectProfilesService;
        prfProfileServiceAPI objProfileService;
        eltReturn = new Element("ProfilesServiceList");
        vectProfilesService = getProfilesService();
        for(int i = 0;i < vectProfilesService.size();i++ ) {
            objProfileService = vectProfilesService.get(i);
            eltReturn.addContent(objProfileService.toJDOM(bFullPrfSrv,bFullPrf,false));
        }
        return eltReturn;
    }
    /**
     * Obtain JDOM profiles list
     * <XMP>
     *   <ProfilesList>
     *     <Profile>
     *       <ProfileId><![CDATA[]]></ProfileId>
     *       <ProfileCode><![CDATA[]]></ProfileCode>
     *       <ProfileLabel><![CDATA[]]></ProfileLabel>
     *       <ProfileDBName><![CDATA[]]></ProfileDBName>
     *       <ProfileDBTable><![CDATA[]]></ProfileDBTable>
     *       <ProfilePurgeDelay><![CDATA[]]></ProfilePurgeDelay>
     *       <ProfilePurgeSQL><![CDATA[]]></ProfilePurgeSQL>
     *       <ProfilePurgeComb><![CDATA[]]></ProfilePurgeComb>
     *       <ProfileTargetId><![CDATA[]]></ProfileTargetId>
     *     </Profile>
     *   </ProfilesList>
     * </XMP>
     * @param bUnUsed get Used Profiles or not
     * @return JDOM Element
     */
    public Element getXmlProfiles(boolean bUnUsed) {
        Element eltReturn,eltProfile;
        Vector<prfProfileAPI> vectProfiles;
        prfProfileAPI objProfile;
        eltReturn = new Element(ProfileFieldsLabel._sProfilesList);
        vectProfiles = getProfiles(bUnUsed);
        for(int i = 0;i < vectProfiles.size();i++ ) {
            objProfile = vectProfiles.get(i);
            eltProfile = objProfile.toJDOM(false);
            if (bUnUsed) { //get all ES tables views (TableNames)
                if (objProfile.profile().getProfileDBName() != null && objProfile.profile().getProfileDBTable() != null
                    && objProfile.profile().getProfileDBName().length() > 0 && objProfile.profile().getProfileDBTable().length() > 0) {
                    Vector<String> vectTablesNames;
                    vectTablesNames = ESATools.getTbNames(objProfile.profile().getProfileDBName(),objProfile.profile().getProfileDBTable(), true);
                    if (vectTablesNames.size() > 0) {
                        String sTbName;
                        Element eltTbName,eltTbNames;
                        eltTbNames = new Element("TbNames");
                        CDATA dataTbName;
                        for (int j = 0; j < vectTablesNames.size(); j++) {
                            sTbName = vectTablesNames.get(j);
                            eltTbName = new Element("TbName");
                            dataTbName = new CDATA(sTbName);
                            eltTbName.addContent(dataTbName);
                            eltTbNames.addContent(eltTbName);
                        }
                        eltProfile.addContent(eltTbNames);
                    }
                }
            }
            eltReturn.addContent(eltProfile);
        }
        return eltReturn;
    }
    /**
     * Obtain profiles list
     * @param bUnUsed get Used Profiles or not
     * @see prfProfileAPI
     */
    public Vector<prfProfileAPI> getProfiles(boolean bUnUsed) {
        Vector<prfProfileAPI> vectReturn;
        DBUtil dbPrf;
        ResultSet rs;
        dbPrf = null;
        rs = null;
        vectReturn = new Vector<prfProfileAPI>();

        String sQry;
        try {
            dbPrf = new DBUtil(_sPrfDBName);
            sQry = "SELECT " + prfProfileAPI.ProfileFields._sDKEY
                 + ", " + prfProfileAPI.ProfileFields._sCODE
                 + ", " + prfProfileAPI.ProfileFields._sLABEL
                 + " FROM " + prfProfileAPI.ProfileFields._sTableName
                 + " WHERE " + prfProfileAPI.ProfileFields._sCODE;
           if (bUnUsed) {
               sQry += " NOT";
           }
           sQry += " IN (SELECT DISTINCT " + prfProfileServiceAPI.ProfileServiceFields._sPRFCODE
                 + " FROM " + prfProfileServiceAPI.ProfileServiceFields.getTableName(_sServiceName)
                 + ") ORDER BY " + prfProfileAPI.ProfileFields._sLABEL;
            rs = dbPrf.execQueryPrepareStatement(prfProfileAPI.ProfileFields._sTableName, sQry, (List<DBUtil.Field>)null);
            if (rs != null) {
                prfProfileAPI objProfile;
                while(rs.next()) {
                    try {
                        objProfile = new prfProfileAPI(_sPrfDBName,rs.getLong(prfProfileAPI.ProfileFields._sDKEY));
                        if (objProfile.hasRightOnTable()) {
                            vectReturn.add(objProfile);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbPrf);
        }
        return vectReturn;
    }
}