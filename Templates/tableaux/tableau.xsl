<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" version="1.0">
   <xsl:output method="xml" encoding="utf-8" standalone="no" />

   <xsl:template match="TABLE">
      <fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">
         <fo:layout-master-set>
            <fo:simple-page-master master-name="all" page-height="16cm" page-width="210mm" margin-top="0cm" margin-bottom="0cm" margin-left="0cm" margin-right="0cm">
               <fo:region-body margin-top="0cm" margin-bottom="0cm" />
               <fo:region-before extent="0cm" />
               <fo:region-after extent="0cm" />
            </fo:simple-page-master>
         </fo:layout-master-set>

         <fo:page-sequence master-reference="all">
            <fo:flow flow-name="xsl-region-body">
               <fo:table width="21cm">
				  <xsl:apply-templates select="TR[1]" mode="Column"/> 
<!--
                  <xsl:call-template name="writeColumn">
                     <xsl:with-param name="quantite" select="@nbcols" />
                  </xsl:call-template>
-->
                  <fo:table-body>
                     <xsl:apply-templates select="TR" />
                  </fo:table-body>
               </fo:table>
            </fo:flow>
         </fo:page-sequence>
      </fo:root>
   </xsl:template>


<xsl:template match="TR">
               <fo:table-row>
   <xsl:choose>            
      <xsl:when test="position() mod 2">            
      <xsl:apply-templates select="TH|TD" mode="cellimpaire"/> 
      </xsl:when>            
      <xsl:otherwise>            
      <xsl:apply-templates select="TH|TD" mode="cell"/> 
      </xsl:otherwise>            
   </xsl:choose>            
               </fo:table-row>
</xsl:template>

<xsl:template match="*"  mode="cellimpaire">

 <fo:table-cell border-width="0.2mm" border-style="solid" >
 <xsl:if test="name(.)='TH'">
   <xsl:attribute name="background-color">green</xsl:attribute>
 </xsl:if>
 <xsl:if test="name(.)='TD'">
   <xsl:attribute name="background-color">lightgreen</xsl:attribute>
 </xsl:if>
 <xsl:if test="@COLSPAN!=''">
   <xsl:attribute name="number-columns-spanned"><xsl:value-of select="@COLSPAN" /></xsl:attribute>
 </xsl:if>
 <xsl:if test="@ROWSPAN!=''">
   <xsl:attribute name="number-rows-spanned"><xsl:value-of select="@ROWSPAN" /></xsl:attribute>
 </xsl:if>
    <fo:block start-indent="3pt" space-before.optimum="5pt" 
             text-align="center" line-height="1em + 2pt">
 <xsl:if test="@nouveau!=''">
   <xsl:attribute name="color">red</xsl:attribute>
 </xsl:if>
 <xsl:if test="@dispo!=''">
   <xsl:attribute name="font-weight">bold</xsl:attribute>
 </xsl:if>
       <xsl:value-of select="."/>
    </fo:block>
   </fo:table-cell>  

</xsl:template>

<xsl:template match="*"  mode="cell">

 <fo:table-cell border-width="0.2mm" border-style="solid" >
 <xsl:if test="name(.)='TH'">
   <xsl:attribute name="background-color">green</xsl:attribute>
 </xsl:if>
 <xsl:if test="@COLSPAN!=''">
   <xsl:attribute name="number-columns-spanned"><xsl:value-of select="@COLSPAN" /></xsl:attribute>
 </xsl:if>
 <xsl:if test="@ROWSPAN!=''">
   <xsl:attribute name="number-rows-spanned"><xsl:value-of select="@ROWSPAN" /></xsl:attribute>
 </xsl:if>
    <fo:block start-indent="3pt" space-before.optimum="5pt" 
             text-align="center" line-height="1em + 2pt">
 <xsl:if test="@nouveau!=''">
   <xsl:attribute name="color">red</xsl:attribute>
 </xsl:if>
 <xsl:if test="@dispo!=''">
   <xsl:attribute name="font-weight">bold</xsl:attribute>
 </xsl:if>
       <xsl:value-of select="."/>
    </fo:block>
   </fo:table-cell>  

</xsl:template>


<xsl:template match="TR" mode="Column">
   <xsl:variable name="quantite" select="0" />
   <xsl:variable name="pos" select="1" />
   <xsl:variable name="maxth" select="count(TH) + 1" />
   <xsl:variable name="maxtd" select="count(TD) + 1" />


    <xsl:call-template name="Column">
       <xsl:with-param name="quantite" select="$quantite" />
       <xsl:with-param name="pos" select="$pos" />
       <xsl:with-param name="maxth" select="$maxth" />
       <xsl:with-param name="maxtd" select="$maxtd" />
    </xsl:call-template>
</xsl:template>




   <xsl:template name="Column">
      <xsl:param name="quantite" />
      <xsl:param name="pos" />
      <xsl:param name="maxth" />
      <xsl:param name="maxtd" />

      <xsl:choose>
         <xsl:when test="$pos &lt; $maxth">
		      <xsl:choose>
		         <xsl:when test="//TABLE/TR[1]/TH[$pos]/@COLSPAN">
				    <xsl:call-template name="Column">
			       	   <xsl:with-param name="quantite" select="$quantite + //TABLE/TR[1]/TH[$pos]/@COLSPAN" />
				       <xsl:with-param name="pos" select="$pos + 1" />
				       <xsl:with-param name="maxth" select="$maxth" />
				       <xsl:with-param name="maxtd" select="$maxtd" />
				    </xsl:call-template>
				 </xsl:when>
		         <xsl:otherwise>
				    <xsl:call-template name="Column">
				       <xsl:with-param name="quantite" select="$quantite + 1" />
				       <xsl:with-param name="pos" select="$pos + 1" />
				       <xsl:with-param name="maxth" select="$maxth" />
				       <xsl:with-param name="maxtd" select="$maxtd" />
				    </xsl:call-template>
		         </xsl:otherwise>
			 </xsl:choose>
         </xsl:when>
         <xsl:otherwise>
		    <xsl:call-template name="Column2">
		       <xsl:with-param name="quantite" select="$quantite" />
		       <xsl:with-param name="pos" select="1" />
		       <xsl:with-param name="maxtd" select="$maxtd" />
		    </xsl:call-template>
         </xsl:otherwise>
      </xsl:choose>
   </xsl:template>
   
   <xsl:template name="Column2">
      <xsl:param name="quantite" />
      <xsl:param name="pos" />
      <xsl:param name="maxtd" />

	  <xsl:variable name="ttot" select="210" />
	  <xsl:variable name="larg" select="$ttot div $quantite" />
      

      <xsl:choose>
         <xsl:when test="$pos&lt;$maxtd">
		      <xsl:choose>
		         <xsl:when test="//TABLE/TR[1]/TD[$pos]/@COLSPAN">
				    <xsl:call-template name="Column2">
				       <xsl:with-param name="quantite" select="$quantite + //TABLE/TR[1]/TD[$pos]/@COLSPAN" />
				       <xsl:with-param name="pos" select="$pos + 1" />
				       <xsl:with-param name="maxtd" select="$maxtd" />
				    </xsl:call-template>
			 	</xsl:when>
		         <xsl:otherwise>
					    <xsl:call-template name="Column2">
					       <xsl:with-param name="quantite" select="$quantite + 1" />
					       <xsl:with-param name="pos" select="$pos + 1" />
					       <xsl:with-param name="maxtd" select="$maxtd" />
					    </xsl:call-template>
		         </xsl:otherwise>
		      </xsl:choose>
         </xsl:when>
         <xsl:otherwise>
            <xsl:call-template name="writeColumn">
               <xsl:with-param name="quantite" select="$quantite" />
               <xsl:with-param name="larg" select="$larg" />
            </xsl:call-template>
         </xsl:otherwise>
      </xsl:choose>
   </xsl:template>
   


   <xsl:template name="writeColumn">
      <xsl:param name="quantite" />
      <xsl:param name="larg" />
      
      <xsl:choose>
         <xsl:when test="$quantite&gt;0">
            <fo:table-column>
		    <xsl:attribute name="column-width"><xsl:value-of select="$larg"/>mm</xsl:attribute>
            </fo:table-column>
            <xsl:call-template name="writeColumn">
               <xsl:with-param name="quantite" select="$quantite - 1" />
               <xsl:with-param name="larg" select="$larg" />
            </xsl:call-template>
         </xsl:when>
      </xsl:choose>
   </xsl:template>
</xsl:stylesheet>

