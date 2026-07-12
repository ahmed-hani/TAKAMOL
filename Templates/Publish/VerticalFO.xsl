<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	xmlns:fo="http://www.w3.org/1999/XSL/Format"
	xmlns:fox="http://xml.apache.org/fop/extensions"
	version="1.0">

	
<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
  	<Keys>${Keys}</Keys>
    <Mode>show</Mode>
    <FieldList>all</FieldList>
    <LinkType>both</LinkType> 
	  <xml>yes</xml>
  </param>
</params>
-->
<xsl:template match="${TableName}">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">

<!-- Définition de la page -->
  <fo:layout-master-set>
    <fo:simple-page-master master-name="all"
		page-height="29.7cm" page-width="21cm"
        	margin-top="1.5cm" margin-bottom="1.5cm" 
        	margin-left="2cm" margin-right="1.5cm">
			<fo:region-body margin-top="3cm"  margin-bottom="1cm"/>
			<fo:region-before extent="3cm" />
			<fo:region-after extent="1cm"/>
    </fo:simple-page-master>
  </fo:layout-master-set>

<!-- contenu de la page -->
	<fo:page-sequence master-reference="all" format="1" initial-page-number="1">

  <!-- En-tête -->
	<fo:static-content flow-name="xsl-region-before">
		<fo:table  line-height="11pt">
			<fo:table-column column-width="3cm"/>
			<fo:table-column column-width="14cm"/>
	    	<fo:table-body font-size="9pt" font-family="sans-serif">
  	   			<fo:table-row>
           			<fo:table-cell text-align="left">
	 	       			<fo:block>
				       		<fo:external-graphic src="imagesdoc/LogoEver.jpg" />
				    	</fo:block>
		    		</fo:table-cell>
           			<fo:table-cell text-align="right" >
		      			<fo:block line-height="15pt" color="silver">
						Table <fo:inline font-weight="bold"> <xsl:value-of select="TableDesc"  /></fo:inline>
			   			</fo:block>
		      			<fo:block line-height="15pt" color="silver">
						[ <fo:inline font-weight="bold"> <xsl:value-of select="name(.)"/></fo:inline> ]
			   			</fo:block>
			   		</fo:table-cell>
  	   	  		</fo:table-row>
        	</fo:table-body>
     	</fo:table>
	</fo:static-content>
  <!-- Bas de page -->
	<fo:static-content flow-name="xsl-region-after">
		<fo:table >
			<fo:table-column column-width="8cm"/>
			<fo:table-column column-width="9.5cm"/>
	    	<fo:table-body font-size="9pt" font-family="serif" line-height="1em + 2pt">
  	   			<fo:table-row>
           			<fo:table-cell text-align="left">
	 	       			<fo:block>
				       		Ever Team - everteam     
				    	</fo:block>
		    		</fo:table-cell>
           			<fo:table-cell text-align="right" >
		      			<fo:block>
							Page <fo:page-number/> sur <fo:page-number-citation  ref-id="terminator"/> 
			   			</fo:block>
   			   		</fo:table-cell>
  	   	  		</fo:table-row>
        	</fo:table-body>
     	</fo:table>
		</fo:static-content>
  <!-- Corps du texte -->
	<fo:flow flow-name="xsl-region-body">
		<fo:block text-align="center" color="black" font-size="14pt">
			Table <fo:inline font-weight="bold"> <xsl:value-of select="TableDesc" /></fo:inline>
		</fo:block>
 		<xsl:apply-templates select="record" />
 		<fo:block id="terminator" />
	</fo:flow>
	</fo:page-sequence>
</fo:root>
</xsl:template>


<!-- analyse des balises pour le texte -->
<xsl:template match="record">
	
	<fo:block text-align="center">
		<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-before="1cm"/> 
  	</fo:block>
	<fo:block text-align="start" font-size="9pt" font-family="sans-serif" line-height="10pt">
		Numéro <fo:inline font-weight="bold" >
				<xsl:value-of select="DKEY|CSUKFIELD"/>
				</fo:inline>
	</fo:block>
	<fo:block text-align="center">
		<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/> 
  	</fo:block>

<!-- Tableau de données -->
	<fo:table space-before="6pt" line-height="10pt">
		<fo:table-column column-width="3cm"/>
		<fo:table-column column-width="14cm"/>
		<fo:table-body font-size="9pt" font-family="sans-serif">
		
				<xsl:apply-templates select="*"/>
		
		</fo:table-body>
	</fo:table>  	
</xsl:template> 	

<!-- Traitement des enregistrements -->
<xsl:template match="*">

	<xsl:choose>
		<!-- champs doublons -->
			<xsl:when test="name(.) = 'CSUKFIELD'"/>
			<xsl:when test="name(.) = 'UniqueKeyValue'"/>

      <!-- champs du document -->		
      <xsl:when test="name(.) = 'DOCDKEY'" />
      <xsl:when test="name(.) = 'DOCNAME'" />
      	
      <!-- champs XML de la notice CSDOCUM -->
      <xsl:when test="name(.) = 'DXML'" />

		<xsl:otherwise>
      <xsl:if test=".!=''">
  			<fo:table-row>
  				<fo:table-cell text-align="start" >
  					<fo:block><xsl:value-of select="@label"/></fo:block> 
  				</fo:table-cell>
  				<fo:table-cell text-align="start">
  					<fo:block  color="navy" linefeed-treatment="preserve" > 
               <xsl:call-template  name="rech-remplacer">
                 <xsl:with-param name="entree"><xsl:value-of select="."/></xsl:with-param>
                 <xsl:with-param name="cherche">/</xsl:with-param>
                 <xsl:with-param name="remplace"> /</xsl:with-param>
               </xsl:call-template>
            </fo:block> 
  				</fo:table-cell>
  			</fo:table-row>
      </xsl:if>
		</xsl:otherwise> 				
	</xsl:choose>
</xsl:template>


<!-- fonction pour remplacer un caractère '$cherche'(ex."/") par une chaîne de carc. '$remplace' (ex. " /") -->
<!-- pour permettre le passge à la ligne des listes importantes -->
  <xsl:template  name="rech-remplacer">
    <xsl:param name="entree"/>
    <xsl:param name="cherche"/>
    <xsl:param name="remplace"/>

  	<xsl:choose>
  		<xsl:when test="$cherche and contains($entree,$cherche)">
       		<xsl:value-of select="substring-before($entree,$cherche)"/>
       		<xsl:value-of select="$remplace"/>
       		<xsl:call-template  name="rech-remplacer">
           		<xsl:with-param name="entree" select="substring-after($entree,$cherche)"/>
           		<xsl:with-param name="cherche" select="$cherche"/>
           		<xsl:with-param name="remplace" select="$remplace"/>
       		</xsl:call-template>
	    </xsl:when>
  		<xsl:otherwise>
          <xsl:value-of select="$entree"/>
   		</xsl:otherwise>
	</xsl:choose>
  </xsl:template>



</xsl:stylesheet>

