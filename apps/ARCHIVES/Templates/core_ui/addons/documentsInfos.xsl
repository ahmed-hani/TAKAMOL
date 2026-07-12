<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"  >
<!--
<params>
  <param>
    <xml>yes</xml>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>DOSSIER</TableName>
    <mode>query</mode>
    <command>Select DC_KEY,BT_KEY,DC_STATUS from DOCUMENT where DC_KEY in (${Keys})</command>
    <rs>CSLISTS</rs>
  </param>
</params>
-->
<!--<records allAreIntegrated="true"><record key="35"><doc key="5819" status="10" /></record><record key="36"><doc key="5820" status="10" /></record></records>-->
<xsl:template match="/">
   <xsl:variable name="total"><xsl:value-of select="count(//record)"/></xsl:variable>
   <xsl:variable name="validated"><xsl:value-of select="count(//record[DC_STATUS = '10'])"/></xsl:variable>
   <xsl:variable name="intobox"><xsl:value-of select="count(//record[BT_KEY > 0])"/></xsl:variable>
<documents>
<xsl:if test="$intobox = $total">
   <xsl:attribute name="allAreInBox"></xsl:attribute>
</xsl:if>
<xsl:if test="$intobox = 0">
   <xsl:attribute name="noneAreInBox"></xsl:attribute>
</xsl:if>
   <xsl:attribute name="validated"><xsl:value-of select="$validated" /></xsl:attribute>
</documents>

</xsl:template>


</xsl:stylesheet>
