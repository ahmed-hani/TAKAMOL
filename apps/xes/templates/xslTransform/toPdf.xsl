<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions" xmlns:lxslt="http://xml.apache.org/xslt" >

    ${inc#ShowPage?Template=apps/xes/templates/xslTransform/commons/common_style.xsl#}
		
	<xsl:template match="/">
		<fo:root>

			<!-- DÃ©finition de la page -->
			<fo:layout-master-set>
				<fo:simple-page-master master-name="page_de_garde"
					page-height="29.7cm" page-width="21cm"
					margin-top="1.5cm" margin-bottom="1.5cm" 
					margin-left="1.5cm" margin-right="1.5cm">
					<fo:region-body margin-top="3cm"  margin-bottom="1cm"/>
				</fo:simple-page-master>
				<fo:simple-page-master master-name="page"
					page-height="29.7cm" page-width="21cm"
					margin-top="1.5cm" margin-bottom="1.5cm" 
					margin-left="1.5cm" margin-right="1.5cm">
					<fo:region-body margin-top="3cm"  margin-bottom="1cm"/>
					<fo:region-before extent="3cm" />
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
			</fo:layout-master-set>
				
			<!-- table de matière et liste des signets externe -->
			<xsl:call-template name="bookmark_signets" />	
			
				
			<!-- Page de garde 		
			<fo:page-sequence master-reference="page_de_garde"> 
				<fo:flow flow-name="xsl-region-body">
					<xsl:call-template name="pagedegarde" />
				</fo:flow>
			</fo:page-sequence>
			-->		
			<!-- contenu de la page -->
			<fo:page-sequence master-reference="page" initial-page-number="1" format="1">

				<!-- Entete -->
				<fo:static-content flow-name="xsl-region-before">
					<xsl:call-template name="en-tete" />
				</fo:static-content>	
				
				<!--Pied de page -->
				<fo:static-content flow-name="xsl-region-after">
				  <xsl:call-template name="pieddepage" />
				</fo:static-content>
			
				<!-- Contenu-->
				<fo:flow flow-name="xsl-region-body">
<!-- 					< ! - - table des matières - - >
					<fo:block xsl:use-attribute-sets="TABLES_TITRE">
						<xsl:text>Table des mati&#232;res</xsl:text>
					</fo:block>
					
					<fo:block  id="TDM" xsl:use-attribute-sets="TABLES_CONTENT" >
						<xsl:call-template name="tdm" />	
					</fo:block>
					
					< ! - - table des signets - - >
					<fo:block xsl:use-attribute-sets="TABLES_TITRE" >
						<xsl:text>Table des signets</xsl:text>
					</fo:block>
					<fo:block id="TDS" xsl:use-attribute-sets="TABLES_CONTENT">
						<xsl:call-template name="tds" />	
					</fo:block>
				<fo:block break-after="page"/>
 -->				
				
					<!-- contenu du document  -->
					<fo:block >
						
										
						<xsl:apply-templates select="*/*/*/*/*"/>	
						
						
					</fo:block>
				
					<fo:block id="NbPageTotal"/>
				</fo:flow>

			</fo:page-sequence>
		</fo:root>
	</xsl:template>

	<!-- Page de garde -->
	<xsl:template name="pagedegarde">

		<fo:block-container
			height="20cm"
			width="auto"
			top="2.5cm"
			background-position-horizontal="center"
			background-position-vertical="bottom"	>
		
			<fo:block 
				color="#008FA5" 
				font-size="26pt" 
				font-weight="bold" 
				text-align="center"> 
				<xsl:value-of select="*/*/TITLE"/>
			</fo:block>
		</fo:block-container>

	</xsl:template>

	<!-- En-tete -->
	<xsl:template name="en-tete">		
		<fo:block-container
			height="40pt"
			position="absolute">
			<fo:block 
				padding-top="20pt"
				border-bottom-width="thin" 
				border-bottom-style="solid" 
				border-bottom-color="#008FA5" 
				font-size="9pt"
				text-align="right"> 
				<xsl:value-of select="*/*/TITLE"/>
			</fo:block>
		</fo:block-container>	

	</xsl:template>
  
	<!-- Pied de page -->
	<xsl:template name="pieddepage">
		<fo:table>
			<fo:table-column column-width="8cm" />
			<fo:table-column column-width="9.5cm" />
			<fo:table-body font-size="9pt" line-height="1em + 2pt">
				<fo:table-row>
					<fo:table-cell text-align="left">
						<fo:block space-before="12pt" />
						<fo:block>Document</fo:block>
						<!--fo:block>
							Cr&#233;e le <xsl:value-of select="*/*/CREATE_DATE"/>
						</fo:block-->
					</fo:table-cell>
					<fo:table-cell text-align="right">
						<fo:block space-before="12pt">
							Page <fo:page-number />/<fo:page-number-citation ref-id="NbPageTotal"/>
						</fo:block>
						<fo:block>
						</fo:block>
					</fo:table-cell>
				</fo:table-row>
			</fo:table-body>
		</fo:table>
	</xsl:template>

	
	<!-- table des matieres -->
	<xsl:template name="bookmark_signets">
	
		<fo:bookmark-tree>
			<fo:bookmark internal-destination="TDM" >
				<fo:bookmark-title>
					<xsl:text>Table des mati&#232;res</xsl:text>
				</fo:bookmark-title>	
				<xsl:for-each select="*/*/*/*">
					<xsl:call-template name="bookmark" />
				</xsl:for-each>
			</fo:bookmark  >
			<fo:bookmark internal-destination="TDS" >
				<fo:bookmark-title>
					<xsl:text>Table des signets</xsl:text>
				</fo:bookmark-title>	
				<xsl:for-each select="*/*/*/*">
					<xsl:call-template name="signets" />
				</xsl:for-each>
			</fo:bookmark  >
		</fo:bookmark-tree>
	</xsl:template>
	
	<xsl:template name="bookmark">
		<xsl:for-each select="*">
			<xsl:choose>
				<xsl:when test="HEADING"> 
					<fo:bookmark internal-destination="{generate-id(HEADING)}" >
						<fo:bookmark-title>
							<xsl:value-of select="HEADING"/>
						</fo:bookmark-title>
						<xsl:call-template name="bookmark" />
					</fo:bookmark>	
				</xsl:when>
				<xsl:otherwise> 
					<xsl:call-template name="bookmark" />
				</xsl:otherwise>
			</xsl:choose>
		</xsl:for-each>
	</xsl:template>
	
	<xsl:template name="signets">
		<xsl:for-each select="*">
			<xsl:if test="@csAName">  
				<fo:bookmark internal-destination="{generate-id(@csAName)}" >
					<fo:bookmark-title>
						<xsl:value-of select="@csAName"/>
					</fo:bookmark-title>
				</fo:bookmark>	
			</xsl:if>
			<xsl:call-template name="signets" />
		</xsl:for-each>
	</xsl:template>
	
	<xsl:template name="tdm">
		<fo:block>
			<xsl:for-each select="*/*/*/*">
				<xsl:call-template name="tdm_2" />
			</xsl:for-each>
		</fo:block>
	</xsl:template>
	
	<xsl:template name="tdm_2">
		<xsl:for-each select="*">
			<fo:block>
				<xsl:choose>
					<xsl:when test="HEADING"> 
						<fo:inline font-weight="bold"> 
							<fo:basic-link internal-destination="{generate-id(HEADING)}"> 
								<xsl:value-of select="HEADING"/>
							</fo:basic-link>
							<fo:inline keep-together.within-line="always">
								<fo:leader leader-pattern="dots"/> 
								<fo:page-number-citation ref-id="{generate-id(HEADING)}"/>
							</fo:inline>
						</fo:inline>	
						<fo:block margin-left="15pt"  >
							<xsl:call-template name="tdm_2" />
						</fo:block>
					</xsl:when>
					<xsl:otherwise> 
						<xsl:call-template name="tdm_2" />
					</xsl:otherwise>
				</xsl:choose>
			</fo:block>
		</xsl:for-each>
	</xsl:template>
	
	<xsl:template name="tds">
		<fo:block>
			<xsl:for-each select="*/*/*/*">
				<xsl:call-template name="tds_2" />
			</xsl:for-each>
		</fo:block>
	</xsl:template>
	
	<xsl:template name="tds_2">
		<xsl:for-each select="*">
			<fo:block>
				<xsl:choose>
					<xsl:when test="@csAName"> 
						<fo:inline font-weight="bold"> 
							<fo:basic-link internal-destination="{generate-id(@csAName)}"> 
								<xsl:value-of select="@csAName"/>
							</fo:basic-link>
							<fo:inline keep-together.within-line="always">
								<fo:leader leader-pattern="dots"/> 
								<fo:page-number-citation ref-id="{generate-id(@csAName)}"/>
							</fo:inline>
						</fo:inline>	
						<fo:block margin-left="15pt"  >
							<xsl:call-template name="tds_2" />
						</fo:block>
					</xsl:when>
					<xsl:otherwise> 
						<xsl:call-template name="tds_2" />
					</xsl:otherwise>
				</xsl:choose>
			</fo:block>
		</xsl:for-each>
	</xsl:template>
	
	<!-- chapitres -->
	<xsl:template match="//*[substring(name(),1,3) = 'CHA']">

		<fo:block  xsl:use-attribute-sets="HEADING">
			<xsl:apply-templates />
		</fo:block>
	</xsl:template>
	
	<!-- titre de chapitre -->
	<xsl:template match="HEADING">
		
		<xsl:variable name="level" select="count(ancestor::*[attribute::eltType='CHAP'])"/>
		<!--<xsl:if test="$level=1"><fo:block break-before="page"/>
		</xsl:if>-->
		
		<xsl:choose>
			<xsl:when test="$level=1">
				<fo:block id="{generate-id()}" xsl:use-attribute-sets="HEADING_1" >	<xsl:value-of select="."/> </fo:block>	
			</xsl:when>	
			<xsl:when test="$level=2">
				<fo:block id="{generate-id()}" xsl:use-attribute-sets="HEADING_2" ><xsl:value-of select="."/> </fo:block>	
			</xsl:when>	
			<xsl:when test="$level=3">
				<fo:block id="{generate-id()}" xsl:use-attribute-sets="HEADING_3" ><xsl:value-of select="."/> </fo:block>	
			</xsl:when>	
			<xsl:otherwise>
				<fo:block id="{generate-id()}" xsl:use-attribute-sets="HEADING_4" ><xsl:value-of select="."/> </fo:block>	
			</xsl:otherwise>
			
		</xsl:choose>
			
		
	</xsl:template>
	
	<!-- bi -->
	<xsl:template match="//*[substring(name(),1,2) = 'BI']">
		<xsl:apply-templates/>
	</xsl:template>
	
	<!-- paragraphes et mise en forme-->
	<xsl:template match="H1">
		<fo:block xsl:use-attribute-sets="H1"><xsl:apply-templates/></fo:block>	
	</xsl:template>

	<xsl:template match="H2">
		<fo:block xsl:use-attribute-sets="H2"><xsl:apply-templates/></fo:block>	
	</xsl:template>

	<xsl:template match="H3">
		<fo:block xsl:use-attribute-sets="H3"><xsl:apply-templates/></fo:block>	
	</xsl:template>

	<xsl:template match="H4">
		<fo:block xsl:use-attribute-sets="H4"><xsl:apply-templates/></fo:block>	
	</xsl:template>

	<xsl:template match="PAR">
		<fo:block xsl:use-attribute-sets="PAR"><xsl:apply-templates/></fo:block>	
	</xsl:template>

	<xsl:template match="UNDERLINE">
		<fo:inline xsl:use-attribute-sets="UNDERLINE"><xsl:apply-templates/></fo:inline> 
	</xsl:template>
	
	<xsl:template match="HIGHLIGHT">
		<fo:inline xsl:use-attribute-sets="ITALIC"><xsl:apply-templates/></fo:inline> 
	</xsl:template>

	<xsl:template match="BOLD|TEMPHASE">
		<fo:inline xsl:use-attribute-sets="BOLD"><xsl:apply-templates/></fo:inline> 
	</xsl:template>

	<xsl:template match="TCITATION">
		<fo:inline xsl:use-attribute-sets="ITALIC"><xsl:apply-templates/></fo:inline> 
	</xsl:template>

	<xsl:template match="NOTE">
		<fo:inline xsl:use-attribute-sets="HIGHLIGHT"><xsl:apply-templates/></fo:inline> 
	</xsl:template>
	
	<xsl:template match="CITATION">
		<fo:inline xsl:use-attribute-sets="FILTRE"><xsl:apply-templates/></fo:inline> 
	</xsl:template>

	<xsl:template match="FILTRE">
		<fo:inline xsl:use-attribute-sets="FILTRE"><xsl:apply-templates/></fo:inline> 
	</xsl:template>
	
	<xsl:template match="ESSENTIEL">
		<fo:inline xsl:use-attribute-sets="ESSENTIEL"><xsl:apply-templates/></fo:inline> 
	</xsl:template>
	
	
	<!-- blocs -->
	<xsl:template match="BLOC_SYNTH">
		<fo:block xsl:use-attribute-sets="BLOC_SYNTH"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<xsl:template match="BLOC_WARN">
		<fo:block xsl:use-attribute-sets="BLOC_WARN"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<xsl:template match="BLOC_QUEST">
		<fo:block xsl:use-attribute-sets="BLOC_QUEST"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<xsl:template match="BLOC_NOTE">
		<fo:block xsl:use-attribute-sets="BLOC_NOTE"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<xsl:template match="BLOC_NEWS">
		<fo:block xsl:use-attribute-sets="BLOC_NEWS"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<xsl:template match="BLOC_INFO">
		<fo:block xsl:use-attribute-sets="BLOC_INFO"><xsl:apply-templates/></fo:block>
	</xsl:template>
	
	<!-- listes -->
	
	<xsl:template match="LIST">
		<xsl:variable name="level" select="count(ancestor::LIST)"/>
		
		<xsl:if test="$level=0">
			<fo:block xsl:use-attribute-sets="PAR">
				<fo:block xsl:use-attribute-sets="LIST_0"><xsl:apply-templates/></fo:block>
			</fo:block>
		</xsl:if>	
		<xsl:if test="$level>0">
			<fo:block xsl:use-attribute-sets="LIST_0"><xsl:apply-templates/></fo:block>
		</xsl:if>	
	
	</xsl:template>
	
	<xsl:template match="LISTITEM">
		<xsl:variable name="level" select="count(ancestor::LIST)"/>
		
		<xsl:choose>
			<xsl:when test="$level=1">
				<fo:block xsl:use-attribute-sets="LIST_1"><xsl:apply-templates/></fo:block>
			</xsl:when>	
			<xsl:when test="$level=2">
				<fo:block xsl:use-attribute-sets="LIST_2"><xsl:apply-templates/></fo:block>	
			</xsl:when>	
			<xsl:when test="$level=3">
				<fo:block xsl:use-attribute-sets="LIST_3"><xsl:apply-templates/></fo:block>	
			</xsl:when>	
			<xsl:when test="$level=4">
				<fo:block xsl:use-attribute-sets="LIST_4"><xsl:apply-templates/></fo:block>	
			</xsl:when>	
			<xsl:when test="$level=5">
				<fo:block xsl:use-attribute-sets="LIST_5"><xsl:apply-templates/></fo:block>	
			</xsl:when>	
			<xsl:when test="$level=6">
				<fo:block xsl:use-attribute-sets="LIST_6"><xsl:apply-templates/></fo:block>	
			</xsl:when>	
			<xsl:otherwise>
				<fo:block xsl:use-attribute-sets="LIST_7"><xsl:apply-templates/></fo:block>	
			</xsl:otherwise>
			
		</xsl:choose>
	</xsl:template>

	<!-- tableaux -->
	
	<xsl:template match="table">	
		<fo:table border-width="1pt" border-style="solid" border-color="black" table-layout="auto">		
			<fo:table-body>
				<xsl:apply-templates/>
			</fo:table-body>				
		</fo:table>				
	</xsl:template>
    	
	<xsl:template match="tr">
		<fo:table-row>
			<xsl:apply-templates/>
		</fo:table-row>
	</xsl:template>
	
	<xsl:template match="td">
		<fo:table-cell border-width="1pt" border-style="solid" border-color="black">
			<xsl:if test="@colspan>=1">
				<xsl:attribute name="number-columns-spanned"><xsl:value-of select="@colspan"/></xsl:attribute>
			</xsl:if>
			<xsl:if test="@rowspan>=1">
				<xsl:attribute name="number-rows-spanned"><xsl:value-of select="@rowspan"/></xsl:attribute>
			</xsl:if>			
            <xsl:apply-templates/>				
		</fo:table-cell>
	</xsl:template>	
	
	<!-- PAR des colonnes -->
	<xsl:template match="td/PAR">
        <fo:block-container overflow="hidden">
		     <fo:block text-align="left" xsl:use-attribute-sets="PAR_CELL" ><xsl:apply-templates/></fo:block>
        </fo:block-container>	
	</xsl:template>
		
	<!-- elements dynamiques -->
	<xsl:template match="ILELT">
		<xsl:choose>
		
			<xsl:when test="@csHLink">
				<!-- lien vers une adresse -->
				<xsl:if test="(starts-with(@csHLink,'#')) != 'true'">
				  <fo:inline color="red" xsl:use-attribute-sets="UNDERLINE">
							  <xsl:value-of disable-output-escaping="yes" select="@csText" />
			    </fo:inline>
				  <!-- Disable external link in PDF mode
					<fo:basic-link>
					  <xsl:attribute name="external-destination"><xsl:value-of disable-output-escaping="yes" select="@csHLink" />
					  </xsl:attribute>
					  <xsl:attribute name="target-processing-context">"_top"</xsl:attribute>
					  <xsl:value-of disable-output-escaping="yes" select="@csText" />
					</fo:basic-link>
					-->
	 		</xsl:if>
				
				<!-- lien vers un signet -->
				<xsl:if test="starts-with(@csHLink,'#') = 'true'">
				  <fo:inline color="blue">
					<fo:basic-link>
					  <xsl:attribute name="internal-destination"><xsl:value-of disable-output-escaping="yes" select="@csHLink" />
					  </xsl:attribute>
					  <xsl:value-of disable-output-escaping="yes" select="@csText" />
					</fo:basic-link>
				  </fo:inline>
				</xsl:if>
			</xsl:when>

			<!-- mise en place d'un signet -->
			<xsl:when test="@csAName">
				<fo:inline id="{generate-id(@csAName)}"
					color="magenta"
					font-size="14pt">
					<xsl:value-of disable-output-escaping="yes" select="@csAName" />
				</fo:inline>
			</xsl:when>
			
			<!-- lien vers des images -->
			<xsl:when test="@csImgRef"> 
				<xsl:choose>
			
					<xsl:when test="contains(@csImgRef,'getdocs:')">
						<xsl:variable name="uri" select="substring-after(@csImgRef,'getdocs:')"/>
						<fo:external-graphic content-width="50%">
							<xsl:attribute name="src">"url('${sd.DocRootPrefix}AisManager?Action=ViewDoc&amp;Format=image/jpeg&amp;Location=getdocs:<xsl:copy-of select="$uri"/>')"</xsl:attribute>
						</fo:external-graphic>
					</xsl:when>
					<xsl:otherwise>
						<fo:external-graphic content-width="50%">
							<xsl:attribute name="src">"url('<xsl:value-of select="@csImgRef"/>')"</xsl:attribute>
						</fo:external-graphic>
					</xsl:otherwise>
				</xsl:choose>
			
			</xsl:when>
					
		</xsl:choose>
	</xsl:template>

	
	
	
	
	
	

</xsl:stylesheet>