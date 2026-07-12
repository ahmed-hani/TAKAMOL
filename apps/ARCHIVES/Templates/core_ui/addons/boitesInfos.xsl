<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"  >
<!--
<params>
  <param>
    <xml>yes</xml>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE</TableName>
    <mode>query</mode>
    <command>Select BT_KEY,VE_KEY,BT_STATUS from BOITE where BT_KEY in (${Keys})</command>
    <rs>CSLISTS</rs>
  </param>
</params>
-->
<xsl:template match="/">
   <xsl:variable name="total"><xsl:value-of select="count(//record)"/></xsl:variable>
   <xsl:variable name="validated"><xsl:value-of select="count(//record[BT_STATUS = '10'])"/></xsl:variable>
   <xsl:variable name="intovers"><xsl:value-of select="count(//record[VE_KEY > 0])"/></xsl:variable>
<documents>
<xsl:if test="$intovers = $total">
   <xsl:attribute name="allAreInVers"></xsl:attribute>
</xsl:if>
<xsl:if test="$intovers = 0">
   <xsl:attribute name="noneAreInVers"></xsl:attribute>
</xsl:if>
   <xsl:attribute name="validated"><xsl:value-of select="$validated" /></xsl:attribute>
</documents>

</xsl:template>


</xsl:stylesheet>
