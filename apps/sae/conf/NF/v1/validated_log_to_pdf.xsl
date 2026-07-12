<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions"
    version="1.0">

    <xsl:output encoding="UTF-8" version="1.0" doctype-public="xml" />

    <xsl:variable name="WRAPPED_LINE_SIZE" select="40" />

    <xsl:attribute-set name="table-border">
        <xsl:attribute name="border-style">solid</xsl:attribute>
        <xsl:attribute name="border-width">2</xsl:attribute>
        <xsl:attribute name="border-color">#a1a1a1</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="event-entete">
        <xsl:attribute name="font-size">9pt</xsl:attribute>
        <xsl:attribute name="padding-bottom">5px</xsl:attribute>
        <xsl:attribute name="margin-bottom">3px</xsl:attribute>
        <xsl:attribute name="padding-top">5px</xsl:attribute>
        <xsl:attribute name="margin-top">3px</xsl:attribute>
        <xsl:attribute name="padding-left">5px</xsl:attribute>
        <xsl:attribute name="margin-left">3px</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="event-datas">
        <xsl:attribute name="font-size">9pt</xsl:attribute>
        <xsl:attribute name="padding-bottom">5px</xsl:attribute>
        <xsl:attribute name="margin-bottom">3px</xsl:attribute>
        <xsl:attribute name="padding-top">5px</xsl:attribute>
        <xsl:attribute name="margin-top">3px</xsl:attribute>
        <xsl:attribute name="padding-left">5px</xsl:attribute>
        <xsl:attribute name="margin-left">3px</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="action">
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="space-before">2mm</xsl:attribute>
        <xsl:attribute name="space-after">10mm</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="bold">
        <xsl:attribute name="font-weight">bold</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="info">
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="space-before">2mm</xsl:attribute>
        <xsl:attribute name="space-after">2mm</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="infoBold" use-attribute-sets="bold info">
    </xsl:attribute-set>

    <xsl:attribute-set name="infoGrey" use-attribute-sets="info">
        <xsl:attribute name="color">grey</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="infoGreyBig" use-attribute-sets="infoGrey">
        <xsl:attribute name="font-size">14pt</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="infoBoldRed" use-attribute-sets="bold info">
        <xsl:attribute name="color">red</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="tableTitle">
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="space-before">2mm</xsl:attribute>
        <xsl:attribute name="space-after">2mm</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="session">
        <xsl:attribute name="font-size">8pt</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="lineBreak">
        <xsl:attribute name="padding-after">10px</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="infoAction">
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="space-before">2mm</xsl:attribute>
        <xsl:attribute name="space-after">2mm</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="entete">
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="font-size">12pt</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="paddLeft">
        <xsl:attribute name="padding-left">5px</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="previousLog">
        <xsl:attribute name="font-size">8pt</xsl:attribute>
        <xsl:attribute name="space-before">2mm</xsl:attribute>
        <xsl:attribute name="space-after">2mm</xsl:attribute>
    </xsl:attribute-set>

    <xsl:attribute-set name="previousLogInfo" use-attribute-sets="previousLog paddLeft">
    </xsl:attribute-set>

    <xsl:attribute-set name="previousLogInfoBold" use-attribute-sets="previousLog bold">
    </xsl:attribute-set>


    <xsl:template match="LOG">
        <fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions">

            <!-- Définition de la page -->
            <fo:layout-master-set>
                <fo:simple-page-master master-name="all" page-height="21cm" page-width="29.7cm" margin-top="0.5cm"
                    margin-bottom="0.5cm" margin-left="1.5cm" margin-right="1.5cm">
                    <fo:region-body margin-top="1cm" margin-bottom="0.5cm" />
                    <fo:region-before extent="1cm" />
                    <fo:region-after extent="0.5cm" />
                </fo:simple-page-master>
            </fo:layout-master-set>
            <!-- fin de Définition de la page -->

            <!-- contenu de la page -->
            <fo:page-sequence master-reference="all" initial-page-number="1">

                <!-- En-tête -->
                <fo:static-content flow-name="xsl-region-before">
                    <xsl:apply-templates select="INFO" />
                </fo:static-content>
                <!-- Bas de page -->
                <fo:static-content flow-name="xsl-region-after">
                    <fo:table>
                        <fo:table-column column-width="13cm" />
                        <fo:table-column column-width="13cm" />
                        <fo:table-body font-size="9pt">
                            <fo:table-row>
                                <fo:table-cell text-align="start">
                                    <fo:block>Ever Team - ES Compliance</fo:block>
                                </fo:table-cell>
                                <fo:table-cell text-align="end">
                                    <fo:block>
                                        ${tr.Page}
                                        <fo:page-number />
                                    </fo:block>
                                </fo:table-cell>
                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>
                </fo:static-content>
                <!-- Corps du texte -->
                <fo:flow flow-name="xsl-region-body">
                    <xsl:if test="/LOG/INFO/previous_log">
                        <fo:table xsl:use-attribute-sets="table-border">
                            <fo:table-column column-width="5cm" />
                            <fo:table-column column-width="3cm" />
                            <fo:table-column column-width="18cm" />
                            <fo:table-body xsl:use-attribute-sets="info">
                                <fo:table-row>
                                    <fo:table-cell text-align="center" number-rows-spanned="6">
                                        <fo:block font-size="14pt">${tr.PreviousLog}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell number-columns-spanned="2" vertical-align="middle" height="1cm">
                                        <fo:block></fo:block>
                                        <xsl:for-each select="/LOG/INFO/previous_log/docpath">
                                            <fo:block>
                                                <xsl:value-of select="." />
                                            </fo:block>
                                        </xsl:for-each>
                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="previousLogInfoBold">${tr.URI}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell xsl:use-attribute-sets="previousLogInfo">
                                        <fo:block>
                                            <xsl:value-of select="/LOG/INFO/previous_log/uri" />
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="previousLogInfoBold">${tr.DocUri}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell xsl:use-attribute-sets="previousLogInfo">
                                        <fo:block>
                                            <xsl:value-of select="/LOG/INFO/previous_log/docuri" />
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="previousLogInfoBold">${tr.KeyStoreName}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell xsl:use-attribute-sets="previousLogInfo">
                                        <fo:block>
                                            <xsl:value-of select="/LOG/INFO/previous_log/sign_info/keystore" />
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="previousLogInfoBold">${tr.UsedAlgorithm}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell xsl:use-attribute-sets="previousLogInfo">
                                        <fo:block>
                                            <xsl:value-of select="/LOG/INFO/previous_log/sign_info/algorithm" />
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="previousLogInfoBold">${tr.Signature}</fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell xsl:use-attribute-sets="previousLogInfo">
                                        <fo:block>
                                            <xsl:call-template name="wrapText">
                                                <xsl:with-param name="text">
                                                    <xsl:value-of select="/LOG/INFO/previous_log/sign_info/signature" />
                                                </xsl:with-param>
                                                <xsl:with-param name="nbCharInLine" select="150" />
                                            </xsl:call-template>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                            </fo:table-body>
                        </fo:table>
                    </xsl:if>
                    <xsl:apply-templates select="EVENT_SET" />

                </fo:flow>
                <!-- -->
            </fo:page-sequence>
        </fo:root>
    </xsl:template>

    <xsl:template match="EVENT_SET">
        <fo:block font-size="18pt" text-align="center" space-before="0.5cm" space-after="0.5cm">${tr.History}</fo:block>
        <xsl:if test="count(./*)>0">
            <fo:table>
                <fo:table-column column-width="10cm" />
                <fo:table-column column-width="16cm" />
                <fo:table-body font-size="8pt">

                    <xsl:for-each select="./*">
                        <fo:table-row xsl:use-attribute-sets="table-border">
                            <fo:table-cell>
                                <fo:block-container xsl:use-attribute-sets="event-entete">
                                    <xsl:choose>
                                        <xsl:when test="name()='MISSING_EVENT'">
                                            <fo:block>
                                                <xsl:call-template name="formatIsSignAndSafe">
                                                    <xsl:with-param name="fingerPrint">
                                                        <xsl:value-of select="@fingerPrint" />
                                                    </xsl:with-param>
                                                </xsl:call-template>
                                                -
                                                <fo:inline xsl:use-attribute-sets="infoBoldRed">
                                                    <xsl:value-of select="@key" />
                                                </fo:inline>
                                            </fo:block>
                                            <fo:block>
                                                <fo:inline xsl:use-attribute-sets="infoBold">
                                                    <xsl:value-of select="@label" />
                                                </fo:inline>
                                                ,
                                            </fo:block>
                                        </xsl:when>
                                        <xsl:otherwise>
                                            <fo:block>
                                                <xsl:call-template name="formatIsSignAndSafe">
                                                    <xsl:with-param name="fingerPrint">
                                                        <xsl:value-of select="@fingerPrint" />
                                                    </xsl:with-param>
                                                </xsl:call-template>
                                                -
                                                <fo:inline xsl:use-attribute-sets="infoBoldRed">
                                                    <xsl:value-of select="event/key" />
                                                </fo:inline>
                                            </fo:block>
                                            <fo:block>
                                                <fo:inline xsl:use-attribute-sets="infoBold">
                                                    <xsl:if test="name()='CSBAMNFEVT'">
                                                        <xsl:value-of select="be_event/@actionLabel" />
                                                    </xsl:if>
                                                    <xsl:if test="name()!='CSBAMNFEVT'">
                                                        <xsl:value-of select="@label" />
                                                    </xsl:if>
                                                </fo:inline>
                                                ,
                                            </fo:block>
                                            <fo:block>
                                                ${tr.User} :
                                                <fo:inline xsl:use-attribute-sets="infoBold">
                                                    <xsl:value-of select="user/userid" />
                                                </fo:inline>
                                            </fo:block>
                                            <fo:block>
                                                <fo:inline xsl:use-attribute-sets="infoBold">
                                                    <xsl:value-of select="event/date" />
                                                </fo:inline>
                                                .
                                            </fo:block>
                                            <fo:block xsl:use-attribute-sets="lineBreak" />
                                            <fo:block>
                                                <xsl:value-of select="@system" />
                                                ,
                                            </fo:block>
                                            <fo:block>
                                                <fo:inline>
                                                    <xsl:value-of select="event/service" />
                                                </fo:inline>
                                                -
                                                <fo:inline>
                                                    <xsl:value-of select="event/class" />
                                                </fo:inline>
                                            </fo:block>
                                        </xsl:otherwise>
                                    </xsl:choose>
                                </fo:block-container>
                            </fo:table-cell>
                            <fo:table-cell>
                                <fo:block-container xsl:use-attribute-sets="event-datas">
                                    <fo:block>
                                        <xsl:if test="name()!='SYS_SHUTDOWN' and name()!='MISSING_EVENT'">
                                            <xsl:apply-templates select="." />
                                        </xsl:if>
                                    </fo:block>
                                </fo:block-container>
                            </fo:table-cell>
                        </fo:table-row>
                    </xsl:for-each>
                </fo:table-body>
            </fo:table>
        </xsl:if>
    </xsl:template>

    <xsl:template match="INFO">
        <fo:table>
            <fo:table-column column-width="8cm" />
            <fo:table-column column-width="14cm" />
            <fo:table-column column-width="6cm" />
            <fo:table-body font-size="10pt">
                <fo:table-row>
                    <fo:table-cell text-align="left">
                        <fo:block xsl:use-attribute-sets="infoGrey">
                            ${tr.fileGeneratedAt} :
                            <fo:inline xsl:use-attribute-sets="infoBold">
                                <xsl:value-of select="DATE/GENERATION" />
                            </fo:inline>
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell text-align="center">
                        <fo:block xsl:use-attribute-sets="infoGreyBig">
                            <xsl:choose>
                                <xsl:when test="./type_journal = 'EVENT'">
                                    ${tr.EventLogTitle}
                                </xsl:when>
                                <xsl:when test="./type_journal = 'ARCHIVE'">
                                    ${tr.ArchiveLogTitle}
                                </xsl:when>
                                <xsl:otherwise></xsl:otherwise>
                            </xsl:choose>
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:table line-height="11pt">
                            <fo:table-column column-width="3cm" />
                            <fo:table-column column-width="3cm" />
                            <fo:table-body>
                                <fo:table-row>
                                    <fo:table-cell text-align="end">
                                        <fo:block xsl:use-attribute-sets="infoGrey">${tr.EventsRange} :
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block xsl:use-attribute-sets="infoGrey bold">
                                            <xsl:value-of select="EVENT/KEY_MIN" />
                                            -
                                            <xsl:value-of select="EVENT/KEY_MAX" />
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

    <xsl:template match="DOCPUT|DOCPUT_VERIFIED">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Record} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="record" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="document/suburis">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.DocSubUri} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <xsl:for-each select="document/suburis">
                                <fo:block>
                                    <xsl:value-of select="suburi" />
                                </fo:block>
                            </xsl:for-each>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node" select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="CREATE|MODIFY|REMOVE">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Record} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="record/uri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.ProfileURI} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="record/prfuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="boolean(record/infos)">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.Information} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <fo:block>
                                <xsl:value-of select="record/infos" />
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="PUTVERIFY_FAILED">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCPUT_ERROR">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Record} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="record" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.Error} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Message} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="context/srv_infos" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCSIGN">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.SignInfo} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.KeyStoreName} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/sign_info/keystore" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.UsedAlgorithm} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/sign_info/algorithm" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Signature} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:call-template name="wrapText">
                                <xsl:with-param name="text">
                                    <xsl:value-of select="document/sign_info/signature" />
                                </xsl:with-param>
                                <xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" />
                            </xsl:call-template>
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="document/suburis">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.DocSubUri} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <xsl:for-each select="document/suburis">
                                <fo:block>
                                    <xsl:value-of select="suburi" />
                                </fo:block>
                            </xsl:for-each>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCGET">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Signature} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:call-template name="wrapText">
                                <xsl:with-param name="text">
                                    <xsl:value-of select="document/sign_info/signature" />
                                </xsl:with-param>
                                <xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" />
                            </xsl:call-template>
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCTRSF">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.ModifiedType} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="modify_context/version" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.SignInfo} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Signature} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:call-template name="wrapText">
                                <xsl:with-param name="text">
                                    <xsl:value-of select="document/sign_info/signature" />
                                </xsl:with-param>
                                <xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" />
                            </xsl:call-template>
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="document/suburis">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.DocSubUri} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <xsl:for-each select="document/suburis">
                                <fo:block>
                                    <xsl:value-of select="suburi" />
                                </fo:block>
                            </xsl:for-each>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node" select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCMODIFY">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocReplacedUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document_replaced/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.ModifiedType} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="modify_context/version" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="document/suburis">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.DocSubUri} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <xsl:for-each select="document/suburis">
                                <fo:block>
                                    <xsl:value-of select="suburi" />
                                </fo:block>
                            </xsl:for-each>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node" select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCMODIFY_ERROR">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocOriginalUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document_replaced/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.ModifiedType} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="modify_context/version" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.Error} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.Message} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="modify_context/srv_infos" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCREMOVE|DOCDOWNLOAD">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <xsl:if test="document/sign_info/signature!=''">
                    <fo:table-row>
                        <fo:table-cell number-columns-spanned="2">
                            <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.Signature} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <fo:block>
                                <xsl:call-template name="wrapText">
                                    <xsl:with-param name="text">
                                        <xsl:value-of select="document/sign_info/signature" />
                                    </xsl:with-param>
                                    <xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" />
                                </xsl:call-template>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.DocUri} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="document/docuri" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node" select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="DOCCRTF_ELIM">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.DeletedDocuments} :
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:for-each select="documents/docuri">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.DocUri} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <fo:block>
                                <xsl:value-of select="text()" />
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:for-each>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <!-- <xsl:template match="DOCPUT_ERROR|DOCMODIFY_ERROR"> <fo:table> <fo:table-column column-width="5cm"/> <fo:table-column column-width="10cm"/> <fo:table-body> 
        <fo:table-row> <fo:table-cell number-columns-spanned="2"> <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block> </fo:table-cell> 
        </fo:table-row> <fo:table-row> <fo:table-cell> <fo:block>${tr.Record} : </fo:block> </fo:table-cell> <fo:table-cell> <fo:block><xsl:value-of select="record"/></fo:block> 
        </fo:table-cell> </fo:table-row> <fo:table-row> <fo:table-cell number-columns-spanned="2"> <fo:block xsl:use-attribute-sets="tableTitle">${tr.DocInformation} 
        : </fo:block> </fo:table-cell> </fo:table-row> <fo:table-row> <fo:table-cell> <fo:block>${tr.DocUri} : </fo:block> </fo:table-cell> <fo:table-cell> <fo:block><xsl:value-of 
        select="document/docuri"/></fo:block> </fo:table-cell> </fo:table-row> </fo:table-body> </fo:table> </xsl:template> -->

    <xsl:template match="CSBAMNFEVT">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:for-each select="be_event/*">
                    <xsl:if test=".!=''">
                        <fo:table-row>
                            <fo:table-cell>
                                <fo:block>
                                    <xsl:value-of select="name()" />
                                    :
                                </fo:block>
                            </fo:table-cell>
                            <fo:table-cell>
                                <fo:block>
                                    <xsl:value-of select="." />
                                </fo:block>
                            </fo:table-cell>
                        </fo:table-row>
                    </xsl:if>
                </xsl:for-each>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="SYS_START">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.EnvironnementInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:for-each select="Environnement/*">
                    <xsl:if test=".!=''">
                        <fo:table-row>
                            <fo:table-cell>
                                <fo:block>
                                    <xsl:call-template name="toUpperCase">
                                        <xsl:with-param name="text">
                                            <xsl:value-of select="translate(name(), '_', ' ')" />
                                        </xsl:with-param>
                                    </xsl:call-template>
                                    :
                                </fo:block>
                            </fo:table-cell>
                            <fo:table-cell>
                                <fo:block>
                                    <xsl:value-of select="." />
                                </fo:block>
                            </fo:table-cell>
                        </fo:table-row>
                    </xsl:if>
                </xsl:for-each>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="OSS_EVENT_INITMARK_DONE|OSS_EVENT_CLOSEDMARK_DONE">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.SiteDBName} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/SiteDBName" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.SiteId} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/SiteId" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.PartId} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/PartId" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.MediumId} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/MediumId" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.MediumPath} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/MediumPath" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.FilesCount}
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/FilesCount" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.UsageSize} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/UsageSize" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            ${tr.MarkFile} :
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="oss_infos/MarkFile" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="USERCNX|SYS_SHUTDOWN|USERMAINTENANCEON|USERMAINTENANCEOFF" />

    <xsl:template match="USERFAILEDCNX|USERFAILEDOVERLIMITSCNX">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.ConnexionFailed} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.LoginMethod} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="method" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.UserCode} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="usercode" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="MANAGE">
        <fo:table>
            <fo:table-column column-width="5cm" />
            <fo:table-column column-width="10cm" />
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell number-columns-spanned="2">
                        <fo:block xsl:use-attribute-sets="tableTitle">${tr.GenericInformation} : </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>${tr.ProfileAction} : </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="profile/prfaction" />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
                <xsl:if test="profile/prfuri!=''">
                    <fo:table-row>
                        <fo:table-cell>
                            <fo:block>${tr.ProfileURI} : </fo:block>
                        </fo:table-cell>
                        <fo:table-cell>
                            <fo:block>
                                <xsl:value-of select="profile/prfuri" />
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                </xsl:if>
            </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template name="displaySystemFields">
        <xsl:param name="node" />
        <xsl:for-each select="$node/*">
            <xsl:if test="boolean(.)">
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:choose>
                                <xsl:when test="@label!=''">
                                    <xsl:value-of select="@label" />
                                    :
                                </xsl:when>
                                <xsl:otherwise>
                                    <xsl:value-of select="name()" />
                                    :
                                </xsl:otherwise>
                            </xsl:choose>
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block>
                            <xsl:value-of select="." />
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </xsl:if>
        </xsl:for-each>
    </xsl:template>

    <xsl:template name="formatDateWithoutMillisecond">
        <xsl:param name="date" />
        <fo:inline xsl:use-attribute-sets="infoBold">
            <xsl:value-of select="substring-before($date, '.')" />
        </fo:inline>
    </xsl:template>

    <xsl:template name="formatDate">
        <xsl:param name="date" />
        <!-- 2013-03-27T11:05:03 -->
        ${tr.The}
        <fo:inline xsl:use-attribute-sets="infoBold">
            <xsl:value-of
                select="concat(
                      substring($date, 9, 2),
                      '/',
                      substring($date, 6, 2),
                      '/',
                      substring($date, 1, 4)
                      )" />
        </fo:inline>
        ${tr.At}
        <fo:inline xsl:use-attribute-sets="infoBold">
            <xsl:value-of
                select="concat(
                      substring($date, 12, 2),
                      ':',
                      substring($date, 15, 2),
                      ':',
                      substring($date, 18, 2)
                      )" />
        </fo:inline>
    </xsl:template>

    <xsl:template name="formatUserSession">
        <xsl:param name="session" />
        <fo:block xsl:use-attribute-sets="session">
            <xsl:if test="$session!=''">
                (${tr.Session}:
                <xsl:value-of select="$session" />
                )
            </xsl:if>
        </fo:block>
    </xsl:template>

    <xsl:template name="formatIsSignAndSafe">
        <xsl:param name="fingerPrint" />
        <xsl:choose>
            <xsl:when test="$fingerPrint='VERIFIED_TRUE'">
                <fo:external-graphic src="url('icons/icon16/icon_check.png')" />
            </xsl:when>
            <xsl:when test="$fingerPrint='NO_SIGNATURE'">
                <fo:external-graphic src="url('icons/icon16/icon_cancel.png')" />
            </xsl:when>
            <xsl:otherwise>
                <fo:external-graphic src="url('icons/icon16/icon_alert.png')" />
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:variable name="smallcase" select="'abcdefghijklmnopqrstuvwxyz'" />
    <xsl:variable name="uppercase" select="'ABCDEFGHIJKLMNOPQRSTUVWXYZ'" />
    <xsl:template name="toLowerCase">
        <xsl:param name="text" />
        <fo:inline>
            <xsl:value-of select="translate($text, $uppercase, $smallcase)" />
        </fo:inline>
    </xsl:template>

    <xsl:template name="toUpperCase">
        <xsl:param name="text" />
        <fo:inline>
            <xsl:value-of select="translate($text, $smallcase, $uppercase)" />
        </fo:inline>
    </xsl:template>

    <xsl:template name="wrapText">
        <xsl:param name="text" />
        <xsl:param name="nbCharInLine" />
        <xsl:call-template name="wrapTextRec">
            <xsl:with-param name="text">
                <xsl:value-of select="$text" />
            </xsl:with-param>
            <xsl:with-param name="start">
                <xsl:value-of select="0" />
            </xsl:with-param>
            <xsl:with-param name="length">
                <xsl:value-of select="$nbCharInLine" />
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

    <xsl:template name="wrapTextRec">
        <xsl:param name="text" />
        <xsl:param name="start" />
        <xsl:param name="length" />
        <fo:block>
            <xsl:value-of select="substring($text, $start, $length)" />
        </fo:block>

        <xsl:variable name="rest" select="string-length($text) - $start - $length" />
        <xsl:if test="$rest &gt; 0">
            <xsl:call-template name="wrapTextRec">
                <xsl:with-param name="text">
                    <xsl:value-of select="$text" />
                </xsl:with-param>
                <xsl:with-param name="start">
                    <xsl:value-of select="$start+$length" />
                </xsl:with-param>
                <xsl:with-param name="length">
                    <xsl:value-of select="$length" />
                </xsl:with-param>
            </xsl:call-template>
        </xsl:if>
    </xsl:template>

</xsl:stylesheet>