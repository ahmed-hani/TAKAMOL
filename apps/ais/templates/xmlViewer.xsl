<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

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
      <xsl:attribute name="class">e</xsl:attribute>
      <xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:copy-of select="@_new" />
      <xsl:copy-of select="@xesVersion" />
      <xsl:copy-of select="@versionHighLight" />
      <xsl:copy-of select="@xesEdition" />
      <xsl:if test="*">
        <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
      </xsl:if>
      <xsl:choose>
        <xsl:when test="normalize-space(../text()) != ''">
          <xsl:attribute name="class">i</xsl:attribute>
          <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
          <xsl:value-of select="." />
        </xsl:when>
        <xsl:otherwise>
          <xsl:if test="* and normalize-space(text()) = ''">
            <a class="b c" _fold="next">-</a>
          </xsl:if>
          <span class="t n">&amp;lt;<xsl:value-of select="name(.)" />&amp;nbsp;</span><xsl:apply-templates select="@*" /><span class="t n">&amp;gt;</span><div _toFold="true"><xsl:apply-templates select="*|text()" /></div><span class="t">&amp;lt;/<xsl:value-of select="name(.)" />&amp;gt;</span>
        </xsl:otherwise>
      </xsl:choose>
    </xsl:element>
  </xsl:template>

  <xsl:template match="@*">
    <xsl:if test="name(.) != '_new'">
	    <xsl:if test="name(.) != 'xesVersion'">
		    <xsl:if test="name(.) != 'versionHighLight'">
			    <xsl:if test="name(.) != 'xesEdition'">
			      <div attName="{name(.)}" name="{name(.)}" class="tx n"><xsl:value-of select="." /></div>
			    </xsl:if>
		    </xsl:if>
	    </xsl:if>
    </xsl:if>
    
  </xsl:template>

  <xsl:template match="text()">
    <xsl:if test="normalize-space(.) != ''">
       <div name="{name(..)}" class="v n" style="font-weight:bold;"><xsl:value-of select="." /></div>
    </xsl:if>
  </xsl:template>

</xsl:stylesheet>
