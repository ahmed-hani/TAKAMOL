<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:barcode="org.krysalis.barcode.xalan.BarcodeExt" extension-element-prefixes="barcode">
<!-- Version : $Revision$ -->
<!--
<?xml version="1.0"?>
<params>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>PRET_ELEM</TableName>
		<rs>pelems</rs>
		<MaxRows>100000</MaxRows>
    <command>select * from PRET_ELEM where PEL_KEY in (${pelemKey})</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>PRET_ELEM</TableName>
		<rs>boites</rs>
		<MaxRows>100000</MaxRows>
    <command>
	select BT_KEY, BT_CODE, BT_LOCAT, BT_SITE, BT_LIBELLE from BOITE where BT_KEY in (
select distinct(PEL_ELEM_KEY) from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'BOITE')
</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>PRET_ELEM</TableName>
		<rs>documents</rs>
		<MaxRows>100000</MaxRows>
    <command>select DC_KEY, DC_CODE, DC_LOCAT, DC_SITE, BT_KEY, DC_LIBELLE from DOCUMENT where DC_KEY in (
select distinct(PEL_ELEM_KEY) from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'DOCUMENT')</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>PRET_ELEM</TableName>
		<rs>docsB</rs>
		<MaxRows>100000</MaxRows>
    <command>select BT_KEY, BT_CODE, BT_LOCAT, BT_SITE, BT_LIBELLE from BOITE where BT_KEY in (
                                                   select distinct(BT_KEY) from DOCUMENT where DC_KEY in (select  distinct(PEL_ELEM_KEY)  from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'DOCUMENT'))</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>sites</rs>
		<MaxRows>100000</MaxRows>
    <command>select LOC_KEY, LOC_CODE from STLOCATION where LOC_PARENT is null
    </command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>locationsBD</rs>
		<MaxRows>100000</MaxRows>
    <command>select LOC_KEY, LOC_CODE from STLOCATION where LOC_KEY in (select distinct(BT_LOCAT) from BOITE where BT_KEY in (
	select distinct(BT_KEY) from DOCUMENT where DC_KEY in (select  distinct(PEL_ELEM_KEY)  from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'DOCUMENT')
	))</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>locationsB</rs>
		<MaxRows>100000</MaxRows>
    <command>select LOC_KEY, LOC_CODE from STLOCATION where LOC_KEY in (select distinct(BT_LOCAT) from BOITE where BT_KEY in (
	select distinct(PEL_ELEM_KEY) from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'BOITE'
	))</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>locationsD</rs>
		<MaxRows>100000</MaxRows>
    <command>select LOC_KEY, LOC_CODE from STLOCATION where LOC_KEY in (select distinct(DC_LOCAT) from DOCUMENT where DC_KEY in (
	select distinct(PEL_ELEM_KEY) from PRET_ELEM where PEL_KEY in (${pelemKey}) AND PEL_ELEM_TABLE = 'DOCUMENT')
	)</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>PRET</TableName>
		<rs>prets</rs>
		<MaxRows>100000</MaxRows>
    <command>select *  from PRET where PRE_KEY in ( select distinct (PRE_KEY) FROM PRET_ELEM where PEL_KEY in (${pelemKey}))</command><ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>SERVICE</TableName>
		<rs>service</rs>
		<MaxRows>10</MaxRows>
    <command>select SER_KEY, SER_SER_KEY, SER_LIBELLE FROM SERVICE
               WHERE SER_KEY in (select SER_KEY from PRET
                  where PRE_KEY in (
                    select distinct (PRE_KEY) FROM PRET_ELEM where PEL_KEY in (${pelemKey})
                  )
              )
    </command><ApplySQLFilter>false</ApplySQLFilter>
  </param>

</params>



-->
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>

	<xsl:template match="/root">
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

					     <!--xsl:apply-templates select="boites/record" /-->
					     <xsl:apply-templates select="pelems/record" />

				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>


	<!--xsl:template match="boites/record" >

	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
	                   <xsl:value-of select="BT_CODE"/>
	               </fo:block>
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
	                   <xsl:value-of select="BT_LOCAT"/>
	               </fo:block>
                  <xsl:variable name="site" select="BT_LOCAT"/>
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
                      ffff<xsl:value-of select="//locations/record[LOC_KEY = $site]/LOC_CODE"/>
	               </fo:block>
	</xsl:template-->






	<xsl:template match="pelems/record" >

        <xsl:if test="position() > 1">
            <fo:block break-before="page"  />
        </xsl:if>


		<fo:table table-layout="fixed" >
		<fo:table-column column-width="18cm"/>
		<fo:table-body>
			<fo:table-row>
				<fo:table-cell height="14.8cm" >
				    <fo:block  width="5cm">
                       <fo:external-graphic src="apps/ARCHIVES/images/core_ui/frameset/header_logo.gif" content-width="5cm"/>
                    </fo:block>
               <fo:block space-after="1cm" font-size="18pt" text-align="center" font-weight="700" text-decoration="underline" >
                 ${tr.DUMMY_sheet}
               </fo:block>
               <xsl:call-template name="demi-page">
                  <xsl:with-param name="curElem" select="."/>
               </xsl:call-template>
				</fo:table-cell>
			</fo:table-row>
			<fo:table-row>
				<fo:table-cell height="10.8cm" >
			    <fo:block  width="5cm">
                       <fo:external-graphic src="apps/ARCHIVES/images/core_ui/frameset/header_logo.gif" content-width="5cm"/>
                </fo:block>
               <fo:block space-after="1cm" font-size="18pt" text-align="center" font-weight="700" text-decoration="underline" >
                 ${tr.TRACKER_sheet}
               </fo:block>
               <xsl:call-template name="demi-page">
                  <xsl:with-param name="curElem" select="."/>
               </xsl:call-template>
				</fo:table-cell>
			</fo:table-row>
  	       </fo:table-body>
  	       </fo:table>







	</xsl:template>

	<xsl:template name="demi-page" >
    <xsl:param name="curElem" />

		<fo:table table-layout="fixed" >
		<fo:table-column column-width="4cm"/>
		<fo:table-column column-width="7cm"/>
		<fo:table-column column-width="7cm"/>
		<fo:table-body>

        <xsl:if test="PEL_ELEM_TABLE = 'BOITE'">
			<fo:table-row>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start"  >${tr.BoxReference}</fo:block>
				</fo:table-cell>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
	                   <xsl:value-of select="current()/PEL_ELEM_CODE"/>
	               </fo:block>
				</fo:table-cell>
			</fo:table-row>
        </xsl:if>
        <xsl:if test="PEL_ELEM_TABLE = 'DOCUMENT'">
			<fo:table-row>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start"  >${tr.DocumentReference}</fo:block>
				</fo:table-cell>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
	                   <xsl:value-of select="current()/PEL_ELEM_CODE"/>
	               </fo:block>
				</fo:table-cell>
			</fo:table-row>
        </xsl:if>

			<fo:table-row>
				<fo:table-cell>
    				<fo:block space-before="1cm" />
				</fo:table-cell>
			</fo:table-row>


			<fo:table-row>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" text-decoration="underline"  >${tr.Requester}</fo:block>
				</fo:table-cell>
			</fo:table-row>


			<fo:table-row>
				<fo:table-cell >
	               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Name}</fo:block>
				</fo:table-cell>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" ><xsl:value-of select="//prets/record[PRE_KEY = current()/PRE_KEY]/PRE_CREUSER"/></fo:block>
				</fo:table-cell>
				<fo:table-cell number-rows-spanned="5" >
	               <fo:block text-indent="9mm" space-after="3mm" font-size="10pt" text-align="start" ><xsl:value-of select="PEL_ELEM_CODE"/></fo:block>
	               <fo:block text-align="center" font-weight="700" >
						<fo:instream-foreign-object >
								<barcode:barcode xmlns:barcode="http://barcode4j.krysalis.org/ns"
									message="{PEL_ELEM_CODE}" orientation="0">
									<barcode:code39>
										<barcode:module-width>0.26mm</barcode:module-width>
										<barcode:wide-factor>3</barcode:wide-factor>
										<barcode:height>10mm</barcode:height>
										<barcode:checksum>add</barcode:checksum>
										<barcode:quiet-zone enabled="true">9mm</barcode:quiet-zone>
										<barcode:human-readable>none</barcode:human-readable>
									</barcode:code39>
								</barcode:barcode>
						</fo:instream-foreign-object>
                    </fo:block>
				</fo:table-cell>
			</fo:table-row>


			<fo:table-row>
				<fo:table-cell ><!--Service-->
	               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Department}</fo:block>
				</fo:table-cell>
				<fo:table-cell >
    	     <xsl:for-each select="//service/record" >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
                  <xsl:value-of select="SER_LIBELLE"/>
                 </fo:block>
    	     </xsl:for-each>
				</fo:table-cell>
			</fo:table-row>




      <!-- / ligne vide de separation -->
      <fo:table-row height="5mm">
        <fo:table-cell><fo:block/></fo:table-cell>
      </fo:table-row>


			<fo:table-row>
				<fo:table-cell ><!--Localisation-->
	               <fo:block font-size="10pt" text-align="start" text-decoration="underline" >${tr.Location}</fo:block>
				</fo:table-cell>
			</fo:table-row>

  	          <xsl:if test="PEL_ELEM_TABLE = 'DOCUMENT'">
  	              <xsl:choose>
	                    <!--  dossiers dans une boite -->
	                  <xsl:when test="//documents/record[DC_KEY = current()/PEL_ELEM_KEY]/BT_KEY != ''">
                      <xsl:variable name="btKey" select="//documents/record[DC_KEY = current()/PEL_ELEM_KEY]/BT_KEY"/>


						<fo:table-row>
							<fo:table-cell >
			  	                 <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.BoxRef} </fo:block>
							</fo:table-cell>
							<fo:table-cell >
			    	              <fo:block font-size="10pt" text-align="start" font-weight="700" ><xsl:value-of select="/root/docsB/record[BT_KEY = $btKey]/BT_CODE"/></fo:block>
							</fo:table-cell>
						</fo:table-row>

						<fo:table-row>
							<fo:table-cell >
				               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.BoxSite}</fo:block>
							</fo:table-cell>
							<fo:table-cell >
				               <fo:block font-size="10pt" text-align="start" font-weight="700" >
				                     <xsl:variable name="site" select="/root/docsB/record[BT_KEY = $btKey]/BT_SITE"/>
				                     <xsl:value-of select="//sites/record[LOC_KEY = $site]/LOC_CODE"/>
			                   </fo:block>
							</fo:table-cell>
						</fo:table-row>

						<fo:table-row>
							<fo:table-cell >
				               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.BoxPosition}</fo:block>
							</fo:table-cell>
							<fo:table-cell >
				               <fo:block font-size="10pt" text-align="start" font-weight="700" >
			                  <xsl:variable name="locat" select="/root/docsB/record[BT_KEY = $btKey]/BT_LOCAT"/>
			                  <xsl:value-of select="//locationsBD/record[LOC_KEY = $locat]/LOC_CODE"/>
			                 </fo:block>
							</fo:table-cell>
						</fo:table-row>
















	                  </xsl:when>
	                  <xsl:otherwise>
	                    <!--  dossiers qui ne sont pas dans une boite -->
						<fo:table-row>
							<fo:table-cell >
				               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Site}</fo:block>
							</fo:table-cell>
							<fo:table-cell >
				               <fo:block font-size="10pt" text-align="start" font-weight="700" >
				                     <xsl:variable name="site" select="//documents/record[DC_KEY = current()/PEL_ELEM_KEY]/DC_SITE"/>
				                     <xsl:value-of select="//sites/record[LOC_KEY = $site]/LOC_CODE"/>
			                   </fo:block>
							</fo:table-cell>
						</fo:table-row>
						<fo:table-row>
							<fo:table-cell >
				               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Emplacement}</fo:block>
							</fo:table-cell>
							<fo:table-cell >
				               <fo:block font-size="10pt" text-align="start" font-weight="700" >
			                  <xsl:variable name="locat" select="//documents/record[DC_KEY = current()/PEL_ELEM_KEY]/DC_LOCAT"/>
			                  <xsl:value-of select="//locationsD/record[LOC_KEY = $locat]/LOC_CODE"/>
			                 </fo:block>
							</fo:table-cell>
						</fo:table-row>
	                  </xsl:otherwise>
  	              </xsl:choose>

  	          </xsl:if>

  	          <xsl:if test="PEL_ELEM_TABLE = 'BOITE'">
					<fo:table-row>
						<fo:table-cell >
			               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Site}</fo:block>
						</fo:table-cell>
						<fo:table-cell >
			               <fo:block font-size="10pt" text-align="start" font-weight="700" >
			                     <xsl:variable name="site" select="//boites/record[BT_KEY = current()/PEL_ELEM_KEY]/BT_SITE"/>
			                     <xsl:value-of select="//sites/record[LOC_KEY = $site]/LOC_CODE"/>
		                   </fo:block>
						</fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell >
			               <fo:block text-indent="5mm" font-size="10pt" text-align="start" >${tr.Emplacement}</fo:block>
						</fo:table-cell>
						<fo:table-cell >
			               <fo:block font-size="10pt" text-align="start" font-weight="700" >
		                  <xsl:variable name="locat" select="//boites/record[BT_KEY = current()/PEL_ELEM_KEY]/BT_LOCAT"/>
		                  <xsl:value-of select="//locationsB/record[LOC_KEY = $locat]/LOC_CODE"/>
		                 </fo:block>
						</fo:table-cell>
					</fo:table-row>
  	          </xsl:if>


      <!-- / ligne vide de separation -->
      <fo:table-row height="5mm">
        <fo:table-cell><fo:block/></fo:table-cell>
      </fo:table-row>


			<fo:table-row>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" text-decoration="underline" >${tr.RequestDate}</fo:block>
				</fo:table-cell>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
                  <xsl:value-of select="concat(substring(PEL_VALDATE,1,2),'/', substring(PEL_VALDATE,4,2), '/', substring(PEL_VALDATE,7,4))"/>
                 </fo:block>
				</fo:table-cell>
			</fo:table-row>


			<fo:table-row>
				<fo:table-cell >
	               <fo:block font-size="10pt" text-align="start" text-decoration="underline" >${tr.Description}</fo:block>
				</fo:table-cell>
				<fo:table-cell number-columns-spanned="2" >
	               <fo:block font-size="10pt" text-align="start" font-weight="700" >
				        <xsl:if test="PEL_ELEM_TABLE = 'BOITE'">
			                  <xsl:value-of select="//boites/record[BT_KEY = current()/PEL_ELEM_KEY]/BT_LIBELLE"/>
				        </xsl:if>
				        <xsl:if test="PEL_ELEM_TABLE = 'DOCUMENT'">
			                  <xsl:value-of select="//documents/record[DC_KEY = current()/PEL_ELEM_KEY]/DC_LIBELLE"/>
				        </xsl:if>
                 </fo:block>
				</fo:table-cell>
			</fo:table-row>


		</fo:table-body>
		</fo:table>


	</xsl:template>




</xsl:stylesheet>
