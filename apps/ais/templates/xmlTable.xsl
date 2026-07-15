<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

  
  <xsl:template match="/">
    <div style="text-align:center;width:80%">
      <xsl:apply-templates select="*" mode="cat" />
    </div>
  </xsl:template>

  <xsl:template match="*" mode="cat">
    <xsl:if test="local-name(.) = 'Description'">
  <fieldset class="table">
  <xsl:for-each select="*">
  <xsl:if test="position() = 1">
    <legend><xsl:value-of select="substring-before(name(.), local-name(.))" /></legend>
  </xsl:if>
  </xsl:for-each>
  
  <table cellpadding="1px">
  <xsl:for-each select="*">
  <tr>
  <td style="vertical-align:top;text-align:right;width:200px"><xsl:value-of select="local-name(.)" /></td>
  <td style="padding-left:10px;text-align:left;font-weight:bold">
  <xsl:apply-templates select="." mode="item" />
  </td>
  </tr>
  </xsl:for-each>
  </table>

  </fieldset>
    </xsl:if>
  
      <xsl:apply-templates select="*" mode="cat" />
  </xsl:template>

  <xsl:template match="*" mode="item">
   <xsl:choose>
   <xsl:when test="local-name(.) = 'Seq'" >
       <ul>
         <xsl:apply-templates select="*" mode="item" />
       </ul>
   </xsl:when>
   <xsl:when test="local-name(..) = 'Seq'" >
      <li>
       <div name="{name(..)}" class="v n"><xsl:value-of select="." /></div>
      </li>
   </xsl:when>
   <xsl:when test="count(*) != 0" >
         <xsl:apply-templates select="*" mode="item" />
   </xsl:when>
   <xsl:otherwise>
       <div name="{name(..)}" class="v n"><xsl:value-of select="." /></div>
   </xsl:otherwise>
   </xsl:choose>
    
  </xsl:template>

  <xsl:template match="text()">
    <xsl:if test="normalize-space(.) != ''">
    </xsl:if>
  </xsl:template>

</xsl:stylesheet>
