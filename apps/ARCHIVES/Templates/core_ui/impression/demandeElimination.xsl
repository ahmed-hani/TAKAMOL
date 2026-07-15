<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" 
      xmlns:fo="http://www.w3.org/1999/XSL/Format" >
<!-- Version : $Revision$ -->
<!--
<?xml version="1.0"?>
<params>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>CHRONO_ELIMINATION</TableName>
	<rs>versement</rs>
    <command>select * from CHRONO_ELIMINATION where CE_KEY in (${ceKey})</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE</TableName>
	<rs>boites</rs>
	<MaxRows>100000</MaxRows>
    <command>select BT_KEY,BT_DATEDEBUT,BT_DATEFIN,BT_LIBELLE,BT_CODE,SER_SER_KEY,SER_KEY,VE_KEY from BOITE where CE_KEY in ( ${ceKey}) order by BT_CODE</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>DOCUMENT</TableName>
	<rs>documents</rs>
	<MaxRows>100000</MaxRows>
    <command>select DC_KEY,DC_DATEDEBUT,DC_DATEFIN,DC_LIBELLE,DC_CODE,SER_SER_KEY,SER_KEY,VE_KEY from DOCUMENT where CE_KEY in ( ${ceKey}) and DOC_DC_KEY is null and BT_KEY is null order by DC_CODE</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>SERVICE</TableName>
    <rs>services</rs>
	<MaxRows>100000</MaxRows>
    <command>select * from SERVICE where SER_KEY in (select distinct(SER_SER_KEY) from BOITE where CE_KEY in ( ${ceKey}) ) or SER_KEY in (select distinct(SER_SER_KEY) from DOCUMENT where CE_KEY in ( ${ceKey})  and DOC_DC_KEY is null and BT_KEY is null )  order by SER_SITE</command>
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
						<xsl:if test="not(services)">
							<fo:block font-size="16pt">${tr.Error}</fo:block>
							<fo:block>${tr.CannotFoundServices}</fo:block>
							<fo:block>
								${tr.youShouldVerifyThat} :
						
								<fo:list-block>
						
									<fo:list-item>
										<fo:list-item-label>
											<fo:block>-</fo:block>
										</fo:list-item-label>
										<fo:list-item-body>
											<fo:block margin-left="5mm">${tr.yourDisposalRequestIsntEmpty}
											</fo:block>
										</fo:list-item-body>
									</fo:list-item>
						
									<fo:list-item>
										<fo:list-item-label>
											<fo:block>-</fo:block>
										</fo:list-item-label>
										<fo:list-item-body>
											<fo:block margin-left="5mm">${tr.yourDisposalRequestElementsAreValidated}
											</fo:block>
										</fo:list-item-body>
									</fo:list-item>
						
								</fo:list-block>
							</fo:block>
						</xsl:if>
					     <xsl:apply-templates select="services" />

				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	
	
	<xsl:template match="services" >
					     <xsl:apply-templates select="record" />
	</xsl:template>
	
	
	<xsl:template match="record" >
	        <xsl:variable name="curservice" select="SER_KEY" />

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
			            <fo:inline font-weight="400" space-start="2cm">${tr.BelongingTo} </fo:inline> <xsl:value-of select="concat(SER_LIBELLE, ' (', SER_CODE, ')')"/>
				       </fo:block>
				       <fo:block space-after="0.5cm" font-size="10pt" text-align="center" >
			            ${tr.site_} <fo:inline font-weight="700"><xsl:value-of select="/root/sites/record[LOC_KEY = current()/SER_SITE]/LOC_CODE"/></fo:inline>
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
		               &#160;&#160;&#160;&#160;<fo:inline font-weight="700" space-start="2cm"></fo:inline>${tr.DocumentListsYourBoxesFoldersSubmittedForDisposal}
		               </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell number-columns-spanned="3" >
		               <fo:block font-size="10pt" text-align="start" >
		               &#160;&#160;&#160;&#160;<fo:inline font-weight="700" space-start="2cm"></fo:inline>${tr.IfItemsWishToKeepCrossOutBarcode}
		               </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
				</fo:table-row>
				<fo:table-row>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell number-columns-spanned="3" >
		               <fo:block font-size="10pt" text-align="start" >
		               &#160;&#160;&#160;&#160;<fo:inline font-weight="700" space-start="2cm"></fo:inline>${tr.CorrespondingBoxFolderNotDisposedOf}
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
		               <fo:block font-size="10pt" text-align="start" font-weight="700" number-columns-spanned="2">${tr.ToKeepBoxOrFolder_} </fo:block>
					</fo:table-cell>
					<fo:table-cell><fo:block> </fo:block></fo:table-cell>
					<fo:table-cell >
		               <fo:block font-size="10pt" text-align="start" font-weight="700" number-columns-spanned="2">${tr.ToAuthorizeDestructionBoxFolder_} </fo:block>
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
				<fo:table-column column-width="11cm"/>
				<fo:table-column column-width="7cm"/>
				<fo:table-body>
								<fo:table-row>
									<fo:table-cell number-columns-spanned="2" >
						               <fo:block text-indent="15mm"  font-size="13pt" text-align="center" font-weight="700" >
						               ${tr.BoxFolderList}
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
								<fo:table-row>
									<fo:table-cell number-columns-spanned="2" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >
						                 
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>
					     <xsl:for-each select="/root/boites/record[SER_SER_KEY = $curservice]" >
		                    
								<fo:table-row keep-together="always">
									<fo:table-cell height="1.5cm" >
						               <fo:block  keep-together.within-page="always" space-before="1mm" space-end="15mm" font-size="12pt" font-weight="700" text-align="start">
						                 <xsl:value-of select="concat (BT_CODE , '  ', substring-after(substring-after(BT_ELIM_DATE,'/'),'/'))"/>
						               </fo:block>
						               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
						                 <xsl:value-of select="BT_LIBELLE"/>
						               </fo:block>
									</fo:table-cell>
									<fo:table-cell>
									
									<fo:block> </fo:block>
									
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
								</fo:table-row>
								
								
								

								<fo:table-row>
									<fo:table-cell number-columns-spanned="2" >
						               <fo:block text-indent="15mm" font-size="10pt" text-align="center" >
						                 ________________________________________________________________________
						               </fo:block>
									</fo:table-cell>
								</fo:table-row>
		
					     </xsl:for-each>
					     <xsl:for-each select="/root/documents/record[SER_SER_KEY = $curservice]" >
		                    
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
