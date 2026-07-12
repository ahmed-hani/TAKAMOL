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
      <xsl:attribute name="space-before">2mm</xsl:attribute>
      <xsl:attribute name="space-after">3mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="uriOld">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="color">grey</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="space-after">1mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoLabel">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="space-before">1mm</xsl:attribute>
      <xsl:attribute name="space-after">1mm</xsl:attribute>
  </xsl:attribute-set>

  <xsl:attribute-set name="infoValueBox">
      <xsl:attribute name="font-size">6pt</xsl:attribute>
      <xsl:attribute name="font-style">italic</xsl:attribute>
      <xsl:attribute name="margin">1mm</xsl:attribute>
      <xsl:attribute name="padding">1mm</xsl:attribute>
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

  
    
    
    
    
    
    
    
<xsl:template match="LOG">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format"
         xmlns:fox="http://xml.apache.org/fop/extensions">

<!-- Définition de la page -->
    <fo:layout-master-set>
        <fo:simple-page-master master-name="all"
        page-height="21cm" page-width="29.7cm"
            margin-top="0.5cm" margin-bottom="0.5cm"
            margin-left="0.5cm" margin-right="0.5cm">
            <fo:region-body margin-top="0.25cm"  margin-bottom="0.25cm"/>
            <fo:region-before extent="0.5cm" />
            <fo:region-after extent="0.5cm"/>
                </fo:simple-page-master>
    </fo:layout-master-set>
<!-- fin de Définition de la page -->
 
<!-- contenu de la page -->
  <fo:page-sequence master-reference="all" initial-page-number="1" >

      <!-- En-tête -->
            <fo:static-content flow-name="xsl-region-before"><fo:block/></fo:static-content>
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

              <xsl:apply-templates select="INFO"/>
              <xsl:apply-templates select="EVENT_SET"/>

              <fo:block id="terminator"/>
          </fo:flow>
      <!--  -->
        </fo:page-sequence>
    </fo:root>
</xsl:template>




    <xsl:template match="INFO">
          <fo:table  >
              <fo:table-column column-width="11cm"/>
              <fo:table-column column-width="0.2cm"/>
              <fo:table-column column-width="17cm"/>
              <fo:table-body font-size="12pt" >
                  <fo:table-row>
                      <fo:table-cell text-align="center" >
                          <fo:block font-size="14pt" space-before="0.5cm"  >${tr.ObjectArchiveLog}</fo:block>
                          <fo:block space-before="0.5cm" >${tr.Date} : <xsl:value-of select="DATE/GENERATION"/></fo:block>
                          <fo:block font-size="16pt" font-weight="bold" space-before="1cm" ><xsl:value-of select="../OBJECT/DOC/NAME"/></fo:block>
                          <fo:block font-size="8pt" >(<xsl:value-of select="../OBJECT/DOC/URI"/>)</fo:block>
                      </fo:table-cell>
                      <fo:table-cell>
                          <fo:block/>
                      </fo:table-cell>
                      <fo:table-cell>
                          <xsl:if test="not(../OBJECT/DOC/SIGNATURE)">
                              <fo:block space-before="5cm" >&#160;</fo:block>
                          </xsl:if>
                          <xsl:if test="boolean(../OBJECT/DOC/SIGNATURE)">
                              <fo:block space-before="1cm" >&#160;</fo:block>
                              <fo:table line-height="11pt" >
                                  <fo:table-column column-width="5cm"/>
                                  <fo:table-column column-width="12cm"/>
                                  <fo:table-body font-size="9pt" >
                                      <fo:table-row>
                                          <fo:table-cell text-align="end" >
                                              <fo:block font-size="10pt" margin-right="2mm" >${tr.SignerAlias}</fo:block>
                                          </fo:table-cell>
                                          <fo:table-cell text-align="start" >
                                              <fo:block font-size="10pt" font-weight="bold" ><xsl:value-of select="../OBJECT/DOC/SIGNATURE/SIGNER_ALIAS"/></fo:block>
                                          </fo:table-cell>
                                      </fo:table-row>
                                      <fo:table-row>
                                          <fo:table-cell text-align="end" >
                                              <fo:block font-size="10pt" margin-right="2mm" >${tr.System}</fo:block>
                                          </fo:table-cell>
                                          <fo:table-cell text-align="start" >
                                              <fo:block font-size="10pt" font-weight="bold" ><xsl:value-of select="/LOG/SYSTEM"/></fo:block>
                                          </fo:table-cell>
                                      </fo:table-row>
                                      <fo:table-row>
                                          <fo:table-cell text-align="start" number-columns-spanned="2" >
                                             <fo:block space-before="0.5cm" >&#160;</fo:block>
                                          </fo:table-cell>
                                      </fo:table-row>
                                      <fo:table-row>
                                          <fo:table-cell text-align="end" >
                                              <fo:block font-size="10pt" space-before="1mm" >${tr.Signature} (<xsl:value-of select="../OBJECT/DOC/SIGNATURE/ALGO"/>) : </fo:block>
                                              <fo:block font-size="10pt" space-before="2mm" >
                                              
                                              <xsl:if test="../OBJECT/DOC/SIGNATURE/VALIDITY = 'VERIFIED_TRUE'">
                                                 <fo:block>
                                                    <fo:external-graphic content-width="2cm" src="images/done.gif" />
                                                    &#160;&#160;&#160;&#160;&#160;&#160;
                                                 </fo:block>
                                              </xsl:if>
                                              
                                              <xsl:if test="../OBJECT/DOC/SIGNATURE/VALIDITY = 'VERIFIED_false'">
                                                 <fo:block>
                                                    <fo:external-graphic content-width="2cm" src="images/done_error.gif" />
                                                    &#160;&#160;&#160;&#160;&#160;&#160;
                                                 </fo:block>
                                              </xsl:if>
                                              
                                              
                                              </fo:block>
                                          </fo:table-cell>
                                          <fo:table-cell text-align="center" height="3cm" 
                                              >
                                              <fo:block font-size="8pt" margin="1mm" padding="1mm" 
                                                        border-color="black"    border-style="solid"    border-width="1pt" >
                                              <fo:block margin="1mm" padding="1mm" text-align="start">
                                              <xsl:call-template name="paddText">
                                                  <xsl:with-param name="signature"><xsl:value-of select="../OBJECT/DOC/SIGNATURE/VALUE"/></xsl:with-param> 
                                              </xsl:call-template>
                                              </fo:block>
                                              </fo:block>
                                          </fo:table-cell>
                                      </fo:table-row>
                                  </fo:table-body>
                              </fo:table>
                          </xsl:if>
                      </fo:table-cell>
                  </fo:table-row>
              </fo:table-body>
          </fo:table>
    </xsl:template>


    <xsl:template match="EVENT_SET">


        <fo:block font-size="18pt" text-align="center" space-before="0.5cm" space-after="0.5cm" >${tr.History}</fo:block>
    
    
        <fo:table font-size="6pt" space-before="6pt" line-height="10pt">
            <fo:table-column column-width="0.5cm"/>
            <fo:table-column column-width="3.5cm"/>
            <fo:table-column column-width="6.5cm"/>
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="5.5cm"/>
            <fo:table-column column-width="8.5cm"/>
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="1cm"/>
            <fo:table-body font-size="9pt" >
                <fo:table-row border-bottom-color="black" border-bottom-style="solid" border-bottom-width="1pt" 
                              border-top-color="black"    border-top-style="solid"    border-top-width="1pt" >
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.n°}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.Date}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.ObjectUri}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.User}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.Action}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.Details}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.Result}</fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >${tr.Validity}</fo:block>
                   </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>

        <xsl:apply-templates select="EVENT"/>

    </xsl:template>

    <xsl:template match="EVENT">
        <fo:table font-size="6pt" space-before="6pt" line-height="10pt">
            <fo:table-column column-width="0.5cm"/>
            <fo:table-column column-width="3.5cm"/>
            <fo:table-column column-width="6.5cm"/>
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="5.5cm"/>
            <fo:table-column column-width="8.5cm"/>
            <fo:table-column column-width="1.5cm"/>
            <fo:table-column column-width="1cm"/>
             <fo:table-body font-size="9pt" >
                <fo:table-row border-bottom-color="black" border-bottom-style="solid" border-bottom-width="1pt" >
                   <xsl:if test="(FINGERPRINT = 'VERIFIED_FALSE')">
                       <xsl:attribute name="color">red</xsl:attribute>
                       <xsl:attribute name="font-style">italic</xsl:attribute>
                   </xsl:if>
                   <xsl:if test="(FINGERPRINT = 'VERIFIED_TRUE')">
                       <xsl:attribute name="color">green</xsl:attribute>
                   </xsl:if>
                   <fo:table-cell text-align="end" >
                     <fo:block font-size="6pt" margin-right="2mm" ><xsl:value-of select="position()"/></fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >
                              <xsl:call-template name="formatDate">
                                  <xsl:with-param name="date"><xsl:value-of select="BE_DATE"/></xsl:with-param> 
                              </xsl:call-template>
                     </fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                       <fo:block font-size="7pt" >
                            <xsl:call-template name="splitUris">
                                <xsl:with-param name="uris"><xsl:value-of select="BE_URI"/></xsl:with-param> 
                            </xsl:call-template>
                       </fo:block>
                   </fo:table-cell>
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" ><xsl:value-of select="BE_ID_USER"/></fo:block>
                   </fo:table-cell>

                   <!--         DOCPUT        -->
                  <xsl:if test="(BE_ACTION = 'DOCPUT') or (BE_ACTION = 'DOCPUT_VERIFIED')" >

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsAddedToSae}
                               <xsl:if test="BE_ACTION = 'DOCPUT_VERIFIED'" >
                                   <fo:block xsl:use-attribute-sets="infoAction">
                                      ${tr.DocVerifiedAfterPut}
                                   </fo:block>
                               </xsl:if>
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoLabel">
                              ${tr.DocumentIsAttachedTo} :
                           </fo:block>
                           <fo:block xsl:use-attribute-sets="infoValueBox">
                               <fo:block  xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_RESULT"/></fo:block>
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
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
                                      <fo:block space-start="0.3cm"><xsl:value-of select="."/></fo:block>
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
                         <fo:block />
                       </fo:table-cell>
                   </xsl:if><!-- test="BE_ACTION = 'DOCPUT'" -->
                   
                   
                   
                   <!--         DOCDOWNLOAD        -->
                   <xsl:if test="BE_ACTION = 'DOCDOWNLOAD'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentDownloaded}
                           </fo:block>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
                   </xsl:if><!-- test="BE_ACTION = 'DOCDOWNLOAD'" -->
                   
                   
                   
                   <!--         DOCTRSF        -->
                   <xsl:if test="BE_ACTION = 'DOCTRSF'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsTransferred}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.NewLocalisation} :
                               </fo:block>
                               <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                   <xsl:for-each select="BE_INFOSOUT/suburis/suburi">
                                      <fo:block space-start="0.3cm"><xsl:value-of select="."/></fo:block>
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
                   </xsl:if><!-- test="BE_ACTION = 'DOCTRSF'" -->


                   <!--         CHGPRF        -->
                   <xsl:if test="BE_ACTION = 'CHGPRFDOC'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentChangeProfil}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block xsl:use-attribute-sets="infoLabel">
                                  ${tr.NewProfile} :
                               </fo:block>
                               <fo:block xsl:use-attribute-sets="infoValueBox" font-weight="bold">
                                   <fo:block xsl:use-attribute-sets="infoValue"><xsl:value-of select="BE_PRFURI"/></fo:block>
                               </fo:block>                        
                           </xsl:if>
                           <fo:block/>                        
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
                   </xsl:if><!-- test="BE_ACTION = 'CHGPRFDOC'" -->



                   <!--         DOCMODIFY        -->
                   <xsl:if test="BE_ACTION = 'DOCMODIFY'" >

                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentNoticeIsModified}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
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
                   </xsl:if><!-- test="BE_ACTION = 'DOCMODIFY'" -->



                   <!--         DOCMREMOVE        -->
                   <xsl:if test="BE_ACTION = 'DOCREMOVE'" >


                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsRemovedFromSae}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                         <fo:block />
                       </fo:table-cell>
                   </xsl:if><!-- test="BE_ACTION = 'DOCREMOVE'" -->

                   <!--         CHGPRF        -->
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
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="result">
                               <xsl:value-of select="BE_RESULT"/>
                           </fo:block>
                       </fo:table-cell>
                   </xsl:if><!-- test="start-with(BE_ACTION, 'TRANSFORMFILE')" -->


       <!--         PURGEOBJECTDOC        -->
       <xsl:if test="BE_ACTION = 'PURGEOBJECTDOC'" >
                       <fo:table-cell text-align="start">
                           <fo:block xsl:use-attribute-sets="action">
                              ${tr.DocumentIsPurgedFromProfile}
                           </fo:block>
                       </fo:table-cell>

                       <fo:table-cell text-align="start">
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

                       
                   <!--         DOCMREMOVE        -->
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
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                   </xsl:if><!-- test="BE_ACTION = 'MAIL READ'" -->


                       
                   <!--         DOCMREMOVE        -->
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
                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <fo:block/>                        
                       </fo:table-cell>
                   </xsl:if>
                   <!-- test="BE_ACTION = 'MAIL SPLITTED'" -->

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


       <!--         LOG.LOGOBJECT.CREE.        -->
                   <xsl:if test="BE_ACTION = 'LOG.LOGOBJECT.CREE.'" >
                      <fo:table-cell text-align="start">
                          <fo:block xsl:use-attribute-sets="action"  >${tr.ObjectLog}</fo:block>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
                      <fo:table-cell text-align="start">
                          <fo:block/>
                      </fo:table-cell>
                   </xsl:if>
                       
                   <!--         others        -->
                   <xsl:if  test="(BE_ACTION != 'LOG.LOGOBJECT.CREE.') and 
                                  (BE_ACTION != 'DOCTRSF') and 
                                  (BE_ACTION != 'DOCPUT') and 
                                  (BE_ACTION != 'DOCPUT_VERIFIED') and
                                  (BE_ACTION != 'DOCDOWNLOAD') and 
                                  (BE_ACTION != 'CHGPRFDOC') and 
                                  (BE_ACTION != 'PURGEOBJECTDOC') and
                                  (BE_ACTION != 'DOCMODIFY') and 
                                  (BE_ACTION != 'DOCREMOVE') and 
                                  (BE_ACTION != 'MAIL READ') and 
                                  (BE_ACTION != 'MAIL SPLITTED') and 
                                  (BE_ACTION != 'MAIL DELETED') and
                                  (BE_ACTION != 'MAIL DELETE FAILURE') and
                                  (BE_ACTION != 'MAIL COULD NOT BE IMPORTED') and
                                  (not(starts-with(BE_ACTION, 'TRANSFORMFILE')))" >


                       <fo:table-cell text-align="start">
                           <fo:block font-size="6pt" >
                              <xsl:value-of select="BE_ACTION"/>
                           </fo:block>
                           <fo:block font-size="6pt" >
                              <xsl:value-of select="BE_PRFURI"/>
                           </fo:block>
                           <fo:block font-size="6pt" >
                              <xsl:value-of select="BE_RESULT"/>
                           </fo:block>

                       </fo:table-cell>
                       <fo:table-cell text-align="start">
                           <xsl:if test="boolean(BE_INFOSOUT/suburis/suburi)">
                               <fo:block font-size="6pt" text-align="start" space-before="0.1cm" space-after="0.1cm" >
                                  ${tr.Localisation} :
                               </fo:block>
                               <fo:block font-size="6pt" margin="1mm" padding="1mm" font-weight="bold" 
                                      border-color="lightgrey"    border-style="solid"    border-width="1pt" >
                                   <xsl:for-each select="BE_INFOSOUT/suburis/suburi">
                                      <fo:block text-align="start" space-start="0.3cm"><xsl:value-of select="."/></fo:block>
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
                           <fo:block font-size="6pt" >
                              <xsl:value-of select="BE_RESULT"/>
                           </fo:block>
                       </fo:table-cell>
                   </xsl:if><!-- test others -->
                       
                       
                   <fo:table-cell text-align="start">
                     <fo:block font-size="6pt" >

                         <xsl:if test="FINGERPRINT = 'VERIFIED_TRUE'">
                             <fo:block>
                                <fo:external-graphic content-width="0.5cm" src="icons/icon32/accept.gif" />
                             </fo:block>
                          </xsl:if>
                          
                          <xsl:if test="FINGERPRINT = 'VERIFIED_FALSE'">
                             <fo:block>
                                <fo:external-graphic content-width="0.5cm" src="icons/icon32/delete.gif" />
                             </fo:block>
                          </xsl:if>
                          

                     </fo:block>
                   </fo:table-cell>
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


</xsl:stylesheet>
