<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method = "htm"  version="1.0" encoding="UTF-8" omit-xml-declaration="yes" indent="yes"  />
<xsl:template match="/">
    <xsl:apply-templates select="//*" />
</xsl:template>


<xsl:template match="*">
  <xsl:if test="text() != ''" >
     <xsl:value-of select="concat(name(), '=', text())"/>
      <xsl:element name="br"/>
  </xsl:if>
</xsl:template>

</xsl:stylesheet>

