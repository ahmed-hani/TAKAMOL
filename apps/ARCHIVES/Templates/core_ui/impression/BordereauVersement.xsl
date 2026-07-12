<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:barcode="org.krysalis.barcode.xalan.BarcodeExt" extension-element-prefixes="barcode">
<!-- Version : $Revision$ -->
<!--
<?xml version="1.0"?>
<params>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>VERSEMENT</TableName>
    <MaxRows>10000</MaxRows>
    <rs>versements</rs>
    <command>
        SELECT ve.VE_KEY, ve.VE_CREDATE, se.SER_LIBELLE, ve.VE_LIBELLE, ve.VE_CREUSER, ve.VE_NB_BOITES, us.LASTNAME, us.FIRSTNAME 
        FROM VERSEMENT ve, SERVICE se, CSUSER us
        WHERE ve.SER_KEY=se.SER_KEY 
        AND ve.VE_KEY IN (${veKey}) 
        AND us.USERCODE = ve.VE_CREUSER
        ORDER BY ve_key
    </command>
    <ApplySQLFilter>false</ApplySQLFilter>
  </param>
  <param>
    <DBName>${sd.ArchiveDatabase}</DBName>
    <TableName>BOITE</TableName>
    <rs>docsAndBoites</rs>
    <MaxRows>100000</MaxRows>
    <command>
        SELECT b.BT_CODE,b.VE_KEY,c.CT_CODE, d.DC_CODE, d.DC_LIBELLE, d.DC_DATEDEBUT, d.DC_DATEFIN, t.TY_LIBELLE 
        FROM boite b
        LEFT JOIN CONT_TYPE c ON b.BT_CONTTYPE = c.CT_KEY
        LEFT JOIN DOCUMENT d ON b.BT_KEY=d.BT_KEY
        LEFT JOIN TYPOLOGIE t ON d.TY_KEY = t.TY_KEY
        WHERE b.VE_KEY in (${veKey})
        ORDER BY b.VE_KEY, b.BT_KEY, d.DC_KEY
    </command>
    <ApplySQLFilter>false</ApplySQLFilter>
  </param>
</params>
-->
    <xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes" />

    <xsl:attribute-set name="title">
        <xsl:attribute name="font-size">11pt</xsl:attribute>
        <xsl:attribute name="text-align">start</xsl:attribute>
    </xsl:attribute-set>
    
    <xsl:attribute-set name="titleBold" use-attribute-sets="title">
        <xsl:attribute name="font-weight">700</xsl:attribute>
    </xsl:attribute-set>
    
    <xsl:attribute-set name="table-title">
        <xsl:attribute name="font-size">9pt</xsl:attribute>
        <xsl:attribute name="font-weight">bold</xsl:attribute>
    </xsl:attribute-set>
    
    <xsl:attribute-set name="table-content">
        <xsl:attribute name="font-size">8pt</xsl:attribute>
        <xsl:attribute name="padding-right">8pt</xsl:attribute>
        <xsl:attribute name="margin-right">4pt</xsl:attribute>
    </xsl:attribute-set>

    <xsl:template match="root">
        <fo:root font-family="sans-serif" font-size="10pt">
            <fo:layout-master-set>
                <fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="1.5cm"
                    margin-bottom="1.5cm" margin-left="1cm" margin-right="1cm">
                    <fo:region-body></fo:region-body>
                </fo:simple-page-master>
            </fo:layout-master-set>

            <xsl:apply-templates select="versements" />

        </fo:root>
    </xsl:template>


    <xsl:template match="versements">

        <xsl:for-each select="record">

            <fo:page-sequence master-reference="simpleA4">
                <fo:flow flow-name="xsl-region-body">
                    <!-- xsl:if test="position() != 1"> <fo:block font-size="10pt" break-before="page" text-align="center" /> </xsl:if -->


                    <fo:block space-after="1cm" break-before="page" font-size="16pt" text-align="center" font-weight="700" text-decoration="underline">
                        ${tr.TransferSummary}
                    </fo:block>

                    <fo:table table-layout="fixed">
                        <fo:table-column column-width="1cm" />
                        <fo:table-column column-width="5cm" />
                        <fo:table-column column-width="13cm" />
                        <fo:table-body xsl:use-attribute-sets="title">
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block>${tr.CreationDate}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="VE_CREDATE" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block >${tr.User}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="FIRSTNAME" />
                                        &#160;
                                        <xsl:value-of select="LASTNAME" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block >${tr.Department}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="SER_LIBELLE" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block >${tr.TransferReference}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="VE_KEY" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block >${tr.Label}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="VE_LIBELLE" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                            <fo:table-row>
                                <fo:table-cell>
                                    <fo:block />
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block >${tr.CountOfBoxes}
                                    </fo:block>
                                </fo:table-cell>
                                <fo:table-cell><!--border="solid" border-width="0.1mm" -->
                                    <fo:block xsl:use-attribute-sets="titleBold">
                                        <xsl:value-of select="VE_NB_BOITES" />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
                    <fo:block space-before="2cm" font-size="10pt" text-align="center" />
                    <xsl:if test="count(//docsAndBoites/record[VE_KEY = current()/VE_KEY]) &gt; 0">
                        <fo:table table-layout="fixed" >
                            <fo:table-column column-width="2cm" />
                            <fo:table-column column-width="2cm" />
                            <fo:table-column column-width="2cm" />
                            <fo:table-column column-width="5.5cm" />
                            <fo:table-column column-width="3.5cm" />
                            <fo:table-column column-width="1.75cm" />
                            <fo:table-column column-width="1.75cm" />
                            <fo:table-header xsl:use-attribute-sets="table-title">
                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block>${tr.boxNumber}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.BT_SIZE}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.DOSSIER}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.DC_LIBELLE}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.Typology}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.DC_DATEFIN}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>${tr.DC_DATEDEBUT}</fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                            </fo:table-header>
                            <fo:table-body >
                                <xsl:for-each select="//docsAndBoites/record[VE_KEY = current()/VE_KEY]">
                                    <fo:table-row>
                                        <xsl:choose>
                                            <xsl:when test="( (count(preceding-sibling::record[not( ( BT_CODE = preceding::record/BT_CODE ) or ( BT_CODE = current()/BT_CODE ) )])) mod 2 = 0)">
                                                <xsl:attribute name="background-color">#F2F2F2</xsl:attribute>
                                            </xsl:when>
                                            <xsl:otherwise>
                                                <xsl:attribute name="background-color">#FFFFFF</xsl:attribute>
                                            </xsl:otherwise>
                                        </xsl:choose>
                                      
                                        <xsl:if test="(BT_CODE != preceding-sibling::record[1]/BT_CODE) or not(boolean(preceding-sibling::record[1]))">
                                            <fo:table-cell xsl:use-attribute-sets="table-content" number-rows-spanned="{count(//docsAndBoites/record[BT_CODE = current()/BT_CODE])}">
                                                <fo:block >
                                                    <xsl:value-of select="BT_CODE" />
                                                </fo:block>
                                            </fo:table-cell>
                                            <fo:table-cell xsl:use-attribute-sets="table-content" number-rows-spanned="{count(//docsAndBoites/record[BT_CODE = current()/BT_CODE])}">
                                                <fo:block>
                                                    <xsl:value-of select="CT_CODE" />
                                                </fo:block>
                                            </fo:table-cell>
                                        </xsl:if>
                                        <fo:table-cell xsl:use-attribute-sets="table-content">
                                            <fo:block>
                                                <xsl:value-of select="DC_CODE" />
                                            </fo:block>
                                        </fo:table-cell>
                                        <fo:table-cell xsl:use-attribute-sets="table-content">
                                            <fo:block>
                                                <xsl:value-of select="DC_LIBELLE" />
                                            </fo:block>
                                        </fo:table-cell>
                                        <fo:table-cell xsl:use-attribute-sets="table-content">
                                            <fo:block>
                                                <xsl:value-of select="TY_LIBELLE" />
                                            </fo:block>
                                        </fo:table-cell>
                                        <fo:table-cell xsl:use-attribute-sets="table-content">
                                            <fo:block>
                                                <xsl:call-template name="formatDate">
                                                   <xsl:with-param name="date" select="DC_DATEFIN" />
                                                </xsl:call-template>
                                            </fo:block>
                                        </fo:table-cell>
                                        <fo:table-cell xsl:use-attribute-sets="table-content">
                                            <fo:block>
                                                <xsl:call-template name="formatDate">
                                                   <xsl:with-param name="date" select="DC_DATEDEBUT" />
                                                </xsl:call-template>
                                            </fo:block>
                                        </fo:table-cell>
                                    </fo:table-row>
                                </xsl:for-each>
                            </fo:table-body>
                        </fo:table>
                    </xsl:if>
                    <xsl:if test="count(//docsAndBoites/record[VE_KEY = current()/VE_KEY]) = 0">
                        <fo:block space-before="2cm" font-size="15pt" font-style="italic" text-align="center" text-decoration="underline">
                            ${tr.Empty}
                        </fo:block>
                    </xsl:if>

                    <fo:block font-size="10pt" text-align="center" />

                </fo:flow>
            </fo:page-sequence>


        </xsl:for-each>

    </xsl:template>
    
    <xsl:template name="formatDate">
        <xsl:param name="date" />
        <!-- 19251125 -->
        <xsl:if test="$date!=''">
            <fo:inline>
                <xsl:value-of select="concat(
                                      substring($date, 7, 2),
                                      '/',
                                      substring($date, 5, 2),
                                      '/',
                                      substring($date, 1, 4)
                                      )" />
            </fo:inline>
        </xsl:if>
    </xsl:template>
</xsl:stylesheet>
