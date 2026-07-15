<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output encoding="ISO-8859-1" indent="yes" omit-xml-declaration="yes" />

  <xsl:template match="*|@*|text()">
    <xsl:copy>
      <xsl:apply-templates select="*|@*|text()" />
    </xsl:copy>
  </xsl:template>

  <xsl:template match="*[@_obj]">
    <xsl:element name="form">
      <xsl:copy-of select="@_obj" />
      <xsl:copy-of select="@id" />
      <xsl:for-each select="*">
	    <xsl:element name="div">
	      <xsl:element name="label"><xsl:value-of select="name(.)" /></xsl:element>
	      <xsl:element name="span"><xsl:value-of select="." /></xsl:element>
	    </xsl:element>
      </xsl:for-each>
    </xsl:element>
  </xsl:template>
  
  <xsl:template match="@*">
    <xsl:copy-of select="." />
  </xsl:template>
 
  <xsl:template match="text()">
    <xsl:if test="normalize-space(.) != ''"> 
      <xsl:value-of select="." />
    </xsl:if>
  </xsl:template>

</xsl:stylesheet>
