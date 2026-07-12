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
            var sBasketParams = getBegTag() + "RootParams" + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "DBName" + getEndTag() + sDBName + getBegTag() + "/DBName"  + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "TBName" + getEndTag() + sTBName + getBegTag() + "/TBName"  + getEndTag() + "\n";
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
  <b>${tr.TableName}</b><br/><input type="text" id="TBName" value="" readonly="readonly" disabled="disabled"/>
    <script language="javascript">
      document.forms.formBskType.DBName.value = '<xsl:value-of select="DBName"/>';
      document.forms.formBskType.TBName.value = '<xsl:value-of select="TBName"/>';
    </script>
</xsl:template>

</xsl:stylesheet>

