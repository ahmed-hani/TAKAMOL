<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"  >
	<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>
	<xsl:template match="/">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4" page-height="29.7cm" page-width="21cm" margin-top="1cm" margin-bottom="1cm" margin-left="1cm" margin-right="1cm">
					<fo:region-body margin-bottom="1.1cm"/>
					<fo:region-after extent="1cm"/>
				</fo:simple-page-master>
			</fo:layout-master-set>
			<fo:page-sequence master-reference="simpleA4">
				<fo:static-content flow-name="xsl-region-after">
					<fo:block text-align="center" font-style="italic"/>
				</fo:static-content>
				<fo:flow flow-name="xsl-region-body">
					<fo:block text-align="center" 
					          font-weight="bold" font-size="14pt" 
					          text-decoration="underline" space-after="2mm" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_role.jpg')" />${tr.RoleOverview} <xsl:value-of select="Role/NAME"/></fo:block>
				
				
					<xsl:apply-templates select="Role" mode="resume"/>
					<xsl:apply-templates select="Role/Applications" mode="appli"/>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	
	<xsl:template match="Role" mode="resume">
			<fo:table table-layout="fixed" space-before="3mm" 
                border-style="solid" border-width="0.1mm" border-color="black">
  				<fo:table-column column-width="4.75cm"/>
  				<fo:table-column column-width="4.75cm"/>
  				<fo:table-column column-width="4.75cm"/>
  				<fo:table-column column-width="4.75cm"/>
          <fo:table-header>
        			<fo:table-row height="1cm">
                <fo:table-cell number-columns-spanned="4">
                  <fo:block font-weight="bold" line-height="6mm" 
                            background-repeat="repeat-x"
                            background-image="url('file:apps/core/images/pdfreport/header_application.jpg')" >
                            &#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;
                            <fo:inline color="white" text-decoration="underline" 
                                       >${tr.Summary}</fo:inline>
                            </fo:block>
                </fo:table-cell>
        			</fo:table-row>
          </fo:table-header>
  				<fo:table-body>
        			<fo:table-row height="1.5cm">
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_application.jpg')" /> Applications</fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_menu.jpg')" /> ${tr.Menus}</fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_table.jpg')" /> ${tr.Tables}</fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_user.jpg')" /> ${tr.Users}</fo:block>
        				</fo:table-cell>
        			</fo:table-row>
        			<fo:table-row>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Applications" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Menus" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Tables" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Users" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        			</fo:table-row>
  				</fo:table-body>
			</fo:table>
	</xsl:template>
	
	<xsl:template match="Applications" mode="appli">
      <xsl:apply-templates select="Application" mode="appli"/>
	</xsl:template>
	
	<xsl:template match="Application" mode="appli">
			<fo:table table-layout="fixed" space-before="3mm"
                 border-style="solid" border-width="0.1mm" border-color="black">
  				<fo:table-column column-width="6.33cm"/>
  				<fo:table-column column-width="6.33cm"/>
  				<fo:table-column column-width="6.33cm"/>
          <fo:table-header>
        			<fo:table-row  height="1cm">
                <fo:table-cell number-columns-spanned="3">
                  <fo:block font-weight="bold" line-height="6mm"
                            background-repeat="repeat-x"
                            background-image="url('file:apps/core/images/pdfreport/header_role.jpg')" >
                            &#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;
                            <fo:inline color="white" text-decoration="underline" 
                                       >${tr.ByAppSummary} "<xsl:value-of select="APPNAME"/>"</fo:inline>
                            </fo:block>
                </fo:table-cell>
        			</fo:table-row>
          </fo:table-header>
  				<fo:table-body>
        			<fo:table-row height="1.5cm">
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_menu.jpg')" /> ${tr.Menus}</fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_table.jpg')" /> ${tr.Tables}</fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
        					<fo:block font-weight="bold" ><fo:external-graphic padding-start="0.5mm" vertical-align="middle" src="url('file:apps/core/images/pdfreport/icn_user.jpg')" /> ${tr.Users}</fo:block>
        				</fo:table-cell>
        			</fo:table-row>
        			<fo:table-row>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Menus" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Tables" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        				<fo:table-cell >
            					<fo:block space-before="5mm">
                      <xsl:apply-templates select="Users" mode="liste"/>
                      </fo:block>
        				</fo:table-cell>
        			</fo:table-row>
  				</fo:table-body>
			</fo:table>
	</xsl:template>
	
	<xsl:template match="Roles" mode="liste">
	    <xsl:if test="Role">
      <fo:list-block padding-after="3mm" font-size="8pt" >
   	    <xsl:for-each select="Role">
            <fo:list-item>
                <fo:list-item-label start-indent="0.8cm" >
                    <fo:block>*</fo:block>
                </fo:list-item-label>
                <fo:list-item-body start-indent="1.1cm" >
                    <fo:block><xsl:value-of select="NAME"/></fo:block>
                </fo:list-item-body>
            </fo:list-item>
        </xsl:for-each>
      </fo:list-block> 
      </xsl:if>
      <xsl:if test="not(Role)">
       <block/>
      </xsl:if>
	</xsl:template>

	<xsl:template match="Applications" mode="liste">
	    <xsl:if test="Application">
      <fo:list-block padding-after="3mm" font-size="8pt" >
   	    <xsl:for-each select="Application">
            <fo:list-item>
                <fo:list-item-label start-indent="0.8cm" >
                    <fo:block>*</fo:block>
                </fo:list-item-label>
                <fo:list-item-body start-indent="1.1cm" >
                    <fo:block><xsl:value-of select="APPNAME"/></fo:block>
                </fo:list-item-body>
            </fo:list-item>
        </xsl:for-each>
      </fo:list-block> 
      </xsl:if>
	</xsl:template>
	
	<xsl:template match="Tables" mode="liste">
	    <xsl:if test="Table">
      <fo:list-block padding-after="3mm" font-size="8pt" >
   	    <xsl:for-each select="Table">
            <fo:list-item>
                <fo:list-item-label start-indent="0.8cm" >
                    <fo:block>*</fo:block>
                </fo:list-item-label>
                <fo:list-item-body start-indent="1.1cm" >
                    <fo:block><xsl:value-of select="TABLENAME"/></fo:block>
                </fo:list-item-body>
            </fo:list-item>
        </xsl:for-each>
      </fo:list-block> 
      </xsl:if>
      <xsl:if test="not(Table)">
       <block/>
      </xsl:if>
	</xsl:template>
	
	<xsl:template match="Menus" mode="liste">
	    <xsl:if test="Menu">
      <fo:list-block padding-after="3mm" font-size="8pt" >
   	    <xsl:for-each select="Menu">
            <fo:list-item>
                <fo:list-item-label start-indent="0.8cm" >
                    <fo:block>*</fo:block>
                </fo:list-item-label>
                <fo:list-item-body start-indent="1.1cm" >
                    <fo:block><xsl:value-of select="NAME"/></fo:block>
                </fo:list-item-body>
            </fo:list-item>
        </xsl:for-each>
      </fo:list-block> 
      </xsl:if>
      <xsl:if test="not(Menu)">
       <block/>
      </xsl:if>
	</xsl:template>
	
	<xsl:template match="Users" mode="liste">
      <xsl:if test="User">
      <fo:list-block padding-after="3mm" font-size="8pt">
   	    <xsl:for-each select="User">
            <fo:list-item>
                <fo:list-item-label start-indent="0.8cm" >
                    <fo:block>*</fo:block>
                </fo:list-item-label>
                <fo:list-item-body start-indent="1.1cm" >
                    <fo:block><xsl:value-of select="FIRSTNAME"/>&#160;<xsl:value-of select="LASTNAME"/></fo:block>
                </fo:list-item-body>
            </fo:list-item>
        </xsl:for-each>
      </fo:list-block> 
      </xsl:if>
      <xsl:if test="not(User)">
       <block/>
      </xsl:if>
	</xsl:template>
	
</xsl:stylesheet>
