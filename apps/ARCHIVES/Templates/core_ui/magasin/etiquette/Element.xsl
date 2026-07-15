<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"
xmlns:barcode="org.krysalis.barcode4j.xalan.BarcodeExt" xmlns:xalan="http://xml.apache.org" exclude-result-prefixes="barcode xalan"
>
<!-- Version : $Revision$ -->
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>

	<xsl:template match="/${TableName}">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
					<xsl:choose>
						<xsl:when test="'${barcodeFormat}' = 'qrcode'">
				<fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="1.4cm" margin-bottom="1.3cm" margin-left="1cm" margin-right="1cm">
					<fo:region-body column-count="3" column-gap="0.5cm"></fo:region-body>
				</fo:simple-page-master>
						</xsl:when>
						<xsl:otherwise>
				<fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="1cm" margin-bottom="1cm" margin-left="1cm" margin-right="1cm">
					<fo:region-body column-count="2" column-gap="1cm"></fo:region-body>
				</fo:simple-page-master>
						</xsl:otherwise>
					</xsl:choose>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">
	    <xsl:if test="${skip} &gt; 0">
		<xsl:call-template name="skipElement" >
	       <xsl:with-param name="qtty" select="${skip}"/>
		</xsl:call-template>
		</xsl:if>
					     <xsl:apply-templates select="./record" />
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>


	<xsl:template name="skipElement" >
       <xsl:param name="qtty"/>
       <xsl:if test="$qtty &gt; 1">
			<xsl:call-template name="skipElement" >
		       <xsl:with-param name="qtty" select="$qtty - 1"/>
			</xsl:call-template>
       </xsl:if>
		<fo:table table-layout="fixed">
		<fo:table-column column-width="1cm"/>
		<fo:table-body>
    	<fo:table-row>
		<xsl:choose>
			<xsl:when test="'${barcodeFormat}' = 'qrcode'">
			<fo:table-cell height="2.7cm">
				   <fo:block/>
		   </fo:table-cell>
			</xsl:when>
			<xsl:otherwise>
			<fo:table-cell height="5.14cm">
			   <fo:block />
		   </fo:table-cell>
			</xsl:otherwise>
		</xsl:choose>
	   </fo:table-row>
	   </fo:table-body>
	   </fo:table>
	</xsl:template>



	<xsl:template match="record">
	<xsl:call-template name="element" >
       <xsl:with-param name="qtty" select="${qtty}"/>
	</xsl:call-template>
	</xsl:template>


	<xsl:template name="element" >
       <xsl:param name="qtty"/>
       <xsl:if test="$qtty &gt; 1">
		<xsl:call-template name="element" >
	       <xsl:with-param name="qtty" select="$qtty - 1"/>
		</xsl:call-template>
       </xsl:if>
		<xsl:choose>
			<xsl:when test="'${barcodeFormat}' = 'qrcode'">
				   <xsl:call-template name="cardQR">
				       <xsl:with-param name="code" select="CODE"/>
				   </xsl:call-template>
			</xsl:when>
			<xsl:otherwise>
				   <xsl:call-template name="card">
				       <xsl:with-param name="code" select="CODE"/>
				   </xsl:call-template>
			</xsl:otherwise>
    	</xsl:choose>
	</xsl:template>

	<xsl:template name="card">
       <xsl:param name="code"/>
			<fo:table table-layout="fixed">
				<fo:table-column column-width="5cm"/>
				<fo:table-body>
					<fo:table-row>
						<fo:table-cell height="5.14cm"  >
						    <fo:block height="7mm" />
							<fo:block text-indent="15mm" space-before="4mm" font-family="Courier" font-size="10pt" text-align="center" >
                        <xsl:if test="contains('${TableName}','BOITE')">
                            ${tr.Box}
                        </xsl:if>
                        <xsl:if test="contains('${TableName}','DOCUMENT')">
   							${tr.ARCHIVES_FLD_DOC}
                        </xsl:if>
                        </fo:block>
							<fo:block text-indent="7mm" space-before="4mm" space-after="2mm" height="19mm" >
								<fo:instream-foreign-object>
										<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns" message = "{$code}">
											<barcode:${barcodeFormat}>
												<barcode:module-width>0.26mm</barcode:module-width>
												<barcode:wide-factor>3</barcode:wide-factor>
												<barcode:height>12mm</barcode:height>
											    <barcode:checksum>add</barcode:checksum>
												<barcode:quiet-zone enabled="true">9mm</barcode:quiet-zone>
												<barcode:human-readable>none</barcode:human-readable>
 												</barcode:${barcodeFormat}>
										</barcode:barcode>
								</fo:instream-foreign-object>

							</fo:block>

							<fo:block  space-before="2mm" space-after="3mm" text-indent="20mm" font-family="Courier" font-size="22pt" font-weight="bold" white-space-collapse="false" >
							  <xsl:value-of select="$code"/>
							</fo:block>
							<fo:block space-after="4mm" font-family="Courier" font-size="6pt" text-align="center" >everteam.archive</fo:block>
						</fo:table-cell>
					</fo:table-row>
				</fo:table-body>
			</fo:table>
	</xsl:template>

	<xsl:template name="cardQR">
       <xsl:param name="code"/>

			<fo:table table-layout="fixed">
				<fo:table-column column-width="2.1cm"/>
				<fo:table-column column-width="3.9cm"/>
				<fo:table-body>
					<fo:table-row>
						<fo:table-cell height="2.7cm" ><!--  height="10.93cm"  -->

							<fo:block space-before="1mm" space-after="2mm" height="19mm"  >
								<fo:instream-foreign-object>
									<bc:barcode xmlns:bc="http://barcode4j.krysalis.org/ns"
										message="{$code}">
										<bc:qr>
											<bc:module-width>0.8mm</bc:module-width>
											<bc:ec-level>L</bc:ec-level>
										</bc:qr>
									</bc:barcode>
								</fo:instream-foreign-object>
							</fo:block>
						</fo:table-cell>
						<fo:table-cell>
							<fo:block text-indent="2mm" space-before="2mm" font-family="Courier" font-size="10pt" text-align="center" >
	                        <xsl:if test="contains('${TableName}','BOITE')">
	                            ${tr.Box}
	                        </xsl:if>
	                        <xsl:if test="contains('${TableName}','DOCUMENT')">
	                            ${tr.ARCHIVES_FLD_DOC}
	                        </xsl:if>
	                        </fo:block>
							<fo:block  space-before="2mm" space-after="1mm" font-family="Courier" font-size="16pt" font-weight="bold" white-space-collapse="false" >
							  <xsl:value-of select="$code"/>
							</fo:block>
							<fo:block space-after="4mm" font-family="Courier" font-size="6pt" text-align="right" vertical-align="middle" >
								   Ever Team <fo:external-graphic scaling="uniform" content-width="1cm" content-height="0.5cm" src="images/logo/app_ESArchivesRM.gif" />
							</fo:block>

						</fo:table-cell>
					</fo:table-row>
				</fo:table-body>
			</fo:table>

	</xsl:template>


</xsl:stylesheet>
