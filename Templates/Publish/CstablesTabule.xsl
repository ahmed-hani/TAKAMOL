<?xml version="1.0" encoding="ISO-8859-1"?>
<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Mode>show</Mode>
    <FieldList>all</FieldList>
    <generic>yes</generic>
    <rs>RS</rs>
    <Keys>${Keys}</Keys>
  </param>
</params>
-->

<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">

	<xsl:output method="text" encoding="ISO-8859-1" />
	
	<!-- suppression des espaces blancs à l'intérieur des éléments  -->
	<xsl:strip-space elements="*" />
	<xsl:variable name="vBD">${DBName}</xsl:variable>
	
	<xsl:template match="RS">
      Structure de <xsl:value-of select="NumberOfRecords" /><xsl:text> tables de la base </xsl:text><xsl:value-of select="$vBD" />
      <xsl:text>&#xa;</xsl:text>
      <xsl:text>&#xa;</xsl:text>

      <xsl:apply-templates select="record" />
	</xsl:template>

	<xsl:template match="record">
      <xsl:text>Table : </xsl:text><xsl:value-of select="TABLENAME" />
      <xsl:text>&#xa;</xsl:text>

      <xsl:apply-templates select="FIELDS/table/field[1]/*"  mode="titre" />
	  <xsl:text>&#xa;</xsl:text>
        		
      <xsl:apply-templates select="FIELDS/table/field" />
      <xsl:text>&#xa;</xsl:text>
      <xsl:text>&#xa;</xsl:text>
   </xsl:template>

  <xsl:template match="*"  mode="titre">
   		<xsl:value-of select="name()" />
   		<xsl:text>;</xsl:text>
  </xsl:template>   
   
   <xsl:template match="field">
		<xsl:apply-templates select="*" />         
  		<xsl:text>&#xa;</xsl:text>
   </xsl:template>   

  <xsl:template match="*">
   		<xsl:value-of select="." />
   		<xsl:text>;</xsl:text>
  </xsl:template>   
   

</xsl:stylesheet>


