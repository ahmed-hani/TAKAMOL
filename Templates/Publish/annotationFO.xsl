<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	xmlns:fo="http://www.w3.org/1999/XSL/Format"
	xmlns:fox="http://xml.apache.org/fop/extensions"
	version="1.0">

	

<xsl:template match="/annotations">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">

<!-- Définition de la page -->
  <fo:layout-master-set>
    <fo:simple-page-master master-name="all"
		page-height="29.7cm" page-width="21cm"
        	margin-top="1.5cm" margin-bottom="1.5cm" 
        	margin-left="2cm" margin-right="1.5cm">
			<fo:region-body margin-top="1cm"  margin-bottom="1cm"/>
			<fo:region-before extent="1cm" />
			<fo:region-after extent="1cm"/>
    </fo:simple-page-master>
  </fo:layout-master-set>

<!-- contenu de la page -->
	<fo:page-sequence master-reference="all" format="1" initial-page-number="1">

  <!-- En-tête -->
	<fo:static-content flow-name="xsl-region-before">
		      			<fo:block />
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
				       		Ever Team - EverSuite      
				    	</fo:block>
		    		</fo:table-cell>
           			<fo:table-cell text-align="right" >
		      			<fo:block/>
   			   		</fo:table-cell>
  	   	  		</fo:table-row>
        	</fo:table-body>
     	</fo:table>
		</fo:static-content>
  <!-- Corps du texte -->
	<fo:flow flow-name="xsl-region-body">
		<fo:block text-align="center" vertical-align="middle" color="black" font-size="14pt" font-weight="bold">
           <!-- le contenu de l'attribut label provient du terme du dico : Annotations --> 
               &#160;&#160;<xsl:value-of select="./@label"/>&#160;&#160;
		</fo:block>
  	<fo:block text-align="center">
  		<fo:leader leader-pattern="rule" rule-thickness="3pt" leader-length="100%" space-before="1cm"/> 
    </fo:block>
 		<xsl:apply-templates select="annotation" />
	</fo:flow>
	</fo:page-sequence>
</fo:root>
</xsl:template>


<!-- analyse des balises pour le texte -->
<xsl:template match="annotation">
	
<!-- Tableau de données -->
	<fo:table space-before="6pt" line-height="10pt">
		<fo:table-column column-width="0.6mm"/>
		<fo:table-column column-width="16.4mm"/>
		<fo:table-body font-size="10pt" font-family="sans-serif">
		
  			<fo:table-row>
  				<fo:table-cell>
  			    	<fo:block>
  			        	<fo:external-graphic src="icons/icon128/note.gif" content-width="6mm" /> 
					</fo:block> 
  				</fo:table-cell>
  				<fo:table-cell>

					<fo:table space-before="6pt" line-height="10pt">
						<fo:table-column column-width="4.2cm"/>
						<fo:table-column column-width="0.2cm"/>
						<fo:table-column column-width="12cm"/>
						<fo:table-body font-size="10pt" font-family="sans-serif">
						
				  			<fo:table-row>
				  				<fo:table-cell text-align="end" >
				                    <!-- le contenu de l'attribut label provient du terme du dico : AnnotNumber --> 
				  					<fo:block><xsl:value-of select="./num/@label"/></fo:block> 
				  				</fo:table-cell>
				  				<fo:table-cell>  					<fo:block/>  				</fo:table-cell>
				  				<fo:table-cell text-align="start">
				  					<fo:block  color="navy" linefeed-treatment="preserve" >
				               <xsl:value-of select="./num"/>
				            </fo:block> 
				  				</fo:table-cell>
				  			</fo:table-row>
						
				  			<fo:table-row>
				  				<fo:table-cell text-align="end" >
				                    <!-- le contenu de l'attribut label provient du terme du dico : AnnotUser --> 
				  					<fo:block><xsl:value-of select="./user/@label"/></fo:block> 
				  				</fo:table-cell>
				  				<fo:table-cell>  					<fo:block/>  				</fo:table-cell>
				  				<fo:table-cell text-align="start">
				  					<fo:block  color="navy" linefeed-treatment="preserve" >
				               <xsl:value-of select="./user"/>
				            </fo:block> 
				  				</fo:table-cell>
				  			</fo:table-row>
						
				  			<fo:table-row>
				  				<fo:table-cell text-align="end" >
				                    <!-- le contenu de l'attribut label provient du terme du dico : AnnotType --> 
				  					<fo:block><xsl:value-of select="./type/@label"/></fo:block> 
				  				</fo:table-cell>
				  				<fo:table-cell>  					<fo:block/>  				</fo:table-cell>
				  				<fo:table-cell text-align="start">
				  					<fo:block  color="navy" linefeed-treatment="preserve" >
				               <xsl:value-of select="./type"/>
				            </fo:block> 
				  				</fo:table-cell>
				  			</fo:table-row>
						
				  			<fo:table-row>
				  				<fo:table-cell text-align="end" >
				                    <!-- le contenu de l'attribut label provient du terme du dico : AnnotDatemod --> 
				  					<fo:block><xsl:value-of select="./datemod/@label"/></fo:block> 
				  				</fo:table-cell>
				  				<fo:table-cell>  					<fo:block/>  				</fo:table-cell>
				  				<fo:table-cell text-align="start">
				  					<fo:block  color="navy" linefeed-treatment="preserve" >
				               <xsl:value-of select="./datemod"/>
				            </fo:block> 
				  				</fo:table-cell>
				  			</fo:table-row>
						
				  			<fo:table-row>
				  				<fo:table-cell text-align="end" >
				                    <!-- le contenu de l'attribut label provient du terme du dico : AnnotText --> 
				  					<fo:block><xsl:value-of select="./text/@label"/></fo:block> 
				  				</fo:table-cell>
				  				<fo:table-cell>  					<fo:block/>  				</fo:table-cell>
				  				<fo:table-cell text-align="start">
				  					<fo:block font-size="10pt" font-weight="bold" color="navy" linefeed-treatment="preserve" >
				               <xsl:value-of select="./text"/>
				            </fo:block> 
				  				</fo:table-cell>
				  			</fo:table-row>
						</fo:table-body>
					</fo:table>  	

  				</fo:table-cell>

  			</fo:table-row>
		</fo:table-body>
	</fo:table>  	


	<fo:block text-align="center">
		<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/> 
  	</fo:block>

</xsl:template> 	


</xsl:stylesheet>

