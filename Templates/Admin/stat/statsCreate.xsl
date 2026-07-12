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

<body >

<table width="100%" border="0" cellspacing="0" cellpadding="0">
  <tr valign="top">
    <td align="center">
    
<FONT face="Verdana">
  <p align="center">
    <b><font class="fonthighlight">${tr.Statistics} </font> <font> <bold>${tr.EverSuite}</bold></font></b>
    <br /> </p>

<xsl:variable name="NbrOfRecord" select="count(record)" />
<xsl:variable name="maxMSG" select="sum(record/STA_NBR)" />
<xsl:variable name="totalTiming" select="sum(record/STA_PRT)" />

  <p align="left" class="toolbar" style="border-width:1px;border-color:#999999;border-style:solid;"><font size="1" >${tr.Date} : <b><xsl:value-of select="Date"/></b><br />
    ${tr.DateStart} / ${tr.DateEnd} : <b><xsl:value-of select="DateStart"/> - <xsl:value-of select="DateEnd"/></b><br />
    ${tr.NbrOfMsg} : <b><xsl:value-of select="$maxMSG"/></b><br />
    ${tr.NbrOfRecord} : <b><xsl:value-of select="$NbrOfRecord"/></b><br />
    ${tr.SaveInDB} : <b><xsl:value-of select="SaveDB"/></b><br />
    ${tr.Filter} : <b><xsl:value-of select="Where"/></b></font></p>
             
  <table border="1" style="border-width:1px;border-color:#999999;border-style:solid;border-collapse:collapse;" width="100%" >
    <tr>
      <th><b>${tr.Date}</b></th>
      <th><b>${tr.Path}</b></th>
      <th><b>${tr.Usercode}</b></th>
      <th><b>${tr.DBName}</b></th>
      <th><b>${tr.TableName}</b></th>
      <th><b>${tr.Template}</b></th>
      <th><b>${tr.ProcessTime}</b></th>
      <th><b>${tr.NbrOfMsg}</b></th>
    </tr>

<xsl:for-each select="record">
<xsl:sort select="STA_DATESTAT" order="descending" data-type="text" />
<xsl:sort select="STA_CMD" order="ascending" data-type="text" />
<xsl:sort select="STA_DBNAME" order="ascending" data-type="text" />
<xsl:sort select="STA_TABLENAME" order="ascending" data-type="text" />
<xsl:sort select="STA_TEMPLATE" order="ascending" data-type="text"/>
<xsl:sort select="STA_PRT" order="descending"  data-type="number" />
<xsl:sort select="STA_NBR" order="descending"  data-type="number" />

  <xsl:variable name="oper" select="STA_OPER" />
  <xsl:variable name="cmd" select="STA_CMD" />

    <tr>
      <td align="left"><xsl:value-of select="STA_DATESTAT"/></td>
      
      <td align="left"><b><xsl:value-of select="STA_CMD"/></b> <xsl:if test="$oper != $cmd">(<xsl:value-of select="$oper"/>)</xsl:if></td>
      
  <xsl:variable name="moy" select="STA_PRT" />
  <xsl:for-each select="*">
  <xsl:choose>
		<xsl:when test="name(.) = 'STA_NBR'">
                <td align="left">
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
      <td></td>
      <td class="toolbar"><b><xsl:value-of select="$totalTiming"/></b></td>
      <td class="toolbar"><b><xsl:value-of select="$maxMSG"/></b></td>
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
