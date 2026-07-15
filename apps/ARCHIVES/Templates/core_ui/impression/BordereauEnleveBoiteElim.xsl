<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0"
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format">
	<!-- 
	<params>
		<param>
			<DBName>${sd.ArchiveDatabase}</DBName>
			<TableName>${laTable}</TableName>
			<ContentType>text/html</ContentType>
			<dcharset>UTF-8</dcharset>
			<Action>export</Action>
			<DbgTemplateName>no</DbgTemplateName>
			<multi>${multi}</multi>
			<KeysSelected>${KeysSelected}</KeysSelected>
			<Archive>no</Archive>
			<Command><![CDATA[
			<?xml version="1.0" encoding="UTF-8"?>
<export>
	<output>
		<FORMAT>XML-ONE-FILE-FLAT</FORMAT>
		<XML_NO_LABEL>NO</XML_NO_LABEL>
	</output>
	<datalink Id="clesBoites">${ClesBoites}</datalink>
	<databloc Id="boiteelim">
		<root>yes</root>
		<dbname>${sd.ArchiveDatabase}</dbname>
		<table>BOITE_A_DETRUIRE</table>
		<ukfield>BT_KEY</ukfield>
		<fields>BT_KEY,BT_SITE,BT_SIZE,BT_CODE,BT_NATURE,BT_LOCAT,BT_LIBELLE,BT_NOTE,XT_KEY,BT_EXTERNE_CODE</fields>
		<use_link Id="clesBoites">BT_KEY</use_link>
		<store_in_link Id="localisation">BT_LOCAT</store_in_link>
		<store_in_link Id="localisation">BT_SITE</store_in_link>
		<store_in_link Id="externe">XT_KEY</store_in_link>
	</databloc>
	<databloc Id="localisation">
		<root>yes</root>
		<dbname>${sd.ArchiveDatabase}</dbname>
		<table>STLOCATION</table>
		<ukfield>LOC_KEY</ukfield>
		<fields>LOC_KEY,LOC_CODE,LOC_LEVEL,LOC_PATH</fields>
		<use_link Id="localisation">LOC_KEY</use_link>
	</databloc>
	<databloc Id="externe">
		<root>no</root>
		<dbname>${sd.ArchiveDatabase}</dbname>
		<table>EXTERNE</table>
		<ukfield>XT_KEY</ukfield>
		<fields>XT_KEY,XT_CODE</fields>
		<use_link Id="externe">XT_KEY</use_link>
	</databloc>
</export>
		]]>
			</Command>
		</param>
	</params>
	-->
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1"
		omit-xml-declaration="no" indent="yes" />
	<xsl:preserve-space elements="fo:inline" />
	<xsl:template match="export">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4"
					page-height="29.7cm" page-width="21cm" margin-top="1cm"
					margin-bottom="2cm" margin-left="1cm" margin-right="1cm">
					<fo:region-body></fo:region-body>
				</fo:simple-page-master>
				<fo:simple-page-master master-name="simpleA4cols3"
					page-height="29.7cm" page-width="21cm" margin-top="2cm"
					margin-bottom="2cm" margin-left="1.5cm" margin-right="1.5cm">
					<fo:region-body column-count="3"></fo:region-body>
				</fo:simple-page-master>
			</fo:layout-master-set>

			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">
					<fo:table table-layout="fixed" width="100%">
						<fo:table-column column-width="6cm" />
						<fo:table-column column-width="12cm" />
						<fo:table-body>
							<fo:table-row>
								<fo:table-cell>
									<fo:block width="5cm">
										<fo:external-graphic src="images/logo/app_ESArchivesRM.gif"
											content-width="5cm" />
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block space-before="1cm" space-after="2cm"
										font-size="16pt" text-align="center" font-weight="700">
										${tr.BoxRemoval}
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>

					<fo:table table-layout="fixed" width="100%">
						<fo:table-column column-width="2cm" />
						<fo:table-column column-width="15cm" />
						<fo:table-body>
							<fo:table-row>
								<fo:table-cell>
									<fo:block />
								</fo:table-cell>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="start">
										&#160;
										<fo:inline font-weight="700" space-start="0.2cm">&#160;&#160;&#160;&#160;</fo:inline>${tr.DocumentListsBoxesDisposedInArchivesSolutionToRemoveFromStacks}
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>



					<fo:block font-size="10pt" space-after="5mm" text-align="center" />

					<xsl:if test="count(/export/BOITE_A_DETRUIRE/record) != 0"> 
                        <fo:block space-before="1cm" margin-bottom="1cm" font-size="13pt" text-align="center" >
							 <fo:block>${tr.EstimatedLinearMetersToFree} <xsl:value-of select="sum(/export/BOITE_A_DETRUIRE/record/BT_SIZE) div 100" /> ${tr.LinearMeterAbrev}</fo:block>
                        </fo:block>
					</xsl:if>

					<xsl:apply-templates select="STLOCATION" mode="Place" />


				</fo:flow>
			</fo:page-sequence>

			<xsl:if test="count(/export/BOITE_A_DETRUIRE/record[BT_LOCAT = '']) != 0">
				<fo:page-sequence master-reference="simpleA4cols3">
					<fo:flow flow-name="xsl-region-body">
						<xsl:for-each select="/export/BOITE_A_DETRUIRE/record[BT_LOCAT = '' and XT_KEY = '']">
							<xsl:sort select="BT_SITE" data-type="text" order="ascending" />
							<xsl:sort select="BT_CODE" data-type="text" order="ascending" />
							<xsl:if test="position() = 1">
								<fo:block space-before="2cm" space-after="1cm"
									font-size="10pt" text-align="center" font-weight="700">
									${tr.BelowItemsNotInStacks}
								</fo:block>
							</xsl:if>

							<fo:block font-size="10pt" text-align="center">
								<xsl:value-of
									select="/export/STLOCATION/record[LOC_KEY = current()/BT_SITE]/LOC_CODE" />
								#
								<xsl:value-of select="BT_CODE" />
							</fo:block>

						</xsl:for-each>
						
						<xsl:for-each select="/export/BOITE_A_DETRUIRE/record[BT_LOCAT = '' and XT_KEY != '']">
							<xsl:sort select="XT_KEY" data-type="text" order="ascending" />
							<xsl:sort select="BT_CODE" data-type="text" order="ascending" />
							<xsl:if test="position() = 1">
								<fo:block break-before="column" space-after="1cm"
									font-size="10pt" text-align="center" font-weight="700">
									${tr.BelowItemsWereExternalised}
								</fo:block>
							</xsl:if>

							<fo:block font-size="10pt" text-align="left">
								<xsl:value-of
									select="/export/EXTERNE/record[XT_KEY = current()/XT_KEY]/XT_CODE" />
								#
								<xsl:value-of select="BT_CODE" />
							</fo:block>
							<fo:block space-after="2mm" font-size="8pt" text-align="right" font-style="italic">
								(<xsl:value-of select="BT_EXTERNE_CODE" />)
							</fo:block>

						</xsl:for-each>

					</fo:flow>
				</fo:page-sequence>
			</xsl:if>

		</fo:root>
	</xsl:template>


	<xsl:template match="STLOCATION" mode="Place">

		<fo:table table-layout="fixed" width="100%">

			<fo:table-column column-width="2cm" />
			<fo:table-column column-width="3cm" />
			<fo:table-column column-width="3cm" />
			<fo:table-column column-width="3cm" />
			<fo:table-column column-width="8cm" />

			<fo:table-body>
				<fo:table-row font-size="11pt" font-style="italic"
					text-decoration="underline" text-align="center">
					<fo:table-cell>
						<fo:block>${tr.Site}</fo:block>
					</fo:table-cell>
					<fo:table-cell>
						<fo:block>${tr.Emplacement}</fo:block>
					</fo:table-cell>
					<fo:table-cell>
						<fo:block>${tr.BoxCode}</fo:block>
					</fo:table-cell>
					<fo:table-cell>
						<fo:block>${tr.Size} (cm)</fo:block>
					</fo:table-cell>
					<fo:table-cell>
						<fo:block text-align="start">${tr.Label}</fo:block>
					</fo:table-cell>
				</fo:table-row>
			</fo:table-body>
		</fo:table>

		<xsl:for-each select="record">
			<xsl:sort select="LOC_CODE" data-type="text" order="ascending" />

			<xsl:if test="LOC_LEVEL != '0'">
		<fo:table table-layout="fixed" width="100%">
				<fo:table-column column-width="2cm" />
				<fo:table-column column-width="3cm" />
				<fo:table-column column-width="3cm" />
				<fo:table-column column-width="8cm" />

				<fo:table-body>
					<fo:table-row>

						<fo:table-cell>
							<fo:block font-size="12pt" text-align="center"
								font-weight="400">
								<xsl:variable name="lesite"
									select="substring-before( LOC_PATH, ',')" />
								<xsl:value-of
									select="/export/STLOCATION/record[LOC_KEY = $lesite]/LOC_CODE" />
							</fo:block>
						</fo:table-cell>
						<fo:table-cell>
							<fo:block font-size="12pt" text-align="center"
								font-weight="700">
								<xsl:value-of select="LOC_CODE" />
							</fo:block>
						</fo:table-cell>
						<fo:table-cell>
							<fo:block />
						</fo:table-cell>
						<fo:table-cell>
							<fo:block />
						</fo:table-cell>
					</fo:table-row>
				</fo:table-body>
			</fo:table>

				<xsl:for-each
					select="/export/BOITE_A_DETRUIRE/record[BT_LOCAT = current()/LOC_KEY]">
					<xsl:sort select="BT_CODE" data-type="text" order="ascending" />

					<fo:table table-layout="fixed" width="100%">
						<fo:table-column column-width="2cm" />
						<fo:table-column column-width="3cm" />
						<fo:table-column column-width="3cm" />
						<fo:table-column column-width="3cm" />
						<fo:table-column column-width="8cm" />

						<fo:table-body>
							<fo:table-row>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="center"
										font-weight="700">
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="center"
										font-weight="700">
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="center"
										font-weight="700">
										<xsl:value-of select="BT_CODE" />
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="center"
										font-weight="700">
										<xsl:value-of select="BT_SIZE" />
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block font-size="10pt" text-align="start">
										<xsl:value-of select="BT_LIBELLE" />
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>

				</xsl:for-each>

			</xsl:if>
		</xsl:for-each>



	</xsl:template>



</xsl:stylesheet>

