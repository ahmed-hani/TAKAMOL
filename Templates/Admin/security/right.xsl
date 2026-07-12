<?xml version="1.0" encoding="ISO-8859-1" ?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method="text" encoding="ISO-8859-1"/>
	<xsl:template match="/">
<xsl:text disable-output-escaping="no">
    <![CDATA[
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<HTML>
  <HEAD>
  <style>
    body{
      font-family: trebuchet MS, Arial, Sans Serif;
    }
    A:link {color:#2A57CB;text-decoration: none;font-size:11px;}
    A:visited {color:#2A57CB;text-decoration: none;font-size:11px;}
    A:hover {color:#64A9F0;text-decoration:underline;font-size:11px;}
    A:active {color: #2A57CB;text-decoration:underline;font-size:11px;}
  </style>
     <!-- Version  : $Revision$     -->
     <!-- Template : Admin/security/right.xsl -->
     <!-- includesecurity -->
    <META HTTP-EQUIV="PRAGMA" CONTENT="NO-CACHE"/>
    <script type="text/javascript" language="JavaScript" src="ShowPage?ContentType=text/javascript&UseFM=yes&Template=/scripts/Admin/security/tree_right.js&ObjType=checkbox&withLink=yes"></script>
    <script type="text/javascript" LANGUAGE="JavaScript" SRC="ShowPage?ContentType=text/javascript&UseFM=yes&Template=../scripts/xmlextras.js"></script>
    <script type="text/javascript" language="JavaScript">

  function fnodeSelect(node) {
     var elt;
     var isChecked;
     var form;

     elt       = d0.getSelected();
     isChecked = document.getElementById ("input" + elt.dkey).checked;
     form      = document.forms.updateRight;

     if (isChecked) {
        form.Command.value = "set";
     }
     else {
        form.Command.value = "unset";
     }
     form.RightName.value = elt.rightname;
     form.submit ();
  }

  function update_one_right (rightname, value) {
   var xmlHttp;
   var sUri;
   var form;

   form = document.forms.updateRight;
   if (value == true) {
      form.Command.value = "set";
   }
   else {
      form.Command.value = "unset";
   }
   form.RightName.value  = rightname

   sUri    = form.action
           + "?ActorType=" + form.ActorType.value
           + "&ActorName=" + form.ActorName.value
           + "&Service="   + form.Service.value
           + "&DBName="    + form.DBName.value
           + "&TableName=" + form.TableName.value
           + "&RecordKey=" + form.RecordKey.value
           + "&SuppId="    + form.SuppId.value
           + "&RightName=" + form.RightName.value
           + "&StorageDB=" + form.StorageDB.value
           + "&Command="   + form.Command.value

   xmlHttp = XmlHttp.create();
   xmlHttp.open("POST", sUri, false);
   xmlHttp.send(null);
   
   var doc = xmlHttp.responseXML;
   if (doc && doc.documentElement) {
        return true;
    }
    else {
        document.open();
        document.write( xmlHttp.responseText );
        document.close();
        return false;
    }
  }

  function update_checkbox (node) {
     var continue_right = true;
  
     var nbChild;

     nbChild = node.childNodes.length;
     if (nbChild > 0) {
        for (var i=0 ; i < nbChild ; i++) {
            var child = node.childNodes[i];
            if (child) {
                if (! update_checkbox( child )) {
                    return false;
                }
            }
        }
     }
     else {
        if (node.nodeType == 1 && node.nodeName == "INPUT" && node.getAttribute ("type") == "checkbox") {
           var elt = eval("d" + node.value);
           // the root node is not a real right
           if (elt.rightname) {
              // if the checkbox has not the same value as initial
              if (elt.checked != node.checked) {
                  continue_right = update_one_right (elt.rightname, node.checked);
              }
           }
        }
     }
     
     return continue_right;
  }

  function update_right () {
     if (update_checkbox( document )) {
        document.location.href = document.location;
     }
  }
    
  function checkAll(){
    var chkbxList = document.getElementsByTagName('input');
    for (i = 0 ; i < chkbxList.length ; i ++){
      if(chkbxList[i].type == "checkbox"){
          chkbxList[i].checked = "checked";
      }
    }
    var icnAll = document.getElementById("checkAll");
    var icnNone = document.getElementById("checkNone");
    icnAll.style.display = "none";
    icnNone.style.display = "block";
  }
  
  function clearRights(){
    var chkbxList = document.getElementsByTagName('input');
    for (i = 0 ; i < chkbxList.length ; i ++){
      if(chkbxList[i].type == "checkbox"){
		if(!chkbxList[i].disabled)
          chkbxList[i].checked = "";
      }
    }
    var icnAll = document.getElementById("checkAll");
    var icnNone = document.getElementById("checkNone");
    icnAll.style.display = "block";
    icnNone.style.display = "none";    
  }

  </script>
  </HEAD>
<BODY>

    ]]>
</xsl:text>

<xsl:apply-templates mode="DIV"/>

<xsl:text disable-output-escaping="yes">
    <![CDATA[

<table border="0" width="100%">
<tr><td colspan="0" rowspan="0" width="100%" class="fontAdjust">

  <form name="updateRight" action="Right">
     <input type="hidden" name="ActorType" />
     <input type="hidden" name="ActorName" />
     <input type="hidden" name="Service" />
     <input type="hidden" name="DBName"/>
     <input type="hidden" name="TableName"/>
     <input type="hidden" name="RecordKey"/>
     <input type="hidden" name="SuppId"/>
     <input type="hidden" name="RightName"/>
     <input type="hidden" name="Command" />
     <input type="hidden" name="StorageDB" />
  </form>
  
  <input type="image" src="images/admin/button_off.gif" title="${tr.uncheckAll}" id="checkNone" onClick="clearRights();" style="border-width:0px;display:none;"/>
  <input type="image" src="images/admin/button_on.gif" title="${tr.CheckAll}" id="checkAll" onClick="checkAll();" style="border-width:0px;display:block;"/>   

  <input type="image" src="icons/icon16/icn_floppy.png" title="${tr.Save}" onClick="update_right();" style="border-width:0px;margin-left:50px;float:right;"/>


  <script type="text/javascript" language="JavaScript">
    ]]>
</xsl:text>
<xsl:apply-templates/>
<xsl:apply-templates mode="JS"/>



<xsl:text disable-output-escaping="yes">
    <![CDATA[
  </script>
</td></tr>
</table>
</BODY>
</HTML>
    ]]>
</xsl:text>
	</xsl:template>

	<xsl:template match="*">
		<xsl:variable name="actorType" >user</xsl:variable> 
		<xsl:if test="(name() = 'es_right') or (name() = 'es_archives')">
          var d0 = new WebFXTree('<xsl:value-of select="name()"/>');
          <xsl:if test="./@label != ''">
            var d0 = new WebFXTree('<xsl:value-of select="./@label"/>');
          </xsl:if>
          d0.setBehavior('classic');
        	var d<xsl:value-of select="generate-id(.)"/> = d0;
            d<xsl:value-of select="generate-id(.)"/>.dkey = "<xsl:value-of select="generate-id(.)"/>";
            d<xsl:value-of select="generate-id(.)"/>.label = "<xsl:value-of select="./@description"/>";
			var actorType="<xsl:value-of select="./@ActorType"/>";
            document.forms.updateRight.ActorType.value = "<xsl:value-of select="./@ActorType"/>";
            document.forms.updateRight.ActorName.value = "<xsl:value-of select="./@ActorName"/>";
            document.forms.updateRight.Service.value   = "<xsl:value-of select="./@Service"/>";
            document.forms.updateRight.DBName.value    = "<xsl:value-of select="./@DBName"/>";
            document.forms.updateRight.TableName.value = "<xsl:value-of select="./@TableName"/>";
            document.forms.updateRight.RecordKey.value = "<xsl:value-of select="./@RecordKey"/>";
            document.forms.updateRight.SuppId.value    = "<xsl:value-of select="./@SuppId"/>";
            document.forms.updateRight.StorageDB.value = "<xsl:value-of select="./@StorageDB"/>";

var tname ="";
		</xsl:if>
		<xsl:if test="(name() != 'es_right') and (name() != 'es_archives')">
		  var eltdiv = document.getElementById("<xsl:value-of select="generate-id(.)"/>");
          tname = '<xsl:value-of select="name()"/>';
		  if (eltdiv) {
			  if (eltdiv.innerHTML != "") {
			     tname = eltdiv.innerHTML;
			  }
		  }


            var d<xsl:value-of select="generate-id(.)"/> = new WebFXTreeItem('[<xsl:value-of select="./@eltname"/>] ' + tname);
            d<xsl:value-of select="generate-id(..)"/>.add(d<xsl:value-of select="generate-id(.)"/>);
            d<xsl:value-of select="generate-id(.)"/>.dkey =  "<xsl:value-of select="generate-id(.)"/>";
            d<xsl:value-of select="generate-id(.)"/>.action="javascript:fnodeSelect(d<xsl:value-of select="generate-id(.)"/>);";
            d<xsl:value-of select="generate-id(.)"/>.label = "<xsl:value-of select="./@description"/>";
            d<xsl:value-of select="generate-id(.)"/>.rightname = "<xsl:value-of select="./@rightname"/>";
			var bDbName = "<xsl:value-of select="./@dbPortal"/>"
			var rowActorType="<xsl:value-of select="./@ActorTypeName"/>";
			var enableCheckbox = "<xsl:value-of select="./@Enable"/>";
            var disableCheckbox = "<xsl:value-of select="./@Disable"/>";
			if(enableCheckbox!=""){
				if(enableCheckbox=="true"){
					d<xsl:value-of select="generate-id(.)"/>.disabled = false;
				}else{					
					if(document.forms.updateRight.TableName.value =="_nop_"){
						if(document.forms.updateRight.DBName.value =="_nop_"){
							if(document.forms.updateRight.SuppId.value=="_nop_"){
                                if(disableCheckbox =="true"){
                                    d<xsl:value-of select="generate-id(.)"/>.disabled = true;
                                }else {
                                    d<xsl:value-of select="generate-id(.)"/>.disabled = false;
                                }
							}else{
								d<xsl:value-of select="generate-id(.)"/>.disabled = true;
							}
						}else{
							if(bDbName =="true"){
								d<xsl:value-of select="generate-id(.)"/>.disabled = true;
							}
							else{
								d<xsl:value-of select="generate-id(.)"/>.disabled = true;
							}
						}
					}else{
							d<xsl:value-of select="generate-id(.)"/>.disabled = true;
						}
				}
			}				
			<xsl:choose>
               <xsl:when test="@Valide = 'yes'">
                  d<xsl:value-of select="generate-id(.)"/>.checked = true;
               </xsl:when>
               <xsl:otherwise>
                  d<xsl:value-of select="generate-id(.)"/>.checked = false;
               </xsl:otherwise>
            </xsl:choose>
		</xsl:if>
		<xsl:apply-templates/>
	</xsl:template>
	<xsl:template match="*" mode="JS">
		<xsl:if test="(name() = 'es_right') or (name() = 'es_archives')">
    	document.write (d0);
    	d0.focus ();
        d0.expandAll ();
		</xsl:if>
	</xsl:template>
	
	
	<xsl:template match="*" mode="DIV">
		<xsl:if test="(name() != 'es_right') and (name() != 'es_archives')">
		   <xsl:text disable-output-escaping="yes"><![CDATA[<div style="display:none;" id="]]></xsl:text><xsl:value-of select="generate-id(.)"/><xsl:text disable-output-escaping="yes"><![CDATA[" >]]></xsl:text>
		   <xsl:value-of select="./@label"/>
		   <xsl:text disable-output-escaping="yes"><![CDATA[</div>]]></xsl:text>
		</xsl:if>
			<xsl:apply-templates mode="DIV"/>
	</xsl:template>

	
</xsl:stylesheet>
