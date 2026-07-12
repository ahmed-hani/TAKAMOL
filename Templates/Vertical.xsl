<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">


<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Mode>query</Mode>
    <FieldList>min</FieldList>
    <Keys>${Keys}</Keys>
  </param>
</params>
-->
	

<!-- Header -->

<xsl:template match="${TableName}">

<!--
<xsl:value-of select="@* | * | comment() | text()"/>
</xsl:template>
<xsl:template match="/">
-->


<html>
<head>
<title>Affichage Normal</title>
</head>
<body>
<FONT face="Verdana">
<p align="center">
<b><font size="4"  color="teal">Table <u><xsl:value-of select="TableDesc"/></u></font>
 (<font  color="navy" size="4" face="">${TableName}</font>
) </b>

</p>
<hr/>

<!-- record -->
<xsl:for-each select="record">
<table border="0" width="100%" >
    <tr style="color:black; font-size:9pt">
      <td width="20%">Référence</td>
      <td width="80%"><b><xsl:value-of select="position()"/></b></td>
    </tr>
  <xsl:for-each select="*">
  <xsl:choose>
		<xsl:when test="name(.) = 'CSUKFIELD'" />
		<xsl:when test="name(.) = 'UniqueKeyValue'" />
		<xsl:when test="name(.) = 'PACKAGE'">
			<font size="8pt"  color="blue">
			<tr style="color:black; font-size:9pt">
      			<td width="20%">
                  <xsl:element name="aaa">Toto</xsl:element>
                </td>
<!--            <td width="20%"><xsl:value-of select="@label"/></td>  -->
      			<td width="80%"><b><xsl:value-of select="."/></b></td>
			</tr>
			</font>
		</xsl:when>
		<xsl:otherwise>
			<tr style="color:black; font-size:9pt">
      			<td width="20%"><xsl:value-of select="@label"/><xsl:element name="{@label}">Toto</xsl:element></td>
      			<td width="80%"><b><xsl:value-of select="."/></b></td>
			</tr>
		</xsl:otherwise> 				
	</xsl:choose>
  </xsl:for-each>
</table>
<hr/>
</xsl:for-each>
<!-- /record -->
</FONT>
</body>
</html>

</xsl:template>
</xsl:stylesheet>
