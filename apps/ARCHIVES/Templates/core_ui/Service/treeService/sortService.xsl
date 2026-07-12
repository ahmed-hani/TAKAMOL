<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<xsl:output method = "xml"  version="1.0" encoding="UTF-8" omit-xml-declaration="no"  indent="yes"  />
<xsl:template match="/export">

    <xsl:element  name = "export">
    
       <xsl:for-each select="TYPO_SERV_HAUT">
       
           <!--xsl:element  name = "TYPO_SERV_HAUT"-->

               <xsl:copy-of select="."/>
           <!--/xsl:element-->
       </xsl:for-each>

       <xsl:for-each select="SERVICE">

           <xsl:element  name = "SERVICE">

               <xsl:attribute name="Id"><xsl:value-of select="@Id"/></xsl:attribute>

                   <xsl:apply-templates select="record">
                   <xsl:sort select="SER_LIBELLE" data-type="text" order="ascending" />
                   </xsl:apply-templates>
           </xsl:element>
       </xsl:for-each>

    </xsl:element>

</xsl:template>


<xsl:template match="record">

    <xsl:element  name = "record">
    
       <xsl:for-each select="*|@*">
           <xsl:copy-of select="."/>
       </xsl:for-each> 
       <!--xsl:element  name = "SER_HAS_SUB"><xsl:value-of select="count(//record[SER_SER_KEY = current()/SER_KEY])"/></xsl:element-->

    </xsl:element>

</xsl:template>



</xsl:stylesheet>