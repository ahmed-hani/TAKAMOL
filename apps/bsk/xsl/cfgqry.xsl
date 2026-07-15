<xsl:stylesheet
  version="1.1"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

<xsl:output method="html" />

<xsl:template match="/">
<html>
      <script language="javascript">
          function getBasketParams() {
            var sDBName = document.forms.formBskType.DBName.value;
            var sTBName = document.forms.formBskType.TBName.value;
            var sQuery = document.forms.formBskType.Query.value;
            var sESPRF = document.forms.formBskType.ESPRF.value;
            var sBasketParams = getBegTag() + "RootParams" + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "DBName" + getEndTag() + sDBName + getBegTag() + "/DBName" + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "TBName" + getEndTag() + sTBName + getBegTag() + "/TBName" + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "Query" + getEndTag() + sQuery + getBegTag() + "/Query"  + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "ESPRF" + getEndTag() + sESPRF + getBegTag() + "/ESPRF"  + getEndTag() + "\n";
            sBasketParams += getBegTag() + "/RootParams"  + getEndTag();
            return sBasketParams;
          }
      </script>
    <xsl:apply-templates/>
</html>
</xsl:template>
<xsl:template match="RootParams">
  <b>${tr.DataBase}</b><br/><input type="text" id="DBName" value="" />
  <br/>
  <b>${tr.TableName}</b><br/><input type="text" id="TBName" value="" />
  <br/>
  <b>${tr.ProfileURI}</b><br/><input type="text" id="ESPRF" value="" />
  <br/>
  <b>${tr.SQLQuery}</b><br/><textarea id="Query" rows = "3" cols = "55">Empty</textarea>
  <br/>
    <script language="javascript">
      document.forms.formBskType.DBName.value = '<xsl:value-of select="DBName"/>';
      document.forms.formBskType.TBName.value = '<xsl:value-of select="TBName"/>';
      document.forms.formBskType.ESPRF.value = '<xsl:value-of select="ESPRF"/>';
      var sQuery = "<xsl:value-of select="Query"/>";
      document.forms.formBskType.Query.value = sQuery;
    </script>
</xsl:template>

</xsl:stylesheet>

