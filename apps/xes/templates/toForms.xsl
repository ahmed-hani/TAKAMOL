<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">


${inc#ShowPage?Template=apps/xes/templates/tableUtilities.xsl#}



  <xsl:template match="*|@*|text()">
    <xsl:copy>
      <xsl:apply-templates select="*|@*|text()" />
    </xsl:copy>
  </xsl:template>

  <xsl:template match="/">
    <xsl:apply-templates select="*|@*|text()" />
  </xsl:template>

  <xsl:template match="text()" mode="PAR">
          <xsl:value-of select="." />
  </xsl:template>

  <xsl:template match="*" mode="PAR">
    <xsl:element name="div">
      <xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:copy-of select="@_new" />
          <xsl:attribute name="class">i</xsl:attribute>
          <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
          <xsl:apply-templates select="@*" />
          <xsl:apply-templates select="*|text()" mode="PAR" />
    </xsl:element>
  </xsl:template>

  <xsl:template match="*">
    <xsl:element name="div">
      <xsl:attribute name="class">f</xsl:attribute>
      <xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:copy-of select="@_new" />
      <xsl:if test="*">
        <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
      </xsl:if>
      <xsl:choose>
        <xsl:when test="(name(.) = 'PAR')">
          <span _label="{name(.)}"><xsl:value-of select="name(.)" /></span>
          <div name="{name(.)}" class="v n" contentEditable="true"><xsl:apply-templates select="*|text()" mode="PAR" /></div>
        </xsl:when>
        <xsl:when test="normalize-space(../text()) != ''">
          <xsl:attribute name="class">i</xsl:attribute>
          <xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
          <xsl:value-of select="." />
        </xsl:when>
        <xsl:when test="* and normalize-space(text()) = ''">
          <xsl:element name="fieldset">
            <xsl:element name="legend">
              <xsl:attribute name="_label"><xsl:value-of select="name(.)" /></xsl:attribute>            
              <xsl:attribute name="_fold">next</xsl:attribute>            
              <xsl:value-of select="name(.)" />
            </xsl:element>
            <xsl:element name="div">
              <xsl:attribute name="_toFold">true</xsl:attribute>
              <xsl:apply-templates select="@*" />
              <xsl:apply-templates select="*" />
            </xsl:element>
          </xsl:element>
        </xsl:when>
        <xsl:otherwise>
          <span _label="{name(.)}"><xsl:value-of select="name(.)" /></span>
          <div name="{name(.)}" class="v n"><xsl:apply-templates select="*|text()" /></div>
        </xsl:otherwise>
      </xsl:choose>
    </xsl:element>
  </xsl:template>
  
  <xsl:template match="ILELT">
    <xsl:element name="div">
      <xsl:attribute name="name">ILELT</xsl:attribute>
      <xsl:attribute name="csNodeName">ILELT</xsl:attribute>
      <xsl:attribute name="class">i</xsl:attribute>
      <xsl:copy-of select="@csHLink" />
      <xsl:copy-of select="@csText" />
      <xsl:copy-of select="@csAName" />
      <xsl:copy-of select="@csImgRef" />
      <xsl:choose>
        <xsl:when test="@csImgRef">
          <xsl:element name="img">
            <xsl:attribute name="src"><xsl:value-of select="@csImgRef" /></xsl:attribute>
          </xsl:element>
        </xsl:when>
        <xsl:otherwise>
          <xsl:element name="a">
            <xsl:choose>
              <xsl:when test="@csAName">
                <xsl:attribute name="name"><xsl:value-of select="@csAName" /></xsl:attribute>
                <xsl:element name="img">
                  <xsl:attribute name="alt"><xsl:value-of select="@csAName" /></xsl:attribute>
                  <xsl:attribute name="src">icons/icon16/anchor.gif</xsl:attribute>
                </xsl:element>
              </xsl:when>
              <xsl:otherwise>
                <xsl:attribute name="href"><xsl:value-of select="@csHLink" /></xsl:attribute>
                <xsl:attribute name="target">_blank</xsl:attribute>
                <xsl:value-of select="@csText" />
              </xsl:otherwise>
            </xsl:choose>
          </xsl:element>
        </xsl:otherwise>
      </xsl:choose>
    </xsl:element>
  </xsl:template>

  <xsl:template match="*[@csFieldName]">
    <xsl:element name="div">
      <xsl:copy-of select="@*" />
      <xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
      <xsl:attribute name="class">f</xsl:attribute>
      <span _label="{name(.)}"><xsl:value-of select="name(.)" /></span>
      <div name="{name(.)}" class="v n"><xsl:apply-templates select="*|text()" /></div>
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
      <xsl:value-of select="." />
    </xsl:if>
  </xsl:template>

</xsl:stylesheet>
