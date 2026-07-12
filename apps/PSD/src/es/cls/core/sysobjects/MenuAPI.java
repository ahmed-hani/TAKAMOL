// 
// Decompiled by Procyon v0.5.36
// 

package es.cls.core.sysobjects;

import es.cls.core.tools.SqlTool;
import java.util.ArrayList;
import org.jdom.Content;
import org.jdom.Element;
import java.sql.ResultSet;
import es.cls.core.clsStaticData;
import es.cls.core.tools.ESException;
import java.util.Vector;
import es.cls.core.db.DBUtil;
import java.util.List;

public class MenuAPI
{
    private static String _sCstMenu;
    private boolean bIsValid;
    private candidateMenu theMenu;
    private List<DBUtil.Field> vectFields;
    protected int iFrom;
    
    public MenuAPI() throws ESException {
        this.iFrom = 0;
        this.theMenu = new candidateMenu();
        this.bIsValid = true;
    }
    public MenuAPI(final long lMenuId) throws ESException {
        this.iFrom = -1;
        (this.theMenu = new candidateMenu()).lMenuID = lMenuId;
        this.vectFields = new Vector<DBUtil.Field>();
        if (!(this.bIsValid = this.load())) {
            throw new ESException("MenuDoesNotExist", new String[] { String.valueOf(this.theMenu.lMenuID) });
        }
    }
    
    public MenuAPI(final String sMenuName)  {
        this.iFrom = -1;
        this.theMenu = new candidateMenu();
    }
    
    private boolean load() {
        final boolean bReturn = this.execQry();
        if (!bReturn) {
            this.iFrom = 1;
        }
        return bReturn;
    }
    
    private boolean execQry() {
        boolean bReturn = false;
        String sMenuQry = "SELECT DKEY, NAME, CAPTION, TITLE, ICON, RANK, ADMIN, PARENTMENU, ACTION, TARGET, JSBLOC, EXMODE, APPLIC, DDEFAULT, MOUSEOVER, CLICK, SELECTED, INACTIVE FROM CSMENU WHERE ";
        if (this.theMenu.lMenuID != -1L) {
            sMenuQry += "DKEY = ?";
            this.vectFields.add(new DBUtil.Field("DKEY", String.valueOf(this.theMenu.lMenuID)));
        }
        else {
            sMenuQry += "NAME = ?";
            this.vectFields.add(new DBUtil.Field("NAME", this.theMenu.sMenuName));
        }
        ResultSet rsMenu = null;
        DBUtil dbCnx = null;
        try {
            dbCnx = new DBUtil(clsStaticData.dPortalDBName);
            rsMenu = dbCnx.execQueryPrepareStatement("CSMENU", sMenuQry, this.vectFields);
            if (rsMenu != null) {
                if (rsMenu.next()) {
                    this.theMenu.lMenuID = rsMenu.getLong("DKEY");
                    this.theMenu.sMenuName = rsMenu.getString("NAME");
                    this.theMenu.sMenuCaption = rsMenu.getString("CAPTION");
                    this.theMenu.sMenuTitle = rsMenu.getString("TITLE");
                    this.theMenu.sMenuIcon = rsMenu.getString("ICON");
                    this.theMenu.lMenuRank = rsMenu.getLong("RANK");
                    this.theMenu.sMenuAdmin = rsMenu.getString("ADMIN");
                    this.theMenu.sMenuParentMenu = rsMenu.getString("PARENTMENU");
                    this.theMenu.sMenuAction = rsMenu.getString("ACTION");
                    this.theMenu.sMenuTarget = rsMenu.getString("TARGET");
                    this.theMenu.sMenuJsBloc = rsMenu.getString("JSBLOC");
                    this.theMenu.sMenuExMode = rsMenu.getString("EXMODE");
                    this.theMenu.sMenuApplic = rsMenu.getString("APPLIC");
                    this.theMenu.sMenuDefault = rsMenu.getString("DDEFAULT");
                    this.theMenu.sMenuMouseOver = rsMenu.getString("MOUSEOVER");
                    this.theMenu.sMenuClick = rsMenu.getString("CLICK");
                    this.theMenu.sMenuSelected = rsMenu.getString("SELECTED");
                    this.theMenu.sMenuInactive = rsMenu.getString("INACTIVE");
                    bReturn = true;
                    this.iFrom = 0;
                }
                this.vectFields.clear();
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
        }
        finally {
            DBUtil.closeRS(rsMenu);
            DBUtil.close(dbCnx);
        }
        return bReturn;
    }
    
    public boolean isValid() {
        return this.bIsValid;
    }
    
    public void close() {
    }
    
    @Override
    protected void finalize() throws Throwable {
        try {
            this.close();
        }
        finally {
            super.finalize();
        }
    }
    
    public candidateMenu getMenu() {
        return this.theMenu;
    }
    
    private void addInfo(final Element elt, final String sInfo, final String sValue) {
        final Element eltInfo = new Element(sInfo);
        eltInfo.setText(sValue);
        elt.addContent((Content)eltInfo);
    }
    
    public Element getJDOM() {
        final Element eltReturn = new Element(MenuAPI._sCstMenu);
        this.addInfo(eltReturn, "DKEY", String.valueOf(this.theMenu.lMenuID));
        this.addInfo(eltReturn, "NAME", this.theMenu.sMenuName);
        this.addInfo(eltReturn, "CAPTION", this.theMenu.sMenuCaption);
        this.addInfo(eltReturn, "TITLE", this.theMenu.sMenuTitle);
        this.addInfo(eltReturn, "ICON", this.theMenu.sMenuIcon);
        this.addInfo(eltReturn, "RANK", String.valueOf(this.theMenu.lMenuRank));
        this.addInfo(eltReturn, "ADMIN", this.theMenu.sMenuAdmin);
        this.addInfo(eltReturn, "PARENTMENU", this.theMenu.sMenuParentMenu);
        this.addInfo(eltReturn, "ACTION", this.theMenu.sMenuAction);
        this.addInfo(eltReturn, "TARGET", this.theMenu.sMenuTarget);
        this.addInfo(eltReturn, "JSBLOC", this.theMenu.sMenuJsBloc);
        this.addInfo(eltReturn, "EXMODE", this.theMenu.sMenuExMode);
        this.addInfo(eltReturn, "APPLIC", this.theMenu.sMenuApplic);
        this.addInfo(eltReturn, "DDEFAULT", this.theMenu.sMenuDefault);
        this.addInfo(eltReturn, "MOUSEOVER", this.theMenu.sMenuMouseOver);
        this.addInfo(eltReturn, "SELECTED", this.theMenu.sMenuSelected);
        this.addInfo(eltReturn, "INACTIVE", this.theMenu.sMenuInactive);
        return eltReturn;
    }
    
    public boolean updateFieldMenu(final String sFieldName, final String sFieldValue) {
        this.prepareUpdateMenu(sFieldName, sFieldValue);
        return this.doUpdateMenu();
    }
    
    public void prepareUpdateMenu(final String sFieldName, final String sFieldValue) {
        if (!sFieldName.equals("DKEY")) {
            this.vectFields.add(new DBUtil.Field(sFieldName, sFieldValue));
        }
    }
    
    public boolean doUpdateMenu() {
        boolean bReturn;
        if (clsStaticData._SecurityParams.mayModifyMenus()) {
            bReturn = false;
            if (this.vectFields.size() > 0) {
                DBUtil dbCnx = null;
                try {
                    dbCnx = new DBUtil(clsStaticData.dPortalDBName);
                    dbCnx.execUpdatePrepareStatement("CSMENU", (Vector)this.vectFields, "DKEY = " + this.theMenu.lMenuID);
                    bReturn = true;
                    this.vectFields.clear();
                    this.execQry();
                }
                catch (Exception e) {
                    clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
                }
                finally {
                    DBUtil.close(dbCnx);
                }
                this.vectFields.clear();
            }
        }
        else {
            bReturn = true;
        }
        return bReturn;
    }
    
    public boolean removeMenuUsers() throws ESException {
        boolean bReturn = false;
        final List<DBUtil.Field> whereFields = new ArrayList<DBUtil.Field>();
        whereFields.add(new DBUtil.Field("MENUKEY", this.theMenu.lMenuID, -5));
        DBUtil dbCnx = null;
        try {
            dbCnx = new DBUtil(clsStaticData.dPortalDBName);
            if (SqlTool.selectCount(dbCnx, "CSUSERMENUS", whereFields) > 0) {
                dbCnx.execDeletePrepareStatement("CSUSERMENUS", whereFields);
            }
            bReturn = true;
        }
        catch (Exception e) {
            throw new ESException(e.getMessage(), (Object[])null);
        }
        finally {
            DBUtil.close(dbCnx);
        }
        return bReturn;
    }
    
    public boolean removeMenuPerms() throws ESException {
        DBUtil dbCnx = null;
        boolean bReturn = false;
        this.vectFields.add(new DBUtil.Field("PE_URI", "esmenu://" + this.theMenu.sMenuName));
        try {
            dbCnx = new DBUtil(clsStaticData.dPortalDBName);
            if (SqlTool.selectCount(dbCnx, "CSPERM", this.vectFields) > 0) {
                dbCnx.execDeletePrepareStatement("CSPERM", this.vectFields);
            }
            this.vectFields.clear();
            bReturn = true;
        }
        catch (Exception e) {
            throw new ESException(e.getMessage(), (Object[])null);
        }
        finally {
            DBUtil.close(dbCnx);
        }
        return bReturn;
    }
    
    public boolean removeMenuRoles() throws ESException {
        boolean bReturn = false;
        DBUtil dbCnx = null;
        final List<DBUtil.Field> whereFields = new ArrayList<DBUtil.Field>();
        whereFields.add(new DBUtil.Field("MENUKEY", this.theMenu.lMenuID, -5));
        try {
            dbCnx = new DBUtil(clsStaticData.dPortalDBName);
            if (SqlTool.selectCount(dbCnx, "CSROLEMENUS", whereFields) > 0) {
                dbCnx.execDeletePrepareStatement("CSROLEMENUS", whereFields);
            }
            bReturn = true;
        }
        catch (Exception e) {
            throw new ESException(e.getMessage(), (Object[])null);
        }
        finally {
            DBUtil.close(dbCnx);
        }
        return bReturn;
    }
    
    public boolean removeMenuApps() throws ESException {
        boolean bReturn = false;
        final List<DBUtil.Field> whereFields = new ArrayList<DBUtil.Field>();
        whereFields.add(new DBUtil.Field("MENUKEY", this.theMenu.lMenuID, -5));
        DBUtil dbCnx = null;
        try {
            dbCnx = new DBUtil(clsStaticData.dPortalDBName);
            if (SqlTool.selectCount(dbCnx, "CSAPPMENUS", whereFields) > 0) {
                dbCnx.execDeletePrepareStatement("CSAPPMENUS", whereFields);
            }
            bReturn = true;
        }
        catch (Exception e) {
            throw new ESException(e.getMessage(), (Object[])null);
        }
        finally {
            DBUtil.close(dbCnx);
        }
        return bReturn;
    }
    
    static {
        MenuAPI._sCstMenu = "Menu";
    }
    
    public static final class MenuFields
    {
        public static final String S_CST_TABLENAME = "CSMENU";
        public static final String S_CST_DKEY = "DKEY";
        public static final String S_CST_MENUNAME = "NAME";
        public static final String S_CST_MENUCAPTION = "CAPTION";
        public static final String S_CST_MENUTITLE = "TITLE";
        public static final String S_CST_MENUICON = "ICON";
        public static final String S_CST_MENURANK = "RANK";
        public static final String S_CST_MENUADMIN = "ADMIN";
        public static final String S_CST_MENUPARENTMENU = "PARENTMENU";
        public static final String S_CST_MENUACTION = "ACTION";
        public static final String S_CST_MENUTARGET = "TARGET";
        public static final String S_CST_MENUJSBLOC = "JSBLOC";
        public static final String S_CST_MENUEXMODE = "EXMODE";
        public static final String S_CST_MENUAPPLIC = "APPLIC";
        public static final String S_CST_MENUDDEFAULT = "DDEFAULT";
        public static final String S_CST_MENUMOUSEOVER = "MOUSEOVER";
        public static final String S_CST_MENUCLICK = "CLICK";
        public static final String S_CST_MENUSELECTED = "SELECTED";
        public static final String S_CST_MENUINACTIVE = "INACTIVE";
    }
    
    public static class candidateMenu
    {
        private long lMenuID;
        private String sMenuName;
        private String sMenuCaption;
        private String sMenuTitle;
        private String sMenuIcon;
        private long lMenuRank;
        private String sMenuAdmin;
        private String sMenuParentMenu;
        private String sMenuAction;
        private String sMenuTarget;
        private String sMenuJsBloc;
        private String sMenuExMode;
        private String sMenuApplic;
        private String sMenuDefault;
        private String sMenuMouseOver;
        private String sMenuClick;
        private String sMenuSelected;
        private String sMenuInactive;
        
        public candidateMenu() {
            this.lMenuID = -1L;
            this.sMenuName = null;
        }
        
        public long getMenuID() {
            return this.lMenuID;
        }
        
        public String getMenuName() {
            return this.sMenuName;
        }
        
        public String getMenuCaption() {
            return this.sMenuCaption;
        }
        
        public String getMenuTitle() {
            return this.sMenuTitle;
        }
        
        public String getMenuIcon() {
            return this.sMenuIcon;
        }
        
        public long getMenuRank() {
            return this.lMenuRank;
        }
        
        public String getMenuAdmin() {
            return this.sMenuAdmin;
        }
        
        public String getMenuParentMenu() {
            return this.sMenuParentMenu;
        }
        
        public String getMenuAction() {
            return this.sMenuAction;
        }
        
        public String getMenuTarget() {
            return this.sMenuTarget;
        }
        
        public String getMenuJsBloc() {
            return this.sMenuJsBloc;
        }
        
        public String getMenuExMode() {
            return this.sMenuExMode;
        }
        
        public String getMenuApplic() {
            return this.sMenuApplic;
        }
        
        public String getMenuDefault() {
            return this.sMenuDefault;
        }
        
        public String getMenuMouseOver() {
            return this.sMenuMouseOver;
        }
        
        public String getMenuClick() {
            return this.sMenuClick;
        }
        
        public String getMenuSelected() {
            return this.sMenuSelected;
        }
        
        public String getMenuInactive() {
            return this.sMenuInactive;
        }

		public void setlMenuID(long lMenuID) {
			this.lMenuID = lMenuID;
		}

		public void setsMenuName(String sMenuName) {
			this.sMenuName = sMenuName;
		}

		public void setsMenuCaption(String sMenuCaption) {
			this.sMenuCaption = sMenuCaption;
		}

		public void setsMenuTitle(String sMenuTitle) {
			this.sMenuTitle = sMenuTitle;
		}

		public void setsMenuIcon(String sMenuIcon) {
			this.sMenuIcon = sMenuIcon;
		}

		public void setlMenuRank(long lMenuRank) {
			this.lMenuRank = lMenuRank;
		}

		public void setsMenuAdmin(String sMenuAdmin) {
			this.sMenuAdmin = sMenuAdmin;
		}

		public void setsMenuParentMenu(String sMenuParentMenu) {
			this.sMenuParentMenu = sMenuParentMenu;
		}

		public void setsMenuAction(String sMenuAction) {
			this.sMenuAction = sMenuAction;
		}

		public void setsMenuTarget(String sMenuTarget) {
			this.sMenuTarget = sMenuTarget;
		}

		public void setsMenuJsBloc(String sMenuJsBloc) {
			this.sMenuJsBloc = sMenuJsBloc;
		}

		public void setsMenuExMode(String sMenuExMode) {
			this.sMenuExMode = sMenuExMode;
		}

		public void setsMenuApplic(String sMenuApplic) {
			this.sMenuApplic = sMenuApplic;
		}

		public void setsMenuDefault(String sMenuDefault) {
			this.sMenuDefault = sMenuDefault;
		}

		public void setsMenuMouseOver(String sMenuMouseOver) {
			this.sMenuMouseOver = sMenuMouseOver;
		}

		public void setsMenuClick(String sMenuClick) {
			this.sMenuClick = sMenuClick;
		}

		public void setsMenuSelected(String sMenuSelected) {
			this.sMenuSelected = sMenuSelected;
		}

		public void setsMenuInactive(String sMenuInactive) {
			this.sMenuInactive = sMenuInactive;
		}
        
    }
}
