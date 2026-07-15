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
                                    <fo:block>EVER-TEAM - ES Compliance</fo:block>
                                </fo:table-cell>
                                <fo:table-cell text-align="end">
                                    <fo:block>
                            ${tr.Page} <fo:page-number/>
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
            </fo:static-content>
      <!-- Corps du texte -->
          <fo:flow flow-name="xsl-region-body">

             <xsl:apply-templates select="INFO/PREVIOUS_LOG"/>
             <xsl:apply-templates select="EVENT_SET"/>

          </fo:flow>
      <!--  -->
        </fo:page-sequence>
    </fo:root>
</xsl:template>




    <xsl:template match="INFO">
          <fo:table>
              <fo:table-column column-width="12cm"/>
              <fo:table-column column-width="2cm"/>
              <fo:table-column column-width="14cm"/>
              <fo:table-body font-size="9pt" >
                  <fo:table-row>
                      <fo:table-cell text-align="center" >
                          <fo:block font-size="12pt" >${tr.EventLog}</fo:block>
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




    <xsl:template match="PREVIOUS_LOG">
    <fo:block>verification : <xsl:value-of select="VERIFICATION" /></fo:block>
    <fo:block>signatures : <xsl:value-of select="count(SIGNATURES/SIGNATURE)" /></fo:block>
    <fo:block><xsl:value-of select="VERIFICATION" /></fo:block>
    <fo:block><xsl:value-of select="VERIFICATION" /></fo:block>
          <xsl:if test="(VERIFICATION = 'VERIFIED_FALSE')  or boolean(ERROR)">
	          <fo:table >
	              <fo:table-column column-width="5cm"/>
	              <fo:table-column column-width="3cm"/>
	              <fo:table-column column-width="20cm"/>
	              <fo:table-body font-size="9pt" >

	                  <fo:table-row>
	                      <fo:table-cell text-align="center" >
	                          <fo:block font-size="12pt" >ERROR</fo:block>
	                      </fo:table-cell>
	                      <fo:table-cell>
	                          <fo:block/>
	                      </fo:table-cell>
	                      <fo:table-cell>
	                          <fo:block>
								<xsl:value-of select="ERROR"></xsl:value-of>
	                          </fo:block>
	                      </fo:table-cell>
	                  </fo:table-row>

	              </fo:table-body>
	          </fo:table>
          </xsl:if>

          <xsl:if test="boolean(SIGNATURES/SIGNATURE)">
	          <fo:table >
	              <fo:table-column column-width="3cm"/>
	              <fo:table-column column-width="5cm"/>
	              <fo:table-column column-width="3cm"/>
	              <fo:table-column column-width="17cm"/>
	              <fo:table-body font-size="9pt" >

		          <xsl:for-each select="SIGNATURES/SIGNATURE">
	                  <fo:table-row>
	                      <fo:table-cell text-align="center" >
	                          <fo:block />
	                      </fo:table-cell>
	                      <fo:table-cell>
                              <fo:block><xsl:value-of select="ALIAS" /></fo:block>
	                      </fo:table-cell>
	                      <fo:table-cell>
                              <fo:block><xsl:value-of select="ALGO" /></fo:block>
	                      </fo:table-cell>
	                      <fo:table-cell>
                              <fo:block><xsl:value-of select="DATA_BASE64" /></fo:block>
	                      </fo:table-cell>
	                  </fo:table-row>
		          </xsl:for-each>
	              </fo:table-body>
	          </fo:table>
          </xsl:if>


    </xsl:template>


    <xsl:template match="EVENT_SET">


        <fo:block font-size="18pt" text-align="center" space-before="0.5cm" space-after="0.5cm" >${tr.History}</fo:block>


        <fo:table font-size="6pt" space-before="6pt" line-height="10pt">
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="3cm"/>
            <fo:table-column column-width="3cm"/>
            <fo:table-column column-width="1cm"/>
            <fo:table-column column-width="2.5cm"/>
            <fo:table-column column-width="2cm"/>
            <fo:table-column column-width="5cm"/>
            <fo:table-column column-width="7.4cm"/>
            <fo:table-column column-width="2.4cm"/>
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
                     <fo:block font-size="6pt" >${tr.System}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Module}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.User}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Category}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Action}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Detail}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="center">
                     <fo:block font-size="6pt" >${tr.Result}</fo:block>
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
            <fo:table-column column-width="3cm"/>
            <fo:table-column column-width="3cm"/>
            <fo:table-column column-width="1cm"/>
            <fo:table-column column-width="2.5cm"/>
            <fo:table-column column-width="2cm"/>
            <fo:table-column column-width="5cm"/>
            <fo:table-column column-width="7.4cm"/>
            <fo:table-column column-width="2.4cm"/>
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
                         <fo:block font-size="6pt" margin-right="2mm" ><xsl:value-of select="BE_KEY"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell number-columns-spanned="9" text-align="center" >
                         <fo:block font-weight="bold" >${tr.EventNotFound} - ${tr.EventNotFound} - ${tr.EventNotFound} - ${tr.EventNotFound}</fo:block>
                       </fo:table-cell>
                   </xsl:if>
                   <xsl:if test="not(MISSING)">
                       <fo:table-cell text-align="end" >
                         <fo:block font-size="6pt" margin-right="2mm" ><xsl:value-of select="BE_KEY"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                            <fo:block font-size="5pt" >
                              <xsl:call-template name="formatDate">
                                  <xsl:with-param name="date"><xsl:value-of select="BE_DATE"/></xsl:with-param>
                              </xsl:call-template>
                            </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:value-of select="BE_SYSTEM"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" >
                              <xsl:call-template name="formatService">
                                  <xsl:with-param name="service"><xsl:value-of select="BE_SERVICE"/></xsl:with-param>
                              </xsl:call-template>
                         </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="center">
                         <fo:block font-size="6pt" ><xsl:value-of select="BE_ID_USER"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:value-of select="BE_EVT_CLASS"/></fo:block>
                       </fo:table-cell>


       <!--         CHGPRFDOC        -->
       <xsl:if test="BE_ACTION = 'CHGPRFDOC'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentChangeProfil}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="splitUris">
                                    <xsl:with-param name="uris"><xsl:value-of select="BE_URI"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.NewProfile} :
                               </fo:block>
                               <xsl:call-template  name="cutData">
								   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
								   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
							   </xsl:call-template>
                           </xsl:if>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
       </xsl:if>
       <!--         CHGPRFDOC        -->

       <!--         DOCDOWNLOAD        -->
       <xsl:if test="BE_ACTION = 'DOCDOWNLOAD'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentDownloaded}
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
       </xsl:if>
       <!--         DOCDOWNLOAD        -->

       <!--         MODIFY        -->
       <xsl:if test="BE_ACTION = 'MODIFY'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentNoticeIsModified}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.Profile} :
                               </fo:block>
                               <fo:block xsl:use-attribute-sets="infoValueBox">
                                   <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_PRFURI"/></fo:block>
                               </fo:block>
                           </xsl:if>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
       </xsl:if>
       <!--         DOCMODIFY        -->

       <!--         DOCPUT        -->
       <xsl:if test="(BE_ACTION = 'DOCPUT') or
                     (BE_ACTION = 'DOCPUT_VERIFIED') or
                     (BE_ACTION = 'DOCPUT_ERROR')" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsAddedToSae}
                           <xsl:if test="BE_ACTION = 'DOCPUT_VERIFIED'" >
	                           <fo:block xsl:use-attribute-sets="infoAction">
	                              ${tr.DocVerifiedAfterPut}
	                           </fo:block>
                           </xsl:if>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                               <fo:block  xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_RESULT"/></fo:block>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                          <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ConservationProfile} :
                           </fo:block>
                           <fo:block font-size="6pt" font-style="italic" margin-left="2mm" >
                               <xsl:value-of select="BE_PRFURI"/>
                           </fo:block>
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.Localisation} :
                               </fo:block>
                               <fo:block xsl:use-attribute-sets="infoValueBox">
                                   <xsl:for-each select="BE_INFOSOUT/suburis/suburi">
                                      <fo:block space-start="0.3cm">
                                        <xsl:call-template  name="cutData">
										   <xsl:with-param name="data"><xsl:value-of select="."/></xsl:with-param>
										   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
										</xsl:call-template>
                                      </fo:block>
                                   </xsl:for-each>
                               </fo:block>
                           </xsl:if>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Fingerprint} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="paddTextSize">
                                  <xsl:with-param name="signature"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                  <xsl:with-param name="size">50</xsl:with-param>
                              </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
					       <xsl:if test="(BE_ACTION = 'DOCPUT_ERROR')" >
                                <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_RESULT"/></fo:block>
					       </xsl:if>
                         <fo:block />
                       </fo:table-cell>
       </xsl:if>
       <!--         DOCPUT        -->

       <!--         DOCREMOVE        -->
       <xsl:if test="BE_ACTION = 'DOCREMOVE'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsRemovedFromSae}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
       </xsl:if>
       <!--         DOCREMOVE        -->

       <!--         DOCTRSF        -->
       <xsl:if test="BE_ACTION = 'DOCTRSF'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsTransferred}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.NewLocalisation} :
                               </fo:block>
                               <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                   <xsl:for-each select="BE_INFOSOUT/suburis/suburi">
                                      <fo:block space-start="0.3cm">
                                        <xsl:call-template  name="cutData">
										   <xsl:with-param name="data"><xsl:value-of select="."/></xsl:with-param>
										   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
										</xsl:call-template>
                                      </fo:block>
                                   </xsl:for-each>
                               </fo:block>
                           </xsl:if>
                           <fo:block/>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Fingerprint} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="paddTextSize">
                                  <xsl:with-param name="signature"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                  <xsl:with-param name="size">50</xsl:with-param>
                              </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ></fo:block>
                       </fo:table-cell>
       </xsl:if>
       <!--         DOCTRSF        -->

       <!--         MNGPURGE        -->
       <xsl:if test="BE_ACTION = 'MNGPURGE'" >
             <xsl:if test="BE_MESSAGE = 'prepareUpdateProfileChangePurgeDelay'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.PurgeDelayForProfileIsModified}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ProfileUri} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValue">
                              <xsl:value-of select="BE_PRFURI"/>
                           </fo:block>

                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.PurgeDelay} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValue">
	                            <xsl:call-template name="delayTable">
	                                <xsl:with-param name="newY"><xsl:value-of select="BE_INFOSOUT/DELAY/YEAR"/></xsl:with-param>
	                                <xsl:with-param name="newM"><xsl:value-of select="BE_INFOSOUT/DELAY/MONTH"/></xsl:with-param>
	                                <xsl:with-param name="newD"><xsl:value-of select="BE_INFOSOUT/DELAY/DAY"/></xsl:with-param>
	                                <xsl:with-param name="oldY"><xsl:value-of select="BE_INFOSIN/DELAY/YEAR"/></xsl:with-param>
	                                <xsl:with-param name="oldM"><xsl:value-of select="BE_INFOSIN/DELAY/MONTH"/></xsl:with-param>
	                                <xsl:with-param name="oldD"><xsl:value-of select="BE_INFOSIN/DELAY/DAY"/></xsl:with-param>
	                            </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ></fo:block>
                       </fo:table-cell>
             </xsl:if>
             <xsl:if test="BE_MESSAGE != 'prepareUpdateProfileChangePurgeDelay'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.ProfilePurgeIsModified}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ProfileUri} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValue">
                              <xsl:value-of select="BE_PRFURI"/>
                           </fo:block>

                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Message} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValue">
                              <xsl:value-of select="BE_MESSAGE"/>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ></fo:block>
                       </fo:table-cell>
             </xsl:if>
       </xsl:if>
       <!--         MNGPURGE        -->

       <!--         MANAGE        -->
       <xsl:if test="BE_ACTION = 'MANAGE'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.ProfileIsModified}
                               <fo:block font-size="6pt" color="lightgrey" >
                                  <xsl:value-of select="BE_MESSAGE"/>
                               </fo:block>
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                            <xsl:call-template name="displayProfile">
                                <xsl:with-param name="uri"><xsl:value-of select="BE_PRFURI"/></xsl:with-param>
                                <xsl:with-param name="prf"><xsl:value-of select="BE_INFOSOUT"/></xsl:with-param>
                            </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ></fo:block>
                       </fo:table-cell>
       </xsl:if>
       <!--         MANAGE        -->

       <!--         PURGEOBJECTDOC        -->
       <xsl:if test="BE_ACTION = 'PURGEOBJECTDOC'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsPurgedFromProfile}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>

                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Profile} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                               <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_PRFURI"/></fo:block>
                           </fo:block>

                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ></fo:block>
                       </fo:table-cell>
       </xsl:if>
       <!--         PURGEOBJECTDOC        -->

       <!--         USERCNX        -->
       <xsl:if test="BE_ACTION = 'USERCNX'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  > ${tr.UserConnexion}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoLabel" >${tr.LoggedAs}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSOUT"/></fo:block>
                            <!--fo:block xsl:use-attribute-sets="infoLabel" >${tr.fromIP}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSIN"/></fo:block-->
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
       </xsl:if>
       <!--         USERCNX        -->

       <!--         USERFAILEDCNX        -->
       <xsl:if test="BE_ACTION = 'USERFAILEDCNX'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  > ${tr.UserConnexionFailed}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoLabel" >${tr.TryToLogAs}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSOUT"/></fo:block>
                            <!--fo:block xsl:use-attribute-sets="infoLabel" >${tr.fromIP}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSIN"/></fo:block-->
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
       </xsl:if>
       <!--         USERFAILEDCNX        -->

       <!--         USERFAILEDOVERLIMITSCNX        -->
       <xsl:if test="BE_ACTION = 'USERFAILEDOVERLIMITSCNX'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  > ${tr.UserMaxConnexionFailed}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoLabel" >${tr.TryToLogAs}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSOUT"/></fo:block>
                            <!--fo:block xsl:use-attribute-sets="infoLabel" >${tr.fromIP}</fo:block>
                            <fo:block xsl:use-attribute-sets="infoValue" ><xsl:value-of select="BE_INFOSIN"/></fo:block-->
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
       </xsl:if>
       <!--         USERFAILEDOVERLIMITSCNX        -->

       <!--         USERMAINTENANCEOFF        -->
       <xsl:if test="BE_ACTION = 'USERMAINTENANCEOFF'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  > ${tr.UserMaintenanceOff}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
       </xsl:if>
       <!--         USERMAINTENANCEOFF        -->

       <!--         USERMAINTENANCEON        -->
       <xsl:if test="BE_ACTION = 'USERMAINTENANCEON'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  > ${tr.UserMaintenanceOn}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block></fo:block>
                        </fo:table-cell>
       </xsl:if>
       <!--         USERMAINTENANCEON        -->

       <!--         JOB START        -->
       <xsl:if test="BE_ACTION = 'JOB START'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.JobStart}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         JOB START        -->

       <!--         JOB END OK        -->
       <xsl:if test="BE_ACTION = 'JOB END OK'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.JobEndOk}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         JOB END OK        -->

       <!--         JOB CANCEL        -->
       <xsl:if test="BE_ACTION = 'JOB CANCEL'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.JobCancel}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         JOB CANCEL        -->

       <!--         JOB END ERROR        -->
       <xsl:if test="BE_ACTION = 'JOB END ERROR'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.JobEndError}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <xsl:call-template name="JobStepError">
                                <xsl:with-param name="info"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         JOB END ERROR        -->

       <!--         STEP BEGIN        -->
       <xsl:if test="BE_ACTION = 'STEP BEGIN'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.StepBegin}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         STEP BEGIN        -->

       <!--         STEP END OK        -->
       <xsl:if test="BE_ACTION = 'STEP END OK'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.StepEndOk}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         STEP END OK        -->

       <!--         STEP END ERROR        -->
       <xsl:if test="BE_ACTION = 'STEP END ERROR'" >
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="action"  >${tr.StepEndError}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <xsl:call-template name="JobStepInfo">
                                <xsl:with-param name="info"><xsl:value-of select="BE_MESSAGE"/></xsl:with-param>
                            </xsl:call-template>
                            <xsl:call-template name="JobStepError">
                                <xsl:with-param name="info"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                            </xsl:call-template>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block/>
                        </fo:table-cell>
       </xsl:if>
       <!--         STEP END ERROR        -->

       <!--         MAIL READ        -->
       <xsl:if test="BE_ACTION = 'MAIL READ'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MailIsRead}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.MailIdOnMailServer} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                               <fo:block xsl:use-attribute-sets="infoValueBox">
                                      <xsl:value-of select="BE_INFOSIN"/>
                               </fo:block>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         MAIL READ        -->

       <!--         MAIL SPLITTED        -->
       <xsl:if test="BE_ACTION = 'MAIL SPLITTED'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MailIsSplitted}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.IdsOfPartsFound} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="splitMailParts">
                                  <xsl:with-param name="parts"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                              </xsl:call-template>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         MAIL SPLITTED        -->
                   <!--         MAIL DELETED        -->
                   <xsl:if test="BE_ACTION = 'MAIL DELETED'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MailDeleted}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.IdsOfPartsFound} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="splitMailParts">
                                  <xsl:with-param name="parts"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param> 
                              </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                   </xsl:if>
                   <!-- test="BE_ACTION = 'MAIL DELETED'" -->

                   <!--         MAIL DELETE FAILURE        -->
                   <xsl:if test="BE_ACTION = 'MAIL DELETE FAILURE'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MailDeleteFailure}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.IdsOfPartsFound} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="splitMailParts">
                                  <xsl:with-param name="parts"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param> 
                              </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                   </xsl:if>
                   <!-- test="BE_ACTION = 'MAIL DELETE FAILURE'" -->

                   <!--         MAIL COULD NOT BE IMPORTED        -->
                   <xsl:if test="BE_ACTION = 'MAIL COULD NOT BE IMPORTED'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MailCouldNotBeImported}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.IdsOfPartsFound} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                              <xsl:call-template name="splitMailParts">
                                  <xsl:with-param name="parts"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param> 
                              </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                   </xsl:if>
                   <!-- test="BE_ACTION = 'MAIL COULD NOT BE IMPORTED'" -->


       <!--         LOG.LOGEVENT.CREE.       -->
       <xsl:if test="BE_ACTION = 'LOG.LOGEVENT.CREE.'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.EventsLog}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="infoLabel" >${tr.EventsRange}</fo:block>
                          <fo:block xsl:use-attribute-sets="infoValueBox" ><xsl:value-of select="BE_MESSAGE"/></fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         LOG.LOGEVENT.CREE.        -->

       <!--         LOG.LOGHCAP.CREE.       -->
       <xsl:if test="BE_ACTION = 'LOG.LOGHCAP.CREE.'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.HCAPLog}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="infoLabel" >${tr.EventsRange}</fo:block>
                          <fo:block xsl:use-attribute-sets="infoValueBox" ><xsl:value-of select="BE_MESSAGE"/></fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         LOG.LOGHCAP.CREE.        -->

       <!--         LOG.LOGOBJECT.CREE.        -->
       <xsl:if test="BE_ACTION = 'LOG.LOGOBJECT.CREE.'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.ObjectLog}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="infoLabel" >${tr.ObjectUri}</fo:block>
                          <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         LOG.LOGOBJECT.CREE.        -->
.
       <!--         LOG.LOGARCHIVE.CREE.        -->
       <xsl:if test="BE_ACTION = 'LOG.LOGARCHIVE.CREE.'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.ArchiveLog}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="infoLabel" >${tr.DateRange}</fo:block>
                          <fo:block xsl:use-attribute-sets="infoValueBox" ><xsl:value-of select="BE_MESSAGE"/></fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         LOG.LOGARCHIVE.CREE.        -->

       <!--         SYS_START        -->
       <xsl:if test="BE_ACTION = 'SYS_START'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.SystemStartup}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <xsl:call-template name="StartupInfosToVisible">
                              <xsl:with-param name="info" select="./BE_INFOSIN" />
                          </xsl:call-template>
                          <fo:block/>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         SYS_START        -->

       <!--         SYS_SHUTDOWN        -->
       <xsl:if test="BE_ACTION = 'SYS_SHUTDOWN'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.SystemShutdown}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
       </xsl:if>
       <!--         SYS_SHUTDOWN        -->



       <!-- test="start-with(BE_ACTION, 'TRANSFORMFILE')" -->
       <xsl:if test="starts-with(BE_ACTION, 'TRANSFORMFILE')" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentTransformation}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.FormatConversion} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                                     <!-- old format : keep it-->
                              <xsl:value-of select="translate(substring-after(BE_ACTION, 'TRANSFORMFILE'), 'TO', 'to')"/>
                              <!-- new format : BE_INFOSOUT is null only if TRANFORMFILE contains 'xxx to yyy'-->
                              <!-- then the content these two value-of are exclusive, when one is set, other is empty -->
                              <xsl:value-of select="translate(BE_INFOSOUT, 'TO', 'to')"/>
                           </fo:block>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.ObjectUri} :
                           </fo:block>
                           <xsl:call-template  name="cutData">
							   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
							   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
						   </xsl:call-template>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="result">
                               <xsl:value-of select="BE_RESULT"/>
                           </fo:block>
                       </fo:table-cell>
       </xsl:if>
       <!-- test="start-with(BE_ACTION, 'TRANSFORMFILE')" -->

       <!--         STORERECORD        -->
       <xsl:if test="BE_ACTION = 'STORERECORD'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.STORERECORD}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
			      ${tr.URI} :
			   </fo:block>
			   <xsl:call-template  name="cutData">
				   <xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param>
				   <xsl:with-param name="length">45</xsl:with-param>  <!-- nombre de caractères pour la découpe -->
			   </xsl:call-template>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Detail} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="splitUris">
                                    <xsl:with-param name="uris"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
  		           <fo:block xsl:use-attribute-sets="infoLabel">
			      ${tr.Result} :
		           </fo:block>
		           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
			       <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_INFOSOUT"/></fo:block>
		           </fo:block>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>

       </xsl:if>
       <!--         STORERECORD        -->

       <!--         OSS_EVENT_MEDIUM_CLOSED        -->
       <xsl:if test="BE_ACTION = 'OSS_EVENT_MEDIUM_CLOSED'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.OssMediumClosed}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.MediumInfo} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="Medium">
                                    <xsl:with-param name="med"><xsl:value-of select="BE_INFOSIN/Root"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_EVENT_MEDIUM_CLOSED        -->


       <!--         OSS_EVENT_MEDIUM_CHANGED        -->
       <xsl:if test="BE_ACTION = 'OSS_EVENT_MEDIUM_CHANGED'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.OssMediumChanged}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.MediumInfo} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="Medium">
                                    <xsl:with-param name="med"><xsl:value-of select="BE_INFOSIN/Root/MediumNew"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.OldMediumInfo} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="Medium">
                                    <xsl:with-param name="med"><xsl:value-of select="BE_INFOSIN/Root/MediumOld"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_EVENT_MEDIUM_CLOSED        -->

       <!--         OSS_CMD_xxx_MEDIUM        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_ATTACH_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_DETACH_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_DISCONNECT_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_MODIFY_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_INSERT_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_CLOSE_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_DELETE_MEDIUM' or
                     BE_ACTION = 'OSS_CMD_DEACTIVATE_MEDIUM'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                <xsl:if test="BE_ACTION = 'OSS_CMD_ATTACH_MEDIUM'"  >
                                     ${tr.OSS_CMD_ATTACH_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DETACH_MEDIUM'"  >
                                     ${tr.OSS_CMD_DETACH_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DISCONNECT_MEDIUM'"  >
                                     ${tr.OSS_CMD_DISCONNECT_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_MODIFY_MEDIUM'"  >
                                     ${tr.OSS_CMD_MODIFY_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_INSERT_MEDIUM'"  >
                                     ${tr.OSS_CMD_INSERT_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_CLOSE_MEDIUM'"  >
                                     ${tr.OSS_CMD_CLOSE_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DELETE_MEDIUM'"  >
                                     ${tr.OSS_CMD_DELETE_MEDIUM}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DEACTIVATE_MEDIUM'"  >
                                     ${tr.OSS_CMD_DEACTIVATE_MEDIUM}
                                </xsl:if>
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.MediumId} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:value-of select="BE_INFOSIN"/>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_xxx_MEDIUM        -->

       <!--         OSS_CMD_xxx_PARTITION        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_MODIFY_PARTITION' or
                     BE_ACTION = 'OSS_CMD_DELETE_PARTITION' or
                     BE_ACTION = 'OSS_CMD_DEACTIVATE_PARTITION'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                <xsl:if test="BE_ACTION = 'OSS_CMD_MODIFY_PARTITION'"  >
                                     ${tr.OSS_CMD_MODIFY_PARTITION}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DELETE_PARTITION'"  >
                                     ${tr.OSS_CMD_DELETE_PARTITION}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DEACTIVATE_PARTITION'"  >
                                     ${tr.OSS_CMD_DEACTIVATE_PARTITION}
                                </xsl:if>
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.PartitionId} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="Partition">
                                    <xsl:with-param name="part"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_xxx_PARTITION        -->


       <!--         OSS_CMD_xxx_SITE        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_DELETE_SITE' or
                     BE_ACTION = 'OSS_CMD_MODIFY_SITE' or
                     BE_ACTION = 'OSS_CMD_DEACTIVATE_SITE'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DELETE_SITE'"  >
                                     ${tr.OSS_CMD_DELETE_SITE}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_MODIFY_SITE'"  >
                                     ${tr.OSS_CMD_MODIFY_SITE}
                                </xsl:if>
                                <xsl:if test="BE_ACTION = 'OSS_CMD_DEACTIVATE_SITE'"  >
                                     ${tr.OSS_CMD_DEACTIVATE_SITE}
                                </xsl:if>
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.SiteId} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="Site">
                                    <xsl:with-param name="site"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_xxx_SITE        -->

       <!--         OSS_CMD_TAKEOVER        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_TAKEOVER'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                     ${tr.OSS_CMD_TAKEOVER}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block />
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_TAKEOVER        -->

       <!--         OSS_CMD_PURGELOG        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_PURGELOG'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                     ${tr.OSS_CMD_PURGELOG}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block />
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_PURGELOG        -->

       <!--         OSS_CMD_RENAMERESOURCE        -->
       <xsl:if test="BE_ACTION = 'OSS_CMD_RENAMERESOURCE'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                                     ${tr.OSS_CMD_RENAMERESOURCE}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block />
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         OSS_CMD_RENAMERESOURCE        -->


       <!--         MIRROR_PUTFILEUNIT        -->
       <xsl:if test="BE_ACTION = 'MIRROR_PUTFILEUNIT'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MIRROR_PUTFILEUNIT}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.OldLocalisation} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="splitUris">
                                    <xsl:with-param name="uris"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
  		           <fo:block xsl:use-attribute-sets="infoLabel">
			      ${tr.Localisation} :
		           </fo:block>
		           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
			       <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_INFOSOUT"/></fo:block>
		           </fo:block>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>

       </xsl:if>
       <!--         MIRROR_PUTFILEUNIT        -->


       <!--         MIRROR_PUTFILEGLOBAL        -->
       <xsl:if test="BE_ACTION = 'MIRROR_PUTFILEGLOBAL'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MIRROR_PUTFILEGLOBAL}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.OldLocalisation} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:call-template name="splitUris">
                                    <xsl:with-param name="uris"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
                                </xsl:call-template>
                           </fo:block>
  		           <fo:block xsl:use-attribute-sets="infoLabel">
			      ${tr.Localisation} :
		           </fo:block>
		           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
			       <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_INFOSOUT"/></fo:block>
		           </fo:block>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>

       </xsl:if>
       <!--         MIRROR_PUTFILEGLOBAL        -->

       <!--         MIRROR_PUTFILEFAILED        -->
       <xsl:if test="BE_ACTION = 'MIRROR_PUTFILEFAILED'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MIRROR_PUTFILEFAILED}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Information} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:value-of select="BE_INFOSIN"/>

                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         MIRROR_PUTFILEFAILED        -->

       <!--         MIRROR_DELETEFILE        -->
       <xsl:if test="BE_ACTION = 'MIRROR_DELETEFILE'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.MIRROR_DELETEFILE}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.Information} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                <xsl:value-of select="BE_INFOSIN"/>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         MIRROR_DELETEFILE        -->

       <!--         LISTNER_START        -->
       <xsl:if test="BE_ACTION = 'LISTNER_START'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.ServiceListenerStarted}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
						    <xsl:call-template name="Protocol">
						        <xsl:with-param name="prot"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
						    </xsl:call-template>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         LISTNER_START        -->


       <!--         LISTNER_STOP        -->
       <xsl:if test="BE_ACTION = 'LISTNER_STOP'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.ServiceListenerStopped}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
						    <xsl:call-template name="Protocol">
						        <xsl:with-param name="prot"><xsl:value-of select="BE_INFOSIN"/></xsl:with-param>
						    </xsl:call-template>
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
       </xsl:if>
       <!--         LISTNER_STOP        -->

       <!--         other events        -->
       <xsl:if test="(BE_ACTION != 'CHGPRFDOC')
                        and (BE_ACTION != 'DOCDOWNLOAD')
                        and (BE_ACTION != 'MODIFY')
                        and (BE_ACTION != 'DOCPUT')
                        and (BE_ACTION != 'DOCPUT_VERIFIED')
                        and (BE_ACTION != 'DOCPUT_ERROR')
                        and (BE_ACTION != 'DOCREMOVE')
                        and (BE_ACTION != 'DOCTRSF')
                        and (BE_ACTION != 'MNGPURGE')
                        and (BE_ACTION != 'MANAGE')
                        and (BE_ACTION != 'PURGEOBJECTDOC')
                        and (BE_ACTION != 'CHGSTATEDOC')
                        and (BE_ACTION != 'USERCNX')
                        and (BE_ACTION != 'USERFAILEDCNX')
                        and (BE_ACTION != 'USERFAILEDOVERLIMITSCNX')
                        and (BE_ACTION != 'USERMAINTENANCEOFF')
                        and (BE_ACTION != 'USERMAINTENANCEON')
                        and (BE_ACTION != 'JOB START')
                        and (BE_ACTION != 'JOB END OK')
                        and (BE_ACTION != 'JOB END ERROR')
                        and (BE_ACTION != 'STEP BEGIN')
                        and (BE_ACTION != 'STEP END OK')
                        and (BE_ACTION != 'STEP END ERROR')
                        and (BE_ACTION != 'MAIL READ')
                        and (BE_ACTION != 'MAIL SPLITTED')

                        and (BE_ACTION != 'MAIL DELETED')
                        and (BE_ACTION != 'MAIL DELETE FAILURE')
                        and (BE_ACTION != 'MAIL COULD NOT BE IMPORTED')

                        and (BE_ACTION != 'LOG.LOGEVENT.CREE.')
                        and (BE_ACTION != 'LOG.LOGARCHIVE.CREE.')
                        and (BE_ACTION != 'LOG.LOGOBJECT.CREE.')
                        and (BE_ACTION != 'LOG.LOGHCAP.CREE.')
                        and (BE_ACTION != 'SYS_START')
                        and (BE_ACTION != 'SYS_SHUTDOWN')

                        and (BE_ACTION != 'OSS_CMD_ATTACH_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_DETACH_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_DISCONNECT_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_MODIFY_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_INSERT_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_CLOSE_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_DELETE_MEDIUM')
                        and (BE_ACTION != 'OSS_CMD_DEACTIVATE_MEDIUM')

                        and (BE_ACTION != 'OSS_CMD_MODIFY_PARTITION')
                        and (BE_ACTION != 'OSS_CMD_DELETE_PARTITION')
                        and (BE_ACTION != 'OSS_CMD_DEACTIVATE_PARTITION')

                        and (BE_ACTION != 'OSS_CMD_DELETE_SITE')
                        and (BE_ACTION != 'OSS_CMD_MODIFY_SITE')
                        and (BE_ACTION != 'OSS_CMD_DEACTIVATE_SITE')

                        and (BE_ACTION != 'OSS_CMD_TAKEOVER')
                        and (BE_ACTION != 'OSS_CMD_PURGELOG')
                        and (BE_ACTION != 'OSS_CMD_RENAMERESOURCE')

                        and (BE_ACTION != 'OSS_EVENT_MEDIUM_CLOSED')
                        and (BE_ACTION != 'OSS_EVENT_MEDIUM_CHANGED')
                        and (BE_ACTION != 'LISTNER_START')
                        and (BE_ACTION != 'LISTNER_STOP')
                        and (BE_ACTION != 'MIRROR_PUTFILEGLOBAL')
                        and (BE_ACTION != 'MIRROR_PUTFILEFAILED')
                        and (BE_ACTION != 'MIRROR_PUTFILEUNIT')
                        and (BE_ACTION != 'MIRROR_DELETEFILE')
                        and (BE_ACTION != 'STORERECORD')
                        and (not(starts-with(BE_ACTION, 'TRANSFORMFILE')))">

                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" color="blue" ><xsl:value-of select="BE_ACTION"/></fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
<fo:block xsl:use-attribute-sets="toPresentBlue"  >BE_MESSAGE</fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue"  ><xsl:value-of select="BE_MESSAGE"/></fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" >BE_URI</fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" ><xsl:call-template  name="cutData"><xsl:with-param name="data"><xsl:value-of select="BE_URI"/></xsl:with-param><xsl:with-param name="length">45</xsl:with-param></xsl:call-template></fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" >BE_PRFURI</fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" ><xsl:value-of select="BE_PRFURI"/></fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" >BE_INFOSIN</fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" ><xsl:value-of select="BE_INFOSIN"/></fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" >BE_INFOSOUT</fo:block>
<fo:block xsl:use-attribute-sets="toPresentBlue" ><xsl:value-of select="BE_INFOSOUT"/></fo:block>
                            <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                            <fo:block/>
                         <!--fo:block font-size="6pt" color="orange" ><xsl:value-of select="BE_RESULT"/></fo:block-->
                       </fo:table-cell>

       </xsl:if>
       <!--         other events        -->




                       <fo:table-cell text-align="start">
                         <fo:block font-size="6pt" ><xsl:if test="FINGERPRINT = 'false'">${tr.ALTERED}</xsl:if></fo:block>
                       </fo:table-cell>
                   </xsl:if>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>


    <xsl:template name="paddText">
        <xsl:param name="signature"  />
        <xsl:call-template name="paddTextSize">
            <xsl:with-param name="signature"><xsl:value-of select="$signature"/></xsl:with-param>
            <xsl:with-param name="size">50</xsl:with-param>
        </xsl:call-template>
        <fo:block/>
    </xsl:template>


    <xsl:template name="paddTextSize">
        <xsl:param name="signature"  />
        <xsl:param name="size"  />
        <fo:block><xsl:value-of select="substring($signature, 0, $size)"/></fo:block>
        <xsl:if test="string-length($signature) > $size">
          <xsl:call-template name="paddTextSize">
              <xsl:with-param name="signature"><xsl:value-of select="substring($signature, $size)"/></xsl:with-param>
              <xsl:with-param name="size"><xsl:value-of select="$size"/></xsl:with-param>
          </xsl:call-template>
        </xsl:if>
    </xsl:template>


    <xsl:template name="splitUris">
        <xsl:param name="uris"  />
        <fo:block xsl:use-attribute-sets="uri">
          <xsl:call-template name="getLastUri">
              <xsl:with-param name="uris"><xsl:value-of select="$uris"/></xsl:with-param>
          </xsl:call-template>
        </fo:block>
        <xsl:if test="contains($uris, '|')">
          <fo:block xsl:use-attribute-sets="infoLabel">
             ${tr.OldUrisList} :
          </fo:block>
          <fo:block xsl:use-attribute-sets="infoValueBox">
            <xsl:call-template name="getUrisListButLast">
                <xsl:with-param name="uris"><xsl:value-of select="$uris"/></xsl:with-param>
            </xsl:call-template>
          </fo:block>
        </xsl:if>
    </xsl:template>


    <xsl:template name="splitMailParts">
        <xsl:param name="parts"  />
        <xsl:if test="not(contains($parts, '|'))">
          <fo:block xsl:use-attribute-sets="infoValue">
             <xsl:value-of select="$parts"/>
          </fo:block>
        </xsl:if>
        <xsl:if test="contains($parts, '|')">
          <fo:block xsl:use-attribute-sets="infoValue">
             <xsl:value-of select="substring-before($parts, '|')"/>
          </fo:block>
          <xsl:call-template name="splitMailParts">
              <xsl:with-param name="parts"><xsl:value-of select="substring-after($parts, '|')"/></xsl:with-param>
          </xsl:call-template>
        </xsl:if>
    </xsl:template>

    <xsl:template name="getLastUri">
        <xsl:param name="uris"  />
        <xsl:if test="not(contains($uris, '|'))">
            <xsl:value-of select="$uris"/>
        </xsl:if>
        <xsl:if test="contains($uris, '|')">
          <xsl:call-template name="getLastUri">
              <xsl:with-param name="uris"><xsl:value-of select="substring-after($uris, '|')"/></xsl:with-param>
          </xsl:call-template>
        </xsl:if>
    </xsl:template>

    <xsl:template name="getUrisListButLast">
        <xsl:param name="uris"  />
        <xsl:if test="contains($uris, '|')">
          <xsl:call-template name="getUrisListButLast">
              <xsl:with-param name="uris"><xsl:value-of select="substring-after($uris, '|')"/></xsl:with-param>
          </xsl:call-template>
          <fo:block xsl:use-attribute-sets="uriOld" ><xsl:value-of select="substring-before($uris, '|')"/></fo:block>
        </xsl:if>
    </xsl:template>

    <xsl:template name="formatDate">
        <xsl:param name="date"  />
        <xsl:value-of select="substring-before($date, '+')"/>+<xsl:value-of select="substring(substring-after($date, '+'), 1 , 2)"/>:<xsl:value-of select="substring(substring-after($date, '+'), 3 , 5)"/>
    </xsl:template>


    <xsl:template name="formatDateWithoutMillisecond">
        <xsl:param name="date"  />
        <xsl:value-of select="substring-before($date, '.')"/>
    </xsl:template>



    <xsl:template name="JobStepInfo">
        <xsl:param name="info" />
<!--JOB_148_PARSEMAILTABLE_STEP_1_ExplodedMailToView_-->
        <xsl:variable name="id"><xsl:value-of select="substring-before(substring-after(substring-before($info, '_STEP_'), 'JOB_'), '_')"/></xsl:variable>
        <xsl:variable name="job"><xsl:value-of select="substring-after(substring-after(substring-before($info, '_STEP_'), 'JOB_'), '_')"/></xsl:variable>
        <xsl:variable name="step"><xsl:value-of select="substring-after($info, '_STEP_')"/></xsl:variable>

         <xsl:if test="string-length($job) > 0">
             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.JobInfo} :
             </fo:block>
             <fo:block xsl:use-attribute-sets="infoValue">
                <xsl:value-of select="concat($job, ' (', $id,')')"/>
             </fo:block>
         </xsl:if>
         <xsl:if test="string-length($step) > 0">
             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.StepInfo} :
             </fo:block>
             <fo:block xsl:use-attribute-sets="infoValue">
                <xsl:value-of select="$step"/>
             </fo:block>
         </xsl:if>

    </xsl:template>

    <xsl:template name="JobStepError">
        <xsl:param name="info" />
<!--{ErrorMessage=DTS *** (java.lang.NullPointerException) Une Exception s'est produite, InputTable=dPortal.MAILTABLE, WORKDIR=d:/tmp/mms/job2\dPortal.MAILTABLE\PARSEMAILTABLE\1253522013667, MMSTarget=DOCUMENT, RootFolder=d:/tmp/mms/job2, ID=PARSEMAILTABLE1253522013324}-->
        <xsl:variable name="error"><xsl:value-of select="substring-before(substring-after($info, 'ErrorMessage='), ', ')"/></xsl:variable>
         <xsl:if test="string-length($error) > 0">
             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.Error} :
             </fo:block>
             <fo:block xsl:use-attribute-sets="infoValue">
                <xsl:value-of select="$error"/>
             </fo:block>
         </xsl:if>
    </xsl:template>


    <xsl:template name="StartupInfosToVisible">
        <xsl:param name="info" />
            <!--Environnement>
               <Os_name>Windows XP</Os_name>
               <Os_version>5.1</Os_version>
               <Os_patch_level>Service Pack 2</Os_patch_level>
               <java_runtime>Java(TM) 2 Runtime Environment, Standard Edition</java_runtime>
               <java_version>1.4.2_08</java_version>
               <Web_Server_Version>Apache Tomcat/5.0.28</Web_Server_Version>
               <System_base>4.2 alpha</System_base>
               <Manifest_es_tag />
               <Binary_es_Version>4.2 T420_00</Binary_es_Version>
               <projects />
            </Environnement-->


         <xsl:if test="boolean($info/Environnement)">

             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.OperatingSystem} :
             </fo:block>
            <fo:table>
                <fo:table-column column-width="0.4cm"/>
                <fo:table-column column-width="2.6cm"/>
                <fo:table-column column-width="4.4cm"/>
                <fo:table-body font-size="9pt">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Os_name}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/Os_name"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Os_version}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/Os_version"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Os_patch_level}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/Os_patch_level"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </fo:table-body>
            </fo:table>
             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.java} :
             </fo:block>
            <fo:table>
                <fo:table-column column-width="0.4cm"/>
                <fo:table-column column-width="2.6cm"/>
                <fo:table-column column-width="4.4cm"/>
                <fo:table-body font-size="9pt">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.java_runtime}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/java_runtime"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.java_version}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/java_version"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </fo:table-body>
            </fo:table>
             <fo:block xsl:use-attribute-sets="infoLabel">
                ${tr.Server} :
             </fo:block>
            <fo:table>
                <fo:table-column column-width="0.4cm"/>
                <fo:table-column column-width="2.6cm"/>
                <fo:table-column column-width="4.4cm"/>
                <fo:table-body font-size="9pt">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Web_Server_Version}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/Web_Server_Version"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Binary_es_Version}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">
                                <xsl:value-of select="$info/Environnement/Binary_es_Version"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block/>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoTabLabel">${tr.Manifest_es_tag}</fo:block>
                        </fo:table-cell>
                        <fo:table-cell text-align="start">
                            <fo:block xsl:use-attribute-sets="infoValue">
                                <xsl:value-of select="$info/Environnement/Manifest_es_tag"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </fo:table-body>
            </fo:table>
         </xsl:if>
    </xsl:template>


	<xsl:template name="delayTable">
      <xsl:param name="newY"/>
      <xsl:param name="newM"/>
      <xsl:param name="newD"/>
      <xsl:param name="oldY"/>
      <xsl:param name="oldM"/>
      <xsl:param name="oldD"/>

          <fo:table>
                <fo:table-column column-width="2cm"/>
                <fo:table-column column-width="1.2cm"/>
                <fo:table-column column-width="1.2cm"/>
                <fo:table-column column-width="1.2cm"/>
                <fo:table-header font-size="9pt">
                    <fo:table-row>
                        <fo:table-cell><fo:block/></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Year}</fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Month}</fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Day}</fo:block></fo:table-cell>
                    </fo:table-row>
                </fo:table-header>
                <fo:table-body font-size="9pt">
                    <fo:table-row>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableCategory">${tr.New}</fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$newY"/></fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$newM"/></fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$newD"/></fo:block></fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableCategory">${tr.Old}</fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$oldY"/></fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$oldM"/></fo:block></fo:table-cell>
                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$oldD"/></fo:block></fo:table-cell>
                    </fo:table-row>
                </fo:table-body>
	        </fo:table>

	</xsl:template>

<!--

<?xml version="1.0" encoding="ISO-8859-1"?>
<MngProfiles>
   <Info>
      <Command><![CDATA[modifyProfile]]></Command>
      <Return><![CDATA[true]]></Return>
   </Info>
   <Profile PRFProfile="OK">
      <ProfileId><![CDATA[5]]></ProfileId>
      <ProfileCode><![CDATA[SAEDOC]]></ProfileCode>
      <ProfileLabel><![CDATA[Documents]]></ProfileLabel>
      <ProfileLabelCode><![CDATA[Documents]]></ProfileLabelCode>
      <ProfileDBName><![CDATA[dPortal]]></ProfileDBName>
      <ProfileDBTable><![CDATA[SAE_DOCS]]></ProfileDBTable>
      <ProfileURI><![CDATA[esprf:///dPortal/SAEDOC/]]></ProfileURI>
      <Rights>
         <QueryPerm>true</QueryPerm>
         <InsertPerm>true</InsertPerm>
         <UpdatePerm>true</UpdatePerm>
         <DeletePerm>true</DeletePerm>
      </Rights>
      <ProfilePurgeDelay>
         <DELAY>
            <DAY>0</DAY>
            <MONTH>0</MONTH>
            <YEAR>153</YEAR>
         </DELAY>
      </ProfilePurgeDelay>
      <ProfilePurgeSQL />
      <ProfilePurgeComb><![CDATA[UNION]]></ProfilePurgeComb>
      <ProfileTargetId><![CDATA[-1]]></ProfileTargetId>
      <ProfileDocStoreUri />
      <StoreURIs>
         <StoreURI>
            <URI><![CDATA[oss:///1/1/]]></URI>
            <Name><![CDATA[Part]]></Name>
         </StoreURI>
      </StoreURIs>
      <ProfileDesiredDateColumn />
      <ProfilePurgeMode><![CDATA[dynamic]]></ProfilePurgeMode>
      <ProfileActions>
         <root>
            <actions>
               <CREATE />
               <MODIFY />
               <CHANGE />
            </actions>
         </root>
      </ProfileActions>
   </Profile>
   <ProfilesList />
</MngProfiles>


-->
    <xsl:template name="displayProfile">
        <xsl:param name="uri"/>
        <xsl:param name="prf"/>
        <!--fo:block><xsl:value-of select="$new"/></fo:block-->

       <fo:block xsl:use-attribute-sets="infoLabel">
          ${tr.ProfileUri} :
       </fo:block>

       <fo:block xsl:use-attribute-sets="infoValue">
          <xsl:value-of select="$uri"/>
       </fo:block>



        <xsl:if test="boolean($prf/MngProfiles)">
        <xsl:if test="boolean($prf/MngProfiles/Profile)">

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfilePurgeDelay)">
		            <xsl:variable name="val" select="$prf/MngProfiles/Profile/ProfilePurgeDelay"/>

			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfilePurgeDelay} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
			            <fo:table>
			                <fo:table-column column-width="2cm"/>
			                <fo:table-column column-width="1.2cm"/>
			                <fo:table-column column-width="1.2cm"/>
			                <fo:table-column column-width="1.2cm"/>
			                <fo:table-header font-size="9pt">
			                    <fo:table-row>
			                        <fo:table-cell><fo:block/></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Year}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Month}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Day}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-header>
			                <fo:table-body font-size="9pt">
			                    <fo:table-row>
			                        <fo:table-cell><fo:block/></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$val/DELAY/YEAR"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$val/DELAY/MONTH"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableNumber"><xsl:value-of select="$val/DELAY/DAY"/></fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-body>
				        </fo:table>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfilePurgeSQL)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfilePurgeSQL} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfilePurgeSQL"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfilePurgeComb)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfilePurgeComb} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfilePurgeComb"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfileTargetId)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfileTargetId} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfileTargetId"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfileDocStoreUri)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfileDocStoreUri} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfileDocStoreUri"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/StoreURIs/StoreURI)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.StoreURIs} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
			            <fo:table>
			                <fo:table-column column-width="1.5cm"/>
			                <fo:table-column column-width="1.5cm"/>
			                <fo:table-column column-width="4cm"/>
			                <fo:table-header font-size="9pt">
			                    <fo:table-row>
				                        <fo:table-cell><fo:block/></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Name}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Uri}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-header>
			                <fo:table-body font-size="9pt">
			                    <xsl:for-each select="$prf/MngProfiles/Profile/StoreURIs">
			                    <xsl:for-each select="current()/StoreURI">
				                    <fo:table-row>
				                        <fo:table-cell><fo:block/></fo:table-cell>
				                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="current()/Name"/></fo:block></fo:table-cell>
				                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="current()/URI"/></fo:block></fo:table-cell>
				                    </fo:table-row>
			                    </xsl:for-each>
			                    </xsl:for-each>
			                </fo:table-body>
				        </fo:table>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfileDesiredDateColumn)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfileDesiredDateColumn} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfileDesiredDateColumn"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfilePurgeMode)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfilePurgeMode} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfilePurgeMode"/>
			       </fo:block>
		      </xsl:if>

		      <xsl:if test="boolean($prf/MngProfiles/Profile/ProfileActions)">
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.ProfileActions} :
			       </fo:block>
			       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$prf/MngProfiles/Profile/ProfileActions"/>
			       </fo:block>
		      </xsl:if>

		      </xsl:if>

	    </xsl:if>

      <fo:block/>
	</xsl:template>




  <xsl:template name="Partition">
      <xsl:param name="part"/>
		       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$part"/>
			       </fo:block>
      <fo:block/>
	</xsl:template>


  <xsl:template name="Site">
      <xsl:param name="site"/>
		       <fo:block xsl:use-attribute-sets="infoValue">
		               <xsl:value-of select="$site"/>
			       </fo:block>
      <fo:block/>
	</xsl:template>




    <xsl:template name="Medium">
        <xsl:param name="med"/>
			       <fo:block xsl:use-attribute-sets="infoValue">
			            <fo:table>
			                <fo:table-column column-width="1.8cm"/>
			                <fo:table-column column-width="1.8cm"/>
			                <fo:table-column column-width="1.8cm"/>
			                <fo:table-column column-width="1.8cm"/>
			                <fo:table-header font-size="9pt">
			                    <fo:table-row>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.SiteDBName}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.SiteId}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.PartId}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.MediumId}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-header>
			                <fo:table-body font-size="9pt">
			                    <fo:table-row>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$med/SiteDBName"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$med/SiteId"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$med/PartId"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$med/MediumId"/></fo:block></fo:table-cell>
			                    </fo:table-row>
			                    <fo:table-row >
			                        <fo:table-cell number-columns-spanned="4" xsl:use-attribute-sets="infoTableHeader"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.MediumPath}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                    <fo:table-row>
			                        <fo:table-cell number-columns-spanned="4" xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$med/MediumPath"/></fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-body>
				        </fo:table>
			       </fo:block>
    </xsl:template>



<!--protocol>
   <name>Syslog</name>
   <class>es.cls.listenProtocol.ESSyslog</class>
   <method>ListenToProtocol</method>
   <runOnStart>yes</runOnStart>
   <args>
      <arg description="portnumber">514</arg>
      <arg description="allowedIps">192.168.3.91/192.168.3.92</arg>
      <arg description="DBName">dPortal</arg>
      <arg description="TBName">CSLOGHCAP</arg>
   </args>
</protocol-->
    <xsl:template name="Protocol">
        <xsl:param name="prot"/>
			       <fo:block xsl:use-attribute-sets="infoLabel">
			          ${tr.Protocol} :
			       </fo:block>
            <xsl:if test="boolean($prot/protocol/name)">
			       <fo:block xsl:use-attribute-sets="infoValue">
			            <fo:table>
			                <fo:table-column column-width="3.6cm"/>
			                <fo:table-column column-width="3.6cm"/>
			                <fo:table-body font-size="9pt">
			                    <fo:table-row>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.Name}</fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.PortNumber}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                    <fo:table-row>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$prot/protocol/name"/></fo:block></fo:table-cell>
			                        <fo:table-cell xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$prot/protocol/args/arg[@description = 'portnumber']"/></fo:block></fo:table-cell>
			                    </fo:table-row>
			                    <fo:table-row >
			                        <fo:table-cell number-columns-spanned="2" xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableHeader">${tr.AllowedIp}</fo:block></fo:table-cell>
			                    </fo:table-row>
			                    <fo:table-row>
			                        <fo:table-cell number-columns-spanned="2" xsl:use-attribute-sets="infoTableBorder"><fo:block xsl:use-attribute-sets="infoTableTextStart"><xsl:value-of select="$prot/protocol/args/arg[@description = 'allowedIps']"/></fo:block></fo:table-cell>
			                    </fo:table-row>
			                </fo:table-body>
				        </fo:table>
			       </fo:block>
            </xsl:if>
    </xsl:template>

    <xsl:template name="formatService">
         <xsl:param name="service"/>
         <xsl:if test="$service = 'SAE'">
              <fo:block font-size="6pt" >Archivage</fo:block>
         </xsl:if>
         <xsl:if test="$service = 'CORE'">
              <fo:block font-size="6pt" >Noyau</fo:block>
         </xsl:if>
         <xsl:if test="$service = 'dts'">
              <fo:block font-size="6pt" >Capture</fo:block>
         </xsl:if>
         <xsl:if test="$service = 'prf'">
              <fo:block font-size="6pt" >Elimination</fo:block>
         </xsl:if>
         <xsl:if test="$service = 'ListenProtocol'">
              <fo:block font-size="6pt" >Protocole</fo:block>
         </xsl:if>


    </xsl:template>

	<!-- pour permettre le passage à la ligne des listes importantes -->

  <xsl:template  name="cutData">
    <xsl:param name="data"/>
    <xsl:param name="length"/>

      <xsl:choose>
          <xsl:when test="string-length($data) &gt; $length">
               <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold"><xsl:value-of select="substring($data, 0,$length)"/></fo:block>
               <xsl:call-template  name="cutData">
                   <xsl:with-param name="data" select="substring($data, $length)"/>
                   <xsl:with-param name="length" select="$length"/>
               </xsl:call-template>
          </xsl:when>
          <xsl:otherwise>
               <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold"><xsl:value-of select="$data"/></fo:block>
          </xsl:otherwise>
    </xsl:choose>
  </xsl:template>

</xsl:stylesheet>
