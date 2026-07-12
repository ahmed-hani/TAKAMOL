<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0"
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

	<xsl:template match="/">
		<html>
			<body>
				<h2>
					<xsl:value-of select="root/request"/>
					<xsl:value-of select="@name"/>
				</h2>
				<xsl:for-each select="root/answers/answer">
					<div>
						<xsl:value-of select="cs_uid" />
					</div>
				</xsl:for-each>
			</body>
		</html>
	</xsl:template>

</xsl:stylesheet>