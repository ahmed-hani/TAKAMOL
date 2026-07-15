<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions" version="1.0">
	<xsl:output method="xml" encoding="iso-8859-1" standalone="no"/>
	<!--
<params>
  <param>
	    <DBName>${DBName}</DBName>
	    <TableName>${TableName}</TableName>
    	<Keys>${Keys}</Keys> 
    	<Mode>show</Mode>
    	<FieldList>all</FieldList>
	    <xml>yes</xml>
  </param>
</params>
-->
<!--	<xsl:template match="${TableName}">-->
	<xsl:template match="CSDOCUM">
	
		<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions">
			<!-- Définition de la page -->
			<fo:layout-master-set>
				<fo:simple-page-master master-name="all" page-height="29.7cm" page-width="21cm" margin-top="1.5cm" margin-bottom="1cm" margin-left="2cm" margin-right="1.5cm">
					<fo:region-body margin-top="3cm" margin-bottom="1cm"/>
					<fo:region-before extent="3cm"/>
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
				
				<fo:simple-page-master master-name="couv" page-height="29.7cm" page-width="21cm" margin-top="1.5cm" margin-bottom="1.5cm" margin-left="2cm" margin-right="1.5cm">
					<fo:region-body margin-top="1cm" margin-bottom="1cm"/>
					<fo:region-before extent="3cm"/>
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
				
				<fo:simple-page-master master-name="toc" page-height="29.7cm" page-width="21cm" margin-top="1.5cm" margin-bottom="1.5cm" margin-left="2cm" margin-right="1.5cm">
					<fo:region-body margin-top="2cm" margin-bottom="1cm"/>
					<fo:region-before extent="2cm"/>
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<!-- fin de Définition de la page -->

			<!-- Extensions du FO  -->
			<xsl:apply-templates select="record" mode="OUT"/>

			<!-- Couverture -->
			<fo:page-sequence master-reference="couv">
				<fo:static-content flow-name="xsl-region-before" master-reference="couv">
            <!--<xsl:apply-templates select="record[1]/DMODULE" mode="en-tete" />--> 
				</fo:static-content>
				<fo:static-content flow-name="xsl-region-after" master-reference="couv">
					<fo:block text-align="center" font-size="9pt" font-family="serif" space-before="6pt" line-height="1em + 2pt">
		     	Ever Team - EverSuite     
      		</fo:block>
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body" master-reference="couv" margin-top="12mm">
					<xsl:apply-templates select="record[1]/DMODULE" mode="couv"/>
					<xsl:call-template name="pagecopyright"/>
					<fo:block space-before="10pt"/>
				</fo:flow>
			</fo:page-sequence>

			<!-- Table des matières -->
			<fo:page-sequence master-reference="toc">
				<fo:static-content flow-name="xsl-region-before" master-reference="toc">
            <xsl:call-template name="en-tete" />
				</fo:static-content>
				<fo:static-content flow-name="xsl-region-after" master-reference="toc">
<!--            <xsl:call-template name="pieddepage" />-->
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body" master-reference="toc" margin-top="12mm">
					<fo:block text-align="center" font-weight="bold" font-size="18pt" space-before="6pt" space-after="4pt"> Table des matières </fo:block>
					<fo:block text-align="center">
						<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="15%" space-after="24pt"/>
					</fo:block>
			  		<xsl:apply-templates select="record" mode="TOC"/>
        		<fo:block text-align="start" color="black" font-weight="bold" font-family="sans-serif" font-size="10pt" line-height="30pt">
        			<xsl:text>INDEX DES FIGURES </xsl:text>
        		</fo:block>
					<fo:block text-align="center">
						<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="15%"/>
					</fo:block>
				</fo:flow>
			</fo:page-sequence>

			<!-- corps du texte -->
			<fo:page-sequence master-reference="all"  initial-page-number="1">
				<fo:static-content flow-name="xsl-region-before">
            <xsl:call-template name="en-tete" />
				</fo:static-content>
				<fo:static-content flow-name="xsl-region-after">
            <xsl:call-template name="pieddepage" />
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body">
					<xsl:apply-templates select="record"/>
					<fo:block id="terminator"/>
				</fo:flow>
			</fo:page-sequence>

			<!--  Index des figures et Index des tableaux  -->
			<fo:page-sequence master-reference="all">
				<fo:static-content flow-name="xsl-region-before" master-reference="all">
            <xsl:call-template name="en-tete" />
				</fo:static-content>
        <fo:static-content flow-name="xsl-region-after">
            <xsl:call-template name="pieddepage" />
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body" master-reference="all" margin-top="12mm">
					<fo:block text-align="start" font-weight="bold" font-size="18pt" space-before="12pt" space-after="4pt"> Index des figures </fo:block>
										<xsl:apply-templates select="record" mode="FIG"/>
					<fo:block text-align="center">
										<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="15%"/>
					</fo:block>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>

	<!--  Balises pour l'extension (arborescence à gauche pour naviguer)-->
	<xsl:template match="record" mode="OUT">
		<xsl:apply-templates select="DXML/CSDOCUM/DESC" mode="OUT"/>
	</xsl:template>
	<xsl:template match="DESC" mode="OUT">
		<xsl:apply-templates select="H1|H2|H3|H4|TIDOC" mode="OUT"/>
	</xsl:template>
	<xsl:template match="H1" mode="OUT">
		<xsl:if test="normalize-space(text())!=''">
			<fox:outline>
				<xsl:attribute name="internal-destination"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
				<fox:label>
					<xsl:value-of disable-output-escaping="yes" select="text()"/>
				</fox:label>
				<xsl:apply-templates select="H2" mode="OUT"/>
			</fox:outline>
		</xsl:if>
	</xsl:template>
	<xsl:template match="H2" mode="OUT">
		<xsl:if test="normalize-space(text())!=''">
			<fox:outline>
				<xsl:attribute name="internal-destination"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
				<fox:label>    .<xsl:value-of disable-output-escaping="yes" select="text()"/>
				</fox:label>
			</fox:outline>
			<xsl:apply-templates select="H3" mode="OUT"/>
		</xsl:if>
	</xsl:template>
	<xsl:template match="H3" mode="OUT">
		<xsl:if test="normalize-space(text())!=''">
			<fox:outline>
				<xsl:attribute name="internal-destination"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
				<fox:label>        .<xsl:value-of disable-output-escaping="yes" select="text()"/>
				</fox:label>
			</fox:outline>
			<xsl:apply-templates select="H4" mode="OUT"/>
		</xsl:if>
	</xsl:template>
	<xsl:template match="H4" mode="OUT">
		<xsl:if test="normalize-space(text())!=''">
			<fox:outline>
				<xsl:attribute name="internal-destination"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
				<fox:label>            .<xsl:value-of disable-output-escaping="yes" select="text()"/>
				</fox:label>
			</fox:outline>
			<xsl:apply-templates select="H4" mode="OUT"/>
		</xsl:if>
	</xsl:template>
	<xsl:template match="TIDOC" mode="OUT">
		<xsl:if test="normalize-space(text())!=''">
			<fox:outline>
				<xsl:attribute name="internal-destination"><xsl:value-of select="generate-id(.)"/></xsl:attribute>
				<fox:label>
					<xsl:value-of disable-output-escaping="yes" select="LINK|text()"/>
				</fox:label>
			</fox:outline>
		</xsl:if>
	</xsl:template>

	<!-- analyse des balises pour la table des matières -->
	<xsl:template match="record" mode="TOC">
		<xsl:apply-templates select="DXML/CSDOCUM/DESC" mode="TOC"/>
	</xsl:template>
	<xsl:template match="DESC" mode="TOC">
			<xsl:apply-templates select="TIDOC|H1|H2|H3|H4|H1ANN|H2ANN" mode="TOC"/>
	</xsl:template>
	<xsl:template match="TIDOC" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="navy" font-family="sans-serif" font-size="8pt" line-height="15pt">
			<xsl:value-of disable-output-escaping="yes" select="."/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="H1" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="black" font-weight="bold" font-family="sans-serif" font-size="10pt" line-height="30pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="H2" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="navy" font-family="sans-serif" margin-left="0.4in" font-size="10pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="H3" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="teal" margin-left="0.8in" font-size="10pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="H4" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="grey" margin-left="1.2in" font-size="10pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>

	<xsl:template match="H1ANN" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="black" font-weight="bold" font-family="sans-serif" font-size="10pt" line-height="30pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="H2ANN" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="navy" font-family="sans-serif" margin-left="0.4in" font-size="10pt">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>

<!--	Pour inscrire Index des figures dans la table des matières   A RETESTER-->
<!--	<xsl:template name="index" mode="TOC">
		<fo:block text-align="start" text-align-last="justify" color="navy" font-family="sans-serif" margin-left="0.4in" font-size="10pt">
			<xsl:text>Index des figures </xsl:text>
		<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation> 
		</fo:block>
	</xsl:template>
-->

	<!-- Index des figures -->
	<xsl:template match="record" mode="FIG">
		<xsl:apply-templates select="DXML/CSDOCUM/DESC" mode="FIG"/>
	</xsl:template>
	<xsl:template match="DESC" mode="FIG">
		<xsl:apply-templates select="LEGFIG" mode="FIG"/>
	</xsl:template>
	<xsl:template match="LEGFIG" mode="FIG">
		<fo:block text-align="start" text-align-last="justify" color="black" font-weight="bold" font-family="sans-serif" font-size="10pt" line-height="15pt">
			<xsl:value-of disable-output-escaping="yes" select="."/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="LEGFIG">
		<fo:block font="cursive" text-align="justify" margin-left="4cm" text-align-last="start" line-height="12pt" space-before="0.5cm" font-size="9pt" font-weight="bold" text-decoration="underline">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<!-- Index des Tableaux -->
	<xsl:template match="record" mode="TAB">
		<xsl:apply-templates select="DXML/CSDOCUM/DESC" mode="TAB"/>
	</xsl:template>
	<xsl:template match="DESC" mode="TAB">
		<xsl:apply-templates select="LEGTAB" mode="TAB"/>
	</xsl:template>
	<xsl:template match="LEGTAB" mode="TAB">
		<fo:block text-align="start" text-align-last="justify" color="black" font-weight="bold" font-family="sans-serif" font-size="10pt" line-height="15pt">
			<xsl:value-of disable-output-escaping="yes" select="."/>
			<fo:leader leader-pattern="dots" leader-pattern-width="8pt"/>
			<fo:page-number-citation>
				<xsl:attribute name="ref-id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			</fo:page-number-citation>
		</fo:block>
	</xsl:template>
	<xsl:template match="LEGTAB">
		<fo:block font="cursive" text-align="justify" margin-left="4cm" text-align-last="start" line-height="12pt" space-before="1cm" font-size="9pt" font-weight="bold" text-decoration="underline">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>

	<!-- Couverture -->
	<xsl:template match="record/DMODULE" mode="couv">
    <xsl:variable name="module"><xsl:value-of disable-output-escaping="yes" select="."/></xsl:variable>
    	<xsl:choose>
  	  	<xsl:when test="(starts-with($module,'ES-ARCH')) = 'true'">
      		<fo:block space-before="240pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="48pt" line-height="32pt" color="navy">EverSuite </fo:block>
      		<fo:block space-before="10pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="24pt" line-height="30pt" color="#2932A5">
      			<xsl:value-of disable-output-escaping="yes" select="."/>
          </fo:block>
          <fo:block space-before="10pt">
		        <fo:inline>
			  	    <fo:external-graphic>
				  		  <xsl:attribute name="src">"track\imagesdoc\es-archives\esArchives_Big.jpg"</xsl:attribute>
    			  	</fo:external-graphic>
		    		</fo:inline>
      		</fo:block>
	  	  </xsl:when>
        <xsl:when test="(starts-with($module,'ES-HDS')) = 'true'">
      		<fo:block space-before="220pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="48pt" line-height="32pt" color="navy">EverSuite </fo:block>
      		<fo:block space-before="10pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="24pt" line-height="30pt" color="#2932A5">
      			<xsl:value-of disable-output-escaping="yes" select="."/>
          </fo:block>
          <fo:block space-before="10pt">
		     		<fo:inline>
			 	    	<fo:external-graphic>
			  		    <xsl:attribute name="src">"track\imagesdoc\es-hds\esHDS_Big.jpg"</xsl:attribute>
    		  		</fo:external-graphic>
		   		  </fo:inline>
      	  </fo:block>
  	  	</xsl:when>
        <xsl:when test="(starts-with($module,'DMS')) = 'true'">
      		<fo:block space-before="180pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="48pt" line-height="32pt" color="navy">EverSuite </fo:block>
      		<fo:block space-before="10pt"/>
      		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="24pt" line-height="30pt" color="#2932A5">
      			<xsl:value-of disable-output-escaping="yes" select="."/>
          </fo:block>
          <fo:block space-before="10pt">
		     		<fo:inline>
			 	    	<fo:external-graphic>
			  		    <xsl:attribute name="src">"track\imagesdoc\es-dms\esDMS_Big.jpg"</xsl:attribute>
    		  		</fo:external-graphic>
		   		  </fo:inline>
      	  </fo:block>
  	  	</xsl:when>
        <xsl:otherwise>
      		<fo:block space-before="280pt"/>
      		<fo:block text-align="start" margin-left="2cm" font-weight="bold" font-size="48pt" line-height="32pt" color="navy">EverSuite </fo:block>
      		<fo:block space-before="10pt"/>
      		<fo:block text-align="start" margin-left="2cm" font-weight="bold" font-size="24pt" line-height="30pt" color="#2932A5">
      			<xsl:value-of disable-output-escaping="yes" select="."/>
          </fo:block>
        		<fo:block text-align="start" margin-left="2cm">
        			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="25pt" />
        		</fo:block>
          <fo:block space-before="150pt"  text-align="start" margin-left="8cm" >
		     		<fo:inline>
			 	    	<fo:external-graphic>
			  		    <xsl:attribute name="src">"track\imagesdoc\es-eversuite\ES_logoEverSuite.jpg"</xsl:attribute>
    		  		</fo:external-graphic>
		   		  </fo:inline>
      	  </fo:block>
        </xsl:otherwise>
   	</xsl:choose>
	</xsl:template>

  <!-- l'impression du titre n'est plus paramétrée -->
	<xsl:template match="TITLE" mode="couv">
		<fo:block space-before="5pt"/>
		<fo:block text-align="start" margin-left="3cm" font-weight="bold" font-size="22pt" font-style="italic" color="#2932A5">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:block>
	</xsl:template>

	<!-- En-tete -->
	<xsl:template name="en-tete">
    <xsl:variable name="module2"><xsl:value-of disable-output-escaping="yes" select="record[1]/DMODULE"/></xsl:variable>
  		<fo:table border-before-color="red">
				<fo:table-column column-width="8,5cm"/>
				<fo:table-column column-width="8,5cm"/>
				<fo:table-body font-size="9pt" font-family="sans-serif">
					<fo:table-row>
  					<fo:table-cell text-align="left">
            	<fo:block font-size="8pt" font-family="sans-serif" color="red"  font-weight="bold">
		              <fo:external-graphic>
                   	<xsl:choose>
                 	  	<xsl:when test="(starts-with($module2,'ES-ARCH')) = 'true'">
         				  		  <xsl:attribute name="src">"track\imagesdoc\es-archives\esArchives_Small.jpg"</xsl:attribute>
               	  	  </xsl:when>
                      <xsl:when test="(starts-with($module2,'ES-HDS')) = 'true'">
         			  		    <xsl:attribute name="src">"track\imagesdoc\es-hds\esHDS_Small.jpg"</xsl:attribute>
                 	  	</xsl:when>
                      <xsl:when test="(starts-with($module2,'DMS')) = 'true'">
       			  		       <xsl:attribute name="src">"track\imagesdoc\es-dms\esDMS_Small.jpg"</xsl:attribute>
       	              </xsl:when>
                      <xsl:otherwise>
         			  		    <xsl:attribute name="src">"track\imagesdoc\es-eversuite\ES_logo_petit.jpg"</xsl:attribute>
                      </xsl:otherwise>
                   	</xsl:choose>
      	  	  	  </fo:external-graphic>
            	</fo:block>
  					</fo:table-cell>
  					<fo:table-cell text-align="right">
            	<fo:block font-size="9pt" font-family="sans-serif" color="black"  font-weight="bold">
             			<xsl:value-of disable-output-escaping="yes" select="$module2"/>
            	</fo:block>
  					</fo:table-cell>
					</fo:table-row>
				</fo:table-body>
			</fo:table>
	</xsl:template>
	
	<!-- Pied de page -->
	<xsl:template name="pieddepage">
		<fo:table>
			<fo:table-column column-width="8cm"/>
			<fo:table-column column-width="9.5cm"/>
			<fo:table-body font-size="9pt" font-family="serif" line-height="1em + 2pt">
				<fo:table-row>
		  		<fo:table-cell text-align="left">
						<fo:block space-before="12pt"/>
									<fo:block>
				       		EVER TEAM - EverSuite      
	  			    	</fo:block>
  						</fo:table-cell>
							<fo:table-cell text-align="right">
								<fo:block space-before="12pt">
			      			Page <fo:page-number/> sur <fo:page-number-citation ref-id="terminator"/>
						</fo:block>
					</fo:table-cell>
				</fo:table-row>
			</fo:table-body>
		</fo:table>
	</xsl:template>


	<!-- analyse des balises pour le texte -->
	<xsl:template match="record">
		<xsl:apply-templates select="DXML/CSDOCUM/DESC|DXML/CSDOCUM/PARAMS|DXML/CSDOCUM/TABLES"/>
	</xsl:template>
	<xsl:template match="DESC">
		<fo:block>
			<xsl:apply-templates select="*|@*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="DEFINITION|PARAM|TABLE">
		<xsl:apply-templates select="*|@*|text()"/>
	</xsl:template>
	<xsl:template match="TI">
		<fo:block text-align="start" margin-left="4cm" space-before="1cm" keep-with-next="always" space-after="0.2cm" font-size="11pt" font-weight="bold" font-family="sans-serif" color="black" line-height="20pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
						 	<!-- titre utilisé pour les fiches de la table des paramètres de type Servlet, Templates ou Paramètres -->
	<xsl:template match="TIDOC">
		<fo:block keep-with-next="always" text-align="left" font-size="10pt" font-family="sans-serif" color="navy" line-height="10pt" space-before="30pt">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="0.5" leader-length="100%" space-after="30pt"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="LINK">
		<fo:block><fo:inline text-align="start" font-style="italic" color="navy">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
   </fo:block>
	</xsl:template>
								 	<!-- fin du titre-->
	<xsl:template match="H1">
   	<xsl:choose>
   	  	<xsl:when test="ancestor::record[count(preceding-sibling::record) = 0] and ancestor::DESC[count(preceding-sibling::DESC) = 0]">
          		<fo:block  keep-with-next="always" space-before="2cm" font="sans-serif" font-size="16pt" font-weight="bold">
          			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
        			<xsl:apply-templates select="*|text()"/>
          		</fo:block>
        		<fo:block text-align="center">
        			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="25pt"/>
        		</fo:block>
  	  </xsl:when>
     <xsl:otherwise>
	  	<fo:block break-before="page" keep-with-next="always" space-before="2cm" font="sans-serif" font-size="16pt" font-weight="bold">
		  	<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			  <xsl:apply-templates select="*|text()"/>
  		</fo:block>
	  	<fo:block text-align="center">
		  	<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="25pt"/>
  		</fo:block>
     </xsl:otherwise>
 	</xsl:choose>
	</xsl:template>

	<xsl:template match="H2">
		<fo:block text-align="start" keep-with-next="always" space-before="1cm" space-after="0.5cm" font-family="sans-serif" font-size="16pt" font-weight="bold" color="navy">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
          <xsl:apply-templates select="*|text()"/>
<!--			 <fo:inline text-decoration="underline"><xsl:apply-templates select="*|text()"/></fo:inline>-->
		</fo:block>
	</xsl:template>
	<xsl:template match="H3">
		<fo:block text-align="start" keep-with-next="always" space-before="0.5cm" space-after="0.2cm" font-family="sans-serif" font-size="14pt" font-weight="bold" color="navy">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="H4">
		<fo:block text-align="start" keep-with-next="always" space-before="0.5cm" space-after="0.2cm" font-family="sans-serif" font-size="10pt" font-weight="bold" color="black">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>

  <!-- balises des annexes -->
	<xsl:template match="H1ANN">
		<fo:block break-before="page" keep-with-next="always" text-align="center" space-before="12cm" font="sans-serif" font-size="16pt" font-weight="bold">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="H2ANN">
		<fo:block break-before="page" keep-with-next="always" space-before="1cm" font="sans-serif" font-size="16pt" font-weight="bold">
			<xsl:attribute name="id"><xsl:value-of disable-output-escaping="yes" select="generate-id(.)"/></xsl:attribute>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="25pt"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="PARANN">
		<fo:block text-align="justify" space-before="6pt" margin-left="2cm" text-align-last="start" font-size="9pt" line-height="12pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
  <!-- fin annexes -->

	<xsl:template match="PAR">
		<fo:block text-align="justify" space-before="12pt" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="EXEMPLE">
		<fo:block text-align="justify" text-align-last="start" margin-left="4cm" space-before="6pt" font-size="9pt" font-style="italic" color="#003366" line-height="12pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="CODE">
		<fo:block text-align="start" margin-left="4cm" padding-before="0.2cm" padding-after="0.2cm" padding-start="0.2cm" padding-end="0.2cm" border="0.6pt groove silver" font-size="8pt" font-family="monospace" color="teal" line-height="20pt">
			<xsl:apply-templates select="PARCODE"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="PARCODE">
		<fo:block>
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:block>
	</xsl:template>

<!--	<xsl:template match="LIST">
		<xsl:apply-templates select="TETE"/>
		<fo:list-block margin-left="4cm" provisional-distance-between-starts="0.15in" start-indent="0.2in" space-before.optimum="6pt" space-after.optimum="6pt">
			<xsl:apply-templates select="ITSIMP"/>
		</fo:list-block>
	</xsl:template>
-->
	
	<xsl:template match="LIST">
		<xsl:apply-templates select="TETE"/>
    <fo:list-block margin-left="4cm" provisional-distance-between-starts="1cm" 
              provisional-label-separation="0.5cm" 
              space-before.optimum="6pt" space-after.optimum="6pt">
			<xsl:apply-templates select="ITSIMP"/>
		</fo:list-block>
	</xsl:template>

	<xsl:template match="TETE">
		<fo:block text-align="start" margin-left="4cm" keep-with-next="always" space-before.optimum="6pt" font-size="10pt" font-weight="bold" line-height="15pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>

	<xsl:template match="ITSIMP">
		<fo:list-item>
			<fo:list-item-label start-ident="1cm" end-indent="label-end()">
				<fo:block>&#x2022;</fo:block>
			</fo:list-item-label>
			<fo:list-item-body>
				<fo:block font-size="9pt" start-indent="body-start()" line-height="12pt">
					<xsl:apply-templates select="*|text()"/>
				</fo:block>
			</fo:list-item-body>
		</fo:list-item>
	</xsl:template>

<!--
	<xsl:template match="ITSIMP">
		<fo:list-item>
			<fo:list-item-label>
				<fo:block>&#x2022;</fo:block>
			</fo:list-item-label>
			<fo:list-item-body>
				<fo:block font-size="9pt" start-indent="body-start()" space-after="6pt" line-height="12pt">
					<xsl:apply-templates select="*|text()"/>
				</fo:block>
			</fo:list-item-body>
		</fo:list-item>
	</xsl:template>
-->	
  <xsl:template match="ITPLEX">
		<fo:list-block start-indent="from-parent(start-indent) + 0.1in" space-before.optimum="6pt" space-after.optimum="6pt" text-align="justify">
			<xsl:apply-templates select="ITSIMP"/>
		</fo:list-block>
	</xsl:template>

	<xsl:template match="PROCEDURE">
		<fo:list-block margin-left="4cm" provisional-distance-between-starts="0.15in" start-indent="0.2in" space-before.optimum="6pt" space-after.optimum="6pt">
			<xsl:apply-templates select="ITNUM"/>
		</fo:list-block>
	</xsl:template>
	<xsl:template match="ITNUM">
		<fo:list-item>
			<fo:list-item-label>
				<fo:block font-size="10pt" ><xsl:value-of disable-output-escaping="yes" select="position()"/><xsl:text>-</xsl:text></fo:block>
			</fo:list-item-label>
			<fo:list-item-body>
				<fo:block font-size="9pt" start-indent="body-start()" space-after="6pt" line-height="12pt">
					<xsl:apply-templates select="*|text()"/>
				</fo:block>
			</fo:list-item-body>
		</fo:list-item>
	</xsl:template>
	
 <xsl:template match="ILELT">
		<xsl:choose>
  		<xsl:when test="@csHLink">
        <!-- lien vers une adresse -->
			  <xsl:if test="(starts-with(@csHLink,'#')) != 'true'">
					<fo:inline color="red"><fo:basic-link>
							<xsl:attribute name="external-destination"><xsl:value-of disable-output-escaping="yes" select="@csHLink"/></xsl:attribute>
							<xsl:attribute name="target-processing-context">"_top"</xsl:attribute>
							<xsl:value-of disable-output-escaping="yes" select="@csText"/>
						</fo:basic-link></fo:inline>

<!--
					<fo:block><fo:inline color="red"><fo:basic-link>
							<xsl:attribute name="external-destination"><xsl:value-of disable-output-escaping="yes" select="@csHLink"/></xsl:attribute>
							<xsl:attribute name="target-processing-context">"_top"</xsl:attribute>
							<xsl:value-of disable-output-escaping="yes" select="@csText"/>
						</fo:basic-link></fo:inline></fo:block>
-->
				</xsl:if>
      <!-- lien vers un signet -->
  			<xsl:if test="starts-with(@csHLink,'#') = 'true'">
					<fo:inline color="blue"><fo:basic-link>
							<xsl:attribute name="internal-destination"><xsl:value-of disable-output-escaping="yes" select="@csHLink"/></xsl:attribute>
							<xsl:value-of disable-output-escaping="yes" select="@csText"/>
						   </fo:basic-link>
          </fo:inline>
	  		</xsl:if> 
			</xsl:when>
      <!-- mise en place d'un signet -->
			<xsl:when test="@csAName">
        <fo:inline color="magenta">
					<xsl:attribute name="id">#<xsl:value-of select="@csAName"/></xsl:attribute>
				</fo:inline>
			</xsl:when>
     <!-- lien vers des images -->
			<xsl:when test="@csImgRef">
				<fo:inline>
					<fo:external-graphic display-align="after" scaling="non-uniform" keep-with-next="always">
						<xsl:attribute name="src">"<xsl:value-of select="@csImgRef"/>"</xsl:attribute>
						<xsl:attribute name="width">"<xsl:value-of select="@csWidth"/>"</xsl:attribute>
						<xsl:attribute name="height">"<xsl:value-of select="@csHeight"/>"</xsl:attribute>
					</fo:external-graphic>
				</fo:inline>
			</xsl:when> 
		</xsl:choose>
	</xsl:template>




	<xsl:template match="DEFTITRE">
		<fo:block margin-left="4cm" text-align="start" space-before="8pt" font-size="10pt" font-weight="bold">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="DEFTEXTE">
		<fo:block text-align="justify" text-align-last="start" space-after="6pt" margin-left="4.5cm" font-size="9pt">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="DEFEXEMPLE">
		<fo:block text-align="justify" text-align-last="start" space-after="6pt"  margin-left="4.5cm" font-size="9pt" font-style="italic">
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="PARAMS">
		<fo:table space-before="6pt" line-height="10pt">
			<fo:table-column column-width="4cm"/>
			<fo:table-column column-width="3cm"/>
			<fo:table-column column-width="7cm"/>
			<fo:table-column column-width="2cm"/>
			<fo:table-body font-size="8pt" font-family="sans-serif">
				<fo:table-row keep-with-next="always">
					<fo:table-cell><fo:block/></fo:table-cell>
					<fo:table-cell text-align="center" background-color="green" color="yellow" border="1px solid green">
						<fo:block>Paramètre</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" background-color="green" color="yellow" border="1px solid green">
						<fo:block>Utilisation du Paramètre</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" background-color="green" color="yellow" border="1px solid green">
						<fo:block>Obligatoire</fo:block>
					</fo:table-cell>
				</fo:table-row>
				<xsl:apply-templates select="PARAM"/>
			</fo:table-body>
		</fo:table>
	</xsl:template>
	<xsl:template match="PARAM">
		<fo:table-row keep-with-next="always">
			<fo:table-cell><fo:block/></fo:table-cell>
			<fo:table-cell border="0.6pt solid green" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="PNAME"/>
			</fo:table-cell>
			<fo:table-cell border="0.6pt solid green" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="PUSE"/>
			</fo:table-cell>
			<fo:table-cell border="0.6pt solid green" text-align="center">
				<xsl:apply-templates select="PMAND"/>
			</fo:table-cell>
		</fo:table-row>
	</xsl:template>
	<xsl:template match="PNAME">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="PUSE">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="PMAND">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="TABLEAU">
		<fo:table space-before="6pt" line-height="10pt">
			<xsl:choose>
				<xsl:when test="./TABTETCOL/TETCOL4">
					<fo:table-column column-width="4.3cm"/>
					<fo:table-column column-width="4.3cm"/>
					<fo:table-column column-width="4.3cm"/>
					<fo:table-column column-width="4.3cm"/>
				</xsl:when>
				<xsl:when test="./TABTETCOL/TETCOL3  and not (./TABTETCOL/TETCOL4)">
			    <fo:table-column column-width="4cm"/>
					<fo:table-column column-width="4.4cm"/>
					<fo:table-column column-width="4.4cm"/>
					<fo:table-column column-width="4.4cm"/>
				</xsl:when>
				<xsl:otherwise>
					<fo:table-column column-width="4cm"/>
					<fo:table-column column-width="6.2cm"/>
					<fo:table-column column-width="6.2cm"/>
				</xsl:otherwise>
			</xsl:choose>
			
			<fo:table-body font-family="sans-serif">
				<fo:table-row font-size="9pt" keep-with-next="always">
				<xsl:choose>
				
				<xsl:when test="./TABTETCOL/TETCOL4">
					<fo:table-cell text-align="center" font-weight="bold" border="1px groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL1"/>
						</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL2"/>
						</fo:block>
					</fo:table-cell>
					<xsl:if test="./TABTETCOL/TETCOL3">
						<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
							<fo:block>
								<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL3"/>
							</fo:block>
						</fo:table-cell>
					</xsl:if>
					<xsl:if test="./TABTETCOL/TETCOL4">
						<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
							<fo:block>
								<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL4"/>
							</fo:block>
						</fo:table-cell>
					</xsl:if>
				</xsl:when>
				
				<xsl:otherwise>
					<fo:table-cell><fo:block/></fo:table-cell>
					<fo:table-cell text-align="center" font-weight="bold" border="1px groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL1"/>
						</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL2"/>
						</fo:block>
					</fo:table-cell>
					<xsl:if test="./TABTETCOL/TETCOL3">
						<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
							<fo:block>
								<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL3"/>
							</fo:block>
						</fo:table-cell>
					</xsl:if>
				</xsl:otherwise>

			</xsl:choose>
			</fo:table-row>
				<xsl:apply-templates select="TABLIGNE"/>
			</fo:table-body>
			
			<!--
			<fo:table-body font-family="sans-serif">
				<fo:table-row font-size="7pt">
					<fo:table-cell><fo:block/></fo:table-cell>
					<fo:table-cell text-align="center" font-weight="bold" border="1px groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL1"/>
						</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
						<fo:block>
							<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL2"/>
						</fo:block>
					</fo:table-cell>
					<xsl:if test="./TABTETCOL/TETCOL3">
						<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
							<fo:block>
								<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL3"/>
							</fo:block>
						</fo:table-cell>
					</xsl:if>
					<xsl:if test="./TABTETCOL/TETCOL4">
						<fo:table-cell text-align="center" font-weight="bold" border="1px  groove silver">
							<fo:block>
								<xsl:value-of disable-output-escaping="yes" select="TABTETCOL/TETCOL4"/>
							</fo:block>
						</fo:table-cell>
					</xsl:if>
				</fo:table-row>
				<xsl:apply-templates select="TABLIGNE"/>
			</fo:table-body>
						-->
		</fo:table>
	</xsl:template>

	<xsl:template match="TABLIGNE">
		<fo:table-row font-size="8pt">
				<xsl:choose>

			<xsl:when test="TCOL4">
			<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="TCOL1"/>
			</fo:table-cell>
			<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="TCOL2"/>
			</fo:table-cell>
			<xsl:if test="TCOL3">
				<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
					<xsl:apply-templates select="TCOL3"/>
				</fo:table-cell>
			</xsl:if>
			<xsl:if test="TCOL4">
				<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
					<xsl:apply-templates select="TCOL4"/>
				</fo:table-cell>
			</xsl:if>
				</xsl:when>
				
				<xsl:otherwise>
					<fo:table-cell><fo:block/></fo:table-cell>
						<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
							<xsl:apply-templates select="TCOL1"/>
						</fo:table-cell>
						<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
							<xsl:apply-templates select="TCOL2"/>
						</fo:table-cell>
						<xsl:if test="TCOL3">
								<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
									 <xsl:apply-templates select="TCOL3"/>
								</fo:table-cell>
							</xsl:if>
							 <xsl:if test="TCOL4">
							<fo:table-cell border="0.6pt  groove silver" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
											 <xsl:apply-templates select="TCOL4"/>
					</fo:table-cell>
							</xsl:if>
				</xsl:otherwise>
			</xsl:choose>
		</fo:table-row>
	</xsl:template>
	
	<xsl:template match="TCOL1|TCOL2|TCOL3|TCOL4">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="TABLES">
		<fo:table space-before="6pt" line-height="10pt">
			<fo:table-column column-width="4cm"/>
			<fo:table-column column-width="3cm"/>
			<fo:table-column column-width="9cm"/>
			<fo:table-body font-size="9pt" font-family="sans-serif">
				<fo:table-row>
					<fo:table-cell><fo:block/></fo:table-cell>
					<fo:table-cell text-align="center" background-color="navy" color="yellow" border="1px solid navy">
						<fo:block>Table</fo:block>
					</fo:table-cell>
					<fo:table-cell text-align="center" background-color="navy" color="yellow" border="1px solid navy">
						<fo:block>Rôle de la table</fo:block>
					</fo:table-cell>
				</fo:table-row>
				<xsl:apply-templates select="TABLE"/>
			</fo:table-body>
		</fo:table>
	</xsl:template>
	<xsl:template match="TABLE">
		<fo:table-row>
			<fo:table-cell><fo:block/></fo:table-cell>
			<fo:table-cell border="0.6pt solid navy" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="TNAME"/>
			</fo:table-cell>
			<fo:table-cell border="0.6pt solid navy" text-align="left" padding="0.1cm 0.1cm 0.1cm 0.1cm">
				<xsl:apply-templates select="TUSE"/>
			</fo:table-cell>
		</fo:table-row>
	</xsl:template>
	<xsl:template match="TNAME">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>
	<xsl:template match="TUSE">
		<fo:block>
			<xsl:apply-templates select="*|text()"/>
		</fo:block>
	</xsl:template>

	<xsl:template match="TTABLE|TFIELD">
		<fo:inline font-weight="bold" color="navy">
			<xsl:value-of disable-output-escaping="yes" select="text()"/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TPARAM | PAGE">
		<fo:inline color="teal">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TFM">
		<fo:inline color="green">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TSERVLET">
		<fo:inline color="red">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TSESSION|TPARVAL">
		<fo:inline color="#800000">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TEMPHASE">
		<fo:inline font-weight="bold">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TCITATION">
		<fo:inline font-style="italic">
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>
	<xsl:template match="TCAR">
		<fo:inline>
			<xsl:value-of disable-output-escaping="yes" select="."/>
		</fo:inline>
	</xsl:template>


	<!-- page consacrée aux droits  -->

	<xsl:template name="pagecopyright">
		<fo:block break-before="page" space-before="1cm" font="sans-serif" font-size="16pt" font-weight="bold">
			<xsl:text>${tr.TermsAndConditions}</xsl:text>
		</fo:block>
		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="30pt"/>
		</fo:block>
		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-before="30pt" space-after="15pt">
			<xsl:text>${tr.CopyR_1_1} </xsl:text><fo:inline font-weight="bold" font-size="12pt">EverSuite</fo:inline><xsl:text>${tr.CopyR_1_2}</xsl:text>
		</fo:block>
		
		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="15pt">
			<xsl:text>${tr.CopyR_2}</xsl:text>
		</fo:block>
		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="15pt">
			<xsl:text>${tr.CopyR_3}</xsl:text>
		</fo:block>

		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="15pt">
			<xsl:text>${tr.CopyR_4}</xsl:text>
		</fo:block>

		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="40pt">
			<xsl:text>${tr.CopyR_5_1}</xsl:text><fo:inline font-weight="bold" font-size="12pt">EverSuite</fo:inline><xsl:text>${tr.CopyR_5_2}</xsl:text>
		</fo:block>

		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="10pt">
			 <fo:inline font-weight="bold" font-size="14pt">EverSuite</fo:inline><fo:inline font-size="12pt" font-weight="bold">®</fo:inline> <xsl:text>${tr.CopyR_6}</xsl:text>
		</fo:block>
		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="10pt">
			<xsl:text>${tr.CopyR_7}</xsl:text>
		</fo:block>

		<fo:block text-align="justify" margin-left="4cm" text-align-last="start" font-size="9pt" line-height="12pt" space-after="15pt">
			<xsl:text>EVER TEAM</xsl:text>
		</fo:block>2	</xsl:template>

	<xsl:template match="*">
		<xsl:value-of disable-output-escaping="yes" select="."/>
	</xsl:template>
</xsl:stylesheet>
