<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"  >
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>
	<xsl:template match="CSUSER">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="2.5cm" margin-bottom="2.5cm" margin-left="2cm" margin-right="2cm">
					<fo:region-body margin-bottom="1.1cm"/>
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:static-content flow-name="xsl-region-after">
					<fo:block text-align="center" font-style="italic"/>
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body">
					<fo:block break-before="page" font-weight="bold" font-size="16pt" padding-top="1mm" padding-bottom="1mm" space-after="3mm" text-align="center">
						<fo:table table-layout="fixed" space-before="3mm">
							<fo:table-column column-width="8.5cm"/>
							<fo:table-column column-width="8.5cm"/>
							<fo:table-body>
								<xsl:apply-templates select="record"/>
							</fo:table-body>
						</fo:table>
					</fo:block>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	<xsl:template match="record">
	     <xsl:if test="LASTNAME != ''">
			<fo:table-row>
				<fo:table-cell background-color="lightgrey" padding="1mm" border="solid" border-width="1px">
					<fo:block>
						<xsl:value-of select="FIRSTNAME"/>
					</fo:block>
					<fo:block>
						<xsl:value-of select="LASTNAME"/>
					</fo:block>
				</fo:table-cell>
				<fo:table-cell padding="1mm" border="solid" border-width="1px">
					<fo:block height="25mm">
						<fo:instream-foreign-object>
								<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns" message="{LASTNAME}" orientation="0">
									<barcode:code128>
										<barcode:height>20mm</barcode:height>
										<barcode:module-width>0.3mm</barcode:module-width>
										<barcode:quiet-zone enabled="true">20mm</barcode:quiet-zone>
										<barcode:human-readable>bottom</barcode:human-readable>
									</barcode:code128>
								</barcode:barcode>
						</fo:instream-foreign-object>
					</fo:block>
				</fo:table-cell>
			</fo:table-row>
		</xsl:if>
	</xsl:template>
</xsl:stylesheet>
