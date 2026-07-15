<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    version="1.0">


    <xsl:template match="LOG">
        <html>
            <head>
                <script type="text/javascript" src="scripts/jquery-ui/js/jquery-1.6.2.min.js"></script>
                <script src="scripts/jquery-ui/js/jquery-ui-1.8.16.custom.min.js" type="text/javascript"></script>
                <style>
                    *, html, body{
                        font-family:Segoe UI, Arial, Sans Serif;
                        font-size:12px;
                        padding:0px;
                        margin:0px;
                    }
                    h2 {
                        font-size:15px;
                        padding:5px;
                        margin-left:20px;
                    }
                    .LogTitle{
                        font-size:24px;
                        font-weight:300;
                        margin-left:15px;
                        margin-top:15px;
                        color:#00ae8d;
                        padding:0px;
                    }
                    .previousLog{
                        float:left;
                        padding:10px;
                        margin:5px;
                        background-color:#f7f7f7;
                        width:97%;
                        overflow:hidden;
                        font-size:1.3em;
                    }
                    .previousLog, .previousLog b{
                        font-size:16px;
                    }
                    .title{
                        float:left;
                        width:100%;
                        overflow:hidden;
                    }
                    .event-block{
                        background-color:#f7f7f7;
                        float:left;
                        margin-top:10px;
                        width:98%;
                        padding:1%;
                        height:65px;
                        overflow:hidden;
                        cursor:pointer;
                        display:block;
                        -webkit-transition:all .3s;
                        transition:all .3s;
                    }
                    .event-block-expand {
                        background-image:url("icons/icon32/icn_expand.png");
                        background-repeat:no-repeat;
                        width:32px;
                        height:32px;
                        float:right;
                    }
                    .focus{
                        display:table;
                    }
                    .event-entete {
                        float:left;
                        width:350px;
                    }
                    .event-smallDetails {
                        float:left;
                    }
                    .event-largeDetails {
                        float:left;
                    }
                    .operation{
                        font-weight:bold;
                        font-size:115%;
                    }
                    .key{
                        font-size:105%;
                        color:#ff0000;
                    }
                    .userid{
                        font-weight:bold;
                    }
                    .session{
                        font-size:80%;
                    }
                    td[colspan="2"]{
                        font-weight:bold;
                        font-size:115%;
                        padding-top:5px;
                    }
                    td {
                        max-width: 650px;
                    }
                    .grey{
                        color:#444444;
                        font-size: 2em;
                        font-weight:300;
                    }
                    .first{
                        height:auto;
                        margin-bottom:10px;
                    }
                </style>
                <script>
                    function fOpen (obj){
                        var divHeight = $(obj).css('height');
                        var divHeightLength = (divHeight.length) - 2;
                        divHeight = divHeight.substr(0, divHeightLength); 
                        divHeight = Math.round(divHeight);
                        if(divHeight == '200'){
                            $( obj ).animate({
                                height: '65px'
                              }, 300, function() {
                                    $(obj).children("div.event-block-expand").css({
                                            '-moz-transform':'rotate(0deg)',
                                            '-webkit-transform':'rotate(0deg)',
                                            '-o-transform':'rotate(0deg)',
                                            '-ms-transform':'rotate(0deg)',
                                            'transform':'rotate(0deg)'
                                    });
                            });
                        }else{
                            $( obj ).animate({
                                height: '200px'
                              }, 300, function() {
                                    $(obj).children("div.event-block-expand").css({
                                        '-moz-transform':'rotate(180deg)',
                                        '-webkit-transform':'rotate(180deg)',
                                        '-o-transform':'rotate(180deg)',
                                        '-ms-transform':'rotate(180deg)',
                                        'transform':'rotate(180deg)'
                                    });
                            });
                        }
                    }
                </script>
            </head>
            <body>
                <xsl:apply-templates select="INFO" />
                <xsl:apply-templates select="EVENT_SET" />
            </body>
        </html>
    </xsl:template>

    <xsl:variable name="WRAPPED_LINE_SIZE" select="80" />

    <xsl:template match="EVENT_SET">
        <xsl:for-each select="./*">
            <a class="event-block" onclick="fOpen(this);">
                <div class="event-entete">
                    <xsl:choose>
                        <xsl:when test="name()='MISSING_EVENT'">
                            <xsl:call-template name="formatIsSignAndSafe">
                                <xsl:with-param name="fingerPrint">
                                    <xsl:value-of select="@fingerPrint" />
                                </xsl:with-param>
                            </xsl:call-template>
                            -
                            <span class="key">
                                <xsl:value-of select="@key" />
                            </span>
                            <br />
                            <span class="operation">
                                <xsl:value-of select="@label" />
                            </span>
                        </xsl:when>
                        <xsl:otherwise>
                            <xsl:call-template name="formatIsSignAndSafe">
                                <xsl:with-param name="fingerPrint">
                                    <xsl:value-of select="@fingerPrint" />
                                </xsl:with-param>
                            </xsl:call-template>
                            -
                            <span class="key">
                                <xsl:value-of select="event/key" />
                            </span>
                            <br />
                            <span class="operation">
                               <xsl:if test="name()='CSBAMNFEVT'">
                                   <xsl:value-of select="be_event/@actionLabel" />
                               </xsl:if>
                               <xsl:if test="name()!='CSBAMNFEVT'">
                                   <xsl:value-of select="@label" />
                               </xsl:if>
                           </span>
                            ,
                            <br />
                            ${tr.User} :
                            <span class="userid">
                                <xsl:value-of select="user/userid" />
                            </span>
                            ,
                            <br />
                            <b>
                                <xsl:value-of select="event/date" />
                            </b>
                            <br />
                            <br />
                            <span>
                                <xsl:value-of select="@system" />
                            </span>
                            ,
                            <br />
                            <span>
                                <xsl:value-of select="event/service" />
                            </span>
                            -
                            <span>
                                <xsl:value-of select="event/class" />
                            </span>
                        </xsl:otherwise>
                    </xsl:choose>
                </div>

                <xsl:if
                    test="name()!='SYS_SHUTDOWN' and name()!='MISSING_EVENT'">
                    <div class="event-smallDetails">
                        <xsl:apply-templates select="." />
                    </div>
                </xsl:if>
                <div id="event-block-expand" class="event-block-expand"></div>
            </a>
        </xsl:for-each>
    </xsl:template>

    <xsl:template match="INFO">
        <table class="title" style="width:100%" cellpadding="0"
            cellspacing="0">
            <tbody>
                <tr>
                    <td colspan="2">
                        <div class="LogTitle">
                            <xsl:choose>
                                <xsl:when test="./type_journal = 'EVENT'">
                                    ${tr.EventLogTitle}
                                </xsl:when>
                                <xsl:when test="./type_journal = 'ARCHIVE'">
                                    ${tr.ArchiveLogTitle}
                                </xsl:when>
                                <xsl:otherwise></xsl:otherwise>
                            </xsl:choose>
                        </div>
                    </td>
                </tr>
                <tr>
                    <td>
                        <div class="grey first">
                            ${tr.fileGeneratedAt} :&#160;
                            <xsl:value-of select="DATE/GENERATION" />
                            <br />
                            ${tr.EventsRange} :&#160;
                            <xsl:value-of select="EVENT/KEY_MIN" />
                            -
                            <xsl:value-of select="EVENT/KEY_MAX" />
                            .
                        </div>
                    </td>
                    <td>
                        <xsl:if test="previous_log">
                            <div class="previousLog">
                                <b>${tr.PreviousLog}:&#160;</b>
                                <br />
                                <xsl:for-each select="previous_log/docpath">
                                    <xsl:value-of select="." />
                                    <br />
                                </xsl:for-each>
                                <b>${tr.URI}:&#160;</b>
                                <xsl:value-of select="previous_log/uri" />
                                <br />
                                <b>${tr.DocUri}:&#160;</b>
                                <xsl:value-of select="previous_log/docuri" />
                                <br />
                                <b>${tr.KeyStoreName}:&#160;</b>
                                <xsl:value-of
                                    select="previous_log/sign_info/keystore" />
                                <br />
                                <b>${tr.UsedAlgorithm}:&#160;</b>
                                <xsl:value-of
                                    select="previous_log/sign_info/algorithm" />
                                <br />
                                <b>${tr.Signature}:&#160;</b>
                                <xsl:call-template
                                    name="wrapText">
                                    <xsl:with-param name="text">
                                        <xsl:value-of
                                            select="previous_log/sign_info/signature" />
                                    </xsl:with-param>
                                    <xsl:with-param name="nbCharInLine"
                                        select="150" />
                                </xsl:call-template>
                            </div>
                        </xsl:if>
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCPUT|DOCPUT_VERIFIED">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Record} :
                    </td>
                    <td>
                        <xsl:value-of select="record" />
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
                <xsl:if test="document/suburis">
                    <tr>
                        <td>
                            ${tr.DocSubUri} :
                        </td>
                        <td>
                            <xsl:for-each select="document/suburis">
                                <xsl:value-of select="suburi" />
                            </xsl:for-each>
                        </td>
                    </tr>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node"
                            select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="CREATE|MODIFY|REMOVE">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Record} :
                    </td>
                    <td>
                        <xsl:value-of select="record/uri" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.ProfileURI} :
                    </td>
                    <td>
                        <xsl:value-of select="record/prfuri" />
                    </td>
                </tr>
                <xsl:if test="boolean(record/infos)">
                    <tr>
                        <td>
                            ${tr.Information} :
                        </td>
                        <td>
                            <xsl:value-of select="record/infos" />
                        </td>
                    </tr>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="PUTVERIFY_FAILED">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCPUT_ERROR">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Record} :
                    </td>
                    <td>
                        <xsl:value-of select="record" />
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.Error} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Message} :
                    </td>
                    <td>
                        <xsl:value-of select="context/srv_infos" />
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCSIGN">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.SignInfo} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.KeyStoreName} :
                    </td>
                    <td>
                        <xsl:value-of select="document/sign_info/keystore" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.UsedAlgorithm} :
                    </td>
                    <td>
                        <xsl:value-of select="document/sign_info/algorithm" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Signature} :
                    </td>
                    <td>
                        <xsl:call-template name="wrapText">
                            <xsl:with-param name="text">
                                <xsl:value-of
                                    select="document/sign_info/signature" />
                            </xsl:with-param>
                            <xsl:with-param name="nbCharInLine"
                                select="$WRAPPED_LINE_SIZE" />
                        </xsl:call-template>
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
                <xsl:if test="document/suburis">
                    <tr>
                        <td>
                            ${tr.DocSubUri} :
                        </td>
                        <td>
                            <xsl:for-each select="document/suburis">
                                <xsl:value-of select="suburi" />
                            </xsl:for-each>
                        </td>
                    </tr>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCGET">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Signature} :
                    </td>
                    <td>
                        <xsl:call-template name="wrapText">
                            <xsl:with-param name="text">
                                <xsl:value-of
                                    select="document/sign_info/signature" />
                            </xsl:with-param>
                            <xsl:with-param name="nbCharInLine"
                                select="$WRAPPED_LINE_SIZE" />
                        </xsl:call-template>
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCTRSF">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.ModifiedType} :
                    </td>
                    <td>
                        <xsl:value-of select="modify_context/version" />
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.SignInfo} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Signature} :
                    </td>
                    <td>
                        <xsl:call-template name="wrapText">
                            <xsl:with-param name="text">
                                <xsl:value-of select="document/sign_info/signature" />
                            </xsl:with-param>
                            <xsl:with-param name="nbCharInLine" select="$WRAPPED_LINE_SIZE" />
                        </xsl:call-template>
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
                <xsl:if test="document/suburis">
                    <tr>
                        <td>
                            ${tr.DocSubUri} :
                        </td>
                        <td>
                            <xsl:for-each select="document/suburis">
                                <xsl:value-of select="suburi" />
                            </xsl:for-each>
                        </td>
                    </tr>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node" select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCMODIFY">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocReplacedUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document_replaced/docuri" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.ModifiedType} :
                    </td>
                    <td>
                        <xsl:value-of select="modify_context/version" />
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
                <xsl:if test="document/suburis">
                    <tr>
                        <td>
                            ${tr.DocSubUri} :
                        </td>
                        <td>
                            <xsl:for-each select="document/suburis">
                                <xsl:value-of select="suburi" />
                            </xsl:for-each>
                        </td>
                    </tr>
                </xsl:if>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node"
                            select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCMODIFY_ERROR">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocOriginalUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document_replaced/docuri" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.ModifiedType} :
                    </td>
                    <td>
                        <xsl:value-of select="modify_context/version" />
                    </td>
                </tr>
                <tr>
                    <td colspan="2">
                        ${tr.Error} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.Message} :
                    </td>
                    <td>
                        <xsl:value-of select="modify_context/srv_infos" />
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="DOCREMOVE|DOCDOWNLOAD">
        <table>
            <tbody>
                <xsl:if test="document/sign_info/signature!=''">
                    <tr>
                        <td colspan="2">
                            ${tr.GenericInformation} :
                        </td>
                    </tr>
                    <tr>
                        <td>
                            ${tr.Signature} :
                        </td>
                        <td>
                            <xsl:call-template name="wrapText">
                                <xsl:with-param name="text">
                                    <xsl:value-of
                                        select="document/sign_info/signature" />
                                </xsl:with-param>
                                <xsl:with-param name="nbCharInLine"
                                    select="$WRAPPED_LINE_SIZE" />
                            </xsl:call-template>
                        </td>
                    </tr>
                </xsl:if>
                <tr>
                    <td colspan="2">
                        ${tr.DocInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.DocUri} :
                    </td>
                    <td>
                        <xsl:value-of select="document/docuri" />
                    </td>
                </tr>
                <xsl:if test="system_fields">
                    <xsl:call-template name="displaySystemFields">
                        <xsl:with-param name="node"
                            select="system_fields" />
                    </xsl:call-template>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>


    <xsl:template match="DOCCRTF_ELIM">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.DeletedDocuments} :
                    </td>
                </tr>
                <xsl:for-each select="documents/docuri">
                    <tr>
                        <td>
                            ${tr.DocUri} :
                        </td>
                        <td>
                            <xsl:value-of select="text()" />
                        </td>
                    </tr>
                </xsl:for-each>
            </tbody>
        </table>
    </xsl:template>

    <!-- <xsl:template match="DOCPUT_ERROR|DOCMODIFY_ERROR"> <table> <tbody> 
        <tr> <td colspan="2"> ${tr.GenericInformation} : </td> </tr> <tr> <td> ${tr.Record} 
        : </td> <td> <xsl:value-of select="record"/> </td> </tr> <tr> <td colspan="2"> 
        ${tr.DocInformation} : </td> </tr> <tr> <td> ${tr.DocUri} : </td> <td> <xsl:value-of 
        select="document/docuri"/> </td> </tr> </tbody> </table> </xsl:template> -->

    <xsl:template match="CSBAMNFEVT">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <xsl:for-each select="be_event/*">
                    <xsl:if test=".!=''">
                        <tr>
                            <td>
                                <xsl:value-of select="name()" />
                                :
                            </td>
                            <td>
                                <xsl:value-of select="." />
                            </td>
                        </tr>
                    </xsl:if>
                </xsl:for-each>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="SYS_START">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.EnvironnementInformation} :
                    </td>
                </tr>
                <xsl:for-each select="Environnement/*">
                    <xsl:if test=".!=''">
                        <tr>
                            <td>
                                <xsl:call-template
                                    name="toUpperCase">
                                    <xsl:with-param name="text">
                                        <xsl:value-of
                                            select="translate(name(), '_', ' ')" />
                                    </xsl:with-param>
                                </xsl:call-template>
                                :
                            </td>
                            <td>
                                <xsl:value-of select="." />
                            </td>
                        </tr>
                    </xsl:if>
                </xsl:for-each>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="OSS_EVENT_INITMARK_DONE|OSS_EVENT_CLOSEDMARK_DONE">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.SiteDBName} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/SiteDBName" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.SiteId} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/SiteId" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.PartId} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/PartId" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.MediumId} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/MediumId" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.MediumPath} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/MediumPath" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.FilesCount} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/FilesCount" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.UsageSize} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/UsageSize" />
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.MarkFile} :
                    </td>
                    <td>
                        <xsl:value-of select="oss_infos/MarkFile" />
                    </td>
                </tr>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="SYS_SHUTDOWN|USERCNX|USERMAINTENANCEON|USERMAINTENANCEOFF" />

    <xsl:template match="MANAGE">
        <table>
            <tbody>
                <tr>
                    <td colspan="2">
                        ${tr.GenericInformation} :
                    </td>
                </tr>
                <tr>
                    <td>
                        ${tr.ProfileAction} :
                    </td>
                    <td>
                        <xsl:value-of select="profile/prfaction" />
                    </td>
                </tr>
                <xsl:if test="profile/prfuri!=''">
                    <tr>
                        <td>
                            ${tr.ProfileURI} :
                        </td>
                        <td>
                            <xsl:value-of select="profile/prfuri" />
                        </td>
                    </tr>
                </xsl:if>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template name="displaySystemFields">
        <xsl:param name="node" />
        <xsl:for-each select="$node/*">
            <xsl:if test="boolean(.)">
                <tr>
                    <td>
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
                    </td>
                    <td>
                        <xsl:value-of select="." />
                    </td>
                </tr>
            </xsl:if>
        </xsl:for-each>
    </xsl:template>

    <xsl:template name="formatDateWithoutMillisecond">
        <xsl:param name="date" />
        <b>
            <xsl:value-of select="substring-before($date, '.')" />
        </b>
    </xsl:template>

    <xsl:template name="formatDate">
        <xsl:param name="date" />
        <!-- 2013-03-27T11:05:03 -->
        ${tr.The}
        <b>
            <xsl:value-of
                select="concat(
                      substring($date, 9, 2),
                      '/',
                      substring($date, 6, 2),
                      '/',
                      substring($date, 1, 4)
                      )" />
        </b>
        ${tr.At}
        <b>
            <xsl:value-of
                select="concat(
                      substring($date, 12, 2),
                      ':',
                      substring($date, 15, 2),
                      ':',
                      substring($date, 18, 2)
                      )" />
        </b>
    </xsl:template>

    <xsl:template name="formatUserSession">
        <xsl:param name="session" />
        <xsl:if test="$session!=''">
            ,
            <br />
            <span class="session">
                (${tr.Session}:
                <xsl:value-of select="$session" />
                )
            </span>
        </xsl:if>
        .
    </xsl:template>

    <xsl:template name="formatIsSignAndSafe">
        <xsl:param name="fingerPrint" />
        <xsl:choose>
            <xsl:when test="$fingerPrint='VERIFIED_TRUE'">
                <img src="apps/box/ui/images/icons/sig_valid.png"></img>
            </xsl:when>
            <xsl:when test="$fingerPrint='NO_SIGNATURE'">
                <img src="apps/box/ui/images/icons/sig_error.png"></img>
            </xsl:when>
            <xsl:otherwise>
                <img src="apps/box/ui/images/icons/sig_error.png"></img>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:variable name="smallcase" select="'abcdefghijklmnopqrstuvwxyz'" />
    <xsl:variable name="uppercase" select="'ABCDEFGHIJKLMNOPQRSTUVWXYZ'" />
    <xsl:template name="toLowerCase">
        <xsl:param name="text" />
        <xsl:value-of select="translate($text, $uppercase, $smallcase)" />
    </xsl:template>

    <xsl:template name="toUpperCase">
        <xsl:param name="text" />
        <xsl:value-of select="translate($text, $smallcase, $uppercase)" />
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
        <xsl:value-of select="substring($text, $start, $length)" />
        <br />

        <xsl:variable name="rest"
            select="string-length($text) - $start - $length" />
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