<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
	<xsl:output method="html" encoding="ISO-8859-1"/>
	<!-- version : $Revision$  -->
	<!-- Template : ${Template} -->
	<xsl:template match="${TableName}">
		<html>
			<head>
				<xsl:if test="'${SecondPass}' != 'true' ">
					<xsl:text disable-output-escaping="yes">
<![CDATA[ 
    <META HTTP-EQUIV="refresh" CONTENT="5;url=GetRecords?Template=ImpDocPlusNotice.xsl&DBName=${DBName}&DBTable=${DBTable}&TableNameVue=${TableName}&TableName=${DBTable}&DocInfo=yes&Keys=${Keys}&SecondPass=true"/>
]]>

          </xsl:text>
        </xsl:if>
		
      <title>${tr.Impression par lot} - ${TableName}</title>
					<xsl:text disable-output-escaping="yes"><![CDATA[ 
	
<script language="JavaScript" type="text/javascript">

      function doPrintNoticeOnly() {
	    window.open('GetRecords?DBName=${DBName}&DBTable=${DBTable}&TableName=${TableName}&DocInfo=no&DocInfoFull=no&Template=Publish/VerticalDocsFO.xsl&Keys=${Keys}&tt=.pdf');
      }

      function doPrintDocs() {
	    window.open('GetRecords?DBName=${DBName}&DBTable=${DBTable}&TableName=${TableName}&DocInfo=insert&DocInfoFull=yes&Template=Publish/VerticalDocsFO.xsl&Keys=${Keys}&tt=.pdf');
      }

      function doPrintDocsEnd() {
	    window.open('GetRecords?DBName=${DBName}&DBTable=${DBTable}&TableName=${TableName}&DocInfo=yes&DocInfoFull=yes&Template=Publish/VerticalDocsFO.xsl&Keys=${Keys}&tt=.pdf');
      }
      
      function doPrintDocsOnly() {
	    window.open('Doc?Action=MergeFromRecord&DBName=${DBName}&TableName=${TableName}&Keys=${Keys}');
      }
      
      
           ]]></xsl:text>
      
      <xsl:if test="'${SecondPass}' = 'true' "> 
          <xsl:text disable-output-escaping="yes"><![CDATA[ 
      img2=new Image()
      img2.src="images/loader2.gif" 
      img3=new Image()
      img3.src="icons/icon16/delete.gif" 
   ]]></xsl:text>
       </xsl:if>

       <xsl:text disable-output-escaping="yes"><![CDATA[ 
      
      function changeImage()
      {
           ]]></xsl:text>

       <xsl:if test="'${SecondPass}' = 'true' "> 

         <xsl:text disable-output-escaping="yes"><![CDATA[
      document.images.myImage.src=img3.src;
   ]]></xsl:text>
      
      </xsl:if>
  
      <xsl:text disable-output-escaping="yes"><![CDATA[ 
      }
      function doOnLoad() {

    ]]></xsl:text>

      <xsl:if test="'${SecondPass}' = 'true' "> 
					<xsl:if test="not(//DocInfos//doc)">
			  		<xsl:message>Trouvé //DocInfos//doc</xsl:message>
				  	<xsl:text disable-output-escaping="yes"><![CDATA[ 

/* rediriger 
 document.location.href = 'GetRecords?DBName=${DBName}&DBTable=${DBTable}&TableName=${TableName}&Template=Publish/VerticalDocsFO.xsl&Keys=${Keys}&tt=.pdf';
*/
 document.location.href = 'GetRecords?DBName=${DBName}&DBTable=${DBTable}&TableName=${TableName}&Template=Publish/VerticalDocsFO.xsl&Keys=${Keys}&tt=.pdf';

           ]]></xsl:text>
					</xsl:if>
      </xsl:if>
			
  		<xsl:text disable-output-escaping="yes"><![CDATA[ 
      }
    </script>
		
  ]]></xsl:text>
		
    <link rel="stylesheet" type="text/css" href="css/${se.stylesheet}"/>
		</head>
		

  	<body onload="doOnLoad();changeImage()" >
				<xsl:text disable-output-escaping="yes"><![CDATA[ 
<center>
<table width="70%" >
<tr align="center" height="100" VALIGN="MIDDLE">
<td>
<img id="myImage" src="images/loader2.gif"></img>
</td>
</tr>
</table>
<table cols=2 width="60%">
<tr><td colspan=2 align="center" height="30"><b><H2>${tr.BatchPrinting}</H2></b><br/><br/></td></tr>
<tr valign="middle">

  ]]></xsl:text>
	
			<xsl:if test="('${SecondPass}' = 'true') and  //DocInfos//doc">
					<xsl:for-each select="/${DBTable}/record">
						<xsl:if test="position() = 1">
							<xsl:text disable-output-escaping="yes"><![CDATA[ 
<td align="right" width="30%">
<img src="icons/icon16/printer.gif" onclick="javascript:doPrintNoticeOnly();" alt="Imprimer" style="cursor:hand;cursor:pointer;"/></img></td>
<td>&nbsp;&nbsp;${tr.PrintRecordOnly}<br/></td></tr>

           ]]></xsl:text>
						</xsl:if>
					</xsl:for-each>
					<xsl:for-each select="//DocInfos//natif">
						<xsl:if test="position() = 1">
							<xsl:text disable-output-escaping="yes"><![CDATA[ 
<tr><td align="right" width="30%">
<img src="icons/icon16/printer.gif" onclick="javascript:doPrintDocs();" style="cursor:hand;cursor:pointer;"/></img>
</td><td>&nbsp;&nbsp;${tr.PrintRecordAndDoc}<br/></td></tr>
<tr><td align="right" width="30%">
<img src="icons/icon16/printer.gif" onclick="javascript:doPrintDocsEnd();" style="cursor:hand;cursor:pointer;"/></img>
<br/></td><td>&nbsp;&nbsp;${tr.PrintRecordAndDocsEnd}</td></tr>
<tr><td align="right" width="30%">
<img src="icons/icon16/printer.gif" onclick="javascript:doPrintDocsOnly();" style="cursor:hand;cursor:pointer;"/></img>
<br/></td><td>&nbsp;&nbsp;${tr.PrintDocsOnly}</td></tr>
</table>
           ]]></xsl:text>
						</xsl:if>
					</xsl:for-each>

					<xsl:for-each select="//DocInfos//autre/doc">
						<xsl:if test="position() = 1">
							<xsl:text disable-output-escaping="yes"><![CDATA[ 
<table>
<tr>
<td></td>
</tr>
</table>
<table  width="100%" cols="3"><tr><td  align="center" colspan="3"><br/><br/><b>${tr.Alert}</b><br/>${tr.Alert01}<br/><br/></td>
           ]]></xsl:text>
						</xsl:if>

						<xsl:text disable-output-escaping="yes"><![CDATA[
<tr><td width="24%" ></td><td width="50%">
<a target="null" href="GetDoc?ShowPath=false&Download=false&UniqueKeyValue=]]></xsl:text>
						<xsl:value-of select="."/>
						<xsl:text disable-output-escaping="yes"><![CDATA[&ttt=]]></xsl:text>
						<xsl:value-of select="@name"/>
						<xsl:text disable-output-escaping="yes"><![CDATA[">]]></xsl:text>
						<xsl:value-of select="@name"/>
						<xsl:text disable-output-escaping="yes"><![CDATA[</a><br/>]]></xsl:text>
						<xsl:if test="position() = last()">
  						<xsl:text disable-output-escaping="yes"><![CDATA[ <br/>
</td><td width="25%"></td></tr><tr align="left" height="10" VALIGN="top"><td colspan="3"><HR/><br/>${tr.RemarkBP01}<br/></br>${tr.RemarkBP02}<br/><br/>${tr.RemarkBP03}</td></tr>
           ]]></xsl:text>
						</xsl:if>
					</xsl:for-each>
				</xsl:if>

				<xsl:if test="('${SecondPass}' = 'true') and  not(//DocInfos//doc)">
					<xsl:text disable-output-escaping="yes"><![CDATA[ 
    ${tr.CommentBP01}<br/>${tr.CommentBP02}<br/>
  ]]></xsl:text>
				</xsl:if>
	
        <xsl:if test="'${SecondPass}' != 'true' ">
					<xsl:text disable-output-escaping="yes"><![CDATA[ 
<td align="center">${tr.CommentBP03}<br/>${tr.CommentBP02}<br/>
  ]]></xsl:text>
				</xsl:if>
				
        <xsl:text disable-output-escaping="yes"><![CDATA[ 
</td>
</tr>
</table>
</center>
  ]]></xsl:text>
			</body>
		</html>
	</xsl:template>
</xsl:stylesheet>
