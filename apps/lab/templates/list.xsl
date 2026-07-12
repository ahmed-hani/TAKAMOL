<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output encoding="ISO-8859-1" indent="yes" />

  <xsl:template match="*|@*|text()">
    <xsl:copy>
      <xsl:apply-templates select="*|@*|text()" />
    </xsl:copy>
  </xsl:template>

  <xsl:template match="/">
    <div>
      <xsl:apply-templates select="*|@*|text()" />
    </div>
  </xsl:template>

  <xsl:template match="*">
    <xsl:element name="div">
      <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:apply-templates select="@*" />
    </xsl:element>
    <xsl:apply-templates select="*|text()" />
  </xsl:template>
  
  <xsl:template match="*[@_class = 'table']">
    <xsl:element name="table">
      <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:attribute name="border">1</xsl:attribute>
      <xsl:apply-templates select="@*" />
      <xsl:element name="tr">
        <xsl:for-each select="*[1]/*">
          <xsl:element name="th"><xsl:call-template name="desc" /></xsl:element>
        </xsl:for-each>
      </xsl:element>
      <xsl:for-each select="*">
        <xsl:element name="tr">
          <xsl:copy-of select="@_obj" />
          <xsl:copy-of select="@id" />
          <xsl:if test="not(@_header)">
            <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
          </xsl:if>
          <xsl:for-each select="*">
            <xsl:element name="td">
              <xsl:element name="div">
                <xsl:if test="not(@_header)">
                  <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
                </xsl:if>
                <xsl:apply-templates select="*|text()" />
              </xsl:element>
            </xsl:element>
          </xsl:for-each>
        </xsl:element>
      </xsl:for-each>
    </xsl:element>
  </xsl:template>
  
  <xsl:template name="desc">
    <xsl:choose>
      <xsl:when test="@_desc"><xsl:value-of select="@_desc" /></xsl:when>
      <xsl:otherwise>
        <xsl:attribute name="_label"><xsl:value-of select="name(.)" /></xsl:attribute>
        <xsl:value-of select="name(.)" />
      </xsl:otherwise>
    </xsl:choose>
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
