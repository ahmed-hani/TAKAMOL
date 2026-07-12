package hdsext;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.dbo.mappings.DmsHdsActorRights;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsParams;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI.ProfileFieldsLabel;
import hdsext.map.DmsHdsActorRight;

public class hdsNodeRightExt extends hdsNodeRight
{
     
     private DBUtil    _dbHds;
     private hdsParams _hdsParamsObj;
     private boolean   _bRightUnion;
     
     public hdsNodeRightExt(DBUtil dbHds, hdsParams objHdsParamsObj)
     {
          super(dbHds , objHdsParamsObj);
          _dbHds = dbHds;
          
          if (objHdsParamsObj != null)
          {
               _hdsParamsObj = objHdsParamsObj;
          }
          else
          {
               _hdsParamsObj = new hdsParams(_dbHds.getDBName());
          }
          _bRightUnion = _hdsParamsObj.getIncRight();
     }
     public boolean[] getArrayRights(String sDkeyNode, boolean bGetProfilesRights) {
         boolean[] bTabRights;
         bTabRights = this.prepRights(this._hdsParamsObj.getDefaultRight(""));
         ResultSet rs = null;
         int DkeyNode = Integer.parseInt(sDkeyNode);
         String sSql = "SELECT MAX(HDSNODERIGHT.HNR_RIGHT0), MAX(HDSNODERIGHT.HNR_RIGHT1), MAX(HDSNODERIGHT.HNR_RIGHT2), MAX(HDSNODERIGHT.HNR_RIGHT3),MAX(HDSNODERIGHT.HNR_RIGHT4), MAX(HDSNODERIGHT.HNR_RIGHT5), MAX(HDSNODERIGHT.HNR_RIGHT6),MAX(HDSNODERIGHT.HNR_RIGHT7), MAX(HDSNODERIGHT.HNR_RIGHT8),MAX(HDSNODERIGHT.HNR_RIGHT9),HDSNODERIGHT.HNR_NODEID FROM HDSNODERIGHT ";
         Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
         if (bGetProfilesRights && this._hdsParamsObj.getRightNodeRef()) {
             sSql = sSql + ", HDSNODE";
             sSql = sSql + " WHERE (HDSNODERIGHT.HNR_NODEID = ? OR HDSNODERIGHT.HNR_NODEID = HDSNODE.NODEREFID) AND HDSNODE.DKEY = ?";
             vFieldsWhere.add(new DBUtil.Field("HDSNODERIGHT.HNR_NODEID", (Object)DkeyNode, 2));
             vFieldsWhere.add(new DBUtil.Field("HDSNODE.DKEY", (Object)DkeyNode, 2));
         } else {
             sSql = sSql + " WHERE HDSNODERIGHT.HNR_NODEID = ?";
             vFieldsWhere.add(new DBUtil.Field("HDSNODERIGHT.HNR_NODEID", (Object)DkeyNode, 2));
         }
         sSql = sSql + hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());
         clsStaticData.tra.debug((Object)("getArrayRights query : " + sSql));
         sSql = sSql + " GROUP BY HDSNODERIGHT.HNR_NODEID";
         try {
             rs= this._dbHds.execQueryPrepareStatement("HDSNODERIGHT", sSql, vFieldsWhere);
             if (rs != null && rs != null && rs.next() && rs.getLong(1) > 0) {
                 if (this._bRightUnion) {
                     bTabRights[0] = rs.getLong(1) > 0;
                     bTabRights[1] = rs.getLong(2) > 0;
                     bTabRights[2] = rs.getLong(3) > 0;
                     bTabRights[3] = rs.getLong(4) > 0;
                     bTabRights[4] = rs.getLong(5) > 0;
                     bTabRights[5] = rs.getLong(6) > 0;
                     bTabRights[6] = rs.getLong(7) > 0;
                     bTabRights[7] = rs.getLong(8) > 0;
                     bTabRights[8] = rs.getLong(9) > 0;
                     bTabRights[9] = rs.getLong(10) > 0;
                 } else {
                 	 bTabRights[0] = rs.getLong(1) == 0;
                     bTabRights[1] = rs.getLong(2)== 0;
                     bTabRights[2] = rs.getLong(3)== 0;
                     bTabRights[3] = rs.getLong(4)== 0;
                     bTabRights[4] = rs.getLong(5)== 0;
                     bTabRights[5] = rs.getLong(6)== 0;
                     bTabRights[6] = rs.getLong(7) == 0;
                     bTabRights[7] = rs.getLong(8) == 0;
                     bTabRights[8] = rs.getLong(9) == 0;
                     bTabRights[9] = rs.getLong(10) == 0;
                 }
             }
         }
         catch (Exception e) {
             e.printStackTrace();
         }
         finally {
             DBUtil.closeRS((ResultSet)rs);
         }
         if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), this._hdsParamsObj)) {
             bTabRights[0] = true;
             bTabRights[6] = true;
             bTabRights[7] = true;
         }
         if (clsStaticData.isReadOnlyAccessMode((String)CurrentESSession.getUserCode())) {
             bTabRights[1] = false;
             bTabRights[2] = false;
             bTabRights[3] = false;
             bTabRights[4] = false;
             bTabRights[5] = false;
             bTabRights[6] = false;
             bTabRights[7] = false;
         }
         return bTabRights;
     }
     public boolean[] getArrayRightsDI(String sDkeyNode, boolean bGetProfilesRights) {
    	 boolean[] bTabRights;
    	 bTabRights = this.prepRights(this._hdsParamsObj.getDefaultRight(""));
    	 ResultSet rs = null;
    	 int DkeyNode = Integer.parseInt(sDkeyNode);
    	 String sSql = "SELECT MAX(HDSNODERIGHT.HNR_RIGHT0), MAX(HDSNODERIGHT.HNR_RIGHT1), MAX(HDSNODERIGHT.HNR_RIGHT2), MAX(HDSNODERIGHT.HNR_RIGHT3),MAX(HDSNODERIGHT.HNR_RIGHT4), MAX(HDSNODERIGHT.HNR_RIGHT5), MAX(HDSNODERIGHT.HNR_RIGHT6),MAX(HDSNODERIGHT.HNR_RIGHT7), MAX(HDSNODERIGHT.HNR_RIGHT8),MAX(HDSNODERIGHT.HNR_RIGHT9),HDSNODERIGHT.HNR_NODEID FROM HDSNODERIGHT ";
    	 Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
    	 if (bGetProfilesRights && this._hdsParamsObj.getRightNodeRef()) {
    		 sSql = sSql + ", HDSNODE";
    		 sSql = sSql + " WHERE (HDSNODERIGHT.HNR_NODEID = ? OR HDSNODERIGHT.HNR_NODEID = HDSNODE.NODEREFID) AND HDSNODE.DKEY = ?";
    		 vFieldsWhere.add(new DBUtil.Field("HDSNODERIGHT.HNR_NODEID", (Object)DkeyNode, 2));
    		 vFieldsWhere.add(new DBUtil.Field("HDSNODE.DKEY", (Object)DkeyNode, 2));
    	 } else {
    		 sSql = sSql + " WHERE HDSNODERIGHT.HNR_NODEID = ?";
    		 vFieldsWhere.add(new DBUtil.Field("HDSNODERIGHT.HNR_NODEID", (Object)DkeyNode, 2));
    	 }
    	 sSql = sSql + hdsTools.getNodeClauseRightDI(CurrentESSession.getUserCode(),null);
    	 
    	 clsStaticData.tra.debug((Object)("getArrayRights query : " + sSql));
    	 sSql = sSql + " GROUP BY HDSNODERIGHT.HNR_NODEID";
    	 try {
    		 rs= this._dbHds.execQueryPrepareStatement("HDSNODERIGHT", sSql, vFieldsWhere);
    		 if (rs != null && rs != null && rs.next() && rs.getLong(1) > 0) {
    			 if (this._bRightUnion) {
    				 bTabRights[0] = rs.getLong(1) > 0;
    				 bTabRights[1] = rs.getLong(2) > 0;
    				 bTabRights[2] = rs.getLong(3) > 0;
    				 bTabRights[3] = rs.getLong(4) > 0;
    				 bTabRights[4] = rs.getLong(5) > 0;
    				 bTabRights[5] = rs.getLong(6) > 0;
    				 bTabRights[6] = rs.getLong(7) > 0;
    				 bTabRights[7] = rs.getLong(8) > 0;
    				 bTabRights[8] = rs.getLong(9) > 0;
    				 bTabRights[9] = rs.getLong(10) > 0;
    			 } else {
    				 bTabRights[0] = rs.getLong(1) == 0;
    				 bTabRights[1] = rs.getLong(2)== 0;
    				 bTabRights[2] = rs.getLong(3)== 0;
    				 bTabRights[3] = rs.getLong(4)== 0;
    				 bTabRights[4] = rs.getLong(5)== 0;
    				 bTabRights[5] = rs.getLong(6)== 0;
    				 bTabRights[6] = rs.getLong(7) == 0;
    				 bTabRights[7] = rs.getLong(8) == 0;
    				 bTabRights[8] = rs.getLong(9) == 0;
    				 bTabRights[9] = rs.getLong(10) == 0;
    			 }
    		 }
    	 }
    	 catch (Exception e) {
    		 e.printStackTrace();
    	 }
    	 finally {
    		 DBUtil.closeRS((ResultSet)rs);
    	 }
    	 if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), this._hdsParamsObj)) {
    		 bTabRights[0] = true;
    		 bTabRights[6] = true;
    		 bTabRights[7] = true;
    	 }
    	 if (clsStaticData.isReadOnlyAccessMode((String)CurrentESSession.getUserCode())) {
    		 bTabRights[1] = false;
    		 bTabRights[2] = false;
    		 bTabRights[3] = false;
    		 bTabRights[4] = false;
    		 bTabRights[5] = false;
    		 bTabRights[6] = false;
    		 bTabRights[7] = false;
    	 }
    	 return bTabRights;
     }
     
     /**
      * Obtenir les droits
      * 
      * @param sDkeyNode
      *             Id noeud
      * @param bGetProfilesRights
      *             Obtenir les droits sur les dossiers de reference
      * @return ELement DOM des droits
      */
     public DmsHdsActorRights getRightsExt(String sDkeyNode, boolean bGetProfilesRights)
     {
          Element eltReturn = new Element("XmlRights");
          List<DmsHdsActorRight> actorRightsList = new ArrayList<DmsHdsActorRight>();
          ResultSet rs;
          String sSql;
          int DkeyNode = Integer.parseInt(sDkeyNode);
          sSql = "SELECT " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.DKEY + ", " + hdsTools.T_HDSNODERIGHT.TableName + "."
                    + hdsTools.T_HDSNODERIGHT.ACTORID + ", " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE + ", "
                    + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._0_READ + ", " + hdsTools.T_HDSNODERIGHT.TableName + "."
                    + hdsTools.T_HDSNODERIGHT._1_WRITE + ", " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ", "
                    + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ", " + hdsTools.T_HDSNODERIGHT.TableName + "."
                    + hdsTools.T_HDSNODERIGHT._4_MOVE + ", " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ", "
                    + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._6_DEL + ", " + hdsTools.T_HDSNODERIGHT.TableName + "."
                    + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS + ", " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._8_RIGHT + ", "
                    + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT._9_RIGHT + ", " + hdsTools.T_HDSNODERIGHT.TableName + "."
                    + hdsTools.T_HDSNODERIGHT.NODEID + " FROM " + hdsTools.T_HDSNODERIGHT.TableName;
          List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
          if (bGetProfilesRights && _hdsParamsObj.getRightNodeRef())
          {
               sSql += ", " + hdsTools.T_HDSNODE.TableName;
               sSql += " WHERE (" + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.NODEID + " = ?" + " OR "
                         + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.NODEID + " = " + hdsTools.T_HDSNODE.TableName + "."
                         + hdsTools.T_HDSNODE.NODEREFID + ") AND " + hdsTools.T_HDSNODE.TableName + "." + hdsTools.T_HDSNODE.DKEY + " = ?";
               vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.NODEID , DkeyNode ,
                         java.sql.Types.NUMERIC));
               vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName + "." + hdsTools.T_HDSNODE.DKEY , DkeyNode , java.sql.Types.NUMERIC));
          }
          else
          {
               sSql += " WHERE " + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.NODEID + " = ?";
               vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.NODEID , DkeyNode ,
                         java.sql.Types.NUMERIC));
          }
          rs = null;
          
          clsStaticData.tra.debug("getRights query : " + sSql);
          try
          {
               rs = _dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODERIGHT.TableName , sSql , vFieldsWhere);
               if (rs != null)
               {
                    Element eltActorRight , eltActorType , eltActorName , eltActorId , eltRights;
                    Element eltRead , eltMove , eltWrite , eltLkNode , eltLkObj , eltDel , eltCopy , eltMngRights;
                    long lActorType , lActorId;
                    DmsHdsActorRight singleActor;
                    String sActorName;
                    while (rs.next())
                    {
                         
                         singleActor = new DmsHdsActorRight();
                         
                         eltActorRight = new Element("ActorRight");
                         eltActorType = new Element("ActorType");
                         eltActorName = new Element("ActorName");
                         eltActorId = new Element("ActorId");
                         eltRights = new Element("Rights");
                         eltActorRight.addContent(eltActorType);
                         eltActorRight.addContent(eltActorName);
                         eltActorRight.addContent(eltActorId);
                         eltActorRight.addContent(eltRights);
                         
                         if (bGetProfilesRights && _hdsParamsObj.getRightNodeRef()
                                   && !(rs.getString(hdsTools.T_HDSNODERIGHT.NODEID)).equals(sDkeyNode))
                         {
                              eltActorRight.setAttribute(ProfileFieldsLabel._sProfile , "true");
                         }
                         
                         lActorType = rs.getLong(3);
                         lActorId = rs.getLong(2);
                         sActorName = StringUtils.EMPTY;
                         eltActorType.setText(String.valueOf(lActorType));
                         eltActorId.setText(String.valueOf(lActorId));
                         if (lActorType == hdsTools.ActorRight.lActorUser)
                         {
                              sActorName = hdsTools.getUserName(lActorId);
                              eltActorName.setText(sActorName);
                              
                         }
                         else if (lActorType == hdsTools.ActorRight.lActorRole)
                         {
                              sActorName = hdsTools.getRoleName(lActorId);
                              eltActorName.setText(sActorName);
                         }
                         
                         eltRead = new Element(hdsTools.NodeRightLabel.R_READ);
                         eltRights.addContent(eltRead);
                         eltWrite = new Element(hdsTools.NodeRightLabel.R_WRITE);
                         eltRights.addContent(eltWrite);
                         eltMove = new Element(hdsTools.NodeRightLabel.R_MOVE);
                         eltRights.addContent(eltMove);
                         eltCopy = new Element(hdsTools.NodeRightLabel.R_COPY);
                         eltRights.addContent(eltCopy);
                         eltDel = new Element(hdsTools.NodeRightLabel.R_DEL);
                         eltRights.addContent(eltDel);
                         eltLkNode = new Element(hdsTools.NodeRightLabel.R_LINK);
                         eltRights.addContent(eltLkNode);
                         eltLkObj = new Element(hdsTools.NodeRightLabel.R_LINKOBJ);
                         eltRights.addContent(eltLkObj);
                         eltMngRights = new Element(hdsTools.NodeRightLabel.R_RIGHTS);
                         eltRights.addContent(eltMngRights);
                         eltRead.setText(rs.getInt(4) == 1 ? "yes" : "no");
                         eltWrite.setText(rs.getInt(5) == 1 ? "yes" : "no");
                         eltLkNode.setText(rs.getInt(6) == 1 ? "yes" : "no");
                         eltLkObj.setText(rs.getInt(7) == 1 ? "yes" : "no");
                         eltMove.setText(rs.getInt(8) == 1 ? "yes" : "no");
                         eltCopy.setText(rs.getInt(9) == 1 ? "yes" : "no");
                         eltDel.setText(rs.getInt(10) == 1 ? "yes" : "no");
                         eltMngRights.setText(rs.getInt(11) == 1 ? "yes" : "no");
                         
                         eltReturn.addContent(eltActorRight);
                         
                         singleActor.setActorId(lActorId);
                         singleActor.setActorName(sActorName);
                         singleActor.setActorType(lActorType);
                         
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_READ , eltRead.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_WRITE , eltWrite.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_LINK , eltLkNode.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_LINKOBJ , eltLkObj.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_MOVE , eltMove.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_COPY , eltCopy.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_DEL , eltDel.getText());
                         singleActor.getRights().put(hdsTools.NodeRightLabel.R_RIGHTS , eltMngRights.getText());
                         
                         actorRightsList.add(singleActor);
                    }
               }
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          
          return new DmsHdsActorRights(actorRightsList , eltReturn);
     }
     
     private boolean[] prepRights(boolean bDefaultRight) {
          boolean[] bTabRights = new boolean[infoRightsNode._cstSizeRight];
          bTabRights[infoRightsNode._cstNumRead]       = bDefaultRight;
          bTabRights[infoRightsNode._cstNumWrite]      = bDefaultRight;
          bTabRights[infoRightsNode._cstNumLinkNode]   = bDefaultRight;
          bTabRights[infoRightsNode._cstNumLinkObject] = bDefaultRight;
          bTabRights[infoRightsNode._cstNumMove]       = bDefaultRight;
          bTabRights[infoRightsNode._cstNumCopy]       = bDefaultRight;
          bTabRights[infoRightsNode._cstNumDelete]     = bDefaultRight;
          bTabRights[infoRightsNode._cstNumRights]     = bDefaultRight;
          bTabRights[infoRightsNode._cstNum9]          = bDefaultRight;
          bTabRights[infoRightsNode._cstNum10]         = bDefaultRight;
          return bTabRights;
      } 
     
     /**
      * Obtenir les droits
      * @param sDkeyNode Id noeud
      * @param bGetProfilesRights Obtenir les droits sur les dossiers de reference
      * @return ELement DOM des droits
      */
     public boolean[] getArrayRightModified(String sDkeyNode, boolean bGetProfilesRights) {
         boolean[] bTabRights = prepRights(_hdsParamsObj.getDefaultRight(""));
         ResultSet rs = null;
         String sSql;
         int DkeyNode = Integer.parseInt(sDkeyNode);
         sSql = "SELECT "
             + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT.DKEY
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT.ACTORID
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._0_READ
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._1_WRITE
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._4_MOVE
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._5_COPY
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._6_DEL
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._8_RIGHT
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT._9_RIGHT
             + ", " + hdsTools.T_HDSNODERIGHT.TableName
             + "." + hdsTools.T_HDSNODERIGHT.NODEID
             + " FROM " + hdsTools.T_HDSNODERIGHT.TableName;
         List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
         if (bGetProfilesRights && _hdsParamsObj.getRightNodeRef()) {
             sSql += ", " + hdsTools.T_HDSNODE.TableName;
             sSql += " WHERE ("
                 + hdsTools.T_HDSNODERIGHT.TableName
                 + "." + hdsTools.T_HDSNODERIGHT.NODEID
                 + " = ?"
                 + " OR "
                 + hdsTools.T_HDSNODERIGHT.TableName
                 + "." + hdsTools.T_HDSNODERIGHT.NODEID
                 + " = "
                 + hdsTools.T_HDSNODE.TableName
                 + "." + hdsTools.T_HDSNODE.NODEREFID
                 + ") AND "
                 + hdsTools.T_HDSNODE.TableName
                 + "." + hdsTools.T_HDSNODE.DKEY
                 + " = ?";
             vFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODERIGHT.TableName
                                                + "." + hdsTools.T_HDSNODERIGHT.NODEID,DkeyNode,java.sql.Types.NUMERIC));
             vFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.TableName
                                                + "." + hdsTools.T_HDSNODE.DKEY,DkeyNode,java.sql.Types.NUMERIC));
         } else {
             sSql += " WHERE "
                  + hdsTools.T_HDSNODERIGHT.TableName
                  + "." + hdsTools.T_HDSNODERIGHT.NODEID
                  + " = ?";
             vFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODERIGHT.TableName
                                                + "." + hdsTools.T_HDSNODERIGHT.NODEID,DkeyNode,java.sql.Types.NUMERIC));
         }
         sSql += hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());
 clsStaticData.tra.debug("getArrayRights query : " + sSql);
         try {
             rs = _dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODERIGHT.TableName, sSql, vFieldsWhere);
             if (rs != null) {
                 if (rs !=null && rs.next()) {
                     if (rs.getLong(1) > 0) {
                         if (_bRightUnion) {
                             bTabRights[infoRightsNode._cstNumRead]       = rs.getLong(4)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumWrite]      = rs.getLong(5)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumLinkNode]   = rs.getLong(6)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumLinkObject] = rs.getLong(7)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumMove]       = rs.getLong(8)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumCopy]       = rs.getLong(9)  > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumDelete]     = rs.getLong(10) > 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumRights]     = rs.getLong(11) > 0 ? true : false;
                         }
                         else {
                             bTabRights[infoRightsNode._cstNumRead]       = rs.getLong(4)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumWrite]      = rs.getLong(5)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumLinkNode]   = rs.getLong(6)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumLinkObject] = rs.getLong(7)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumMove]       = rs.getLong(8)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumCopy]       = rs.getLong(9)  == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumDelete]     = rs.getLong(10) == 0 ? true : false;
                             bTabRights[infoRightsNode._cstNumRights]     = rs.getLong(11) == 0 ? true : false;
                         }
                     }
                 }
             }
         }
         catch (Exception e) {
             e.printStackTrace();
         } finally {
             DBUtil.closeRS(rs);
         }

         return bTabRights;
     }
     
}
