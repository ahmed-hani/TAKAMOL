<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<!-- Header -->
<xsl:template match="Root">

<html>
<head>
    <title>Affichage Normal</title>
    <script type="text/javascript" language="JavaScript">
    function fSelect(obj){
        var vSignet = obj.value;
        document.location = "#" + vSignet;
    }
    </script>
</head>

<body>
<FONT face="Verdana">
  <p align="center">
    <b><font size="2"  color="teal">Versions : </font> <font size="4"> <bold>EverSuite</bold></font>(<font  color="navy" size="2" face=""><xsl:value-of select="Date"/></font>)</b>
    <br />
    <font size="2"  >for RootPath : <b><xsl:value-of select="RootPath"/></b></font>
  </p>

  <p align="left"><font size="1" >RootPath : </font><font size="2"><xsl:value-of select="RootPath"/></font><br />
    RecordCount : <font size="2"><xsl:value-of select="RecordCount"/></font><br />
    MissingRecordCount : <font size="2"> <xsl:value-of select="MissingRecordCount"/></font><br />
    PresentRecordCount : <font size="2"><xsl:value-of select="PresentRecordCount"/></font><br /></p>
  <hr />

<table border="0" width="100%">
  <tr>
    <td width="100%" align="left" valign="top">
    <p> Acces direct : <select ID="liste" selected = "selected"  onchange="fSelect(this);" OLDonchange="changeButton(this)"> 
<xsl:for-each select="//record" > 
<xsl:sort select="FILE" order="ascending" />
            <option> 
<xsl:attribute name="value"><xsl:value-of select="FILE"/></xsl:attribute> 
<xsl:value-of select="FILE"/></option> 
</xsl:for-each> 
        </select><font size="2"><b>Selectionner un module pour acceder directement a ses informations.</b></font>
    </p></td>
    <td width="50%"></td>
  </tr>
</table>
             
<hr />
<!-- record -->
<DIV CLASS="wrapping" > 
<xsl:for-each select="record">
  <table border="0" width="100%" >
    <tr style="color:black; font-size:9pt">
     <a><xsl:attribute name="name"><xsl:value-of select="FILE"/></xsl:attribute>
      <td width="20%">No</td></a>
      <td width="80%"><xsl:value-of select="position()"/></td>
    </tr>

  <xsl:for-each select="*">
  <xsl:choose>
		<xsl:when test="name(.) = 'TOTO'">
			<font size="8pt"  color="blue">
			<tr style="color:black; font-size:9pt">
      			<td  colspan="2" width="100%" bgcolor="#FFFFB9">.</td>
			</tr>
			</font>
		</xsl:when>
		<xsl:otherwise>
    		  <tr style="color:black; font-size:9pt">
      			<td width="20%"><xsl:value-of select="@label"/></td>
      			<td width="80%"><b><xsl:value-of select="."/></b></td>
              </tr>
		</xsl:otherwise> 				
	</xsl:choose>
  </xsl:for-each>

  </table>
  <hr />
</xsl:for-each>
</DIV> 

<!-- /record -->
</FONT>
</body>
</html>

</xsl:template>
</xsl:stylesheet>
