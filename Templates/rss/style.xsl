<?xml version="1.0"?>
<xsl:stylesheet  xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<xsl:output method="html" indent="yes"/>

<xsl:strip-space elements="*"/>


<xsl:template match="rss">
<html>
    
    <head>
  <title>titre</title>
	<LINK REL="stylesheet" ID="IDCSS" TYPE="text/css" HREF="css/${se.stylesheet}"/>
    </head>
   
    <table class="defaulttabgrey" >
    <xsl:apply-templates/>
    </table>
		
</html>
		
</xsl:template>

<xsl:template match="rss/channel">
<tr>
<td colspan="2" align="center">
<a class="pagetitle">
   <xsl:attribute name="href">
     

<xsl:value-of select="link"/>
    

</xsl:attribute>
    

<b>

<xsl:value-of select="title"/>

</b>


</a>
</td>
</tr>
<xsl:apply-templates/>
</xsl:template>

<xsl:template match="rss/channel/link">
</xsl:template>

<xsl:template match="rss/channel/title">
</xsl:template>

<xsl:template match="rss/channel/description">
</xsl:template>

<xsl:template match="rss/channel/language">
</xsl:template>

<xsl:template match="rss/channel/copyright">
</xsl:template>

<xsl:template match="rss/channel/managingEditor">
</xsl:template>

<xsl:template match="rss/channel/webMaster">
</xsl:template>

<xsl:template match="rss/channel/image">
</xsl:template>

<xsl:template match="rss/channel/item">
<tr>
     <td>
     <a>
    

<xsl:attribute name="href">
     

<xsl:value-of select="link"/>
    

</xsl:attribute>
    

<b>
     

<xsl:value-of select="title"/>
    

</b>
     </a>
     </td>
     <td>
     <xsl:value-of select="description"/>
     </td>
</tr>
</xsl:template>

</xsl:stylesheet>
