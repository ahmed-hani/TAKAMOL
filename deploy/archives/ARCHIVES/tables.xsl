<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format">
<xsl:template match="*|@*|text()">
<xsl:copy>
<xsl:apply-templates select="*|@*|text()"></xsl:apply-templates>
</xsl:copy>
</xsl:template> 

<xsl:template match="field">
   <xsl:copy >
    <xsl:apply-templates select="order"></xsl:apply-templates>
    <xsl:apply-templates select="name"></xsl:apply-templates>
    <xsl:apply-templates select="desc"></xsl:apply-templates>
    <xsl:apply-templates select="group"></xsl:apply-templates>
    <xsl:apply-templates select="type"></xsl:apply-templates>
    <xsl:apply-templates select="min"></xsl:apply-templates>
    <xsl:apply-templates select="formType"></xsl:apply-templates>
    <xsl:apply-templates select="size"></xsl:apply-templates>
    <xsl:apply-templates select="fsize"></xsl:apply-templates>
    <xsl:apply-templates select="multi"></xsl:apply-templates>
    <xsl:apply-templates select="separ"></xsl:apply-templates>
    <xsl:apply-templates select="mandatory"></xsl:apply-templates>
    <xsl:apply-templates select="insert"></xsl:apply-templates>
    <xsl:apply-templates select="update"></xsl:apply-templates>
    <xsl:apply-templates select="search"></xsl:apply-templates>
    <xsl:apply-templates select="show"></xsl:apply-templates>
    <xsl:apply-templates select="fttype"></xsl:apply-templates>
    <xsl:apply-templates select="control"></xsl:apply-templates>
    <xsl:apply-templates select="sqlType"></xsl:apply-templates>
    <xsl:apply-templates select="sqlSize"></xsl:apply-templates>
    <xsl:apply-templates select="sqlAttributes"></xsl:apply-templates>
    <xsl:apply-templates select="sqlPK"></xsl:apply-templates>
    <xsl:apply-templates select="sqlNullable"></xsl:apply-templates>
    <xsl:apply-templates select="sqlOrder"></xsl:apply-templates>
    </xsl:copy>
</xsl:template>
</xsl:stylesheet>

