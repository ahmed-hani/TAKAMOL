
var blankImage="images/blank.png";
var isHorizontal=1;
var menuWidth="0";
var absolutePos=0;
var posX=30;
var posY=20;
var floatable=0;
var floatIterations=0;
var movable=0;
var moveCursor="default";
var moveImage="";
var moveWidth=0;
var moveHeight=0;
var fontStyle="normal 11pt Trebuchet MS";
var fontColor=["#247BBB","#1A8DC6"];
var fontDecoration=["none","underline"];
var itemBackColor=["",""];
var itemBorderWidth=0;
var itemAlign="left";
var itemBorderColor=["",""];
var itemBorderStyle=["",""];
var itemBackImage=["",""];
var itemSpacing=0;
var itemPadding=7;
var itemCursor="pointer";
var itemTarget="_self";
var iconTopWidth=0;
var iconTopHeight=0;
var iconWidth=0;
var iconHeight=0;
var menuBackImage="";
var menuBackColor="#FFFFFF";
var menuBorderColor="#D5D2D2 ";
var menuBorderStyle=["solid"];
var menuBorderWidth=1;
var subMenuAlign="";
var transparency=100;
var transition=24;
var transDuration=400;
var shadowColor="#CACACA";
var shadowLen=0;
var arrowImageMain=["",""];
var arrowImageSub=["apps/sis/images/arrow.gif","apps/sis/images/arrow.gif"];
var arrowWidth=5;
var arrowHeight=5;
var separatorImage="apps/sis/images/separ.gif";
var separatorWidth="100%";
var separatorHeight="1";
var separatorAlignment="";
var separatorVImage="";
var separatorVWidth="0";
var separatorVHeight="100%";
var statusString="link";
var pressedItem=-2;
var vFramePhantom = window.parent.frames['phantom'];
var indexName = vFramePhantom.indexName;
var templateRedirect= vFramePhantom.templateRedirect;
var itemStyles = [<compress>
   ["fontStyle=bold 9pt Trebuchet MS","fontColor=#000000,#FFFFFF","fontDecoration=none,none","itemBackColor=#E6E6E6,#7C7C7C",],
   ["fontColor=#4D9F4A,#66B764",],
   ["fontColor=#ED8B8B,#F3AFAF",],
</compress>];
var menuItems = [<compress>
    <if "${sd.SisSecurity}" != "true" || ("${hasRight(MODIFY,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")||("${hasRight(DELETE,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")||("${hasRight(CREATE,sis,user,${se.usercode})}" == "yes")>
      ["&nbsp;&nbsp;&nbsp;${tr.Edit}&nbsp;&nbsp;&nbsp;","","","","",,"0",],
           ["|${tr.Index}","","apps/sis/images/iconMenu/index.gif","","","","2",],
      <if "${sd.SisSecurity}" != "true" || ("${hasRight(MODIFY,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")||("${hasRight(DELETE,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")>
        ["||${tr.IndexSelection}","SisManager?Action=GetIndexList&Template=../apps/sis/templates/index_list.htm&indexName=" + indexName,"","","",,"",],
                     ["||-","","","","",,,],
      <if "${sd.SisSecurity}" != "true" || ("${hasRight(MODIFY,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,${CurrIndex})}" == "yes")>
        ["||${tr.IndexModify}","javascript:modifyActiveIndex();","","","",,"",],
      </if>
      <if "${sd.SisSecurity}" != "true" || ("${hasRight(DELETE,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,${CurrIndex})}" == "yes")>
        ["||${tr.Delete}","javascript:cmdIndex('DeleteIndex');","","","",,"",],
      </if>
      </if>
      <if "${sd.SisSecurity}" != "true" || ("${hasRight(CREATE,sis,user,${se.usercode})}" == "yes")>
        ["||${tr.CreateNewIndex}","SisManager?Action=GetIndexCreationInfo&Template=../apps/sis/templates/index_create.htm&IndexName=" + indexName,"","","",,"",],
      </if>
    </if>
   <if "${sd.SisSecurity}" != "true" || ("${hasRight(INIT,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")||("${hasRight(BUILD,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")||("${hasRight(INITALL,sis,user,${se.usercode})}" == "yes") ||("${hasRight(BUILDALL,sis,user,${se.usercode})}" == "yes")>
   ["&nbsp;&nbsp;&nbsp;${tr.Indexation}&nbsp;&nbsp;&nbsp;","","","","",,"0",],
     ["|${tr.IndexList}","SisManager?Action=GetIndexList&Template=apps/sis/templates/manage_main.htm&indexName=" + indexName,"apps/sis/images/iconMenu/view.gif","","",,"2",],
      ["|-","","","","",,,],
     <if "${sd.SisSecurity}" != "true" || ("${hasRight(INIT,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,${CurrIndex})}" == "yes")||("${hasRight(INITALL,sis,user,${se.usercode})}" == "yes")>
     ["|${tr.Init}","","apps/sis/images/iconMenu/initialize.gif","","",,"2",],
       ["||${tr.activeIndex}","javascript:cmdIndex('InitOneIndex');","","","",,"2",],
       <if "${sd.SisSecurity}" != "true" || ("${hasRight(INITALL,sis,user,${se.usercode})}" == "yes")>
       ["||${tr.All_Index}","javascript:cmdIndexAll('InitAllIndex');","","","",,"2",],
       </if>
     </if>
     <if "${sd.SisSecurity}" != "true" || ("${hasRight(BUILD,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,${CurrIndex})}" == "yes")||("${hasRight(BUILDALL,sis,user,${se.usercode})}" == "yes")>
     ["|${tr.Indexation}","","apps/sis/images/iconMenu/hand.gif","","",,"2",],
       ["||${tr.activeIndex}","javascript:cmdIndex('IndexOne');","","","",,"2",],
       <if "${sd.SisSecurity}" != "true" || ("${hasRight(BUILDALL,sis,user,${se.usercode})}" == "yes")>
        ["||${tr.All_Index}","javascript:cmdIndexAll('IndexAll');","","","",,"2",],
       </if>
     ["|${tr.Desindexation}","","apps/sis/images/iconMenu/remove.gif","","",,"2",],
       ["||${tr.activeIndex}","javascript:cmdIndex('UnindexOne');","","","",,"2",],
       <if "${sd.SisSecurity}" != "true" || ("${hasRight(BUILDALL,sis,user,${se.usercode})}" == "yes")>
       ["||${tr.All_Index}","javascript:cmdIndexAll('UnindexAll');","","","",,"2",],
       </if>
     ["|${tr.StopIndexation}","ShowPage?Template=Admin/AlertAdmin&UseFM=yes&keyword=Mnu_ConfirmStopIndexation&action=url:SisManager?Action=StopIndexation;Template=../apps/sis/templates/message.htm","apps/sis/images/iconMenu/stop.gif","","",,"2",],
     </if>
   </if>
   <if "${sd.SisSecurity}" != "true" || ("${hasRight(RIGHT,sis,user,${se.usercode},${sd.dPortalDBName},CSFTPAR,'')}" == "yes")>
   ["&nbsp;&nbsp;&nbsp;${tr.Security}&nbsp;&nbsp;&nbsp;","","","","",,"0",],
           ["|${tr.RoleManagement}","SisManager?Action=GetSecurityRole&Template=apps/sis/templates/securityRole.htm&indexName=" + indexName,"apps/sis/images/iconMenu/roles.gif","","",,"2",],
           ["|${tr.AuthorizationManagement}","SisManager?Action=GetSecurityRole&Template=apps/sis/templates/securityAut.htm&indexName=" + indexName,"apps/sis/images/iconMenu/roles.gif","","",,"2",],
   </if>
   ["${tr.Mnu_IncrementalIndexing_Caption}&nbsp;&nbsp;&nbsp;","","","","",,"0",],
   <if "${sd.SisSecurity}" != "true" || ("${hasRight(INCINDEX,sis,user,${se.usercode})}" == "yes")>
   <if "${sys.sis-gwt}" =="true">
   <if "${se.CSRFId}" != "">
   ["|${tr.Management}","ShowPage?Template=apps/sis/templates/gwt/index.html&CSRFId=${se.CSRFId}","apps/sis/images/iconMenu/time.gif","","",,"2",],
   <else>
   ["|${tr.Management}","apps/sis/templates/gwt/index.html","apps/sis/images/iconMenu/time.gif","","",,"2",],
   </if>
   
   <else>
     ["|${tr.Management}","SisManager?Action=GetIncIndexTasks&Template=apps/sis/templates/IncIndexTasks.htm","apps/sis/images/iconMenu/time.gif","","",,"2",],
   </if>
   </if>
</compress>];
//apy_initFrame ("fset", 0, 1, 0);

