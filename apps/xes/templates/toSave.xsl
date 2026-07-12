<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method = "xml"/>
  <!-- TOSAVE.XSL-->


<xsl:template match="/">
	<xsl:apply-templates select="*|@*" />
</xsl:template>


<!--  -->
<xsl:template match="@*">

<xsl:choose>
<xsl:when test="(name(.) = 'xesversion')"><xsl:attribute name="xesVersion"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'xesedition')"><xsl:attribute name="xesEdition"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cshtml')"><xsl:attribute name="csHtml"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cshlink')"><xsl:attribute name="csHLink"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csimglink')"><xsl:attribute name="csImgLink"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csimgref')"><xsl:attribute name="csImgRef"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csanchor')"><xsl:attribute name="csAnchor"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cstext')"><xsl:attribute name="csText"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csaname')"><xsl:attribute name="csAName"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cstooltip')"><xsl:attribute name="csToolTip"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cstarget')"><xsl:attribute name="csTarget"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csdbname')"><xsl:attribute name="csDBName"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cstablename')"><xsl:attribute name="csTableName"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'csfieldname')"><xsl:attribute name="csFieldName"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cskey')"><xsl:attribute name="csKey"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'cstitle')"><xsl:attribute name="csTitle"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'colspan')"><xsl:attribute name="colspan"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'rowspan')"><xsl:attribute name="rowspan"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:when test="(name(.) = 'eltType')"><xsl:attribute name="eltType"><xsl:value-of select="."/></xsl:attribute></xsl:when>
<xsl:otherwise></xsl:otherwise>
</xsl:choose>

</xsl:template>



 <!-- rechercher les div attname="" en descendant a travers toutes les div qui ne sont pas de noeud xml (@name is null)  -->
<xsl:template match="*" mode="attributes">
<xsl:choose>
	<xsl:when test="boolean(@attname)">
	<xsl:attribute name="{@attname}"> <xsl:value-of select="." /></xsl:attribute>
	</xsl:when>
	<xsl:when test="not(@name)">
	<xsl:apply-templates select="*" mode="attributes"/>
	</xsl:when>
</xsl:choose>
</xsl:template>




<xsl:template match="xmp" mode="cdata" >
((((<xsl:value-of disable-output-escaping="yes" select="."/>))))
</xsl:template>



<xsl:template match="*">

<xsl:choose>

	<!-- skip div attributes -->
	<xsl:when test="boolean(@attname)">
	</xsl:when>

	<xsl:when test="boolean(@name) and (@name != 'control') and (@name != 'TABLE')  and (@name != 'td') ">
		<xsl:element name="{@name}">
		  <!-- rechercher les div attname="" en descendant a travers toutes les div qui ne sont pas de noeud xml (@name is null)  -->
			<xsl:apply-templates select="*" mode="attributes"/>
			<xsl:choose>
				<xsl:when test="boolean(@cshtml)">
					<xsl:apply-templates select="@*" />
					<xsl:apply-templates select="xmp" mode="cdata" />
				</xsl:when>
				<!-- ILELT récupérer le contenu du lien -->
				<xsl:when test="(@name = 'ILELT') and not(@csaname)">
					<xsl:apply-templates select="@*" />
					<xsl:if test="boolean(a)">
						<xsl:value-of select="a" />
					</xsl:if>
				</xsl:when>
				<!-- ILELT récupérer le contenu du lien -->
				<xsl:when test="(@name = 'ILELT') and boolean(@csaname)">
					<xsl:apply-templates select="@*" />
				</xsl:when>
				<!-- BI garder le lien -->
				<xsl:when test="(@name = 'BI')">
					<xsl:apply-templates select="@*" />
					<xsl:if test="boolean(a)">
						<xsl:copy-of select="a" />
					</xsl:if>
				</xsl:when>
			   <xsl:otherwise>
					<xsl:apply-templates select="@*|text()|*" />
			   </xsl:otherwise>
			</xsl:choose>
		</xsl:element>
	</xsl:when>

	<xsl:when test="@name = 'td'">
		<xsl:element name="td">
            <!-- les attrs 'colspan et rowspan' sont dans le vrai noeud td contenant celui @name='td' -->
			<xsl:apply-templates select="../@*" />
			<xsl:apply-templates select="@*|text()|*" />
		</xsl:element>
	</xsl:when>

	<xsl:when test="boolean(@_tofold)">
		<xsl:apply-templates select="text()|*" />
	</xsl:when>


	<xsl:otherwise>
		<xsl:apply-templates select="*" />
	</xsl:otherwise>
</xsl:choose>



<!--xsl:element name="{name()}">

  <xsl:apply-templates select="*" />
</xsl:element-->
</xsl:template>



</xsl:stylesheet>
