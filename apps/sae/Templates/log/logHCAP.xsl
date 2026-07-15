<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:fo="http://www.w3.org/1999/XSL/Format"
  xmlns:fox="http://xml.apache.org/fop/extensions"
  version="1.0">
    <xsl:output encoding="UTF-8" version="1.0" doctype-public="xml"/>

    
    
      <!--======================================================================
      Attribute Sets
  =======================================================================-->

  <!--=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
       Root
                               <fo:block font-size="6pt" margin="1mm" padding="1mm" 
                                      border-color="lightgrey"    border-style="solid"    border-width="1pt" >
  =-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-->

  <xsl:attribute-set name="action">
      <xsl:attribute name="font-size">10pt</xsl:attribute>
      <xsl:attribute name="font-weight">bold</xsl:attribute>
      <xsl:attribute name="space-before">2mm</xsl:attribute>
      <xsl:attribute name="space-after">10mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoAction">
      <xsl:attribute name="font-size">10pt</xsl:attribute>
      <xsl:attribute name="space-before">2mm</xsl:attribute>
      <xsl:attribute name="space-after">2mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="uri">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-weight">bold</xsl:attribute>
      <xsl:attribute name="space-before">1mm</xsl:attribute>
      <xsl:attribute name="padding-left">3mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="uriOld">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="color">grey</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="padding-left">5mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoLabel">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">normal</xsl:attribute>
      <xsl:attribute name="text-decoration">underline</xsl:attribute>
      <xsl:attribute name="space-before">0.5mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoValueBox">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="margin-left">1mm</xsl:attribute>
      <xsl:attribute name="padding-left">1mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoValue">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="space-start">3mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoValueBig">
      <xsl:attribute name="font-size">10pt</xsl:attribute>
      <xsl:attribute name="font-weight">bold</xsl:attribute>
      <xsl:attribute name="space-start">3mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="result">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="space-start">3mm</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="title">
      <xsl:attribute name="font-weight">bold</xsl:attribute>
      <xsl:attribute name="font-size">14pt</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="toPresent">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="color">green</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="space-before">1mm</xsl:attribute>
      <xsl:attribute name="space-after">1mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="toPresentBlue">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="color">blue</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="space-before">1mm</xsl:attribute>
      <xsl:attribute name="space-after">1mm</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="infoTabLabel">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
  </xsl:attribute-set>
    
  <xsl:attribute-set name="infoTableHeader">
      <xsl:attribute name="text-align">center</xsl:attribute>
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="font-weight">bold</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="infoTableCategory">
      <xsl:attribute name="text-align">end</xsl:attribute>
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="padding">0.5mm</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="infoTableNumber">
      <xsl:attribute name="text-align">end</xsl:attribute>
      <xsl:attribute name="font-size">8pt</xsl:attribute>
      <xsl:attribute name="font-weight">bold</xsl:attribute>
      <xsl:attribute name="padding">0.5mm</xsl:attribute>
  </xsl:attribute-set>
    
  <xsl:attribute-set name="infoTableText">
      <xsl:attribute name="text-align">end</xsl:attribute>
      <xsl:attribute name="font-size">8pt</xsl:attribute>
      <xsl:attribute name="padding">0.5mm</xsl:attribute>
  </xsl:attribute-set>
    
  <xsl:attribute-set name="infoTableTextStart">
      <xsl:attribute name="text-align">start</xsl:attribute>
      <xsl:attribute name="font-size">8pt</xsl:attribute>
      <xsl:attribute name="padding">0.5mm</xsl:attribute>
  </xsl:attribute-set>
    
  <xsl:attribute-set name="infoTableBorder">
      <xsl:attribute name="border-style">solid</xsl:attribute>
      <xsl:attribute name="border-width">1px</xsl:attribute>
      <xsl:attribute name="border-color">lightgrey</xsl:attribute>
  </xsl:attribute-set>
    
    
    
    


<xsl:template match="LOG">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format"
         xmlns:fox="http://xml.apache.org/fop/extensions">

<!-- Définition de la page -->
    <fo:layout-master-set>
        <fo:simple-page-master master-name="all"
        page-height="21cm" page-width="29.7cm"
            margin-top="0.5cm" margin-bottom="0.5cm"
            margin-left="0.5cm" margin-right="0.5cm">
            <fo:region-body margin-top="1.5cm"  margin-bottom="0.25cm"/>
            <fo:region-before extent="1.5cm" />
            <fo:region-after extent="0.5cm"/>
                </fo:simple-page-master>
    </fo:layout-master-set>
<!-- fin de Définition de la page -->

<!-- contenu de la page -->
  <fo:page-sequence master-reference="all" initial-page-number="1" >

      <!-- En-tête -->
            <fo:static-content flow-name="xsl-region-before">
              <xsl:apply-templates select="INFO"/>
            </fo:static-content>
      <!-- Bas de page -->
            <fo:static-content flow-name="xsl-region-after">
                    <fo:table>
                        <fo:table-column column-width="14cm"/>
                        <fo:table-column column-width="14cm"/>
                        <fo:table-body font-size="9pt">
                            <fo:table-row>
                                <fo:table-cell text-align="start">
                                    <fo:block>Ever Team - ES Compliance</fo:block>
                                </fo:table-cell>
                                <fo:table-cell text-align="end">
                                    <fo:block>
                            ${tr.Page} <fo:page-number/> / <fo:page-number-citation ref-id="terminator"/>
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
            </fo:static-content>
      <!-- Corps du texte -->
          <fo:flow flow-name="xsl-region-body">

              <xsl:apply-templates select="EVENT_SET"/>

              <fo:block id="terminator"/>
          </fo:flow>
      <!--  -->
        </fo:page-sequence>
    </fo:root>
</xsl:template>




    <xsl:template match="INFO">
          <fo:table  >
              <fo:table-column column-width="12cm"/>
              <fo:table-column column-width="2cm"/>
              <fo:table-column column-width="14cm"/>
              <fo:table-body font-size="9pt" >
                  <fo:table-row>
                      <fo:table-cell text-align="center" >
                          <fo:block font-size="12pt" >${tr.HCAPEventLog}</fo:block>
                          <fo:block>${tr.fileGeneratedAt} :&#160; 
                              <xsl:call-template name="formatDateWithoutMillisecond">
                                  <xsl:with-param name="date"><xsl:value-of select="DATE/GENERATION"/></xsl:with-param> 
                              </xsl:call-template>
                          </fo:block>
                      </fo:table-cell>
                      <fo:table-cell>
                          <fo:block/>
                      </fo:table-cell>
                      <fo:table-cell>

                        <fo:table line-height="11pt" >
                            <fo:table-column column-width="7cm"/>
                            <fo:table-column column-width="7cm"/>
                            <fo:table-body font-size="9pt" >
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="title" >${tr.EventsRange} :&#160;
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block xsl:use-attribute-sets="title" >
                                           <xsl:value-of select="EVENT/KEY_MIN"/>-<xsl:value-of select="EVENT/KEY_MAX"/>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                            </fo:table-body>
                        </fo:table>

                      </fo:table-cell>
                  </fo:table-row>
              </fo:table-body>
          </fo:table>
    </xsl:template>


    <xsl:template match="EVENT_SET">


        <fo:block font-size="18pt" text-align="center" space-before="0.5cm" space-after="0.5cm" >${tr.History}</fo:block>
    
    
        <fo:table font-size="6pt" space-before="6pt" line-height="10pt">
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="3.2cm"/>
            <fo:table-column column-width="2cm"/>
            <fo:table-column column-width="21.1cm"/>
            <fo:table-column column-width="1.2cm"/>
            <fo:table-body font-size="9pt" >
                <fo:table-row border-bottom-color="black" border-bottom-style="solid" border-bottom-width="1pt" 
                              border-top-color="black"    border-top-style="solid"    border-top-width="1pt" >
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.n°}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Date}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.IP}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Message}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Validity}</fo:block>
                   </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>

        <xsl:apply-templates select="EVENT"/>

    </xsl:template>

    <xsl:template match="EVENT">


        <fo:table font-size="6pt" space-before="6pt" line-height="10pt">
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="3.2cm"/>
            <fo:table-column column-width="2cm"/>
            <fo:table-column column-width="21.1cm"/>
            <fo:table-column column-width="1.2cm"/>
             <fo:table-body font-size="9pt" >
                <fo:table-row>
                   <xsl:if test="(FINGERPRINT = 'VERIFIED_FALSE') or boolean(MISSING)">
                       <xsl:attribute name="color">red</xsl:attribute>
                       <xsl:attribute name="font-style">italic</xsl:attribute>
                   </xsl:if>
                   <xsl:if test="(FINGERPRINT = 'VERIFIED_TRUE')">
                       <xsl:attribute name="color">green</xsl:attribute>
                   </xsl:if>
                   <xsl:if test="boolean(MISSING)">
                       <fo:table-cell text-align="end" >
                         <fo:block font-size="6pt" margin-right="2mm" ><xsl:value-of select="HC_KEY"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell number-columns-spanned="9" text-align="center" >
                         <fo:block font-weight="bold" >${tr.EventNotFound} - ${tr.EventNotFound} - ${tr.EventNotFound} - ${tr.EventNotFound}</fo:block>
                       </fo:table-cell>
                   </xsl:if>
                   <xsl:if test="not(MISSING)">
                       <fo:table-cell text-align="end" >
                         <fo:block font-size="6pt" margin-right="2mm" ><xsl:value-of select="HC_KEY"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                            <fo:block font-size="6pt" >
                              <xsl:call-template name="formatDate">
                                  <xsl:with-param name="date"><xsl:value-of select="HC_DATE"/></xsl:with-param> 
                              </xsl:call-template>
                            </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:value-of select="HC_IP"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:value-of select="HC_CONTENT"/></fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:if test="FINGERPRINT = 'false'">${tr.ALTERED}</xsl:if></fo:block>
                       </fo:table-cell>
                   </xsl:if>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template name="formatDate">
        <xsl:param name="date"  /> 
        <xsl:value-of select="substring-before($date, '+')"/>+<xsl:value-of select="substring(substring-after($date, '+'), 1 , 2)"/>:<xsl:value-of select="substring(substring-after($date, '+'), 3 , 5)"/>
    </xsl:template>

    <xsl:template name="formatDateWithoutMillisecond">
        <xsl:param name="date"  /> 
        <xsl:value-of select="substring-before($date, '.')"/>
    </xsl:template>


</xsl:stylesheet>
