<?xml version="1.0" encoding="ISO-8859-1"?>

<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Mode>show</Mode>
    <FieldList>all</FieldList>
    <LinkType>both</LinkType>
    <generic>yes</generic>
    <rs>CSDOCS</rs>
    <Keys>${Keys}</Keys>
  </param>
</params>
-->

<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
   <xsl:output  encoding="ISO-8859-1" />

   <xsl:template match="/">
      <html>
         <head>
			<!--	<xsl:apply-templates  mode="head" />-->
            <title></title>
         </head>

         <body>
          <div style="font-family: Arial; font-size: 16pt; background-color: white">Revue de presse du jour</div>
         <hr/>
          <div style="font-family: Arial; font-size: 10pt"> 
		<xsl:value-of  select="ESDMS_PRESSE/NumberOfRecords" /> nouvelles références.</div>
                
								<xsl:apply-templates  />
								
						<!--	TRI  dans un apply-templates -->
<!--				<xsl:apply-templates select="*">
              <xsl:sort select="TITRE"/>
            </xsl:apply-templates>-->
					
         </body>
      </html>
   </xsl:template>

   <xsl:template match="*">
      <div>
			<!-- TRI  dans un for-each   =  meilleure solution de tri -->
					 <xsl:for-each select="record" > 
                   <xsl:sort select="EXTRAITDE" /> 
         					 <xsl:call-template name="biblio" />
				   </xsl:for-each> 
      </div>
   </xsl:template>
   
   

   <xsl:template name="biblio">
      <div align="left" style="display: block; font-family: Tahoma; font-size: 14pt; font-weight: bold; color: #003366">
         <br />
         <xsl:value-of  select="TITRE" />
      </div>
      <div align="left" style="display: block; font-family: Tahoma; font-size: 12pt; color:black">
         <xsl:value-of  select="AUTEUR" />, <span style=" font-style:italic">
         <xsl:value-of  select="EXTRAITDE" /></span>  <span  style="font-style:italic">
        <xsl:value-of  select="DATES" />
      </span>  
      </div>     
      <div align="left" style="display: block; font-family: Tahoma; font-size: 10pt; color:teal">
        <xsl:value-of  select="MOTSCLES" />
      </div>
   </xsl:template>


 <xsl:template match="text()"/>

</xsl:stylesheet>
