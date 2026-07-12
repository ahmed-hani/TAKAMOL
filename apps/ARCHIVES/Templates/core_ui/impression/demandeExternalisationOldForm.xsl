<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"  >
<!-- Version : $Revision$ -->
<!--
<params>
  <param>
    <DBName></DBName>
    <TableName>CSUSER</TableName>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <Where></Where>
    <generic>yes</generic>
    <rs>user</rs>
    <MaxRows>100</MaxRows>
    <Count>no</Count>
    <FieldDescType>FieldDesc2</FieldDescType>
    <command>select * from CSUSER where USERCODE = '${se.usercode}'</command>
    <LinkType>both</LinkType>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE</TableName>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <Where></Where>
    <generic>yes</generic>
    <rs>boites</rs>
    <MaxRows>100000</MaxRows>
    <Count>no</Count>
    <FieldDescType>FieldDesc2</FieldDescType>
<if ! keyExterne>
    <command>select BT_KEY,BT_CODE,BT_LIBELLE, XT_KEY from BOITE where BT_EXTERNE_ETAT = 5 order by BT_KEY</command>
<else>
    <command>select BT_KEY,BT_CODE,BT_LIBELLE, XT_KEY from BOITE where XT_KEY = ${keyExterne} and BT_EXTERNE_ETAT = 5 order by BT_KEY</command>
</if>
    <LinkType>both</LinkType>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>DOSSIER</TableName>
    <DBTable>DOCUMENT</DBTable>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <Where></Where>
    <generic>yes</generic>
    <rs>docs</rs>
    <MaxRows>100000</MaxRows>
    <Count>no</Count>
    <FieldDescType>FieldDesc2</FieldDescType>
<if ! keyExterne>
    <command>select DC_KEY,DC_CODE,DC_LIBELLE, XT_KEY from DOCUMENT where DC_EXTERNE_ETAT = 5 and DOC_DC_KEY is null and BT_KEY is null  order by DC_KEY</command>
<else>
    <command>select DC_KEY,DC_CODE,DC_LIBELLE, XT_KEY from DOCUMENT where XT_KEY = ${keyExterne} and DC_EXTERNE_ETAT = 5 and DOC_DC_KEY is null and BT_KEY is null  order by DC_KEY</command>
</if>
    <LinkType>both</LinkType>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>EXTERNE</TableName>
    <DBTable>EXTERNE</DBTable>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <Where></Where>
    <generic>yes</generic>
    <rs>externes</rs>
    <Count>no</Count>
    <FieldDescType>FieldDesc2</FieldDescType>
    <command>select * from EXTERNE order by XT_CODE</command>
    <LinkType>both</LinkType>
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
				                       margin-top="1cm" 
				                       margin-bottom="1cm" 
				                       margin-left="0.7cm" 
				                       margin-right="0.7cm">
	<fo:region-body></fo:region-body>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">

					     <xsl:apply-templates select="externes" />

				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	
	
	<xsl:template match="externes" >
					     <xsl:apply-templates select="record" />
	</xsl:template>
	
	
	<xsl:template match="record" >
	        <xsl:variable name="curservice" select="XT_KEY" />
	        <xsl:variable name="nbboites" select="count(/root/boites/record[XT_KEY/@keys = $curservice])" />
	        <xsl:variable name="nbdocs" select="count(/root/docs/record[XT_KEY/@keys = $curservice])" />

	        <xsl:if test="($nbdocs > 0) or ($nbboites > 0)">

		        <xsl:if test="position() > 1">
		            <fo:block font-size="10pt" break-before="page" text-align="center" />
		        </xsl:if>
		        
		        
			   <fo:table table-layout="fixed" >
			   <fo:table-column column-width="6.8cm"/>
			   <fo:table-column column-width="12.8cm"/>
			   <fo:table-body>
					<fo:table-row>
						<fo:table-cell>
                           <fo:block  width="5cm">
                              <fo:external-graphic src="images/logo/app_ESArchivesRM.gif" content-width="5cm"/> 
                           </fo:block>
						</fo:table-cell>
						<fo:table-cell>
					       <fo:block space-before="1cm" font-size="16pt" text-align="center" font-weight="700" >
					         ${tr.BoxFolderOutsourcing}
					       </fo:block>
					       <fo:block space-before="2cm" font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_LIBELLE"/>
					       </fo:block>
					       <fo:block  font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_RUE"/>
					       </fo:block>
					       <fo:block  font-size="14pt" text-align="center" >
				              <xsl:value-of select="XT_LOCALITE"/>
					       </fo:block>
					       <fo:block  font-size="14pt" space-after="2cm" text-align="center" >
				              <xsl:value-of select="concat(XT_CP, ' ', XT_VILLE)"/>
					       </fo:block>
						</fo:table-cell>
					</fo:table-row>
			   </fo:table-body>
			   </fo:table>
			
			
	
	
			   <fo:table table-layout="fixed" >
			   <fo:table-column column-width="1.8cm"/>
			   <fo:table-column column-width="7cm"/>
			   <fo:table-column column-width="2cm"/>
			   <fo:table-column column-width="7cm"/>
			   <fo:table-column column-width="1.8cm"/>
			   <fo:table-body>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="3" ><!--border="solid" border-width="0.1mm"-->
			               <fo:block font-size="10pt" text-align="start" >
			                   <fo:inline font-weight="700" space-start="1cm"></fo:inline>${tr.DocumentListsBoxesFoldersWishYouToStore}
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="3" ><!--border="solid" border-width="0.1mm"-->
			               <fo:block font-size="10pt" text-align="start" >
			                   <fo:inline font-weight="700" space-start="1cm"></fo:inline>${tr.ContainsDescriptionBoxesFoldersWithSystemReferences}
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="3" ><!--border="solid" border-width="0.1mm"-->
			               <fo:block font-size="10pt" text-align="start" >
			                   <fo:inline font-weight="700" space-start="1cm"></fo:inline>${tr.PleaseReturnDocumentToConfirmWithStorageReferencesInThirdColumn}
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="3" ><!--border="solid" border-width="0.1mm"-->
			               <fo:block font-size="10pt" text-align="start" >
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="2" >
			               <fo:block space-before="0.5cm" font-size="10pt" text-align="start" >
			                  <fo:inline font-weight="700" space-start="1cm"></fo:inline>${tr.ThanksInAdvance}
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell number-columns-spanned="2" ><fo:block/></fo:table-cell>
						<fo:table-cell >
			               <fo:block space-before="0.5cm" font-size="10pt" text-align="start" >
			                  <xsl:value-of select="concat( /root/user//FIRSTNAME, ' ', /root/user//LASTNAME)"/> 
			               </fo:block>
						</fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell height="5mm" number-columns-spanned="3" ><fo:block/></fo:table-cell>
						<fo:table-cell><fo:block/></fo:table-cell>
					</fo:table-row>
			   </fo:table-body>
			   </fo:table>
		
	
			
			    <fo:block font-size="10pt" space-after="1cm" text-align="center" />
			
					<fo:table table-layout="fixed" >
					<fo:table-column column-width="7.6cm"/>
					<fo:table-column column-width="5.9cm"/>
					<fo:table-column column-width="2.9cm"/>
					<fo:table-body>
									<fo:table-row>
										<fo:table-cell number-columns-spanned="3" >
							               <fo:block space-after="1cm" font-size="13pt" text-align="center" font-weight="700" >
							               ${tr.BoxFolderList}
							               </fo:block>
										</fo:table-cell>
									</fo:table-row>

						     <xsl:for-each select="/root/boites/record[XT_KEY/@keys = $curservice]">
			                    
									<fo:table-row keep-together="always" > 
										<fo:table-cell height="1.5cm"  border-left="1 dotted #000000"  border-top="1 dotted #000000" border-bottom="1 dotted #000000" >
							               <fo:block  keep-together.within-page="always" space-before="1mm" space-end="15mm" font-size="12pt" font-weight="700" text-align="start">
							                 <xsl:value-of select="concat (BT_CODE , '  ', substring-after(substring-after(BT_ELIM_DATE,'/'),'/'))"/>
							               </fo:block>
							               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
							                 <xsl:value-of select="BT_LIBELLE"/>
							               </fo:block>
										</fo:table-cell>
										<fo:table-cell border-top="1 dotted #000000" border-bottom="1 dotted #000000" >
							               <fo:block keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
							    				<fo:instream-foreign-object>
<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns" message="{BT_CODE}" orientation="0">
							    							<barcode:code39>	
							    								<barcode:module-width>0.20mm</barcode:module-width>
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
										<fo:table-cell border="1 dotted #000000" >
                                       <fo:block text-align="center" font-size="6pt"> 
                                    <fo:inline text-decoration="underline">${tr.YourStorageReference}</fo:inline>
							               </fo:block>
										</fo:table-cell>
									</fo:table-row>
									
						     </xsl:for-each>
						     
						     <xsl:for-each select="/root/docs/record[XT_KEY = $curservice]" >
			                    
									<fo:table-row keep-together="always">
										<fo:table-cell height="1.5cm"  border-left="1 dotted #000000"  border-top="1 dotted #000000" border-bottom="1 dotted #000000" >
							               <fo:block  keep-together.within-page="always" space-before="1mm" space-end="15mm" font-size="12pt" font-weight="700" text-align="start">
							                 <xsl:value-of select="concat (DC_CODE , '  ', substring-after(substring-after(DC_ELIM_DATE,'/'),'/'))"/>
							               </fo:block>
							               <fo:block  keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
							                 <xsl:value-of select="DC_LIBELLE"/>
							               </fo:block>
										</fo:table-cell>
										<fo:table-cell border-top="1 dotted #000000" border-bottom="1 dotted #000000" >
							               <fo:block keep-together.within-page="always" space-before="1mm" font-size="10pt" text-align="start">
							    				<fo:instream-foreign-object>
<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns" message="{DC_CODE}" orientation="0">
							    							<barcode:code39>	
							    								<barcode:module-width>0.20mm</barcode:module-width>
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
										<fo:table-cell border="1 dotted #000000" >
                                       <fo:block text-align="center" font-size="6pt"> 
                                    		<fo:inline text-decoration="underline">${tr.YourStorageReference}</fo:inline>
							               </fo:block>
										</fo:table-cell>
									</fo:table-row>
									
			
						     </xsl:for-each>
					</fo:table-body>
					</fo:table>
			    <fo:block font-size="10pt" text-align="center" />
			
	        </xsl:if>

	</xsl:template>



</xsl:stylesheet>
