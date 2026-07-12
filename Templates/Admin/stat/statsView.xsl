<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<!-- Header -->
<xsl:template match="Root">

<html>
<head>
<!-- Template : ${Template} -->
<!-- Version : $Revision$ -->

<title>${tr.EverSuite} - ${tr.Statistics}</title>
<xsl:text disable-output-escaping="yes"><![CDATA[ 

<script type="text/javascript" language="JavaScript">

function fSelect(obj){
  var vSignet = obj.value;
  document.location = "#" + vSignet;
}


function fSort(p_sTemplate, p_sDBName, p_sTableName, p_sSortType,
  p_sSortField, p_sFirstRec, p_sMaxRows){
  var vSend = document.forms.send;
  vSend.action = "GetRecords";
  vSend.Template.value = "Admin/stat/statsView.xsl";
  vSend.OrderBy.value = p_sSortField;
  vSend.MaxRows.value = p_sMaxRows;
  if (p_sSortType.toLowerCase() == "d") {
    vSend.SortType.value = "desc";
  }   
  vSend.submit();
}
</script>
 ]]></xsl:text>

<link rel="stylesheet" type="text/css" href="css/${se.stylesheet}" />
<title>${tr.EverSuite} - ${tr.Statistics}</title>
</head>

<xsl:text disable-output-escaping="yes"><![CDATA[ 
<!--

<params>
  <param>
	  <DBName>dPortal</DBName>
	  <TableName>CSSTATS</TableName>
    <command>SELECT * FROM CSSTATS WHERE STA_DATESTAT BETWEEN '${DateStart}' AND '${DateEnd}' </command>
<if OrderBy >
    <OrderBy>${OrderBy}</OrderBy>
<else>
    <OrderBy>STA_CMD, STA_USERCODE</OrderBy>
</if>
    <rs>Root</rs>
		<MaxRows>10000</MaxRows>
  </param>  
</params>
-->
 ]]></xsl:text>
<body >

<table width="100%" border="1" cellspacing="0" cellpadding="0">
  <tr valign="top">
    <td class="stat_haut" align="center"></td>
    <td class="rech_hautdroite"></td>
  </tr>
</table>

<table width="100%" border="1" cellspacing="0" cellpadding="0">
  <tr bgcolor="#E6E6E6">
    <td>
    
<FONT face="Verdana">
  <p align="center">
    <b><font size="2" class="pagetitle">${tr.Statistics} <bold>${tr.EverSuite}</bold></font></b>
    <br /> </p>
<xsl:variable name="NbrOfRecord" select="count(record)" />
<xsl:variable name="maxMSG" select="sum(record/STA_NBR)" />
<xsl:variable name="totalTiming" select="sum(record/STA_PRT)" />

  <p align="left"><font size="1" >${tr.DateStart} / ${tr.DateEnd} : <b><xsl:value-of select="${DateStart}"/> - <xsl:value-of select="${DateEnd}"/></b><br />
    ${tr.NbrOfMsg} : <b><xsl:value-of select="$maxMSG"/></b><br />
    ${tr.NbrOfRecord} : <b><xsl:value-of select="$NbrOfRecord"/></b><br /></font></p>
             
  <table border="1" width="100%" >
    <tr>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.Path}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_CMD', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_CMD', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.Usercode}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_USERCODE', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_USERCODE', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.DBName}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_DBNAME', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_DBNAME', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.TableName}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_TABLENAME', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_TABLENAME', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.Template}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_TEMPLATE', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_TEMPLATE', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.ProcessTime}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_PRT', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_PRT', '0', '');" />
          </th>
        </tr></table>
      </th>
      <th>
        <table width="100%" cellpadding="0" cellspacing="0" ><tr>
          <th ><b>${tr.NbrOfMsg}</b></th>
          <th align="right" width="10" >
            <img src="images/orderedUp.gif" alt="${tr.AscendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'a', 'STA_NBR', '0', '');" />
            <img src="images/orderedDown.gif" alt="${tr.DescendingOrder}" onclick="javascript: fSort('gIdents', '', '', 'd', 'STA_NBR', '0', '');" />
          </th>
        </tr></table>
      </th>
    </tr>
 
<xsl:for-each select="record">

  <xsl:variable name="oper" select="STA_OPER" />
  <xsl:variable name="cmd" select="STA_CMD" />

    <tr>
     <a><xsl:attribute name="name"><xsl:value-of select="STA_CMD"/></xsl:attribute></a>
      <td align="left"><b><xsl:value-of select="STA_CMD"/></b> <xsl:if test="$oper != $cmd">(<xsl:value-of select="$oper"/>)</xsl:if>
      </td>
      
  <xsl:variable name="moy" select="STA_PRT" />
  <xsl:for-each select="*">
  <xsl:choose>
		<xsl:when test="name(.) = 'STA_NBR'">
                <td align="left" ZZZbgcolor="#DBF0DD" bgcolor="#CACACA">
                <font size="-2"><xsl:value-of select="."/></font>
                <img height="5" src="images/stat.jpg" title="ZZ">
                <xsl:attribute name="title">moy : <xsl:value-of select="$moy div ."/></xsl:attribute>
                <xsl:attribute name="width"><xsl:value-of select="(200 div $maxMSG) * ."/></xsl:attribute></img>
                </td>
		</xsl:when>

		<xsl:when test="name(.) = 'STA_USERCODE'">
      			<td align="left" ><xsl:value-of select="."/></td>
		</xsl:when>
		<xsl:when test="name(.) = 'STA_DBNAME'">
      			<td align="left" ><xsl:value-of select="."/></td>
		</xsl:when>
		<xsl:when test="name(.) = 'STA_TABLENAME'">
      			<td align="left" ><xsl:value-of select="."/></td>
		</xsl:when>
		<xsl:when test="name(.) = 'STA_TEMPLATE'">
      			<td align="left" ><xsl:value-of select="."/></td>
		</xsl:when>
		<xsl:when test="name(.) = 'STA_PRT'">
      			<td align="left" ><xsl:value-of select="."/></td>
		</xsl:when>

		<xsl:otherwise>
      			<!-- <td align="left" ><xsl:value-of select="."/></td> -->
		</xsl:otherwise>

	</xsl:choose>
  </xsl:for-each>
    </tr> 
</xsl:for-each>

    <tr>
      <td></td>
      <td></td>
      <td></td>
      <td></td>
      <td></td>
      <td bgcolor="#CACACA"><b><xsl:value-of select="$totalTiming"/></b></td>
      <td bgcolor="#CACACA"><b><xsl:value-of select="$maxMSG"/></b></td>
    </tr>
  </table>
<p><br /></p>

</FONT>
<!-- 
GetRecords?DateStart=20030902&DateEnd=20030902&Template=Admin/stat/statsView.xsl
-->
    <form id="send" method="get" action="GetRecords">
      <input type="hidden" id="Template" name="Template" value="Admin/stat/statsView.xsl" />
      <input type="hidden" id="DBName" name="DBName" value="" />
      <input type="hidden" id="TableName" name="TableName" value="" />
      <input type="hidden" id="DateStart" name="DateStart" value="${DateStart}" />
      <input type="hidden" id="DateEnd" name="DateEnd" value="${DateEnd}" />
      <input type="hidden" id="Action" name="Action" value="this" />
      <input type="hidden" id="Version" name="Version" value="" />
      <input type="hidden" id="AlphaKey" name="AlphaKey" value="no" />
      <input type="hidden" id="command" name="command" value="" />
      <input type="hidden" id="OrderBy" name="OrderBy" value="" />
      <input type="hidden" id="MaxRows" name="MaxRows" value="" />
      <input type="hidden" id="SortType" name="SortType" value="" />
      <input type="hidden" id="vKeysCsdocs" name="vKeysCsdocs" value="" />
    </form>
    
    </td>
  </tr>
</table>
<table width="100%" border="1" cellspacing="0" cellpadding="0">
  <tr>
    <td class="rech_bas"></td>
    <td class="rech_basdroite"></td>
  </tr>
</table>

</body>
</html>

</xsl:template>
</xsl:stylesheet>
