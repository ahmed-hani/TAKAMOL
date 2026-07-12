<xsl:stylesheet
  version="1.1"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method="html" />

<xsl:template match="/">
<html>
      <script language="javascript">
          function getBasketParams() {
            var sURL = document.forms.formBskType.URL.value;
            var sBasketParams = getBegTag() + "RootParams" + getEndTag() + "\n";
            sBasketParams += "   " + getBegTag() + "URL" + getEndTag() + sURL + getBegTag() + "/URL" + getEndTag() + "\n";
            sBasketParams += getBegTag() + "/RootParams"  + getEndTag();
            return sBasketParams;
          }
      </script>
    <xsl:apply-templates/>
</html>
</xsl:template>
<xsl:template match="RootParams">
  <b>${tr.Site URL}</b><br/><textarea id="URL" rows = "3" cols = "55">Empty</textarea>
  <br/>
    <script language="javascript">
      var sURL = "<xsl:value-of select="URL"/>";
      document.forms.formBskType.URL.value = sURL;
    </script>
</xsl:template>

</xsl:stylesheet>

