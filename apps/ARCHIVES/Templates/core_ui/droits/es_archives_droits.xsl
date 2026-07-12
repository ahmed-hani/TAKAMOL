<?xml version="1.0" encoding="ISO-8859-1" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
<xsl:output method="text" encoding="ISO-8859-1"/>

	<xsl:template match="/">

   var chk;
   var cnode;
	        <xsl:apply-templates/>
	        <xsl:apply-templates mode="JS"/>

	</xsl:template>


	<xsl:template match="*">
		<xsl:if test="name() = 'es_archives'">



          var d0 = new WebFXTree('<xsl:value-of select="name()"/>');
          d0.setBehavior('classic');
        	var d<xsl:value-of select="generate-id(.)"/> = d0;
            d<xsl:value-of select="generate-id(.)"/>.dkey = "<xsl:value-of select="generate-id(.)"/>";
            d<xsl:value-of select="generate-id(.)"/>.label = "<xsl:value-of select="./@label"/>";
            d<xsl:value-of select="generate-id(.)"/>.descr = "<xsl:value-of select="./@description"/>";
            
            d<xsl:value-of select="generate-id(.)"/>.csmenus = "<xsl:value-of select="./@csmenus"/>";
            d<xsl:value-of select="generate-id(.)"/>.csmenuslabels = "<xsl:value-of select="./@csmenuslabels"/>";

			<xsl:apply-templates/>
		</xsl:if>

		<xsl:if test="name() != 'es_archives'">

         	var d<xsl:value-of select="generate-id(.)"/> = new WebFXTreeItem('<xsl:value-of select="name()"/>');
    	   	d<xsl:value-of select="generate-id(..)"/>.add(d<xsl:value-of select="generate-id(.)"/>);
            d<xsl:value-of select="generate-id(.)"/>.dkey =  "<xsl:value-of select="generate-id(.)"/>";
        	d<xsl:value-of select="generate-id(.)"/>.action="javascript:fnodeSelect(d<xsl:value-of select="generate-id(.)"/>);";
            d<xsl:value-of select="generate-id(.)"/>.label = "<xsl:value-of select="./@label"/>";
            d<xsl:value-of select="generate-id(.)"/>.descr = "<xsl:value-of select="./@description"/>";

            d<xsl:value-of select="generate-id(.)"/>.csmenus = "<xsl:value-of select="./@csmenus"/>";
            d<xsl:value-of select="generate-id(.)"/>.csmenuslabels = "<xsl:value-of select="./@csmenuslabels"/>";

			<xsl:if test="@Valide = 'yes'">
          d<xsl:value-of select="generate-id(.)"/>.checked = true;
			</xsl:if>


			<xsl:apply-templates/>
		</xsl:if>

	</xsl:template>



	<xsl:template match="*" mode="JS">
		<xsl:if test="name() = 'es_archives'">



    	document.write( d0 );

    	d0.focus();

        d0.expandAll();

        var tmp = 'input<xsl:value-of select="generate-id(.)"/>';
        chk = document.getElementById(tmp);
        if (chk) {
           chk.style.display = 'none';
        }

			<xsl:apply-templates  mode="JS"/>
		</xsl:if>

		<xsl:if test="name() != 'es_archives'">

    cnode = d<xsl:value-of select="generate-id(.)"/>;
    if (cnode.getFirst()) {
        var tmp = 'input<xsl:value-of select="generate-id(.)"/>';
        chk = document.getElementById(tmp);
        if (chk) {
           chk.style.display = 'none';
        }
    }
    else {
        var tmp = 'input<xsl:value-of select="generate-id(.)"/>';
        chk = document.getElementById(tmp);
        chk.value = "<xsl:value-of select="@Path"/>";
    }

			<xsl:apply-templates  mode="JS"/>
		</xsl:if>

	</xsl:template>


</xsl:stylesheet>
