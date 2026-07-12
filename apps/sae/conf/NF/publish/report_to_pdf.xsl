<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:fo="http://www.w3.org/1999/XSL/Format"
  xmlns:fox="http://xml.apache.org/fop/extensions"
  version="1.0">
  
  <xsl:output encoding="UTF-8" version="1.0" doctype-public="xml"/>

  <xsl:variable name="WRAPPED_LINE_SIZE" select="120" />
  
  <xsl:attribute-set name="AllBody">
  	  <xsl:attribute name="font-family">Georgia, serif</xsl:attribute>
	  <xsl:attribute name="color">#000000</xsl:attribute>
	  <xsl:attribute name="font-size">12pt</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Title">
  	  <xsl:attribute name="font-weight">bold</xsl:attribute>
	  <xsl:attribute name="text-align">center</xsl:attribute>
	  <xsl:attribute name="font-size">14pt</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="MainInfos_Container">
	  <xsl:attribute name="padding">10px</xsl:attribute>
	  <xsl:attribute name="margin-left">30px</xsl:attribute>
	  <xsl:attribute name="margin-right">30px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="RecordInfos_Container">
	  <xsl:attribute name="background-color">#EDEDED</xsl:attribute>
	  <xsl:attribute name="padding">10px</xsl:attribute>
	  <xsl:attribute name="margin-right">30px</xsl:attribute>
	  <xsl:attribute name="margin-top">40px</xsl:attribute>
	  <xsl:attribute name="margin-left">30px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="RecordInfos_InnerContainer">
      <xsl:attribute name="font-size">9pt</xsl:attribute>
      <xsl:attribute name="padding">5px</xsl:attribute>
      <xsl:attribute name="width">100%</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="NoticeInfos_Label">
      <xsl:attribute name="padding-top">25px</xsl:attribute>
      <xsl:attribute name="margin-left">60px</xsl:attribute>
      <xsl:attribute name="height">50px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Infos_Container">
      <xsl:attribute name="margin-left">60px</xsl:attribute>
      <xsl:attribute name="margin-right">30px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Infos_InnerContainer">
      <xsl:attribute name="border">1px solid #333333</xsl:attribute>
      <xsl:attribute name="width">100%</xsl:attribute>
      <xsl:attribute name="padding">5px</xsl:attribute>
      <xsl:attribute name="font-size">11pt</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="TableBackground">
      <xsl:attribute name="background-color">#EDEDED</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="DocumentInfos_Label">
      <xsl:attribute name="padding-top">25px</xsl:attribute>
      <xsl:attribute name="margin-left">60px</xsl:attribute>
      <xsl:attribute name="height">50px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Infos_Label">
      <xsl:attribute name="vertical-align">middle</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Infos_Label_Small">
	  <xsl:attribute name="font-style">italic</xsl:attribute>
	  <xsl:attribute name="font-size">9pt</xsl:attribute>
	  <xsl:attribute name="margin-left">30px</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Header_Style">
      <xsl:attribute name="width">60px</xsl:attribute>
  </xsl:attribute-set>
    
  <xsl:attribute-set name="Bold">
      <xsl:attribute name="font-weight">bold</xsl:attribute>
  </xsl:attribute-set>
  
  <xsl:attribute-set name="Italic">
      <xsl:attribute name="font-style">italic</xsl:attribute>
  </xsl:attribute-set>


<xsl:template match="REPORT">
	<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format"
         xmlns:fox="http://xml.apache.org/fop/extensions">

<!-- Définition de la page -->
    <fo:layout-master-set>
        <fo:simple-page-master master-name="all"
        page-height="21cm" page-width="29.7cm"
            margin-top="0.5cm" margin-bottom="0.5cm"
            margin-left="1.5cm" margin-right="1.5cm">
            <fo:region-body margin-top="1.5cm"  margin-bottom="1cm"/>
            <fo:region-before extent="1.5cm" />
            <fo:region-after extent="0.5cm"/>
         </fo:simple-page-master>
    </fo:layout-master-set>
<!-- fin de Définition de la page -->

<!-- contenu de la page -->
  	<fo:page-sequence master-reference="all" initial-page-number="1" >

      <!-- En-tête -->
         <!--    <fo:static-content flow-name="xsl-region-before">
            </fo:static-content>  -->
      <!-- Bas de page -->
            <fo:static-content flow-name="xsl-region-after">
                    <fo:table>
                        <fo:table-column column-width="13cm"/>
                        <fo:table-column column-width="13cm"/>
                        <fo:table-body font-size="9pt">
                            <fo:table-row>
                                <fo:table-cell text-align="start">
                                    <fo:block>Ever Team - ES Compliance</fo:block>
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
          	<fo:block-container xsl:use-attribute-sets="AllBody">
			  <xsl:apply-templates select="METADATA"/>
              <xsl:apply-templates select="RECORDS"/>
			</fo:block-container>
          </fo:flow>
      <!--  -->
        </fo:page-sequence>
    </fo:root>
</xsl:template>

<xsl:template match="METADATA">
	<fo:block-container>
		<fo:block xsl:use-attribute-sets="Title">
			<xsl:value-of select="TITLE" />
		</fo:block>
		<fo:block-container xsl:use-attribute-sets="MainInfos_Container">
			<fo:block>
				<fo:inline xsl:use-attribute-sets="Bold">${tr.fileGeneratedAt}</fo:inline> :  
				<fo:inline>
					<xsl:call-template name="formatDateWithoutMillisecond">
						<xsl:with-param name="date"><xsl:value-of select="DATE"/></xsl:with-param> 
					</xsl:call-template>
				</fo:inline>
		  	 </fo:block>
		  	 <fo:block>
		  	 	<fo:inline xsl:use-attribute-sets="Bold">${tr.By}</fo:inline> :
	 			<fo:inline><xsl:value-of select="SENDER" /></fo:inline>
		  	 </fo:block>
		  	 <fo:block> 
		  	 	<fo:inline xsl:use-attribute-sets="Bold">${tr.For}</fo:inline> : 
		  	 	<fo:inline>
	 				<xsl:value-of select="APPLICANT" />
	  	 		</fo:inline>
		  	 </fo:block>
		  	 <fo:block> 
		  	 	<fo:inline xsl:use-attribute-sets="Bold">${tr.Signature}</fo:inline> : 
		  	 	<fo:inline>
	  	 			<xsl:call-template name="wrapText">
						<xsl:with-param name="text"><xsl:value-of select="SIGNATURE"/></xsl:with-param> 
						<xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" /> 
					</xsl:call-template>
				</fo:inline>
		  	 </fo:block>
	  	 </fo:block-container>
	</fo:block-container>
</xsl:template>

<xsl:template match="RECORD_INFORMATION">
	<fo:block-container xsl:use-attribute-sets="RecordInfos_Container">
		<fo:table >
		  <fo:table-column column-width="1cm"/>
		  <fo:table-column column-width="11cm"/>
		  <fo:table-column column-width="11cm"/>
		  <fo:table-body xsl:use-attribute-sets="RecordInfos_InnerContainer">
		  	<fo:table-row>
		  		<fo:table-cell xsl:use-attribute-sets="Header_Style">
		  			<fo:block>
		  				<fo:external-graphic src="url('icons/icon32/icon_help.png')" content-height="32px"/>
		  			</fo:block>
		  		</fo:table-cell>
		  		<fo:table-cell>	
		  			<fo:block>
						<fo:block xsl:use-attribute-sets="Italic"><xsl:value-of select="@DBName"/>/<xsl:value-of select="@TableName"/>/<xsl:value-of select="@CODE"/></fo:block>
					<xsl:for-each select="./*">
						<xsl:if test="text()!=''">
							
								<fo:block><xsl:value-of select="@label"/> : <fo:inline xsl:use-attribute-sets="Bold"><xsl:value-of select="text()" /></fo:inline></fo:block>
							
						</xsl:if>
					</xsl:for-each>
					</fo:block>		
				</fo:table-cell>
			</fo:table-row>
		  </fo:table-body>
 		 </fo:table>
	</fo:block-container>
</xsl:template>

<xsl:template match="RECORDS">
<xsl:for-each select="./*">
	<xsl:apply-templates select="RECORD_INFORMATION"/>
	<xsl:for-each select="MATCHES/*">
		<xsl:choose>
			<xsl:when test="name()='DOCUMENT'">
				<fo:block xsl:use-attribute-sets="DocumentInfos_Label">
					<fo:external-graphic src="url('images/clipSmall.png')" />
					<fo:inline xsl:use-attribute-sets="Infos_Label">${tr.Document} - <xsl:value-of select="@uri" /></fo:inline>
					<fo:block xsl:use-attribute-sets="Infos_Label_Small"><xsl:value-of select="@path" /></fo:block>
				</fo:block>
			</xsl:when>
			<xsl:otherwise>
				<fo:block xsl:use-attribute-sets="NoticeInfos_Label">
					<fo:external-graphic src="url('images/docSmall.png')" content-height="24px"/>
					<fo:inline xsl:use-attribute-sets="Infos_Label">${tr.Record} - <xsl:value-of select="@uri" /></fo:inline>
					<fo:block xsl:use-attribute-sets="Infos_Label_Small"><xsl:value-of select="@path" /></fo:block>
				</fo:block>
			</xsl:otherwise>
		</xsl:choose>
		<fo:block xsl:use-attribute-sets="Infos_Container">
			<fo:table xsl:use-attribute-sets="Infos_InnerContainer">
			  <fo:table-column column-width="2cm"/>
			  <fo:table-column column-width="4cm"/>
			  <fo:table-column column-width="4cm"/>
			  <fo:table-column column-width="8cm"/>
			  <fo:table-column column-width="5cm"/>
			  <fo:table-body font-size="8pt" >
					<xsl:apply-templates select="MATCH"/>
			  </fo:table-body>
	 		 </fo:table>
		</fo:block>
	</xsl:for-each>
</xsl:for-each>
</xsl:template>

<xsl:template match="MATCH">
	<fo:table-row>
		<fo:table-cell>
			<fo:block>
					<xsl:value-of select="@eventId" />
			</fo:block>
		</fo:table-cell>
		<fo:table-cell>
			<fo:block>
				<xsl:value-of select="@class" />
			</fo:block>
		</fo:table-cell>
		<fo:table-cell>
			<fo:block>
				<xsl:value-of select="@type" />
			</fo:block>
		</fo:table-cell>
		<fo:table-cell>
			<fo:block>
				<xsl:call-template name="getJournalPath">
					<xsl:with-param name="uri"><xsl:value-of select="@journalUri"/></xsl:with-param> 
				</xsl:call-template>
			</fo:block>
		</fo:table-cell>
		<fo:table-cell>
			<fo:block>
					<xsl:call-template name="formatDateWithoutMillisecond">
						<xsl:with-param name="date"><xsl:value-of select="@date"/></xsl:with-param> 
					</xsl:call-template>
			</fo:block>
		</fo:table-cell>
	</fo:table-row>
</xsl:template>

<xsl:template name="getJournalPath">
  <xsl:param name="uri" />
  <fo:inline><xsl:value-of select="/REPORT/JOURNALS/JOURNAL[@uri=$uri]" /></fo:inline>
</xsl:template>


<xsl:template name="formatDateWithoutMillisecond">
	<xsl:param name="date"  /> 
	<fo:inline><xsl:value-of select="substring-before($date, '.')"/></fo:inline>
</xsl:template>

<xsl:template name="formatDate">
	<xsl:param name="date"  />
	<!-- 2013-03-27T11:05:03 -->
    ${tr.The} <fo:inline xsl:use-attribute-sets="Bold">
				<xsl:value-of select="concat(
                      substring($date, 9, 2),
                      '/',
                      substring($date, 6, 2),
                      '/',
                      substring($date, 1, 4)
                      )"/>
			  </fo:inline>
	${tr.At} <fo:inline xsl:use-attribute-sets="Bold">
				<xsl:value-of select="concat(
                      substring($date, 12, 2),
                      ':',
                      substring($date, 15, 2),
                      ':',
                      substring($date, 18, 2)
                      )"/>
			 </fo:inline>
</xsl:template>

<xsl:variable name="smallcase" select="'abcdefghijklmnopqrstuvwxyz'" />
<xsl:variable name="uppercase" select="'ABCDEFGHIJKLMNOPQRSTUVWXYZ'" />
<xsl:template name="toLowerCase">
	<xsl:param name="text"  /> 
	<fo:inline><xsl:value-of select="translate($text, $uppercase, $smallcase)" /></fo:inline>
</xsl:template>

<xsl:template name="toUpperCase">
	<xsl:param name="text"  /> 
	<fo:inline><xsl:value-of select="translate($text, $smallcase, $uppercase)" /></fo:inline>
</xsl:template>

<xsl:template name="wrapText">
	<xsl:param name="text"/>
	<xsl:param name="nbCharInLine"/>
	<xsl:call-template name="wrapTextRec">
			<xsl:with-param name="text"><xsl:value-of select="$text"/></xsl:with-param> 
			<xsl:with-param name="start"><xsl:value-of select="0"/></xsl:with-param>
			<xsl:with-param name="length"><xsl:value-of select="$nbCharInLine"/></xsl:with-param>
		</xsl:call-template>
</xsl:template>

<xsl:template name="wrapTextRec">
	<xsl:param name="text"/>
	<xsl:param name="start"/>
	<xsl:param name="length"/>
	<fo:block>
		<xsl:value-of select="substring($text, $start, $length)" />
	</fo:block>
		
	<xsl:variable name="rest" select="string-length($text) - $start - $length"/>
	<xsl:if test="$rest &gt; 0">
		<xsl:call-template name="wrapTextRec">
			<xsl:with-param name="text"><xsl:value-of select="$text"/></xsl:with-param> 
			<xsl:with-param name="start"><xsl:value-of select="$start+$length"/></xsl:with-param>
			<xsl:with-param name="length"><xsl:value-of select="$length"/></xsl:with-param>
		</xsl:call-template>
	</xsl:if>
</xsl:template>

</xsl:stylesheet>