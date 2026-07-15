<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method = "xml"  version="1.0" encoding="UTF-8" omit-xml-declaration="no"  indent="yes"  />
<xsl:template match="/export">
    <xsl:element  name = "root">
        <xsl:element name="elements">
            <xsl:attribute name="name">externe</xsl:attribute>
                <xsl:apply-templates select="EXTERNE/record"/>
        </xsl:element>
    </xsl:element>
</xsl:template>


<xsl:template match="EXTERNE/record">
    <xsl:element name="element">
        <xsl:element name="X_CLE">
            <xsl:value-of select="XT_KEY"/>
        </xsl:element>
        <xsl:element name="X_LIBELLE">
            <xsl:value-of select="XT_LIBELLE"/>
        </xsl:element>
        <xsl:element name="X_RUE">
            <xsl:value-of select="XT_RUE"/>
        </xsl:element>
        <xsl:element name="X_LOCALITE">
            <xsl:value-of select="XT_LOCALITE"/>
        </xsl:element>
        <xsl:element name="X_CP">
            <xsl:value-of select="XT_CP"/>
        </xsl:element>
        <xsl:element name="X_VILLE">
            <xsl:value-of select="XT_VILLE"/>
        </xsl:element>
        <xsl:element name="X_USER">
            <xsl:value-of select="concat(FIRSTNAME, ' ', LASTNAME)"/>
        </xsl:element>
        <xsl:element name="elements">
            <xsl:attribute name="name">boitedoc</xsl:attribute>
            <xsl:apply-templates select="//BOITE/record[XT_KEY = current()/XT_KEY]"/>
            <!--xsl:apply-templates select="//DOCUMENT/record[XT_KEY = current()/XT_KEY]"/-->
        </xsl:element>
    </xsl:element>
</xsl:template>


<xsl:template match="BOITE/record">
    <xsl:element name="element">
        <xsl:element name="E_CLE">
            <xsl:value-of select="BT_KEY"/>
        </xsl:element>
        <xsl:element name="E_CODE">
            <xsl:value-of select="BT_CODE"/>
        </xsl:element>
        <xsl:element name="E_LIBELLE">
            <xsl:value-of select="BT_LIBELLE"/>
        </xsl:element>
    </xsl:element>
</xsl:template>


<xsl:template match="DOCUMENT/record">
    <xsl:element name="element">
        <xsl:element name="E_CLE">
            <xsl:value-of select="DC_KEY"/>
        </xsl:element>
        <xsl:element name="E_CODE">
            <xsl:value-of select="DC_CODE"/>
        </xsl:element>
        <xsl:element name="E_LIBELLE">
            <xsl:value-of select="DC_LIBELLE"/>
        </xsl:element>
    </xsl:element>
</xsl:template>

</xsl:stylesheet>
