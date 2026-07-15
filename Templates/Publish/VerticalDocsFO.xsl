<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:fo="http://www.w3.org/1999/XSL/Format"
  xmlns:fox="http://xml.apache.org/fop/extensions"
  xmlns:java="http://xml.apache.org/xslt/java" extension-element-prefixes="java"
  version="1.0">
    <xsl:output encoding="UTF-8" version="1.0" doctype-public="xml"/>

<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <OrderBy>${OrderBy}</OrderBy>
    <Mode>show</Mode>
    <FieldList>all</FieldList>
      <Keys>${Keys}</Keys>
      <MaxRows>100000</MaxRows>
    <LinkType>both</LinkType>
      <xml>yes</xml>
    <DocInfo><if !DocInfo>insert<else>${DocInfo}</if></DocInfo>
    <DocInfoFull><if !DocInfoFull>yes<else>${DocInfoFull}</if></DocInfoFull>
  </param>
</params>
-->

<xsl:attribute-set name="tableau_details">
    <xsl:attribute name="border">0.5pt solid black</xsl:attribute>
    <xsl:attribute name="padding">3pt</xsl:attribute>
  </xsl:attribute-set>

<xsl:template match="/*">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format"
         xmlns:fox="http://xml.apache.org/fop/extensions">

<!-- Définition de la page -->
    <fo:layout-master-set>
        <fo:simple-page-master master-name="all"
        page-height="29.7cm" page-width="21cm"
            margin-top="1cm" margin-bottom="0.5cm"
            margin-left="1.5cm" margin-right="1.5cm">
            <fo:region-body margin-top="2cm"  margin-bottom="2cm"/>
            <fo:region-before extent="2cm" />
            <fo:region-after extent="0.5cm"/>
                </fo:simple-page-master>
    </fo:layout-master-set>
<!-- fin de Définition de la page -->

<!-- contenu de la page -->
  <fo:page-sequence master-reference="all" initial-page-number="1" >

      <!-- En-tête -->
            <fo:static-content flow-name="xsl-region-before">
                    <fo:table line-height="11pt">
                        <fo:table-column column-width="3cm"/>
                        <fo:table-column column-width="14cm"/>
                        <fo:table-body >
                            <fo:table-row>
                                <fo:table-cell text-align="left">
                                    <fo:block>
                               <fo:external-graphic scaling="uniform" content-width="2cm" content-height="1cm"
                                        src="images/logo/logoEverTeam.jpg" />
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell text-align="center">
                                 <fo:block display-align="before" text-align="center" color="black" font-size="14pt">
			    		             <fo:inline font-weight="bold"> <xsl:value-of select="TableDesc" /></fo:inline>
		   		               </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
            </fo:static-content>
      <!-- Bas de page -->
            <fo:static-content flow-name="xsl-region-after">
                    <fo:table>
                        <fo:table-column column-width="8cm"/>
                        <fo:table-column column-width="9.5cm"/>
                        <fo:table-body font-family="serif" line-height="1em + 2pt">
                            <fo:table-row>
                                <fo:table-cell text-align="left">
                                    <fo:block>
                               Ever Team - EverSuite
                        </fo:block>
                                </fo:table-cell>
                                <fo:table-cell text-align="right">
                                    <fo:block>
                                      <fo:page-number/> / <fo:page-number-citation ref-id="terminator"/>
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
            </fo:static-content>
      <!-- Corps du texte -->
          <fo:flow flow-name="xsl-region-body" font-size="10pt" font-family="sans-serif">

            <xsl:apply-templates select="record"/>
                    <!-- recherche des docs en fin de documemt pdf /-->
                       <xsl:if test="DocInfos/DocInfo/natif/doc">
                                  <xsl:for-each select="DocInfos/DocInfo/natif/doc">
                                      <xsl:sort select="." data-type="number" order="ascending" />
                                      <xsl:apply-templates select="." mode="DOCUMENT"/>
                                  </xsl:for-each>
                       </xsl:if>
                    <fo:block id="terminator"/>
                </fo:flow>
      <!--  -->
        </fo:page-sequence>
    </fo:root>
</xsl:template>

<!-- analyse des balises pour le texte -->

    <xsl:template match="record">
        <xsl:if test="position() &gt; 1">
<!--			<fo:block break-before="page"/>-->
        </xsl:if>
        <fo:block text-align="start">
           <fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="80%" space-before="1cm"/>&#160;&#160;&#160;${tr.Number}&#160;<xsl:value-of select="CSUKFIELD"/>
        </fo:block>

<!-- Tableau de données -->
        <fo:table space-before="6pt" line-height="10pt">
            <fo:table-column column-width="5cm"/>
            <fo:table-column column-width="12.5cm"/>
            <fo:table-body >
                <xsl:apply-templates select="*"/>
            </fo:table-body>
        </fo:table>
        <!-- Recherche des docs insérés à la suite des fiches -->
        <xsl:if test="DocInfos/DocInfo/natif/doc">
                <!--fo:block break-before="page" /-->
                <xsl:for-each select="DocInfos/DocInfo/natif/doc">
                    <xsl:sort select="." data-type="number" order="ascending" />
                    <xsl:apply-templates select="." mode="DOCUMENT"/>
                </xsl:for-each>
        </xsl:if>
    </xsl:template>


<!-- Traitement des enregistrements -->
    <xsl:template match="*">
        <xsl:choose>
        <!-- champs doublons -->
            <xsl:when test="name(.) = 'CSUKFIELD'"/>
            <xsl:when test="name(.) = 'UniqueKeyValue'"/>

        <!-- champs du document -->
            <xsl:when test="name(.) = 'DOCUMENTSASSOCIES'" />
            <xsl:when test="name(.) = 'DOCDKEY'" />
            <xsl:when test="name(.) = 'DOCNAME'" />
            <xsl:when test="name(.) = 'DocInfos'" />


        <!-- champs XML de la notice CSDOCUM -->
            <xsl:when test="name(.) = 'DXML'" />

      <xsl:otherwise>
      	<xsl:if test="not(./Details)">
	        <xsl:if test=".!=''">
	          <fo:table-row>
	             <fo:table-cell text-align="start">
	               <fo:block><xsl:value-of select="@label"/></fo:block>
	             </fo:table-cell>
	             <fo:table-cell color="navy" text-align="start" >
	               <fo:block  linefeed-treatment="preserve" white-space-collapse="false">
	                 <xsl:call-template  name="rech-remplacer">
	                 <xsl:with-param name="entree"><xsl:value-of select="."/></xsl:with-param>
	                 <xsl:with-param name="cherche">/</xsl:with-param>
	                 <xsl:with-param name="remplace"> /</xsl:with-param>
	                 </xsl:call-template>
	               </fo:block>
	            </fo:table-cell>
	          </fo:table-row>
	        </xsl:if>
	    </xsl:if>
	    <xsl:if test="./Details">
	        <xsl:if test="./Details/Detail/@count != 0">
				<xsl:call-template  name="display-details">
	                 <xsl:with-param name="entree"><xsl:value-of select="."/></xsl:with-param>
                </xsl:call-template>
	        </xsl:if>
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

  <!-- Affichage d'un controle details -->
  <xsl:template  name="display-details">
    <xsl:param name="entree"/>
    	<fo:table-row>
           <fo:table-cell text-align="start">
             <fo:block><xsl:value-of select="@label"/></fo:block>
           </fo:table-cell>
           <fo:table-cell color="navy" text-align="start">

             <fo:table xsl:use-attribute-sets="tableau_details">
			            <xsl:variable name="larg"><xsl:value-of select="13 div count(./Details/Detail/Header/Fields/Field)" /> </xsl:variable>
			            <!--<xsl:variable name="cntgpo"><xsl:value-of select="count(./Details/Detail/Header/Fields/Field)" /> </xsl:variable>-->
			<xsl:for-each select="./Details/Detail/Header/Fields/Field">
                     		<fo:table-column xsl:use-attribute-sets="tableau_details" column-width="{$larg}cm" />
			</xsl:for-each>
                     <fo:table-body font-size="9pt" font-family="serif" xsl:use-attribute-sets="tableau_details" line-height="1em + 2pt">


                         <fo:table-row xsl:use-attribute-sets="tableau_details">
                         	<xsl:for-each select="./Details/Detail/Header/Fields/Field">
                             	<fo:table-cell background-color="#C0C0C0" text-align="left" xsl:use-attribute-sets="tableau_details">
                                 	<fo:block>
                                 		<fo:inline font-size="11pt"><xsl:value-of select="./@label" /></fo:inline>
                                 		<!--<fo:inline font-style="bold" font-size="11pt"><xsl:value-of select="$cntgpo" /></fo:inline>-->
                     				</fo:block>
                             	</fo:table-cell>
					</xsl:for-each>
                         </fo:table-row>
                         <xsl:for-each select="./Details/Detail/Links/Link">
                         	<fo:table-row xsl:use-attribute-sets="tableau_details">
                         		<xsl:for-each select="./Fields/Field">
                         			<fo:table-cell text-align="left" xsl:use-attribute-sets="tableau_details">
	                                 	<fo:block>
	                                 		<xsl:value-of select="./VisibleValue" />
	                     				</fo:block>
	                             	</fo:table-cell>
                         		</xsl:for-each>
                         	</fo:table-row>
                         </xsl:for-each>
                     </fo:table-body>
                 </fo:table>
          </fo:table-cell>
        </fo:table-row>
  </xsl:template>

<!-- Traitement des documents attachés : images et textes -->
    <xsl:template match="doc" mode="DOCUMENT">
        <xsl:choose>
            <!-- documents en cache (donc image)-->
            <xsl:when test="@cache != '' ">
                <xsl:call-template name="Pages">
                    <xsl:with-param name="CACHE" select="@cache"/>
                    <xsl:with-param name="RK" select="."/>
                    <xsl:with-param name="PG" select="@NbPages"/>
                    <xsl:with-param name="EXT" select="@Ext"/>
                </xsl:call-template>
            </xsl:when>
            <!-- documents texte à insérer -->
            <xsl:when test="@text = 'true' ">
                <fo:block padding="6mm" font-size="6" border-style="solid" border-width="thin" border-color="black" width="10cm" break-before="page">
                    <xsl:call-template name="Texte">
                        <xsl:with-param name="TEXTE" select="."/>
                    </xsl:call-template>
                </fo:block>
            </xsl:when>
            <xsl:otherwise>
                <xsl:variable name="var4">url(&apos;file:<xsl:value-of select="@path"/>&apos;)</xsl:variable>
                <fo:block space-before.maximum="10pt" break-before="page">
                    <fo:external-graphic scaling="uniform" content-width="17cm">
                        <xsl:attribute name="src"><xsl:value-of select="$var4"/></xsl:attribute>
                    </fo:external-graphic>
                </fo:block>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

<!-- fonction pour les images -->
  <xsl:template name="Pages">
        <xsl:param name="CACHE"/>
        <xsl:param name="RK"/>
        <xsl:param name="PG"/>
        <xsl:param name="EXT"/>
        <xsl:if test="$PG > 1">
            <xsl:call-template name="Pages">
                <xsl:with-param name="CACHE" select="$CACHE"/>
                <xsl:with-param name="RK" select="$RK"/>
                <xsl:with-param name="PG" select="$PG - 1"/>
                <xsl:with-param name="EXT" select="$EXT"/>
            </xsl:call-template>
        </xsl:if>
        <xsl:variable name="var5">url(&apos;file:<xsl:value-of select="$CACHE"/>
            <xsl:value-of select="$RK"/>_<xsl:value-of select="$PG"/>
            <xsl:value-of select="$EXT"/>&apos;)</xsl:variable>
        <fo:block break-before="page">
            <fo:external-graphic scaling="uniform" content-width="10cm" content-height="14cm">
                <xsl:attribute name="src"><xsl:value-of select="$var5"/></xsl:attribute>
            </fo:external-graphic>
        </fo:block>
    </xsl:template>

<!-- fonction pour les textes -->
    <xsl:template name="Texte">
        <xsl:param name="TEXTE"/>
        <xsl:choose>
            <xsl:when test="contains($TEXTE, '&lt;Br/&gt;')">
                <fo:block font-family="Courier " font-size="10pt">
                    <xsl:value-of select="substring-before($TEXTE, '&lt;Br/&gt;')"/>
                </fo:block>
                <xsl:call-template name="Texte">
                    <xsl:with-param name="TEXTE" select="substring-after($TEXTE, '&lt;Br/&gt;')"/>
                </xsl:call-template>
            </xsl:when>
            <xsl:otherwise>
                <fo:block font-family="Courier " font-size="10pt">
                    <xsl:value-of select="$TEXTE"/>
                </fo:block>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

</xsl:stylesheet>
