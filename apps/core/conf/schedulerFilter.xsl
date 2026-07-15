<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0"
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
	<xsl:output method="xml" encoding="ISO-8859-1" />

	<xsl:template match="/">
		<param>
			<xsl:for-each select="//task">
				<xsl:sort data-type="text" order="ascending" select="class" />
				<xsl:sort data-type="text" order="ascending" select="args/arg" />
				<xsl:if test="class != 'es.cls.ods.loader.SourceLoaderTask'">
					<xsl:copy-of select="current()" />
				</xsl:if>
				<xsl:if test="class = 'es.cls.ods.loader.SourceLoaderTask'">
					<xsl:if test="position() = 0">
						<xsl:copy-of select="current()" />
					</xsl:if>
					<xsl:if test="position() > 0">
						<xsl:variable name="cl1" select="string(preceding::class)" />
						<xsl:variable name="cl2" select="string(class)" />
						<xsl:variable name="name1" select="string(preceding::args/arg)" />
						<xsl:variable name="name2" select="string(args/arg)" />



						<xsl:if test="($cl1 != $cl2) or ($name1 != $name2)">
							<xsl:copy-of select="current()" />
						</xsl:if>
					</xsl:if>
				</xsl:if>
			</xsl:for-each>
		</param>
	</xsl:template>
</xsl:stylesheet>
