<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">


<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Mode>show</Mode>
    <FieldList>all</FieldList>
    <Keys>${Keys}</Keys>
    <LinkType>both</LinkType> 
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
<b><font size="4"  color="teal">Table <u><xsl:value-of select="DBTable"/></u></font>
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
		<!-- champs doublons -->
	  <xsl:when test="name(.) = 'CSUKFIELD'"/>
		<xsl:when test="name(.) = 'UniqueKeyValue'"/>

      <!-- champs du document -->		
    <xsl:when test="name(.) = 'DOCDKEY'" />
    <xsl:when test="name(.) = 'DOCNAME'" />
      	
      <!-- champs XML de la notice CSDOCUM -->
    <xsl:when test="name(.) = 'DXML'" />
  	<xsl:when test="name(.) = 'PACKAGE'">
			<font size="8pt"  color="blue">
			<tr style="color:black; font-size:9pt">
      			<td width="20%"><xsl:value-of select="@label"/></td>
      			<td width="80%"><b><xsl:value-of select="."/></b></td>
			</tr>
			</font>
		</xsl:when>
		<xsl:otherwise>
      <xsl:if test=".!=''">
			<tr style="color:black; font-size:9pt">
      			<td width="20%"><xsl:value-of select="@label"/></td>
      			<td width="80%"><b>
                <xsl:call-template  name="rech-remplacer">
                 <xsl:with-param name="entree"><xsl:value-of select="."/></xsl:with-param>
                 <xsl:with-param name="cherche" select="'/'"/>
                 <xsl:with-param name="remplace" select="',  '"/>
               </xsl:call-template>
            </b></td>
			</tr>
      </xsl:if>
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

<!-- fonction rech-remplacer -->
<!-- pour remplacer un caractère '$cherche'(ex."/") par une chaîne de carc. '$remplace' (ex. ",  ") -->
<!-- pour permettre le passge à la ligne des listes importantes -->

  <xsl:template  name="rech-remplacer">
    <xsl:param name="entree"/>
    <xsl:param name="cherche"/>
    <xsl:param name="remplace"/>

  	<xsl:choose>
  		<xsl:when test="$cherche and contains($entree,$cherche)">
       		<xsl:value-of select="substring-before($entree,$cherche)"/>
       		<xsl:value-of select="$remplace"/>
       		<xsl:call-template  name="rech-remplacer">
           		<xsl:with-param name="entree" select="substring-after($entree,$cherche)"/>
           		<xsl:with-param name="cherche" select="$cherche"/>
           		<xsl:with-param name="remplace" select="$remplace"/>
       		</xsl:call-template>
	    </xsl:when>
  		<xsl:otherwise>
          <xsl:value-of select="$entree"/>
   		</xsl:otherwise>
  	</xsl:choose>
  </xsl:template>


</xsl:stylesheet>
