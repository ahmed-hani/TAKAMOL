<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"  >
<xsl:output method="xml" version="1.0" encoding="UTF-8" omit-xml-declaration="no" indent="yes"/>
<xsl:template match="/">
<root>
    <xsl:apply-templates select="//DicoKW" />
</root>
</xsl:template>


<xsl:template match="DicoKW">
<DicoKW>
	<xsl:copy-of select="KEYWORD"/>
    <xsl:apply-templates select="LANG"/>
</DicoKW>
</xsl:template>


<xsl:template match="LANG">
	<VALUE><xsl:value-of select="."/></VALUE>
</xsl:template>


</xsl:stylesheet>
