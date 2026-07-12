package es.cls.hds;


import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Vector;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.prf.prfProfileAPI.ProfileFieldsLabel;

/**
 * Gestion des droits HDS, acces CSPERM
 * @version : $Revision: 1.28 $
 */
public class hdsNodeRight {


    private DBUtil _dbHds;
    private boolean _bRightUnion;
    private hdsParams _hdsParamsObj;

    /**
     * Gestion des droits des noeuds
     */
    public static final class infoRightsNode {
        public static final int _cstSizeRight = 10;
        /** droit de lire le noeud et ses objets */
        public static final int _cstNumRead = 0;
        /** droit de renommer & manipuler les objets sur le noeud */
        public static final int _cstNumWrite = 1;
        /** droit d'ajouter des noeuds fils au noeud */
        public static final int _cstNumLinkNode = 2;
        /** droit d'ajouter des objets fils au noeud */
        public static final int _cstNumLinkObject = 3;
        /** droit de deplacer le noeud */
        public static final int _cstNumMove = 4;
        /** droit de dupliquer le noeud */
        public static final int _cstNumCopy = 5;
        /** droit d'effacer le noeud */
        public static final int _cstNumDelete = 6;
        /** droit d'effacer le noeud */
        public static final int _cstNumRights = 7;

        public static final int _cstNum9 = 8;
        public static final int _cstNum10 = 9;
    }
    /**
     * Constructeur
     * @param dbHds Cnx base HDS
     * @param objHdsParamsObj Parametres API HDS
     */
    public hdsNodeRight(DBUtil dbHds, hdsParams objHdsParamsObj) {
        _dbHds = dbHds;

        if (objHdsParamsObj != null) {
            _hdsParamsObj = objHdsParamsObj;
        } else {
            _hdsParamsObj = new hdsParams(_dbHds.getDBName());
        }
        _bRightUnion = _hdsParamsObj.getIncRight();
    }
    /**
     * "Fermer" la classe
     */
    public void close() {
    }
    /**
     * finalize
     * Appel de Close
     */
    @Override
    protected void finalize() throws Throwable {
        try {
            close();
        }
        finally {
            super.finalize();
        }
    }
    /**
     * Initialiser le table des droits
     * avec la gestion des droits par defaut ou non
     * @param bDefaultRight Valeur du droit par defaut
     * @return tableau des droits
     */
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
     * Obtenir le tableau des droits avec tous les droits
     * @return tableau des droits
     */
    public static final boolean[] getFullRight() {
        boolean[] bTabRights = new boolean[infoRightsNode._cstSizeRight];
        bTabRights[infoRightsNode._cstNumRead]       = true;
        bTabRights[infoRightsNode._cstNumWrite]      = true;
        bTabRights[infoRightsNode._cstNumLinkNode]   = true;
        bTabRights[infoRightsNode._cstNumLinkObject] = true;
        bTabRights[infoRightsNode._cstNumMove]       = true;
        bTabRights[infoRightsNode._cstNumCopy]       = true;
        bTabRights[infoRightsNode._cstNumDelete]     = true;
        bTabRights[infoRightsNode._cstNumRights]     = true;
        bTabRights[infoRightsNode._cstNum9]          = true;
        bTabRights[infoRightsNode._cstNum10]         = true;
        return bTabRights;
    }
    /**
     * Commit ou RollBack
     * @param bCommit true / false
     */
    private void commit(boolean bCommit) {
        try {
            if (bCommit) {
                _dbHds.commit();
            } else {
                _dbHds.rollback();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Fixer AutoCommit et Obtenir l'ancienne valeur
     * @param  bAutoCommit true /false
     * @return La valeur AutoCommit precedente
     */
    private boolean setAutoCommit(boolean bAutoCommit) {
        boolean bReturn;
        bReturn = true;
        try {
            bReturn = _dbHds.getAutoCommit();
            _dbHds.setAutoCommit(bAutoCommit);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bReturn;
    }
    /**
     * Obtenir les droits sur un noeud (pour tous les roles d'un utilisateur)
     * @param lNodeId Identifiant du noeud
     * @param sUserCode Code utilisateur
     * @return Tableau des droits
     */
    public boolean[] getRights(long lNodeId, String sUserCode) {
        boolean[] bTabRights = prepRights(_hdsParamsObj.getDefaultRight(sUserCode));
        ResultSet rs = null;
        String sSql;
        long lCountDkey;
        List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
        vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT.NODEID,lNodeId,java.sql.Types.NUMERIC));
        sSql = "SELECT "
            + "COUNT(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.DKEY + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._0_READ + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._1_WRITE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._4_MOVE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._6_DEL + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._8_RIGHT + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._9_RIGHT + ")"
            + " FROM " + hdsTools.T_HDSNODERIGHT.TableName
            + " WHERE "
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.NODEID
            + " = ?"
            + hdsTools.getNodeClauseRight(sUserCode,vFieldsWhere);
clsStaticData.tra.debug("getRights query : " + sSql);
            try {
                
               
                rs= _dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName,sSql, vFieldsWhere);
                if (rs !=null && rs.next()) {
                    lCountDkey = rs.getLong(1);
                    if (lCountDkey > 0) {
                        if (_bRightUnion) {
                            bTabRights[infoRightsNode._cstNumRead]       = rs.getLong(2)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumWrite]      = rs.getLong(3)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumLinkNode]   = rs.getLong(4)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumLinkObject] = rs.getLong(5)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumMove]       = rs.getLong(6)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumCopy]       = rs.getLong(7)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumDelete]     = rs.getLong(8)  > 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumRights]     = rs.getLong(9)  > 0 ? true : false;
                            //bTabRights[infoRightsNode._cstNum9]          = rs.getLong(10)  > 0 ? true : false;
                            //bTabRights[infoRightsNode._cstNum10]         = rs.getLong(11)  > 0 ? true : false;
                        }
                        else {
                            bTabRights[infoRightsNode._cstNumRead]       = rs.getLong(2) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumWrite]      = rs.getLong(3) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumLinkNode]   = rs.getLong(4) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumLinkObject] = rs.getLong(5) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumMove]       = rs.getLong(6) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumCopy]       = rs.getLong(7) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumDelete]     = rs.getLong(8) == 0 ? true : false;
                            bTabRights[infoRightsNode._cstNumRights]     = rs.getLong(9) == 0 ? true : false;
                            //bTabRights[infoRightsNode._cstNum9]          = rs.getLong(10) == 0 ? true : false;
                            //bTabRights[infoRightsNode._cstNum10]         = rs.getLong(11) == 0 ? true : false;
                        }
                    }
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            } finally {
                DBUtil.closeRS(rs);
            }
            // L'admininstrateur a au moins les droits suivants
            if (hdsTools.isHdsAdmin(sUserCode,_hdsParamsObj)) {
                bTabRights[infoRightsNode._cstNumRead]       = true;
                bTabRights[infoRightsNode._cstNumDelete]     = true;
                bTabRights[infoRightsNode._cstNumRights]     = true;
            }
            if (clsStaticData.isReadOnlyAccessMode(sUserCode)) {
                bTabRights[infoRightsNode._cstNumWrite]      = false;
                bTabRights[infoRightsNode._cstNumLinkNode]   = false;
                bTabRights[infoRightsNode._cstNumLinkObject] = false;
                bTabRights[infoRightsNode._cstNumMove]       = false;
                bTabRights[infoRightsNode._cstNumCopy]       = false;
                bTabRights[infoRightsNode._cstNumDelete]     = false;
                bTabRights[infoRightsNode._cstNumRights]     = false;
            }
        return bTabRights;
    }
    /**
     * MAJ des droits
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur (hdsTools.ActorRight.lActorUser,hdsTools.ActorRight.lActorRole)
     * @param sActeurName Nom de l'acteur
     * @return true / false
     */
    public boolean setFullRights(long lNodeId,
                            long lActeurType,
                            String sActeurName) {
        return setRights(lNodeId,
                         lActeurType,
                         sActeurName,
                         true,
                         true,
                         true,
                         true,
                         true,
                         true,
                         true,
                         true);

    }
    /**
     * MAJ des droits
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur (hdsTools.ActorRight.lActorUser,hdsTools.ActorRight.lActorRole)
     * @param sActeurName Nom de l'acteur
     * @param bRead droit lecteur
     * @param bWrite droit ecriture
     * @param bLkNode droit lier un noeud
     * @param bLkObject droit  lier un objet
     * @param bMove droit deplacer
     * @param bCopy droit copier
     * @param bDelete droit supprimer
     * @param bMngRights droit param droits
     * @return true / false
     */
    public boolean setRights(long lNodeId,
                            long lActeurType,
                            String sActeurName,
                            boolean bRead,
                            boolean bWrite,
                            boolean bLkNode,
                            boolean bLkObject,
                            boolean bMove,
                            boolean bCopy,
                            boolean bDelete,
                            boolean bMngRights) {
        boolean bReturn;
        long lActeur;
        bReturn = false;
        lActeur = -1;
        // Retrouver l'id de l'acteur
        if (lActeurType == hdsTools.ActorRight.lActorUser) {
            lActeur = hdsTools.getUserDkey(sActeurName);
        }
        else if (lActeurType == hdsTools.ActorRight.lActorRole) {
            lActeur = hdsTools.getRoleDkey(sActeurName);
        }
        // Appeler le setRights
        if (lActeur != -1) {
            bReturn = setRights(lNodeId,
                                lActeurType,
                                lActeur,
                                bRead,
                                bWrite,
                                bLkNode,
                                bLkObject,
                                bMove,
                                bCopy,
                                bDelete,
                                bMngRights);
        }
        return bReturn;
    }
    /**
     * V�rifier qu'il existe un droit d�finit sur le noeud pour l'acteur
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @return true / false
     */
    public long existRight(long lNodeId,
                           long lActeurType,
                           long lActeurId) {
        long lReturn;
        lReturn  = -1;
        ResultSet rs = null;
        try {
            rs = rsRight(lNodeId,lActeurType,lActeurId);
            if (rs != null) {
                if (rs.next()) {
                    lReturn = rs.getLong(1);
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }

        return lReturn;
    }
    /**
     * SELECT
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur (hdsTools.ActorRight.lActorUser,hdsTools.ActorRight.lActorRole)
     * @param lActeurId Identifiant de l'acteur
     * @return resulset de la recherche
     */
    public ResultSet rsRight(long lNodeId,
                                long lActeurType,
                                long lActeurId) {

        ResultSet rsReturn;
        String sSql;

        sSql = "SELECT "
            + "COUNT(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.DKEY + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._0_READ + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._1_WRITE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._4_MOVE + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._6_DEL + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._8_RIGHT + ")"
            + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT._9_RIGHT + ")"
            + " FROM " + hdsTools.T_HDSNODERIGHT.TableName
            + " WHERE "
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.NODEID
            + " = ?"
            + " AND "
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.ACTORID
            + " = ?"
            + " AND "
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE
            + " = ?";
        rsReturn = null;
clsStaticData.tra.debug("rsRight query : " + sSql);
        try {
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.NODEID,lNodeId,java.sql.Types.NUMERIC));
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.ACTORID,lActeurId,java.sql.Types.NUMERIC));
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE,lActeurType,java.sql.Types.NUMERIC));
            rsReturn= this._dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName,sSql, vFieldsWhere);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return rsReturn;
    }
    /**
     * Obtenir le tableau des droits pour un Acteur
     * @param lNodeId identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @return tableau des droits
     */
    public boolean[] getRightActor(long lNodeId,
                                    long lActeurType,
                                    long lActeurId) {
        boolean[] bTabRights = prepRights(_hdsParamsObj.getDefaultRight(""));
        ResultSet rs = null;
        try {
            rs = rsRight(lNodeId,lActeurType,lActeurId);
            if (rs != null) {
                if (rs.next()) {
                    if (rs.getLong(1) > 0) {
                        bTabRights[infoRightsNode._cstNumRead]       = rs.getLong(2)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumWrite]      = rs.getLong(3)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumLinkNode]   = rs.getLong(4)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumLinkObject] = rs.getLong(5)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumMove]       = rs.getLong(6)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumCopy]       = rs.getLong(7)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumDelete]     = rs.getLong(8)  > 0 ? true : false;
                        bTabRights[infoRightsNode._cstNumRights]     = rs.getLong(9)  > 0 ? true : false;
                        //bTabRights[infoRightsNode._cstNum9]          = rs.getLong(10)  > 0 ? true : false;
                        //bTabRights[infoRightsNode._cstNum10]         = rs.getLong(11)  > 0 ? true : false;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }
        return bTabRights;

    }
    /**
     * INSERT dans HDSNODERIGHT
     * @param lNodeId Id noeud
     * @param lActeurType Type acteur
     * @param lActeurId Id acteur
     * @param bRead droit lecteur
     * @param bWrite droit ecriture
     * @param bLkNode droit lier un noeud
     * @param bLkObject droit  lier un objet
     * @param bMove droit deplacer
     * @param bCopy droit copier
     * @param bDelete droit supprimer
     * @param bMngRights droit param droits
     * @return true /false
     */
    private boolean insRights(long lNodeId,
                            long lActeurType,
                            long lActeurId,
                            boolean bRead,
                            boolean bWrite,
                            boolean bLkNode,
                            boolean bLkObject,
                            boolean bMove,
                            boolean bCopy,
                            boolean bDelete,
                            boolean bMngRights) {
        boolean bReturn;
        String sSql;
        bReturn = false;
        sSql = "INSERT INTO " + hdsTools.T_HDSNODERIGHT.TableName + " ("
            + hdsTools.T_HDSNODERIGHT.NODEID
            + ", " + hdsTools.T_HDSNODERIGHT.ACTORTYPE
            + ", " + hdsTools.T_HDSNODERIGHT.ACTORID
            + ", " + hdsTools.T_HDSNODERIGHT._0_READ
            + ", " + hdsTools.T_HDSNODERIGHT._1_WRITE
            + ", " + hdsTools.T_HDSNODERIGHT._2_LKNODE
            + ", " + hdsTools.T_HDSNODERIGHT._3_LKOBJ
            + ", " + hdsTools.T_HDSNODERIGHT._4_MOVE
            + ", " + hdsTools.T_HDSNODERIGHT._5_COPY
            + ", " + hdsTools.T_HDSNODERIGHT._6_DEL
            + ", " + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS
            + ", " + hdsTools.T_HDSNODERIGHT._8_RIGHT
            + ", " + hdsTools.T_HDSNODERIGHT._9_RIGHT
            + ") VALUES ("
            + String.valueOf(lNodeId)
            + ", " + String.valueOf(lActeurType)
            + ", " + String.valueOf(lActeurId)
            + ", " + (bRead ? "1" : "0")
            + ", " + (bWrite ? "1" : "0")
            + ", " + (bLkNode ? "1" : "0")
            + ", " + (bLkObject ? "1" : "0")
            + ", " + (bMove ? "1" : "0")
            + ", " + (bCopy ? "1" : "0")
            + ", " + (bDelete ? "1" : "0")
            + ", " + (bMngRights ? "1" : "0")
            + ", 0, 0)";
clsStaticData.tra.debug("insRights query : " + sSql);
        try {
            boolean bAutoCommit;
            bAutoCommit = setAutoCommit(false);
            if (_dbHds.execInsert(sSql) > 0) {
                bReturn = true;
            }
            commit(true);
            setAutoCommit(bAutoCommit);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return bReturn;
    }
    /**
     * UPDATE dans HDSNODERIGHT
     * @param lNodeId Id noeud
     * @param lActeurType Type acteur
     * @param lActeurId Id acteur
     * @param bRead droit lecteur
     * @param bWrite droit ecriture
     * @param bLkNode droit lier un noeud
     * @param bLkObject droit  lier un objet
     * @param bMove droit deplacer
     * @param bCopy droit copier
     * @param bDelete droit supprimer
     * @param bMngRights droit param droits
     * @return true /false
     */
    private boolean updRights(long lNodeId,
                            long lActeurType,
                            long lActeurId,
                            boolean bRead,
                            boolean bWrite,
                            boolean bLkNode,
                            boolean bLkObject,
                            boolean bMove,
                            boolean bCopy,
                            boolean bDelete,
                            boolean bMngRights) {
        boolean bReturn;
        String sSql;
        bReturn = false;
        sSql = "UPDATE " + hdsTools.T_HDSNODERIGHT.TableName + " SET "
            + hdsTools.T_HDSNODERIGHT._0_READ
            + " = " + (bRead ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._1_WRITE
            + " = " + (bWrite ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._2_LKNODE
            + " = " + (bLkNode ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._3_LKOBJ
            + " = " + (bLkObject ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._4_MOVE
            + " = " + (bMove ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._5_COPY
            + " = " + (bCopy ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._6_DEL
            + " = " + (bDelete ? "1" : "0")
            + ", " + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS
            + " = " + (bMngRights ? "1" : "0")
            + " WHERE "
            + hdsTools.T_HDSNODERIGHT.NODEID
            + " = " + String.valueOf(lNodeId)
            + " AND " + hdsTools.T_HDSNODERIGHT.ACTORID
            + " = " + String.valueOf(lActeurId)
            + " AND " + hdsTools.T_HDSNODERIGHT.ACTORTYPE
            + " = " + String.valueOf(lActeurType)
            ;
clsStaticData.tra.debug("updRights query : " + sSql);
        try {
            boolean bAutoCommit;
            bAutoCommit = setAutoCommit(false);
            if (_dbHds.execModify(sSql) > 0) {
                bReturn = true;
            }
            commit(true);
            setAutoCommit(bAutoCommit);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return bReturn;
    }
    /**
     * MAJ des droits
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur (hdsTools.ActorRight.lActorUser,hdsTools.ActorRight.lActorRole)
     * @param lActeurId Identifiant de l'acteur
     * @param bRead droit lecteur
     * @param bWrite droit ecriture
     * @param bLkNode droit lier un noeud
     * @param bLkObject droit  lier un objet
     * @param bMove droit deplacer
     * @param bCopy droit copier
     * @param bDelete droit supprimer
     * @param bMngRights droit param droits
     * @return true / false
     */
    private boolean setRights(long lNodeId,
                            long lActeurType,
                            long lActeurId,
                            boolean bRead,
                            boolean bWrite,
                            boolean bLkNode,
                            boolean bLkObject,
                            boolean bMove,
                            boolean bCopy,
                            boolean bDelete,
                            boolean bMngRights) {
        boolean bReturn,bExistRight;
        ResultSet rs;
        bReturn = false;
        bExistRight = false;
        // Tester si MAJ ou creation
        rs = rsRight(lNodeId,lActeurType,lActeurId);
        try {
            if (rs != null && rs.next()) {
                if (rs.getLong(1) > 0) {
                    bExistRight = true;
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }
        if (bExistRight) { // UPDATE
            bReturn = updRights(lNodeId,
                                lActeurType,
                                lActeurId,
                                bRead,
                                bWrite,
                                bLkNode,
                                bLkObject,
                                bMove,
                                bCopy,
                                bDelete,
                                bMngRights);
        }
        else { // INSERT
            bReturn = insRights(lNodeId,
                                lActeurType,
                                lActeurId,
                                bRead,
                                bWrite,
                                bLkNode,
                                bLkObject,
                                bMove,
                                bCopy,
                                bDelete,
                                bMngRights);
        }
        return bReturn;
    }
    /**
     * Supprimer les droits pour un objet
     * (attention sans commit)
     * @param lNodeId Identifiant du noeud
     * @param lActorId Identifiant de l'acteur
     * @param lActorType Type de l'acteur
     * @return true /false
     */
    private boolean deleteRight(long lNodeId,
                                long lActorId,
                                long lActorType) {
        boolean bReturn;
        String sSql;

        bReturn = false;
        sSql = "DELETE FROM " + hdsTools.T_HDSNODERIGHT.TableName
            + " WHERE "
            + hdsTools.T_HDSNODERIGHT.NODEID
            + " = " + String.valueOf(lNodeId);
        if (lActorId != -1 && lActorType != -1) {
            sSql += " AND " + hdsTools.T_HDSNODERIGHT.ACTORID
                  + " = " + String.valueOf(lActorId)
                  + " AND " + hdsTools.T_HDSNODERIGHT.ACTORTYPE
                  + " = " + String.valueOf(lActorType);
        }
clsStaticData.tra.debug("rmRight query : " + sSql);
        try {
            if (_dbHds.execModify(sSql) > 0) {
                bReturn = true;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return bReturn;
    }
    /**
     * Supprimer les droits pour un noeud
     * @param lNodeId Identifiant du noeud
     * @return true /false
     */
    public boolean delRight(long lNodeId) {
        boolean bReturn;

        boolean bAutoCommit;
        bAutoCommit = setAutoCommit(false);
        bReturn = deleteRight(lNodeId,-1,-1);
        commit(true);
        setAutoCommit(bAutoCommit);
        return bReturn;
    }
    /**
     * Supprimer les droits pour un noeud pour un acteur
     * @param lNodeId Identifiant du noeud
     * @param sActorName Nom de l'acteur
     * @param lActorType Type de l'acteur
     * @return true /false
     */
    public boolean delRight(long lNodeId,
                            String sActorName,
                            long lActorType) {
        boolean bReturn;
        long lActeur;

        boolean bAutoCommit;
        bAutoCommit = setAutoCommit(false);

        lActeur = -1;
        // Retrouver l'id de l'acteur
        if (lActorType == hdsTools.ActorRight.lActorUser) {
            lActeur = hdsTools.getUserDkey(sActorName);
        }
        else if (lActorType == hdsTools.ActorRight.lActorRole) {
            lActeur = hdsTools.getRoleDkey(sActorName);
        }
        bReturn = deleteRight(lNodeId,lActeur,lActorType);
        commit(true);
        setAutoCommit(bAutoCommit);
        return bReturn;
    }
    /**
     * dupliquer les droits d'un noeud pour un autre
     * @param lNodeId Noeud a mettre a jour
     * @param lNodeIdRef Noeud model
     * @param bForce erase
     * @param bRightsArg Tableau masque des droits
     * @return true/false
     */
    public boolean dupliqRights(long lNodeId,
                                long lNodeIdRef,
                                boolean bForce,
                                boolean[] bRightsArg) {
        boolean bReturn;
        String sSqlStmt,sSqlSelect;
        ResultSet rs;
        PreparedStatement psmt = null;
        bReturn = false;

        sSqlSelect = "SELECT "
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE
            + ", " + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.ACTORID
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
            + " FROM " + hdsTools.T_HDSNODERIGHT.TableName;
        List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
       
        if (_hdsParamsObj.getRightNodeRef()) {
            sSqlSelect += ", " + hdsTools.T_HDSNODE.TableName;
            sSqlSelect += " WHERE ("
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
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.NODEID,lNodeIdRef,java.sql.Types.NUMERIC));
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName
                                              + "." + hdsTools.T_HDSNODE.DKEY,lNodeIdRef,java.sql.Types.NUMERIC));
        } else {
            sSqlSelect += " WHERE "
                       + hdsTools.T_HDSNODERIGHT.TableName
                       + "." + hdsTools.T_HDSNODERIGHT.NODEID
                       + " = ?";
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.NODEID,lNodeIdRef,java.sql.Types.NUMERIC));
        }
        rs = null;
        try {
clsStaticData.tra.debug("dupliqRights query : " + sSqlSelect);

            rs = _dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName,sSqlSelect, vFieldsWhere);
            if (rs != null) {
                sSqlStmt = "INSERT INTO " + hdsTools.T_HDSNODERIGHT.TableName + " ("
                    + hdsTools.T_HDSNODERIGHT.NODEID
                    + ", " + hdsTools.T_HDSNODERIGHT.ACTORTYPE
                    + ", " + hdsTools.T_HDSNODERIGHT.ACTORID
                    + ", " + hdsTools.T_HDSNODERIGHT._0_READ
                    + ", " + hdsTools.T_HDSNODERIGHT._1_WRITE
                    + ", " + hdsTools.T_HDSNODERIGHT._2_LKNODE
                    + ", " + hdsTools.T_HDSNODERIGHT._3_LKOBJ
                    + ", " + hdsTools.T_HDSNODERIGHT._4_MOVE
                    + ", " + hdsTools.T_HDSNODERIGHT._5_COPY
                    + ", " + hdsTools.T_HDSNODERIGHT._6_DEL
                    + ", " + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS
                    + ", " + hdsTools.T_HDSNODERIGHT._8_RIGHT
                    + ", " + hdsTools.T_HDSNODERIGHT._9_RIGHT
                    + ") VALUES ("
                    + String.valueOf(lNodeId)
                    + ", ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
clsStaticData.tra.debug("dupliqRights query : " + sSqlStmt);
                psmt = _dbHds.getConnection().prepareStatement(sSqlStmt);
                if (psmt != null) {
                    boolean bAutoCommit,bIns;
                    ResultSet rsExistRight;
                    long lRight;
                    bAutoCommit = setAutoCommit(false);
                    bReturn = true;
                    while (rs.next()) {
                        bIns = true;
                        rsExistRight = null;
                        // Verifier l'existance de droits deja parametres
                        try {
                            rsExistRight = rsRight(lNodeId,rs.getLong(1),rs.getLong(2));
                            if (rsExistRight != null) {
                                if (rsExistRight.next()) {
                                    if (rsExistRight.getLong(1) > 0) {
                                        if (bForce) { // ecraser
                                            bIns = true;
                                            deleteRight(lNodeId,rs.getLong(2),rs.getLong(1));
                                        } else { // Laisser
                                            bIns = false;
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            DBUtil.closeRS(rsExistRight);
                        }
                        if (bIns) {
                            psmt.setLong(1,rs.getLong(1));
                            psmt.setLong(2,rs.getLong(2));
                            lRight = bRightsArg[0] ? rs.getLong(3) : 0; // appliquer le masque
                            psmt.setLong(3,lRight);
                            lRight = bRightsArg[1] ? rs.getLong(4) : 0; // appliquer le masque
                            psmt.setLong(4,lRight);
                            lRight = bRightsArg[2] ? rs.getLong(5) : 0; // appliquer le masque
                            psmt.setLong(5,lRight);
                            lRight = bRightsArg[3] ? rs.getLong(6) : 0; // appliquer le masque
                            psmt.setLong(6,lRight);
                            lRight = bRightsArg[4] ? rs.getLong(7) : 0; // appliquer le masque
                            psmt.setLong(7,lRight);
                            lRight = bRightsArg[5] ? rs.getLong(8) : 0; // appliquer le masque
                            psmt.setLong(8,lRight);
                            lRight = bRightsArg[6] ? rs.getLong(9) : 0; // appliquer le masque
                            psmt.setLong(9,lRight);
                            lRight = bRightsArg[7] ? rs.getLong(10) : 0; // appliquer le masque
                            psmt.setLong(10,lRight);
                            lRight = bRightsArg[8] ? rs.getLong(11) : 0; // appliquer le masque
                            psmt.setLong(11,lRight);
                            lRight = bRightsArg[9] ? rs.getLong(12) : 0; // appliquer le masque
                            psmt.setLong(12,lRight);
                            if (psmt.executeUpdate() > 0) {
                            }
                            else {
                                bReturn = false;
                            }
                        }
                    }
                    commit(true);
                    setAutoCommit(bAutoCommit);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closePrepareStatement(psmt);
            DBUtil.closeRS(rs);
        }
        return bReturn;
    }
    /**
     * Mise a jour des droits en fonction chaine XML (HDSUtilities)
     * @param sDkeyNode Id noeud
     * @param sXmlRights Xml des droits
     * @return Element DOM des droits
     */
    public Element setRights(String sDkeyNode,
                             String sXmlRights) {
        return setRights(sDkeyNode, sXmlRights, false);
    }
    /**
     * Mise a jour des droits en fonction chaine XML (HDSUtilities)
     * @param sDkeyNode Id noeud
     * @param sXmlRights Xml des droits
     * @param bGetProfilesRights Obtenir les droits sur les dossiers de reference
     * @return Element DOM des droits
     */
    public Element setRights(String sDkeyNode,
                             String sXmlRights,
                             boolean bGetProfilesRights) {
        Element eltReturn, eltRoot;
        eltReturn = null;
        eltRoot = ESATools.xmlStringToJDOM(sXmlRights,false);
        if(eltRoot != null) {
            Element eltActorRights,eltRights;
            String sActorId,sActorName,sActorType,sValue,sRemoved;
            long lActorType,lActorId;
            boolean bRead,bWrite,bLkNode,bLkObject,bMove,bCopy,bDelete,bMngRights;

            // Pour chaque acteur (utilisateur,role ou groupe)
            List<Element> list = eltRoot.getChildren("ActorRight");
            for (int i = 0; i < list.size(); i++) {
                eltActorRights = list.get(i);
                // Obtenir le typer d'acteur
                sActorType = eltActorRights.getChildText("ActorType");
                if (sActorType == null || sActorType.equals("")) {
                    sActorType = String.valueOf(hdsTools.ActorRight.lActorUser);
                    lActorType = hdsTools.ActorRight.lActorUser;
                }
                else {
                    lActorType = Long.parseLong(sActorType);
                }
                // Nom de l'acteur
                sActorName = eltActorRights.getChildText("ActorName");
                // Identifiant de l'acteur
                sActorId = eltActorRights.getChildText("ActorId");
                if (sActorId == null || sActorId.equals("")) {
                    sActorId = "-1";
                    lActorId = -1;
                }
                else {
                    lActorId = Long.parseLong(sActorId);
                }
                sRemoved = eltActorRights.getChildText("Removed");
                if (sRemoved == null) sRemoved="no";
                // Supprimer le droit
                if (sRemoved.equalsIgnoreCase("yes")) {
                    if (lActorId != -1) {
                        deleteRight(Long.parseLong(sDkeyNode),lActorId,lActorType);
                    }
                    else {
                        delRight(Long.parseLong(sDkeyNode),sActorName,lActorType);
                    }
                }
                else {
                    // Element des droits
                    eltRights = eltActorRights.getChild("Rights");
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_READ);
                    if (sValue == null) sValue="no";
                    bRead = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_WRITE);
                    if (sValue == null) sValue="no";
                    bWrite = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_LINK);
                    if (sValue == null) sValue="no";
                    bLkNode = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_LINKOBJ);
                    if (sValue == null) sValue="no";
                    bLkObject = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_MOVE);
                    if (sValue == null) sValue="no";
                    bMove = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_COPY);
                    if (sValue == null) sValue="no";
                    bCopy = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_DEL);
                    if (sValue == null) sValue="no";
                    bDelete = sValue.equalsIgnoreCase("yes") ? true : false;
                    sValue = eltRights.getChildText(hdsTools.NodeRightLabel.R_RIGHTS);
                    if (sValue == null) sValue="no";
                    bMngRights = sValue.equalsIgnoreCase("yes") ? true : false;
                    if (lActorId != -1) {
                        setRights(Long.parseLong(sDkeyNode),
                                  lActorType,
                                  lActorId,
                                  bRead,
                                  bWrite,
                                  bLkNode,
                                  bLkObject,
                                  bMove,
                                  bCopy,
                                  bDelete,
                                  bMngRights);
                    }
                    else {
                        setRights(Long.parseLong(sDkeyNode),
                                  lActorType,
                                  sActorName,
                                  bRead,
                                  bWrite,
                                  bLkNode,
                                  bLkObject,
                                  bMove,
                                  bCopy,
                                  bDelete,
                                  bMngRights);
                    }
                }
            }
        }
        eltReturn = getRights(sDkeyNode,bGetProfilesRights);
        return eltReturn;
    }
    /**
     * Obtenir les droits
     * @param sDkeyNode Id noeud
     * @return ELement DOM des droits
     */
    public Element getRights(String sDkeyNode) {
        return getRights(sDkeyNode,false);
    }
    /**
     * Obtenir les droits
     * @param sDkeyNode Id noeud
     * @param bGetProfilesRights Obtenir les droits sur les dossiers de reference
     * @return ELement DOM des droits
     */
    public Element getRights(String sDkeyNode,
                             boolean bGetProfilesRights) {
        Element eltReturn = new Element("XmlRights");
        ResultSet rs;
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
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.NODEID,DkeyNode,java.sql.Types.NUMERIC));
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName
                                              + "." + hdsTools.T_HDSNODE.DKEY,DkeyNode,java.sql.Types.NUMERIC));
        } else {
            sSql += " WHERE "
                 + hdsTools.T_HDSNODERIGHT.TableName
                 + "." + hdsTools.T_HDSNODERIGHT.NODEID
                 + " = ?";
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName
                                              + "." + hdsTools.T_HDSNODERIGHT.NODEID,DkeyNode,java.sql.Types.NUMERIC));
        }
        rs = null;
        
clsStaticData.tra.debug("getRights query : " + sSql);
        try {
            rs= _dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODERIGHT.TableName,sSql, vFieldsWhere);
            if (rs != null) {
                Element eltActorRight,eltActorType,eltActorName,eltActorId,eltRights;
                Element eltRead,eltMove,eltWrite,eltLkNode,eltLkObj,eltDel,eltCopy,eltMngRights;
                long lActorType,lActorId;
                while (rs.next()) {
                    eltActorRight = new Element("ActorRight");
                    eltActorType = new Element("ActorType");
                    eltActorName = new Element("ActorName");
                    eltActorId = new Element("ActorId");
                    eltRights = new Element("Rights");
                    eltActorRight.addContent(eltActorType);
                    eltActorRight.addContent(eltActorName);
                    eltActorRight.addContent(eltActorId);
                    eltActorRight.addContent(eltRights);

                    if (bGetProfilesRights && _hdsParamsObj.getRightNodeRef() && !(rs.getString(hdsTools.T_HDSNODERIGHT.NODEID)).equals(sDkeyNode)) {
                        eltActorRight.setAttribute(ProfileFieldsLabel._sProfile,"true");
                    }

                    lActorType = rs.getLong(3);
                    lActorId = rs.getLong(2);
                    eltActorType.setText(String.valueOf(lActorType));
                    eltActorId.setText(String.valueOf(lActorId));
                    if (lActorType == hdsTools.ActorRight.lActorUser) {
                        eltActorName.setText(hdsTools.getUserName(lActorId));
                    }
                    else if (lActorType == hdsTools.ActorRight.lActorRole) {
                        eltActorName.setText(hdsTools.getRoleName(lActorId));
                    }

                    eltRead      = new Element(hdsTools.NodeRightLabel.R_READ);
                    eltRights.addContent(eltRead);
                    eltWrite     = new Element(hdsTools.NodeRightLabel.R_WRITE);
                    eltRights.addContent(eltWrite);
                    eltMove      = new Element(hdsTools.NodeRightLabel.R_MOVE);
                    eltRights.addContent(eltMove);
                    eltCopy      = new Element(hdsTools.NodeRightLabel.R_COPY);
                    eltRights.addContent(eltCopy);
                    eltDel       = new Element(hdsTools.NodeRightLabel.R_DEL);
                    eltRights.addContent(eltDel);
                    eltLkNode    = new Element(hdsTools.NodeRightLabel.R_LINK);
                    eltRights.addContent(eltLkNode);
                    eltLkObj     = new Element(hdsTools.NodeRightLabel.R_LINKOBJ);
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
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return eltReturn;
    }
    /**
     * get disconnected rights
     * @return no right JDOM
     */
    public Element getDisconnectedRights() {
        Element eltReturn = new Element("XmlRights");
        Element eltActorRight, eltActorType, eltActorName, eltActorId, eltRights;
        Element eltRead, eltMove, eltWrite, eltLkNode, eltLkObj, eltDel, eltCopy, eltMngRights;
        eltActorRight = new Element("ActorRight");
        eltActorType = new Element("ActorType");
        eltActorName = new Element("ActorName");
        eltActorId = new Element("ActorId");
        eltRights = new Element("Rights");
        eltActorRight.addContent(eltActorType);
        eltActorRight.addContent(eltActorName);
        eltActorRight.addContent(eltActorId);
        eltActorRight.addContent(eltRights);

        eltActorType.setText(String.valueOf(hdsTools.ActorRight.lActorUser));
        eltActorId.setText(String.valueOf(-1));
        eltActorName.setText(clsStaticData.getGuestUserCode());

        eltRead = new Element(hdsTools.NodeRightLabel.R_READ);
        eltWrite = new Element(hdsTools.NodeRightLabel.R_WRITE);
        eltMove = new Element(hdsTools.NodeRightLabel.R_MOVE);
        eltCopy = new Element(hdsTools.NodeRightLabel.R_COPY);
        eltDel = new Element(hdsTools.NodeRightLabel.R_DEL);
        eltLkNode = new Element(hdsTools.NodeRightLabel.R_LINK);
        eltLkObj = new Element(hdsTools.NodeRightLabel.R_LINKOBJ);
        eltMngRights = new Element(hdsTools.NodeRightLabel.R_RIGHTS);
        eltRights.addContent(eltRead);
        eltRights.addContent(eltWrite);
        eltRights.addContent(eltMove);
        eltRights.addContent(eltCopy);
        eltRights.addContent(eltDel);
        eltRights.addContent(eltLkNode);
        eltRights.addContent(eltLkObj);
        eltRights.addContent(eltMngRights);
        eltRead.setText("no");
        eltWrite.setText("no");
        eltLkNode.setText("no");
        eltLkObj.setText("no");
        eltMove.setText("no");
        eltCopy.setText("no");
        eltDel.setText("no");
        eltMngRights.setText("no");

        eltReturn.addContent(eltActorRight);

        return eltReturn;
    }
    /**
     * Obtenir les droits
     * @param sDkeyNode Id noeud
     * @param bGetProfilesRights Obtenir les droits sur les dossiers de reference
     * @return ELement DOM des droits
     */
    public boolean[] getArrayRights(String sDkeyNode, boolean bGetProfilesRights) {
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
        // L'admininstrateur a au moins les droits suivants
        if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(),_hdsParamsObj)) {
            bTabRights[infoRightsNode._cstNumRead]       = true;
            bTabRights[infoRightsNode._cstNumDelete]     = true;
            bTabRights[infoRightsNode._cstNumRights]     = true;
        }
        if (clsStaticData.isReadOnlyAccessMode(CurrentESSession.getUserCode())) {
            bTabRights[infoRightsNode._cstNumWrite]      = false;
            bTabRights[infoRightsNode._cstNumLinkNode]   = false;
            bTabRights[infoRightsNode._cstNumLinkObject] = false;
            bTabRights[infoRightsNode._cstNumMove]       = false;
            bTabRights[infoRightsNode._cstNumCopy]       = false;
            bTabRights[infoRightsNode._cstNumDelete]     = false;
            bTabRights[infoRightsNode._cstNumRights]     = false;
        }
        return bTabRights;
    }
    
    /**
     * compatibilite RightManager
     * Positionner un droit (insert ou update)
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @param sRightName Nom du droit
     * @param bRight Valeur (true/false)
     * @return true/false
     */
    public boolean std_SetRight(long lNodeId,
                                long lActeurType,
                                long lActeurId,
                                String sRightName,
                                boolean bRight) {
        boolean bReturn,bExistRight;
        bReturn = false;
        bExistRight = false;
        // Verifier le nom du droit
        if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_READ)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_WRITE)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_COPY)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_DEL)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_MOVE)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINK)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINKOBJ)
                || sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_RIGHTS)) {
            // Tester si MAJ ou creation
            ResultSet rs;
            rs = rsRight(lNodeId,lActeurType,lActeurId);
            try {
                if (rs != null && rs.next()) {
                    if (rs.getLong(1) > 0) {
                        bExistRight = true;
                    }
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            } finally {
                DBUtil.closeRS(rs);
            }
            if (!bExistRight) {
                // creation
                bReturn = std_InsRight(lNodeId,
                                       lActeurType,
                                       lActeurId,
                                       sRightName,
                                       bRight);
            }
            else {
                // MAJ
                bReturn = std_UpdRight(lNodeId,
                                       lActeurType,
                                       lActeurId,
                                       sRightName,
                                       bRight);
            }
        }
        return bReturn;
    }
    /**
     * compatibilite RightManager
     * Mettre a jour un droit
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @param sRightName Nom du droit
     * @param bRight Valeur (true/false)
     * @return true/false
     */
    public boolean std_UpdRight(long lNodeId,
                                long lActeurType,
                                long lActeurId,
                                String sRightName,
                                boolean bRight) {
        boolean bReturn;
        String sUpdQry;
        bReturn = false;

        sUpdQry = "UPDATE " + hdsTools.T_HDSNODERIGHT.TableName + " SET ";
        if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_READ)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._0_READ
                    + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_WRITE)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._1_WRITE
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINK)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._2_LKNODE
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINKOBJ)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._3_LKOBJ
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_MOVE)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._4_MOVE
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_COPY)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._5_COPY
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_DEL)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._6_DEL
            + " = " + (bRight ? "1" : "0");
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_RIGHTS)) {
            sUpdQry += hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS
            + " = " + (bRight ? "1" : "0");
        }
        sUpdQry += " WHERE "
                + hdsTools.T_HDSNODERIGHT.NODEID
                + " = " + String.valueOf(lNodeId)
                + " AND " + hdsTools.T_HDSNODERIGHT.ACTORID
                + " = " + String.valueOf(lActeurId)
                + " AND " + hdsTools.T_HDSNODERIGHT.ACTORTYPE
                + " = " + String.valueOf(lActeurType)
                ;
clsStaticData.tra.debug("std_UpdRight query : " + sUpdQry);
        try {
            boolean bAutoCommit;
            bAutoCommit = setAutoCommit(false);
            if (_dbHds.execModify(sUpdQry) > 0) {
                bReturn = true;
            }
            commit(true);
            setAutoCommit(bAutoCommit);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return bReturn;
    }
    /**
     * compatibilite RightManager
     * Creer un droit
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @param sRightName Nom du droit
     * @param bRight Valeur (true/false)
     * @return true/false
     */
    private boolean std_InsRight(long lNodeId,
                            long lActeurType,
                            long lActeurId,
                            String sRightName,
                            boolean bRight) {
        boolean bReturn;
        boolean bRead,bWrite,bLkNode,bLkObject,bMove,bCopy,bDelete,bMngRights;
        bRead = false;
        bWrite = false;
        bLkNode = false;
        bLkObject = false;
        bMove = false;
        bCopy = false;
        bDelete = false;
        bMngRights = false;

        if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_READ)) {
            bRead = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_WRITE)) {
            bWrite = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_COPY)) {
            bCopy = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_DEL)) {
            bDelete = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_MOVE)) {
            bMove = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINK)) {
            bLkNode = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINKOBJ)) {
            bLkObject = bRight;
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_RIGHTS)) {
            bMngRights = bRight;
        }
        bReturn = insRights(lNodeId,
                lActeurType,
                lActeurId,
                bRead,
                bWrite,
                bLkNode,
                bLkObject,
                bMove,
                bCopy,
                bDelete,
                bMngRights);
        return bReturn;

    }
    /**
     * compatibilite RightManager
     * Obtenir un droit
     * @param lNodeId Identifiant du noeud
     * @param lActeurType Type d'acteur
     * @param lActeurId Identifiant de l'acteur
     * @param sRightName Nom du droit
     * @return true/false
     */
    public boolean std_GetRight(long lNodeId,
                                     long lActeurType,
                                     long lActeurId,
                                     String sRightName) {
        boolean bReturn;
        boolean[] tabRights;
        tabRights = getRightActor(lNodeId,lActeurType,lActeurId);

        bReturn = false;
        if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_READ)) {
            bReturn = tabRights[infoRightsNode._cstNumRead];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_WRITE)) {
            bReturn = tabRights[infoRightsNode._cstNumWrite];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_COPY)) {
            bReturn = tabRights[infoRightsNode._cstNumCopy];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_DEL)) {
            bReturn = tabRights[infoRightsNode._cstNumDelete];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_MOVE)) {
            bReturn = tabRights[infoRightsNode._cstNumMove];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINK)) {
            bReturn = tabRights[infoRightsNode._cstNumLinkNode];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_LINKOBJ)) {
            bReturn = tabRights[infoRightsNode._cstNumLinkObject];
        } else if (sRightName.equalsIgnoreCase(hdsTools.NodeRightLabel.R_RIGHTS)) {
            bReturn = tabRights[infoRightsNode._cstNumRights];
        }
        return bReturn;
    }


}