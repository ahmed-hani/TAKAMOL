<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" >
<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>
<!-- Version : $Revision: 1.7 $ -->
<!--
<?xml version="1.0"?>
<params>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>racine</rs>
		<MaxRows>25</MaxRows>
    <command>select LOC_CODE, LOC_SIZE, LOC_CNTNBR, LOC_KEY as LC_KEY from STLOCATION where LOC_KEY in (${CurPath})</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>STLOCATION</TableName>
		<rs>empls</rs>
		<MaxRows>100000</MaxRows>
    <command>select LOC_CODE, LOC_SIZE, LOC_CNTNBR, LOC_KEY as LC_KEY from STLOCATION where LOC_IS_EMPL = 1 and LOC_CNTNBR > 0 and LOC_PATH like '${CurPath},%'</command>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE_ELIM</TableName>
		<rs>elems</rs>
    <LinkType>both</LinkType>
		<MaxRows>1000000</MaxRows>
    <command>select BT_LOCAT as BT_LOC, BT_CODE as ECODE, BT_SIZE as ESIZE, BT_CONTTYPE as BT_CONTTYPE from BOITE where BT_LOCAT in (select distinct(LOC_KEY) from STLOCATION where LOC_IS_EMPL = 1 and LOC_CNTNBR > 0 and LOC_PATH like '${CurPath},%' ) union
            select DC_LOCAT as BT_LOC, DC_CODE as ECODE, DC_SIZE as ESIZE, DC_CONTTYPE as BT_CONTTYPE  from DOCUMENT where DC_LOCAT in (select distinct(LOC_KEY) from STLOCATION where LOC_IS_EMPL = 1 and LOC_CNTNBR > 0 and LOC_PATH like '${CurPath},%' ) 
     </command>
  </param>
</params>



-->

	<xsl:template match="/root">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="1cm" margin-bottom="1cm" margin-left="1cm" margin-right="1cm">
	<fo:region-body></fo:region-body>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">

       	<fo:table table-layout="fixed" >
    		<fo:table-column column-width="3cm"/>
    		<fo:table-column column-width="13cm"/>
    		<fo:table-column column-width="3cm"/>
    		<fo:table-body>
					<fo:table-row>
						<fo:table-cell ><fo:block><fo:external-graphic src="images/logo/app_ESArchivesRM.gif" /> </fo:block></fo:table-cell>
						<fo:table-cell >
	                        <fo:block space-before="0.2cm" text-align="center" font-size="12pt"><!--border="solid" border-width="0.1mm"-->
	                        ${tr.LocationItemList}
	                        </fo:block>
						</fo:table-cell>
						<fo:table-cell ><fo:block/></fo:table-cell>
					</fo:table-row>
					<fo:table-row>
						<fo:table-cell ><fo:block/></fo:table-cell>
						<fo:table-cell >
	                        <fo:block space-before="0.2cm" space-after="1.5cm" font-size="16pt" text-align="center" font-weight="700"><!--border="solid" border-width="0.1mm"-->
								<xsl:for-each select="racine/record" >
									        <xsl:if test="position() > 1">
									            <fo:inline color="grey"> - </fo:inline>
									        </xsl:if>
							                        <xsl:value-of select="./LOC_CODE"/>
								</xsl:for-each>
	                        </fo:block>
						</fo:table-cell>
						<fo:table-cell ><fo:block/></fo:table-cell>
					</fo:table-row>
    		</fo:table-body>
       	</fo:table>

<xsl:choose>
	<xsl:when test="boolean(empls/record)">


       	<fo:table table-layout="fixed" >
		<fo:table-column column-width="3cm"/>
		<fo:table-column column-width="3cm"/>
		<fo:table-column column-width="5cm"/>
		<fo:table-column column-width="7.5cm"/>
		<fo:table-header>

					<fo:table-row>
						<fo:table-cell >
							<fo:block font-size="12pt" font-weight="bold"  >
							  ${tr.Emplacement}
							</fo:block>
						</fo:table-cell>
						<fo:table-cell >
							<fo:block   font-size="12pt" font-weight="bold" >
							 ${tr.Articles}
							</fo:block>
						</fo:table-cell>
						<fo:table-cell >
							<fo:block   font-size="12pt" font-weight="bold" >
							 ${tr.Type}
							</fo:block>
						</fo:table-cell>
						<fo:table-cell >
							<fo:block   font-size="12pt" font-weight="bold" >

							</fo:block>
						</fo:table-cell>
					</fo:table-row>

		</fo:table-header>
		<fo:table-body>
	<xsl:for-each select="empls/record" >

			<fo:table-row  keep-together="always"  >
				<fo:table-cell  border-top="0.1mm dotted #000000" border-bottom="0.1mm dotted #000000" >
							<fo:block space-before="0.2cm" height="2cm" font-size="12pt">
<xsl:value-of select="LOC_CODE"/>
							</fo:block>
				</fo:table-cell >
				<fo:table-cell number-columns-spanned="3" border-top="0.1mm dotted #000000" border-bottom="0.1mm dotted #000000"  >
        		    <xsl:if test="count(//elems/record[BT_LOC = current()/LC_KEY]) != 0">
	                   	<fo:table table-layout="fixed" >
	                		<fo:table-column column-width="3cm"/>
	                		<fo:table-column column-width="5cm"/>
	                		<fo:table-column column-width="7.5cm"/>
	                		<fo:table-body>
	                	<xsl:for-each select="//elems/record[BT_LOC = current()/LC_KEY]" >
	                			<fo:table-row>
	                				<fo:table-cell >
	                							<fo:block space-before="0.2cm" height="2cm" font-size="11pt">
	                <xsl:value-of select="ECODE"/>
	                							</fo:block>
	                				</fo:table-cell>
	                				<fo:table-cell >
	                							<fo:block space-before="0.2cm" height="2cm" font-size="11pt">
	                <xsl:value-of select="BT_CONTTYPE"/>
	                							</fo:block>
	                				</fo:table-cell>
	                				<fo:table-cell  >
	                							<fo:block space-before="0.2cm" height="2cm" font-size="11pt">
	                							</fo:block>
	                				</fo:table-cell>
	                			</fo:table-row>
	                	</xsl:for-each>
	            		    </fo:table-body>
	            		</fo:table>
		           </xsl:if>
					<fo:block height="1mm" />
				</fo:table-cell>
			</fo:table-row>

	</xsl:for-each>
		</fo:table-body>
		</fo:table>
	</xsl:when>
	<xsl:otherwise>
	</xsl:otherwise>
</xsl:choose>


				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>





</xsl:stylesheet>
