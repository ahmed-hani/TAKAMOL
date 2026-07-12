<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"  >

<!--<records allAreIntegrated="true"><record key="35"><doc key="5819" status="10" /></record><record key="36"><doc key="5820" status="10" /></record></records>-->
<xsl:template match="/records">
<documents>
<xsl:if test="@allAreIntegrated">
   <xsl:attribute name="allAreIntegrated"><xsl:value-of select="@allAreIntegrated"/></xsl:attribute>
</xsl:if>
<xsl:if test="@allDocumentsAreValidated">
   <xsl:attribute name="allDocumentsAreValidated"><xsl:value-of select="@allDocumentsAreValidated"/></xsl:attribute>
</xsl:if>
<xsl:if test="@noneDocumentsAreValidated">
   <xsl:attribute name="noneDocumentsAreValidated"><xsl:value-of select="@noneDocumentsAreValidated"/>,</xsl:attribute>
</xsl:if>
<xsl:if test="@noneAreIntegrated">
   <xsl:attribute name="noneAreIntegrated"><xsl:value-of select="@noneAreIntegrated"/>,</xsl:attribute>
</xsl:if>,<xsl:for-each select="record/doc" ><xsl:value-of select="@key"/>,</xsl:for-each></documents>

</xsl:template>


</xsl:stylesheet>
