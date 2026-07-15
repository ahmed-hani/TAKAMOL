<?xml version="1.0" encoding="UTF-8"?>
<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Where>${Where}</Where>
    <rs>records</rs>
    <mode>query</mode>
    <generic>yes</generic>
    
    <Count>yes</Count>
    <MaxRows>10000</MaxRows>
  </param>

</params>

-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method = "html"  version="1.0" encoding="UTF-8" omit-xml-declaration="no"  indent="yes"  />
	<xsl:variable name="tool_delete">
    <xsl:text disable-output-escaping="yes"><![CDATA[
    <td align="left" id="RecordSet.RS1.TOOL.DELETE" >

      <img src="icons/icon16/icon_bin.png" title="${tr.Delete}" border="0"
       style="cursor:pointer" onclick="deleteRecord(this);"/>
    </td>
    ]]>
    </xsl:text>
  </xsl:variable>
  <xsl:variable name="tool_up">
    <xsl:text disable-output-escaping="yes"><![CDATA[
    <td align="left" id="RecordSet.RS1.TOOL.UP" >
      <img src="icons/icon16/icon_arrowTop.png" title="${tr.Up}" border="0"
       style="cursor:pointer" onclick="moveUpRecord(this);"/>
    </td>
    ]]>
    </xsl:text>
  </xsl:variable>
  <xsl:variable name="tool_down">
    <xsl:text disable-output-escaping="yes"><![CDATA[
    <td align="left" id="RecordSet.RS1.TOOL.DOWN">
      <img src="icons/icon16/icon_arrowBottom.png" title="${tr.Down}" border="0"
       style="cursor:pointer" onclick="moveDownRecord(this);"/>
    </td>
    ]]>
    </xsl:text>
  </xsl:variable>

  <xsl:template match="/records">
    <xsl:variable name="realValue" >${RealValue}</xsl:variable>
    <xsl:variable name="separator" >${Separator}</xsl:variable>

    <html>
      <head>
        <!-- Version : $Revision$ -->
        <!-- Template : ${Template}      -->
        <title>${tr.EverSuite} - ${tr.Result}</title>
        <META http-equiv="PRAGMA" content="NO-CACHE"/>
        <link rel="stylesheet" type="text/css" href="css/${se.stylesheet}"/>
        <link rel="stylesheet" type="text/css" href="${sd.AppCSS}"/>
        <script type="text/javascript" src="scripts/xmlextras.js"></script>
        <script type="text/javascript" src="scripts/assistants/link/selection.js"></script>
        <script type="text/javascript" src="scripts/Records/RecordSet.js"></script>
        <script type="text/javascript" src="ShowPage?ContentType=text/javascript&#38;UseFM=yes&#38;Template=../scripts/Records/Record.js"></script>
        <script type="text/javascript" src="scripts/Records/recordSetUtils.js"></script>
        <script type="text/javascript" src="scripts/jquery/jquery-1.9.0.js"></script>

      </head>


      <body onload="doOnload()">
        <form>


        <table id="RecordSet.RS1.TOOLS" style="display:none">
          <tr>
            <xsl:copy-of select="$tool_delete" />
            <xsl:copy-of select="$tool_up" />
            <xsl:copy-of select="$tool_down" />
          </tr>
        </table>


        <xsl:text disable-output-escaping="yes"><![CDATA[
        <table id="RecordSet.RS1" width="100%" border="0" cellspacing="0" cellpadding="0"
         csDBName="${DBName}" csTableName="${TableName}" csAttribute_FieldLabel="${FieldLabel}"]]></xsl:text>
        <xsl:text disable-output-escaping="yes"><![CDATA[ csDBTable="]]></xsl:text>
        <xsl:value-of select="DBTable" />
        <xsl:text disable-output-escaping="yes"><![CDATA[" csCount="]]></xsl:text>
        <xsl:value-of select="RecordCount" />
        <xsl:text>"</xsl:text>
        <xsl:text disable-output-escaping="yes"><![CDATA[>
          <thead>
            <tr>
              <td width="25" align="left"></td>
              <td width="20" align="left"></td>
              <td width="20" align="left"></td>
              <td align="left"><h2>${tr.Label}</h2></td>
            </tr>
          </thead>

          <tbody>]]></xsl:text>
          <xsl:call-template name="Decoupe" >
            <xsl:with-param name="code" select="$realValue" />
            <xsl:with-param name="sep" select="$separator" />
          </xsl:call-template>
          <xsl:text disable-output-escaping="yes"><![CDATA[</tbody></table>]]></xsl:text>
        </form>
        
        <script type='text/JavaScript'>
        <xsl:text>
        document.addEventListener("keydown", KeyCheck); 
        function KeyCheck(event) {
           if($("#Request",window.parent.frames["frmAssistantLink_search"].document).is(":focus") == false) {
               var KeyID = event.keyCode;
               switch(KeyID) {
                  case 8:
                  event.preventDefault();
                  break; 
                  case 46:
                  event.preventDefault();
                  break;
                  default:
                  break;
               }
           }
        }
        </xsl:text>
        </script>
        
      </body>
    </html>
	</xsl:template>


  <xsl:template name="Decoupe" >
    <xsl:param name="code"  />
    <xsl:param name="sep"  />

    <xsl:if test="string-length($code) != 0">
       <xsl:choose>
         <xsl:when test="contains($code, $sep)">
            <xsl:call-template name="Affiche" >
              <xsl:with-param name="code" select="substring-before($code, $sep)" />
            </xsl:call-template>

            <xsl:call-template name="Decoupe" >
              <xsl:with-param name="code" select="substring-after($code, $sep)" />
              <xsl:with-param name="sep" select="$sep" />
            </xsl:call-template>
         </xsl:when>
         <xsl:otherwise>
            <xsl:call-template name="Affiche" >
              <xsl:with-param name="code" select="$code" />
            </xsl:call-template>
         </xsl:otherwise>
       </xsl:choose>
    </xsl:if>
  </xsl:template>



  <xsl:template name="Affiche" >
    <xsl:param name="code"  />
       <xsl:for-each select="/records/record">
         <xsl:variable name="recPos" select="position()" />
         <xsl:if test="${ReturnField} = $code">

            <xsl:text disable-output-escaping="yes"><![CDATA[
            <tr id="RecordSet.RS1.R]]></xsl:text><xsl:value-of select="$recPos"/>

            <xsl:text disable-output-escaping="yes"><![CDATA[" csCode="]]></xsl:text><xsl:value-of select="UniqueKeyValue" />
            <xsl:text disable-output-escaping="yes"><![CDATA[" csIndex="]]></xsl:text><xsl:value-of select="position()" />
            <xsl:text disable-output-escaping="yes"><![CDATA[">]]></xsl:text>

            <xsl:copy-of select="$tool_delete" />
            <xsl:copy-of select="$tool_up" />
            <xsl:copy-of select="$tool_down" />

            <xsl:for-each select="*">
              <xsl:text disable-output-escaping="yes"><![CDATA[<td align="left"]]>
              </xsl:text>
              <xsl:if test="name(.) != '${FieldLabel}'">
              <xsl:text disable-output-escaping="yes"><![CDATA[ style="display:none"]]>
              </xsl:text>
              </xsl:if>
              <xsl:text disable-output-escaping="yes"><![CDATA[><pre style="font-family:Trebuchet MS;font-size:11px;padding:0px;margin:0px;" id="RecordSet.RS1.R]]></xsl:text><xsl:value-of select="$recPos"/>
              <xsl:text disable-output-escaping="yes"><![CDATA[.F]]></xsl:text><xsl:value-of select="position()" />

              <xsl:text disable-output-escaping="yes"><![CDATA[" csName="]]></xsl:text><xsl:value-of select="name(.)" />
              <xsl:text disable-output-escaping="yes"><![CDATA[">]]></xsl:text><xsl:value-of select="." />
              <xsl:if test="string-length(.) = 0"><xsl:text disable-output-escaping="yes"><![CDATA[&nbsp;]]></xsl:text></xsl:if>
              <xsl:text disable-output-escaping="yes"><![CDATA[</pre></td>]]></xsl:text>
            </xsl:for-each>


            <xsl:text disable-output-escaping="yes"><![CDATA[</tr>]]></xsl:text>

         </xsl:if>
       </xsl:for-each>

  </xsl:template>

</xsl:stylesheet>