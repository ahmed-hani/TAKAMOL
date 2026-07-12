<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<!-- TONORMAL.XSL-->

${inc#ShowPage?Template=apps/xes/templates/tableUtilities.xsl#}


<xsl:template match="/">
	<span>
	&nbsp;<xsl:apply-templates select="*|@*|text()" />
	</span>
</xsl:template>

<xsl:template name="elt">
</xsl:template>




<xsl:template match="*">
	<xsl:element name="span">
		<xsl:attribute name="class">f</xsl:attribute>
		<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:copy-of select="@xesVersion"/>
		<xsl:copy-of select="@eltType"/>
		<xsl:copy-of select="@nextXesVersion"/>
		<xsl:copy-of select="@xesVersionList"/>
		<xsl:copy-of select="@_new" />
		<xsl:if test="*">
			<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
		</xsl:if>

		<xsl:choose>
			<xsl:when test="count(ancestor::PAR)>0 or count(ancestor-or-self::LISTITEM)>0">
				<xsl:attribute name="class">i</xsl:attribute>
				<xsl:attribute name="contentEditable">true</xsl:attribute>


				<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
				<xsl:apply-templates select="*|@*|text()" />
			</xsl:when>

			<xsl:when test="* and normalize-space(text()) = '' and (name(*) != 'LINK') and (name(.) != 'PAR')">
				<xsl:call-template name="fieldset" />
			</xsl:when>

			<xsl:otherwise>
				<xsl:attribute name="class">f v n</xsl:attribute>
				<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
				<!--xsl:if test="name(.) = 'PAR'"-->
				<xsl:attribute name="contentEditable">true</xsl:attribute>
				<!--/xsl:if-->

				<xsl:apply-templates select="*|@*|text()" />
			</xsl:otherwise>

		</xsl:choose>

	</xsl:element>
	<xsl:if test="count(ancestor::PAR)>0 or count(ancestor::LISTITEM)>0">
		<!--pour conserver des espaces entre les bloc inline consécutifs-->
		<xsl:text disable-output-escaping="yes">&nbsp;</xsl:text>

	</xsl:if>

</xsl:template>

<xsl:template name="fieldset">
	<xsl:element name="fieldset">
		<xsl:element name="legend">
			<xsl:attribute name="_label"><xsl:value-of select="name(.)" /></xsl:attribute>
			<xsl:attribute name="_fold">next</xsl:attribute>
			<xsl:call-template name="desc" />
		</xsl:element>
		<xsl:element name="span">
			<xsl:attribute name="_toFold">true</xsl:attribute>
			<xsl:apply-templates select="@*" />

			<xsl:choose>
				<xsl:when test="@_type='table'">
					<xsl:call-template name="table" />
				</xsl:when>
				<xsl:otherwise>
					<xsl:apply-templates select="*|text()" />
				</xsl:otherwise>
			</xsl:choose>
		</xsl:element>
	</xsl:element>
</xsl:template>

<xsl:template name="table">
	<xsl:element name="table">
		<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:attribute name="border">1</xsl:attribute>
		<xsl:element name="tr">
			<xsl:for-each select="*[1]/*">
			<xsl:element name="th"><xsl:call-template name="desc" /></xsl:element>
			</xsl:for-each>
		</xsl:element>
		<xsl:for-each select="*">
			<xsl:element name="tr">
				<xsl:copy-of select="@_new" />
				<xsl:if test="not(@_header)">
					<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
					<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
				</xsl:if>
				<xsl:for-each select="*">
					<xsl:element name="td">
						<xsl:element name="span">
							<xsl:if test="not(@_header)">
							<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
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

<xsl:template match="ILELT">
	<xsl:element name="span">
	    <xsl:attribute name="id"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
		<xsl:attribute name="name">ILELT</xsl:attribute>
		<xsl:attribute name="csNodeName">ILELT</xsl:attribute>
		<xsl:attribute name="class">i</xsl:attribute>
		<xsl:copy-of select="@csHLink" />
		<xsl:copy-of select="@csText" />
		<xsl:copy-of select="@csToolTip" />
		<xsl:copy-of select="@csTarget" />
		<xsl:copy-of select="@csAnchor" />
		<xsl:copy-of select="@csAName" />
		<xsl:copy-of select="@csImgRef" />
		<xsl:copy-of select="@csImgLink" />
		<xsl:copy-of select="@csTitle" />
		<xsl:choose>
			<xsl:when test="@csImgRef">
				<xsl:attribute name="contentEditable">false</xsl:attribute>
				<xsl:element name="img">
					<xsl:attribute name="src"><xsl:value-of select="@csImgRef" /></xsl:attribute>
					<xsl:attribute name="title"><xsl:value-of select="@csToolTip" /></xsl:attribute>
				</xsl:element>
			</xsl:when>
			<xsl:when test="@csAName">
				<xsl:attribute name="contentEditable">false</xsl:attribute>
				<xsl:element name="a">
					<xsl:attribute name="name"><xsl:value-of select="@csAName" /></xsl:attribute>
					<xsl:attribute name="title"><xsl:value-of select="@csToolTip" /></xsl:attribute>
					<xsl:element name="img">
						<xsl:attribute name="alt"><xsl:value-of select="@csAName" /></xsl:attribute>
						<xsl:attribute name="src">icons/icon16/anchor.gif</xsl:attribute>
					</xsl:element>
				</xsl:element>
			</xsl:when>
			<xsl:otherwise>
				<xsl:element name="a">
					<xsl:attribute name="href"><xsl:value-of select="@csHLink" /></xsl:attribute>
					<xsl:attribute name="title"><xsl:value-of select="@csToolTip" /></xsl:attribute>
					<xsl:attribute name="target"><xsl:value-of select="@csTarget" /></xsl:attribute>
					<xsl:value-of select="@csText|text()" />
				</xsl:element>
			</xsl:otherwise>
		</xsl:choose>
		<xsl:apply-templates select="@*" />
	</xsl:element>
</xsl:template>

<xsl:template match="*[@csFieldName]">
	<xsl:element name="span">
		<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:copy-of select="@csDBName" />
		<xsl:copy-of select="@csTableName" />
		<xsl:copy-of select="@csFieldName" />
		<xsl:copy-of select="@csKey" />
		<xsl:copy-of select="@csTitle" />
		<xsl:if test="name(.) = 'BI'">
		    <xsl:attribute name="title"><xsl:value-of select="@csTitle" /></xsl:attribute>
			<xsl:attribute name="contentEditable">false</xsl:attribute>
			<a id="{generate-id(.)}" href="GetRecords?DBName={@csDBName}#TableName={@csTableName}#FieldName=#Keys={@csKey}#Template=apps/xes/templates/xslTransform/toHtml.xsl#ContextParams=WF=false" target="_blank">DOCUMENT inclus (cliquer pour voir)</a>
			<script>
			cleanHREF("<xsl:value-of select="generate-id(.)"/>");
			</script>
		</xsl:if>
	</xsl:element>
</xsl:template>

<xsl:template match="a">
	<xsl:element name="a">
		<xsl:copy-of select="@*"/>
		<xsl:value-of select="."/>
	</xsl:element>
</xsl:template>

<xsl:template match="*[@csHtml]">
	<xsl:element name="span">
		<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
		<xsl:copy-of select="@*" /><xmp><xsl:value-of select="." disable-output-escaping="yes" /></xmp></xsl:element>
</xsl:template>

<xsl:template match="@*">
	<xsl:if test="(name(.) != '_new')
				and (name(.) != 'eltType')
				and (name(.) != 'xesVersion')
				and (name(.) != 'versionHighLight')
				and (name(.) != 'xesEdition')
				and (substring(name(.),1,2) != 'cs')
				and (name(.) != 'colspan')
				and (name(.) != 'rowspan')
				and (name(.) != 'nextXesVersion')
				and (name(.) != 'xesVersionList')">
		<span attName="{name(.)}" name="{name(.)}" class="attribute" contentEditable="false" >&nbsp;<xsl:value-of select="." /></span>
	</xsl:if>
</xsl:template>

<xsl:template match="text()">
	<xsl:if test="normalize-space(.) != ''">
		<xsl:value-of select="." />
	</xsl:if>
</xsl:template>

</xsl:stylesheet>
