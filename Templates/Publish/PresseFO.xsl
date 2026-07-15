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


 <fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions">

<!-- Définition de la page -->
	<fo:layout-master-set>
		<fo:simple-page-master master-name="all"
			page-height="29.7cm" page-width="21cm"
        	margin-top="1.5cm" margin-bottom="1cm" 
        	margin-left="2cm" margin-right="1.5cm">
			<fo:region-body margin-top="2cm"  margin-bottom="1cm"/>
			<fo:region-before extent="2cm" />
			<fo:region-after extent="1cm"/>
		</fo:simple-page-master>
  </fo:layout-master-set>
<!-- fin de Définition de la page -->

<!-- corps du texte -->
  <fo:page-sequence master-reference="all" initial-page-number="1" >

	<fo:static-content flow-name="xsl-region-before">
		<fo:table  line-height="11px">
			<fo:table-column column-width="3cm"/>
			<fo:table-column column-width="14.5"/>
	    	<fo:table-body font-size="9pt" font-family="sans-serif">
  	   			<fo:table-row>
           			<fo:table-cell text-align="left">
	 	       			<fo:block>
				       		<fo:external-graphic src="imagesdoc/LogoEver.jpg" />
				    	</fo:block>
		    		</fo:table-cell>
           			<fo:table-cell text-align="center">
		      			<fo:block font-size="12pt" font-weight="bold" space-before="6pt"  line-height="20pt">
							Revue de Presse
			   			</fo:block>
   			   		</fo:table-cell>
  	   	  		</fo:table-row>
        	</fo:table-body>
     	</fo:table>
	</fo:static-content>

	<fo:static-content flow-name="xsl-region-after">
		<fo:table >
			<fo:table-column column-width="8cm"/>
			<fo:table-column column-width="9.5cm"/>
	    	<fo:table-body font-size="9pt" font-family="serif" line-height="1em + 2pt">
  	   			<fo:table-row>
           			<fo:table-cell text-align="left">
	 	       			<fo:block>
				       		Ever Team - EverSuite      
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
	
	<fo:flow flow-name="xsl-region-body">
 		<xsl:apply-templates select="record" />
 		<fo:block id="terminator" />
	</fo:flow>
	</fo:page-sequence>
 </fo:root>
</xsl:template>


<!-- analyse des noeuds -->

<xsl:template match="record">
	<fo:block text-align="center" space-before="3pt">
		  		<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="3pt"/> 
	</fo:block>

  <fo:block  text-align="start" margin-left="1cm" font="sans-serif"  
      space-before.conditionality="retain"  keep-with-next.within-page="always">
  	<fo:inline font-size="12pt"  font-weight="bold"> 
	  	<xsl:value-of disable-output-escaping="yes" select="TITRE"/>
    </fo:inline>
    <fo:inline  font-size="12pt" >, <xsl:value-of disable-output-escaping="yes" select="AUTEUR"/></fo:inline>
  </fo:block>

  <fo:block  text-align="start" margin-left="1cm" font="sans-serif"  space-before="6pt" font-size="9pt" font-style="italic"
      space-before.conditionality="retain"  keep-with-next.within-page="always">
			<xsl:value-of disable-output-escaping="yes" select="EXTRAITDE"/>, <xsl:value-of disable-output-escaping="yes" select="DATES"/>
  </fo:block>

  <fo:block  text-align="end" font-size="9pt" margin-left="2cm" font="sans-serif"   space-before="3pt" 
      space-before.conditionality="retain"  keep-with-next.within-page="always">
		  Mots-clés : <xsl:value-of disable-output-escaping="yes" select="MOTSCLES"/>
  </fo:block>
  <fo:block  text-align="end"  font="sans-serif" font-size="9pt" 
      space-before.conditionality="retain"  keep-with-next.within-page="always">
			Référence interne : N°<xsl:value-of disable-output-escaping="yes" select="ENREG"/>
  </fo:block>
</xsl:template>


</xsl:stylesheet>
