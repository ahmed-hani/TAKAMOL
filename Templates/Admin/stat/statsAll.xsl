<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<!-- Header -->
<xsl:template match="Root">

<html>
<head>
<!-- Template : ${Template} -->
<!-- Version : $Revision$ -->
<title>${tr.EverSuite} - ${tr.Statistics}</title>
<script type="text/javascript" language="JavaScript">
  function fSelect(obj){
    var vSignet = obj.value;
    document.location = "#" + vSignet;
  }
</script>
<link rel="stylesheet" type="text/css" href="css/${se.stylesheet}" />
<title>${tr.EverSuite} - ${tr.Statistics}</title>
</head>


<!--
<params>
  <param>
	  <DBName>dPortal</DBName>
	  <TableName>CSSTATS</TableName>
    <command>SELECT STA_DATESTAT, SUM(STA_PRT) AS STA_PRT, COUNT(STA_DKEY) AS STA_NBR FROM CSSTATS WHERE STA_DATESTAT BETWEEN '${DateStart}' AND '${DateEnd}' GROUP BY STA_DATESTAT </command>
    <rs>Root</rs>
		<MaxRows>10000</MaxRows>
  </param>  
</params>
-->

<body >

<table width="100%" border="0" cellspacing="0" cellpadding="0">
  <tr valign="top">
    <td align="center">
    
<FONT face="Verdana">
  <p align="center">
    <b><font size="2" class="pagetitle">${tr.Statistics} <bold>${tr.EverSuite}</bold></font></b>
    <br /> 
  </p>
  
    <xsl:variable name="NbrOfRecord" select="count(record)" />
    <xsl:variable name="maxMSG" select="sum(record/STA_NBR)" />
    <xsl:variable name="totalTiming" select="sum(record/STA_PRT)" />
    
    <xsl:variable name="url1">GetRecords?DateStart=</xsl:variable>
    <xsl:variable name="url2">&amp;DateEnd=</xsl:variable>
    <xsl:variable name="url3">&amp;Template=Admin/stat/statsView.xsl </xsl:variable>

  <p align="left" class="toolbar" style="border-width:1px;border-color:#999999;border-style:solid;"><font size="1" >${tr.DateStart} / ${tr.DateEnd} : <b><xsl:value-of select="${DateStart}"/> - <xsl:value-of select="${DateEnd}"/></b><br />
    ${tr.NbrOfMsg} : <b><xsl:value-of select="$maxMSG"/></b><br />
    ${tr.NbrOfRecord} : <b><xsl:value-of select="$NbrOfRecord"/></b><br /></font></p>
             
  <table width="100%" >
    <tr>
      <th><b>${tr.Date}</b></th>
<!--      <th><b>${tr.Usercode}</b></th> -->
<!--      <th><b>${tr.DBName}</b></th> -->
<!--      <th><b>${tr.TableName}</b></th> -->
<!--      <th><b>${tr.Template}</b></th> -->
      <th><b>${tr.ProcessTime}</b></th>
      <th><b>${tr.NbrOfMsg}</b></th>
    </tr>
 
<xsl:for-each select="record">
<xsl:sort select="STA_DATESTAT" order="descending" data-type="text" />

  <xsl:variable name="oper" select="STA_OPER" />
  <xsl:variable name="cmd" select="STA_CMD" />
    <tr>
     
  <xsl:variable name="moy" select="STA_PRT" />
  <xsl:for-each select="*">
  <xsl:choose>
		<xsl:when test="name(.) = 'STA_NBR'">
                <td align="left" ZZZbgcolor="#DBF0DD" bgcolor="#CACACA" >
                <font size="-2"><xsl:value-of select="."/></font>
                <img height="5" src="images/stat.jpg" title="ZZ">
                <xsl:attribute name="title">moy : <xsl:value-of select="$moy div ."/></xsl:attribute>
                <xsl:attribute name="width"><xsl:value-of select="(200 div $maxMSG) * ."/></xsl:attribute></img>
                </td>
		</xsl:when>


		<xsl:when test="name(.) = 'STA_DATESTAT'">
      			<td align="left" >
            <a><xsl:attribute name="href"><xsl:value-of select="$url1"/>
            <xsl:value-of select="."/><xsl:value-of select="$url2"/>
            <xsl:value-of select="."/><xsl:value-of select="$url3"/></xsl:attribute>
            <xsl:value-of select="."/>
            </a>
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
      <td bgcolor="#CACACA"><b><xsl:value-of select="$totalTiming"/></b></td>
      <td bgcolor="#CACACA"><b><xsl:value-of select="$maxMSG"/></b></td>
    </tr>
  </table>
<p><br /></p>

</FONT>

    </td>
  </tr>
</table>
		
</body>
</html>

</xsl:template>
</xsl:stylesheet>
