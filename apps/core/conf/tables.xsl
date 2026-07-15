<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0"
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
	<xsl:output doctype-system="tables.dtd" method="xml" encoding="ISO-8859-1"  />

	<xsl:template match="@*">

		<xsl:copy />

	</xsl:template>


	<xsl:template match="node()|comment()|processing-instruction()">

		<xsl:choose>
			<xsl:when test="(name(.) = 'formType') and (string(.) = 'TextBox') and (../control = '')">
				<formType>ES_TextBox</formType>
			</xsl:when>
			<xsl:when test="(name(.) = 'formType') and (string(.) = 'TextArea') and (../control = '')">
				<formType>ES_TextArea</formType>
			</xsl:when>
			<xsl:otherwise>
				<xsl:copy>

					<xsl:apply-templates select="@* | node()|comment()|processing-instruction()" />

				</xsl:copy>

			</xsl:otherwise>
		</xsl:choose>

	</xsl:template>





</xsl:stylesheet>
