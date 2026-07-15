<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
      xmlns:fo="http://www.w3.org/1999/XSL/Format" >
<!-- Version : $Revision: 1.4.2.1 $ -->
<!--
<?xml version="1.0"?>
<params>
 
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE_A_DETRUIRE</TableName>
	<rs>boites</rs>
	<MaxRows>100000</MaxRows>
    <command>select BT_KEY,BT_ELIM_DATE_DESI,BT_ELIM_DATE,BT_LIBELLE,BT_CODE,BT_EXTERNE_CODE,XT_KEY,VE_KEY from BOITE_A_DETRUIRE where BT_KEY in ( ${boiteKeys}) order by BT_CODE</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>EXTERNE</TableName>
    <rs>externes</rs>
	<MaxRows>100000</MaxRows>
    <command>select * from EXTERNE where XT_KEY in (select distinct(XT_KEY) from BOITE_A_DETRUIRE where BT_KEY in ( ${boiteKeys})) order by XT_CODE</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
    <rs>sites</rs>
	<MaxRows>100000</MaxRows>
    <command>select LOC_KEY, LOC_CODE from STLOCATION where LOC_PARENT is null</command>
  </param>
</params>
-->
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>

	<xsl:template match="root">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4"
				                       page-height="29.7cm"
				                       page-width="21cm"
				                       margin-top="2cm"
				                       margin-bottom="2cm"
				                       margin-left="1.5cm"
				                       margin-right="1.5cm">
	<fo:region-body></fo:region-body>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">

					     <xsl:apply-templates select="externes" />
					     <xsl:if test="count(externes/record) = 0">
                               <fo:block font-size="16pt" text-align="center">
                               ${tr.NoOutsourcedItemsSelected}
                               </fo:block>

					     </xsl:if>

				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>


	<xsl:template match="externes" >
					     <xsl:apply-templates select="record" />
	</xsl:template>


	<xsl:template match="record" >
	        <xsl:variable name="curexterne" select="XT_KEY" />

	        <xsl:if test="position() > 1">
	            <fo:block font-size="10pt" break-before="page" text-align="center" />
	        </xsl:if>


		   <fo:table table-layout="fixed" >
		   <fo:table-column column-width="6cm"/>
		   <fo:table-column column-width="12cm"/>
		   <fo:table-body>
				<fo:table-row>
					<fo:table-cell>
						<fo:block  width="5cm">
							<fo:external-graphic src="images/logo/app_ESArchivesRM.gif" content-width="5cm" />
						</fo:block>
					</fo:table-cell>
					<fo:table-cell>
				       <fo:block space-before="1cm" font-size="16pt" text-align="center" font-weight="700" >
				         ${tr.RequestDisposalBoxesFolders}
				       </fo:block>
				       <fo:block font-size="16pt" text-align="center" font-weight="700" >
			            <fo:inline font-weight="400" space-start="2cm">${tr.StoredBy} </fo:inline> <xsl:value-of select="concat(XT_LIBELLE, ' (', XT_CODE, ')')"/>
				       </fo:block>
					       <fo:block space-before="2cm" font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_LIBELLE"/>
					       </fo:block>
					       <fo:block  font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_RUE"/>&#160;
					       </fo:block>
					       <fo:block  font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_LOCALITE"/>&#160;
					       </fo:block>
					       <fo:block  font-size="14pt" space-after="2cm" text-align="center" >
				              <xsl:value-of select="concat(XT_CP, ' ', XT_VILLE)"/>&#160;
					       </fo:block>
					</fo:table-cell>
				</fo:table-row>
		   </fo:table-body>
		   </fo:table>






		   <fo:table table-layout="fixed" >
		   <fo:table-column column-width="2cm"/>
		   <fo:table-column column-width="5cm"/>
		   <fo:table-column column-width="2cm"/>
		   <fo:table-column column-width="5cm"/>
		   <fo:table-column column-width="2cm"/>
		   <fo:table-body>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell number-columns-spanned="3" >
		               <fo:block font-size="10pt" text-align="start" >
		               &#160;&#160;&#160;&#160;<fo:inline font-weight="700" space-start="2cm"></fo:inline>${tr.DocumentListsBoxesFoldersToDestroy}
		               </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell number-columns-spanned="3" >
		               <fo:block font-size="10pt" text-align="start" >
		               &#160;&#160;&#160;&#160;<fo:inline font-weight="700" space-start="2cm"></fo:inline>${tr.IfItemsUnableToDisposeOfCrossOutBarcode}
		               </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell height="5mm" number-columns-spanned="3"><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell >
		               <fo:block font-size="10pt" text-align="start" font-weight="700" number-columns-spanned="2">${tr.BoxFolderDisposedOf_} </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell >
		               <fo:block font-size="10pt" text-align="start" font-weight="700" number-columns-spanned="2">${tr.BoxFolderNotDisposedOf_} </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell >
						<fo:block  width="5cm">
							<fo:external-graphic content-width="5cm" src="apps/ARCHIVES/images/core_ui/impression/codeBarreKo.gif" />
						</fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell >
						<fo:block  width="5cm">
							<fo:external-graphic content-width="5cm" src="apps/ARCHIVES/images/core_ui/impression/codeBarreOk.gif" />
						</fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
		   </fo:table-body>
		   </fo:table>



		    <fo:block font-size="10pt" space-after="1cm" text-align="center" />


				<fo:table table-layout="fixed" >
				<fo:table-column column-width="5cm"/>
				<fo:table-column column-width="7cm"/>
				<fo:table-column column-width="6cm"/>
				<fo:table-body>
								<fo:table-row>
									<fo:table-cell number-columns-spanned="3" >
						               <fo:block text-indent="15mm"  font-size="13pt" text-align="center" font-weight="700" >
						               ${tr.BoxFolderList}
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row>
									<fo:table-cell number-columns-spanned="3" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >
						                 ________________________________________________________________________
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row>
									<fo:table-cell number-columns-spanned="3" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >

						               </fo:block>
									</fo:table-cell>
								</fo:table-row>
					     <xsl:for-each select="/root/boites/record[XT_KEY = $curexterne]" >

								<fo:table-row keep-together="always">
									<fo:table-cell height="1.5cm" >
						               <fo:block  keep-together.within-page="always" space-before="1mm" space-end="15mm" font-size="12pt" font-weight="700" text-align="start">
						                 <xsl:if test="BT_ELIM_DATE_DESI != ''">
						                 <xsl:value-of select="concat (BT_CODE , ' ${tr.DisposalOn}  ', BT_ELIM_DATE_DESI)"/>
						                 </xsl:if>
						                 <xsl:if test="BT_ELIM_DATE_DESI = ''">
    					                 <xsl:value-of select="concat (BT_CODE , ' ${tr.DisposalOn}  ', BT_ELIM_DATE)"/>
						                 </xsl:if>
						               </fo:block>
						               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="8pt" text-align="start">
						                 <xsl:value-of select="BT_LIBELLE"/>
						               </fo:block>
									</fo:table-cell>
									<fo:table-cell>

						               <fo:block keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
						    				<fo:instream-foreign-object >
						    						<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns"
													    message="{BT_CODE}" orientation="0">
						    							<barcode:code39>
						    								<barcode:module-width>0.24mm</barcode:module-width>
						    								<barcode:wide-factor>3</barcode:wide-factor>
						    								<barcode:height>11mm</barcode:height>
						    							    <barcode:checksum>add</barcode:checksum>
						    								<barcode:quiet-zone enabled="true">9mm</barcode:quiet-zone>
						    								<barcode:human-readable>top</barcode:human-readable>
						    							</barcode:code39>
						    						</barcode:barcode>
						    				</fo:instream-foreign-object>
						               </fo:block>
									</fo:table-cell>
									<fo:table-cell>
						               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
                                           <fo:block text-align="center" font-size="6pt">
                                              <fo:inline text-decoration="underline">${tr.YourStorageReference} </fo:inline>
							               </fo:block>
	                                       <fo:block space-before="3mm" text-align="center" font-size="12pt" font-weight="700">
	                                          <xsl:value-of select="BT_EXTERNE_CODE"/>
	                                       </fo:block>
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>




								<fo:table-row>
									<fo:table-cell number-columns-spanned="2" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >
						                 ________________________________________________________________________
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>

					     </xsl:for-each>
					     <xsl:for-each select="/root/documents/record[XT_KEY = $curexterne]" >

								<fo:table-row keep-together="always">
									<fo:table-cell height="1.5cm" >
						               <fo:block  keep-together.within-page="always" space-before="1mm" space-end="15mm" font-size="12pt" font-weight="700" text-align="start">
						                 <xsl:value-of select="concat (DC_CODE , '  ', substring-after(substring-after(DC_ELIM_DATE,'/'),'/'))"/>
						               </fo:block>
						               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
						                 <xsl:value-of select="DC_LIBELLE"/>
						               </fo:block>
									</fo:table-cell>
									<fo:table-cell>

									   <fo:block> </fo:block>

									   <fo:block keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
						    				<fo:instream-foreign-object >
						    						<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns"
													    message="{DC_CODE}" orientation="0">
						    							<barcode:code39>
						    								<barcode:module-width>0.24mm</barcode:module-width>
						    								<barcode:wide-factor>3</barcode:wide-factor>
						    								<barcode:height>11mm</barcode:height>
						    							    <barcode:checksum>add</barcode:checksum>
						    								<barcode:quiet-zone enabled="true">9mm</barcode:quiet-zone>
						    								<barcode:human-readable>top</barcode:human-readable>
						    							</barcode:code39>
						    						</barcode:barcode>
						    				</fo:instream-foreign-object>
						               </fo:block>
									</fo:table-cell>
									<fo:table-cell>
						               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
                                           <fo:block text-align="center" font-size="6pt">
                                              <fo:inline text-decoration="underline">${tr.YourStorageReference} </fo:inline>
							               </fo:block>
	                                       <fo:block space-before="3mm" text-align="center" font-size="12pt" font-weight="700">
	                                          <xsl:value-of select="DC_EXTERNE_CODE"/>
	                                       </fo:block>
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>

								<fo:table-row>
									<fo:table-cell number-columns-spanned="2" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >
						                 ________________________________________________________________________
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>

					     </xsl:for-each>
				</fo:table-body>
				</fo:table>
		    <fo:block font-size="10pt" text-align="center" />


	</xsl:template>



</xsl:stylesheet>
