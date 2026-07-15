<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" >
<xsl:output method="xml" encoding="UTF-8" />

   	<xsl:template match="/">
<!-- starting XML form XML Field  -->
	   <xsl:apply-templates select="//${FieldName}/*"  mode="filtered" />
	</xsl:template>

<!-- deepCopy of nodesand attributes  -->
    <xsl:template match="node()|@*" mode="filtered">
        <xsl:copy>
            <xsl:apply-templates select="node()|@*" mode="filtered"/>
        </xsl:copy>
    </xsl:template>

<!-- excepted xesXXX attributeswitch are NOT copied  -->
    <xsl:template match="@xesVersion|@xesEdition" mode="filtered"/>


</xsl:stylesheet>