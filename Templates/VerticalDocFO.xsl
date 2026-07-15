<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions" version="1.0">
	<xsl:output encoding="UTF-8" version="1.0" doctype-public="xml"/>
	<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
	<Keys>${Keys}</Keys> 
    <FieldList>all</FieldList>
	<xml>yes</xml>
  </param>
</params>
-->
	<xsl:template match="${TableName}">
		<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="all" page-height="29.7cm" page-width="21cm" margin-top="0.5cm" margin-bottom="0.5cm" margin-left="2cm" margin-right="2cm">
					<fo:region-body margin-top="2cm" margin-bottom="2cm"/>
					<fo:region-before extent="1.5cm"/>
					<fo:region-after extent="1.5cm"/>
					<!-- la région body fait donc 17cm sur 24.5cm -->
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="all" format="1" initial-page-number="1">
				<fo:static-content flow-name="xsl-region-before">
					<fo:table line-height="11pt">
						<fo:table-column column-width="3cm"/>
						<fo:table-column column-width="14cm"/>
						<fo:table-body font-size="9pt" font-family="sans-serif">
							<fo:table-row>
								<fo:table-cell text-align="left">
									<fo:block>
										<fo:external-graphic src="imagesdoc/LogoEver.jpg"/>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell text-align="right">
									<fo:block line-height="15pt" color="silver">
						Table <fo:inline font-weight="bold">
											<xsl:value-of select="TableDesc"/>
										</fo:inline>
									</fo:block>
									<fo:block line-height="15pt" color="silver">
						[ <fo:inline font-weight="bold">
											<xsl:value-of select="name(.)"/>
										</fo:inline> ]
			   			</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>
				</fo:static-content>
				<fo:static-content flow-name="xsl-region-after">
					<fo:table space-before.optimum="20pt">
						<fo:table-column column-width="8cm"/>
						<fo:table-column column-width="9.5cm"/>
						<fo:table-body font-size="9pt" font-family="serif" line-height="1em + 2pt">
							<fo:table-row>
								<fo:table-cell text-align="left">
									<fo:block>
				       		Ever Team - EverSuite      
				    	</fo:block>
								</fo:table-cell>
								<fo:table-cell text-align="right">
									<fo:block>
							Page <fo:page-number/> sur <fo:page-number-citation ref-id="terminator"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body">
					<fo:block text-align="center" color="black" font-size="14pt">
			Table <fo:inline font-weight="bold">
							<xsl:value-of select="TableDesc"/>
						</fo:inline>
					</fo:block>
					<xsl:apply-templates select="record"/>
					<xsl:if test="DocInfos/DocInfo/natif/doc">
						<!--fo:block break-before="page" /-->
						<xsl:apply-templates select="DocInfos/DocInfo/natif/doc" mode="DOCUMENT"/>
					</xsl:if>
					<fo:block id="terminator"/>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	<xsl:template match="record">
		<xsl:if test="position() &gt; 1">
			<fo:block break-before="page"/>
		</xsl:if>
		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-before="1cm"/>
		</fo:block>
		<fo:block text-align="start" font-size="9pt" font-family="sans-serif" line-height="10pt">
		Numéro <fo:inline font-weight="bold">
				<xsl:value-of select="DKEY|CSUKFIELD"/>
			</fo:inline>
		</fo:block>
		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/>
		</fo:block>
		<fo:table space-before="6pt" line-height="10pt">
			<fo:table-column column-width="3cm"/>
			<fo:table-column column-width="10cm"/>
			<fo:table-body font-size="9pt" font-family="sans-serif">
				<xsl:apply-templates select="*"/>
			</fo:table-body>
		</fo:table>
		<xsl:if test="DocInfos/DocInfo/natif/doc">
			<!--fo:block break-before="page" /-->
			<xsl:apply-templates select="DocInfos/DocInfo/natif/doc" mode="DOCUMENT"/>
		</xsl:if>
	</xsl:template>
	<xsl:template match="doc" mode="DOCUMENT">
		<xsl:choose>
			<!-- documents en cache (donc image)-->
			<xsl:when test="@cache != '' ">
				<xsl:call-template name="Pages">
					<xsl:with-param name="CACHE" select="@cache"/>
					<xsl:with-param name="RK" select="."/>
					<xsl:with-param name="PG" select="@NbPages"/>
					<xsl:with-param name="EXT" select="@Ext"/>
				</xsl:call-template>
			</xsl:when>
			<!-- documents texte à insérer -->
			<xsl:when test="@text = 'true' ">
				<fo:block padding="6mm" font-size="6" border-style="solid" border-width="thin" border-color="black" width="10cm" break-before="page">
					<xsl:call-template name="Texte">
						<xsl:with-param name="TEXTE" select="."/>
					</xsl:call-template>
				</fo:block>
			</xsl:when>
			<xsl:otherwise>
				<xsl:variable name="var4">url(&apos;file:<xsl:value-of select="@path"/>&apos;)</xsl:variable>
				<fo:block space-before.maximum="10pt" break-before="page">
					<fo:external-graphic scaling="uniform" content-width="17cm">
						<xsl:attribute name="src"><xsl:value-of select="$var4"/></xsl:attribute>
					</fo:external-graphic>
				</fo:block>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
	<xsl:template match="*">
		<xsl:choose>
			<xsl:when test="name(.) = 'CSUKFIELD'"/>
			<xsl:when test="name(.) = 'UniqueKeyValue'"/>
			<xsl:when test="name(.) = 'DocInfos'"/>
			<xsl:otherwise>
				<fo:table-row>
					<fo:table-cell text-align="start">
						<fo:block>
							<xsl:value-of select="@label"/>
						</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="start">
						<fo:block>
							<xsl:value-of select="."/>
						</fo:block>
					</fo:table-cell>
				</fo:table-row>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
	<xsl:template name="Pages">
		<xsl:param name="CACHE"/>
		<xsl:param name="RK"/>
		<xsl:param name="PG"/>
		<xsl:param name="EXT"/>
		<xsl:if test="$PG > 1">
			<xsl:call-template name="Pages">
				<xsl:with-param name="CACHE" select="$CACHE"/>
				<xsl:with-param name="RK" select="$RK"/>
				<xsl:with-param name="PG" select="$PG - 1"/>
				<xsl:with-param name="EXT" select="$EXT"/>
			</xsl:call-template>
		</xsl:if>
		<xsl:variable name="var5">url(&apos;file:<xsl:value-of select="$CACHE"/>
			<xsl:value-of select="$RK"/>_<xsl:value-of select="$PG"/>
			<xsl:value-of select="$EXT"/>&apos;)</xsl:variable>
		<fo:block break-before="page">
			<fo:external-graphic scaling="uniform" content-width="10cm" content-height="14cm">
				<xsl:attribute name="src"><xsl:value-of select="$var5"/></xsl:attribute>
			</fo:external-graphic>
		</fo:block>
	</xsl:template>
	<xsl:template name="Texte">
		<xsl:param name="TEXTE"/>
		<xsl:choose>
			<xsl:when test="contains($TEXTE, '&lt;Br/&gt;')">
				<fo:block font-family="Courier " font-size="10pt">
					<xsl:value-of select="substring-before($TEXTE, '&lt;Br/&gt;')"/>
				</fo:block>
				<xsl:call-template name="Texte">
					<xsl:with-param name="TEXTE" select="substring-after($TEXTE, '&lt;Br/&gt;')"/>
				</xsl:call-template>
			</xsl:when>
			<xsl:otherwise>
				<fo:block font-family="Courier " font-size="10pt">
					<xsl:value-of select="$TEXTE"/>
				</fo:block>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
</xsl:stylesheet>
