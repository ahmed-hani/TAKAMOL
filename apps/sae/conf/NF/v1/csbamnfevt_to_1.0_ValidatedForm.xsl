<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:template match="/LOG">
        <LOG xmlns="http://www.everteam.com/log/v1.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://www.everteam.com/log/v1.0 ComplianceLog_1.0.xsd">
            <xsl:apply-templates select="*"></xsl:apply-templates>
        </LOG>
    </xsl:template>


    <xsl:template match="INFO">
        <INFO>
            <xsl:copy-of select="DATE" />
            <xsl:copy-of select="EVENT" />
            <type_journal>
                <xsl:value-of select="TYPE_JOURNAL" />
            </type_journal>
            <xsl:apply-templates select="PREVIOUS_LOG" />
            <xsl:apply-templates select="IS_FIRST_LOG" />
        </INFO>
    </xsl:template>


    <xsl:template match="IS_FIRST_LOG">
        <is_first_log />
    </xsl:template>

    <xsl:template match="PREVIOUS_LOG">
        <previous_log>
            <uri>
                <xsl:value-of select="URI" />
            </uri>
            <docuri>
                <xsl:value-of select="DOCURI" />
            </docuri>
            <xsl:for-each select="DOCPATH">
                <docpath>
                    <xsl:value-of select="." />
                </docpath>
            </xsl:for-each>
            <sign_info>
                <keystore>
                    <xsl:value-of select="SIGNATURES/SIGNATURE/ALIAS" />
                </keystore>
                <algorithm>
                    <xsl:value-of select="SIGNATURES/SIGNATURE/ALGO" />
                </algorithm>
                <signature>
                    <xsl:value-of select="SIGNATURES/SIGNATURE/DATA_BASE64" />
                </signature>
            </sign_info>
        </previous_log>
    </xsl:template>


    <xsl:template match="EVENT_SET">
        <xsl:copy>
            <xsl:apply-templates select="*"></xsl:apply-templates>
        </xsl:copy>
    </xsl:template>


    <xsl:template match="EVENT">
        <xsl:choose>
            <xsl:when test="boolean(MISSING)">
                <xsl:element name="MISSING_EVENT" xmlns="http://www.everteam.com/log/v1.0">
                    <xsl:attribute name="key"><xsl:value-of select="BE_KEY" /></xsl:attribute>
                </xsl:element>
            </xsl:when>

            <xsl:when
                test="(BE_ACTION!= 'CREATE') and
                            (BE_ACTION!= 'MODIFY') and
                            (BE_ACTION!= 'REMOVE') and
                            (BE_ACTION!= 'OSS_EVENT_INITMARK_DONE') and
                            (BE_ACTION!= 'OSS_EVENT_CLOSEDMARK_DONE') and
                            (BE_ACTION!= 'DOCDOWNLOAD') and
                            (BE_ACTION!= 'DOCGET') and
                            (BE_ACTION!= 'DOCREMOVE')and
                            (BE_ACTION!= 'DOCCRTF_ELIM')and
                            (BE_ACTION!= 'DOCMODIFY')and
                            (BE_ACTION!= 'DOCPUT')and
                            (BE_ACTION!= 'DOCPUT_ERROR')and
                            (BE_ACTION!= 'DOCPUT_VERIFIED')and
                            (BE_ACTION!= 'DOCSIGN')and
                            (BE_ACTION!= 'DOCTRSF')and
                            (BE_ACTION!= 'DOCMODIFY_ERROR')and
                            (BE_ACTION!= 'PUTVERIFY_FAILED')and
                            (BE_ACTION!= 'SYS_START')and
                            (BE_ACTION!= 'SYS_SHUTDOWN')and
                            (BE_ACTION!= 'USERCNX')and
                            (BE_ACTION!= 'USERMAINTENANCEON')and
                            (BE_ACTION!= 'USERMAINTENANCEOFF')and
                            (BE_ACTION!= 'USERFAILEDCNX')and
                            (BE_ACTION!= 'USERFAILEDOVERLIMITSCNX')and
                            (BE_ACTION!= 'MANAGE')">
                <xsl:element name="CSBAMNFEVT" xmlns="http://www.everteam.com/log/v1.0">
                    <xsl:attribute name="system"><xsl:value-of select="BE_SYSTEM" /></xsl:attribute>
                    <xsl:attribute name="fingerPrint"><xsl:value-of select="FINGERPRINT" /></xsl:attribute>
                    <event>
                        <key>
                            <xsl:value-of select="BE_KEY" />
                        </key>
                        <date>
                            <xsl:value-of select="BE_DATE" />
                        </date>
                        <service>
                            <xsl:value-of select="BE_SERVICE" />
                        </service>
                        <class>
                            <xsl:value-of select="BE_EVT_CLASS" />
                        </class>
                    </event>
                    <user>
                        <userid>
                            <xsl:value-of select="BE_ID_USER" />
                        </userid>
                    </user>
                    <be_event action="{BE_ACTION}">
                        <xsl:for-each select="*">
                            <xsl:if
                                test="(name() !=  'BE_SYSTEM') and
                                          (name() !=  'FINGERPRINT') and
                                          (name() !=  'BE_KEY') and
                                          (name() !=  'BE_ACTION') and
                                          (name() !=  'BE_DATE') and
                                          (name() !=  'BE_SERVICE') and
                                          (name() !=  'BE_EVT_CLASS') and
                                          (name() !=  'BE_ID_USER') and
                                          (name() != 'BE_SESSION')">
                                <xsl:copy-of select="." />
                            </xsl:if>
                        </xsl:for-each>
                    </be_event>
                </xsl:element>
            </xsl:when>
            <xsl:otherwise>

                <xsl:if test="BE_ACTION != 'DOCCRTF_ELIM' or
                             boolean(BE_INFOSIN/text())">

                    <xsl:element name="{BE_ACTION}" xmlns="http://www.everteam.com/log/v1.0">
                        <xsl:attribute name="system"><xsl:value-of select="BE_SYSTEM" /></xsl:attribute>
                        <xsl:attribute name="fingerPrint"><xsl:value-of select="FINGERPRINT" /></xsl:attribute>
                        <xsl:if test="(BE_ACTION = 'DOCREMOVE') and boolean(BE_INFOSIN/text())">
                            <xsl:attribute name="linkCertificateElim"><xsl:value-of select="BE_INFOSIN" /></xsl:attribute>
                        </xsl:if>
                        <event>
                            <key>
                                <xsl:value-of select="BE_KEY" />
                            </key>
                            <date>
                                <xsl:value-of select="BE_DATE" />
                            </date>
                            <service>
                                <xsl:value-of select="BE_SERVICE" />
                            </service>
                            <class>
                                <xsl:value-of select="BE_EVT_CLASS" />
                            </class>
                        </event>
                        <user>
                            <userid>
                                <xsl:value-of select="BE_ID_USER" />
                            </userid>
                        </user>

                        <xsl:choose>
                            <xsl:when
                                test="(BE_ACTION = 'CREATE') or
                                    (BE_ACTION = 'MODIFY') or
                                    (BE_ACTION = 'REMOVE')">
                                <record>
                                    <uri>
                                        <xsl:value-of select="BE_URI" />
                                    </uri>
                                    <prfuri>
                                        <xsl:value-of select="BE_PRFURI" />
                                    </prfuri>
                                    <xsl:if test="boolean(BE_INFOSIN/text())">
                                        <infos>
                                            <xsl:value-of select="BE_INFOSIN" />
                                        </infos>
                                    </xsl:if>
                                </record>
                            </xsl:when>

                            <xsl:when
                                test="(BE_ACTION = 'OSS_EVENT_INITMARK_DONE') or
                                    (BE_ACTION = 'OSS_EVENT_CLOSEDMARK_DONE')">
                                <oss_infos>
                                    <xsl:copy-of select="BE_INFOSIN/Root/*" />
                                </oss_infos>
                            </xsl:when>

                            <xsl:when
                                test="(BE_ACTION = 'DOCDOWNLOAD') or
                                    (BE_ACTION = 'DOCGET') or
                                    (BE_ACTION = 'DOCREMOVE')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_URI" />
                                    </docuri>
                                    <xsl:if test="(BE_ACTION = 'DOCDOWNLOAD') or
	                                                (BE_ACTION = 'DOCGET')">
                                        <sign_info>
                                            <signature>
                                                <xsl:value-of select="BE_INFOSIN" />
                                            </signature>
                                        </sign_info>
                                    </xsl:if>
                                </document>
                                <xsl:if test="boolean(BE_CONTEXT/*)">
                                    <xsl:copy-of select="BE_CONTEXT/*" /> <!-- <system_fields>...</system_fields> -->
                                </xsl:if>
                            </xsl:when>
                            <xsl:when test="(BE_ACTION = 'DOCMODIFY') or
                                            (BE_ACTION = 'DOCMODIFY_ERROR')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_RESULT" />
                                    </docuri>
                                    <xsl:if test="boolean(BE_INFOSOUT/suburis)">
                                        <xsl:copy-of select="BE_INFOSOUT/suburis" /><!-- <suburis>... -->
                                    </xsl:if>
                                </document>
                                <document_replaced>
                                    <docuri>
                                        <xsl:value-of select="BE_MESSAGE" />
                                    </docuri>
                                </document_replaced>
                                <xsl:copy-of select="BE_CONTEXT/*" /> <!-- <modify_context><version>MIN</version></modify_context><system_fields>...</system_fields> -->
                            </xsl:when>
                            <xsl:when test="(BE_ACTION = 'DOCTRSF')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_URI" />
                                    </docuri>
                                    <xsl:if test="boolean(BE_INFOSOUT/suburis)">
                                        <xsl:copy-of select="BE_INFOSOUT/suburis" /><!-- <suburis>... -->
                                    </xsl:if>
                                    <sign_info>
                                        <signature>
                                            <xsl:copy-of select="BE_INFOSIN/text()" />
                                        </signature>
                                    </sign_info>
                                </document>
                                <xsl:copy-of select="BE_CONTEXT/*" /> <!-- <modify_context><version>MIN</version></modify_context><system_fields>...</system_fields> -->
                            </xsl:when>
                            <xsl:when
                                test="(BE_ACTION = 'DOCPUT') or
                                            (BE_ACTION = 'DOCPUT_VERIFIED') or
                                            (BE_ACTION = 'DOCPUT_ERROR')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_URI" />
                                    </docuri>
                                    <xsl:if test="boolean(BE_INFOSOUT/suburis)">
                                        <xsl:copy-of select="BE_INFOSOUT/suburis" /><!-- <suburis>... -->
                                    </xsl:if>
                                </document>
                                <record>
                                    <xsl:value-of select="BE_RESULT" />
                                </record>
                                <xsl:copy-of select="BE_CONTEXT/*" />   <!-- <context><srv_infos> </srv_infos></context><system_fields>...</system_fields> -->
                                <!-- <xsl:if test="(BE_ACTION = 'DOCPUT')"> <record> <xsl:value-of select="BE_RESULT" /> </record> </xsl:if> <xsl:if test="(BE_ACTION 
                                    = 'DOCMODIFY')"> <document_replaced> <docuri> <xsl:value-of select="BE_MESSAGE" /> </docuri> </document_replaced> <xsl:copy-of select="BE_CONTEXT/*" /> 
                                    <modify_context><version>MIN</version></modify_context> </xsl:if> -->
                            </xsl:when>
                            <xsl:when test="(BE_ACTION = 'DOCSIGN')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_URI" />
                                    </docuri>
                                    <xsl:if test="boolean(BE_CONTEXT/sign_infos/signature)">
                                        <sign_info>
                                            <xsl:copy-of select="BE_CONTEXT/sign_infos/*" />
                                        </sign_info>
                                    </xsl:if>
                                    <xsl:if test="boolean(BE_INFOSOUT/suburis)">
                                        <xsl:copy-of select="BE_INFOSOUT/suburis" /><!-- <suburis>... -->
                                    </xsl:if>
                                </document>
                            </xsl:when>
                            <xsl:when test="(BE_ACTION = 'PUTVERIFY_FAILED')">
                                <document>
                                    <docuri>
                                        <xsl:value-of select="BE_URI" />
                                    </docuri>
                                </document>
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'SYS_START')">
                                <xsl:copy-of select="BE_INFOSIN/*" />  <!-- <Environnement>... -->
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'SYS_SHUTDOWN')">
                            </xsl:when>

                            <xsl:when
                                test="(BE_ACTION = 'USERCNX') or 
                                            (BE_ACTION = 'USERMAINTENANCEON') or
                                            (BE_ACTION = 'USERMAINTENANCEOFF') ">
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'USERFAILEDCNX')">
                                <method>
                                    <xsl:value-of select="BE_INFOSIN" />
                                </method>
                                <usercode>
                                    <xsl:value-of select="BE_INFOSOUT" />
                                </usercode>
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'USERFAILEDOVERLIMITSCNX')">
                                <method>
                                    <xsl:value-of select="BE_INFOSIN" />
                                </method>
                                <usercode>
                                    <xsl:value-of select="BE_INFOSOUT" />
                                </usercode>
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'MANAGE')">
                                <profile>
                                    <prfaction>
                                        <xsl:value-of select="BE_MESSAGE" />
                                    </prfaction>
                                    <prfuri>
                                        <xsl:value-of select="BE_PRFURI" />
                                    </prfuri>
                                </profile>
                                <xsl:copy-of select="BE_INFOSOUT/*" />  <!-- <MngProfiles><Infos><Command><![CDATA[createProfile]]></Command> <Return><![CDATA[true]]></Return>... -->
                            </xsl:when>

                            <xsl:when test="(BE_ACTION = 'DOCCRTF_ELIM')">
                                <xsl:variable name="linkEventKey" select="BE_INFOSIN" />
                                <documents>
                                    <linkCertificateElim>
                                        <xsl:value-of select="$linkEventKey" />
                                    </linkCertificateElim>
                                    <xsl:copy-of select="BE_CONTEXT/docsToDelete/*" />
                                    <xsl:for-each select="../EVENT[BE_ACTION='DOCREMOVE' and BE_INFOSIN=$linkEventKey]">
                                        <docuri>
                                            <xsl:value-of select="BE_URI" />
                                        </docuri>
                                    </xsl:for-each>
                                </documents>
                            </xsl:when>

                        </xsl:choose>
                    </xsl:element>

                </xsl:if>

            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

</xsl:stylesheet>

