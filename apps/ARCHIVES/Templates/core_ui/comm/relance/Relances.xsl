<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" 
     xmlns:fo="http://www.w3.org/1999/XSL/Format" >
<!-- exemple de xml généré
<?xml version="1.0" encoding="UTF-8"?>
<relances>
  <jour>23/10/2008</jour>
  <admin>
    <MailAdmin_LANGUAGE>FR</MailAdmin_LANGUAGE>
    <MailAdmin_LASTNAME>es-archives</MailAdmin_LASTNAME>
    <MailAdmin_USERCODE>es-archives</MailAdmin_USERCODE>
    <MailAdmin_APPNAME>ES-ARCHIVES</MailAdmin_APPNAME>
    <MailAdmin_DKEY>6</MailAdmin_DKEY>
    <MailAdmin_STYLESHEET>../apps/ARCHIVES/css/archives_core_ui.css</MailAdmin_STYLESHEET>
    <MailAdmin_SERVICE>8</MailAdmin_SERVICE>
    <MailAdmin_FIRSTNAME>es-archives</MailAdmin_FIRSTNAME>
    <MailAdmin_FIRSTMENU>mnu_archives</MailAdmin_FIRSTMENU>
  </admin>
  <user>
    <STYLESHEET>../apps/ARCHIVES/css/archives_core_ui.css</STYLESHEET>
    <SERVICE>8</SERVICE>
    <LANGUAGE>FR</LANGUAGE>
    <APPNAME>ES-ARCHIVES</APPNAME>
    <DKEY>6</DKEY>
    <LASTNAME>es-archives</LASTNAME>
    <FIRSTNAME>es-archives</FIRSTNAME>
    <USERCODE>es-archives</USERCODE>
    <FIRSTMENU>mnu_archives</FIRSTMENU>
  </user>
  <service>
    <SER_HAS_SUB>0</SER_HAS_SUB>
    <SER_CREUSER>es-archives</SER_CREUSER>
    <SER_KEY>8</SER_KEY>
    <SER_SITE>1</SER_SITE>
    <SER_CREDATE>20081022104143</SER_CREDATE>
    <SER_CODE>PRO</SER_CODE>
    <SER_LIBELLE>Production</SER_LIBELLE>
    <SER_SER_KEY>7</SER_SER_KEY>
  </service>
  <boites>
    <boite>
      <key>5</key>
      <code>B0000000005</code>
      <label>Sed tempus tincidunt lorem.</label>
      <valdate>20081023</valdate>
      <retourprevu>20081212</retourprevu>
      <usercode>es-archives</usercode>
    </boite>
    <boite>
      <key>6</key>
      <code>B0000000006</code>
      <label>Cras sed risus.</label>
      <valdate>20081023</valdate>
      <retourprevu>20081212</retourprevu>
      <usercode>es-archives</usercode>
    </boite>
  </boites>
  <documents>
    <document>
      <key>5</key>
      <code>B0000000005</code>
      <label>Sed tempus tincidunt lorem.</label>
      <valdate>20081023</valdate>
      <retourprevu>20081212</retourprevu>
      <usercode>es-archives</usercode>
    </document>
    <document>
      <key>6</key>
      <code>B0000000006</code>
      <label>Cras sed risus.</label>
      <valdate>20081023</valdate>
      <retourprevu>20081212</retourprevu>
      <usercode>es-archives</usercode>
    </document>
  </documents>
</relances>

-->
<xsl:output method="xml" version="1.0" encoding="ISO-8859-1" omit-xml-declaration="no" indent="yes"/>
<xsl:preserve-space elements="fo:inline"/>	
	<xsl:template match="relances">
		<fo:root font-family="sans-serif" font-size="10pt">
			<fo:layout-master-set>
				<fo:simple-page-master master-name="simpleA4" 
				                       page-height="29.7cm" 
				                       page-width="21cm" 
				                       margin-top="1cm" 
				                       margin-bottom="2cm" 
				                       margin-left="1.5cm" 
				                       margin-right="1.5cm">
	         <fo:region-body></fo:region-body>
				</fo:simple-page-master>
			</fo:layout-master-set>

			<fo:page-sequence master-reference="simpleA4">
				<fo:flow flow-name="xsl-region-body">
				
        		   <fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="12cm"/>
        		   <fo:table-column column-width="6cm"/>
        		   <fo:table-body>
        				<fo:table-row>
        					<fo:table-cell>
                    <fo:block/>
        					</fo:table-cell>
        					<fo:table-cell>
                                                  <fo:block  width="5cm">
                               <fo:external-graphic src="images/logo/app_ESArchivesRM.gif" content-width="5cm"/> 
                                                  </fo:block>
        					</fo:table-cell>
        					<!--fo:table-cell>
        				       <fo:block space-before="1cm" space-after="2cm" font-size="16pt" text-align="center" font-weight="700" >
        				         Enlèvement des Boîtes
        				       </fo:block>
        					</fo:table-cell-->
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table>
        		

               <fo:block font-size="10pt" text-align="start" 
                         space-after="5mm"  >
                    <fo:inline font-weight="700" space-start="0.2cm" >&#160;&#160;&#160;&#160;${tr.Subject_} : </fo:inline>${tr.OverdueReminder}
               </fo:block>

        		   <!--fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="2cm"/>
        		   <fo:table-column column-width="15cm"/>
        		   <fo:table-body>
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell><fo:block/></fo:table-cell>
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table-->
        	
        
        		
        		    <fo:block font-size="10pt" space-after="5mm" text-align="center" />
        
        		   <fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="8cm"/>
        		   <fo:table-column column-width="9cm"/>
        		   <fo:table-body font-size="10pt" text-align="start" >
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell >
        		               <fo:block >
                           ${tr._Date_} <fo:inline font-weight="700" space-start="0.2cm" ><xsl:value-of select="jour"/></fo:inline>
                           </fo:block>
        					</fo:table-cell>
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table>
        				
        		    <fo:block font-size="10pt" space-after="10mm" text-align="center" />
        				
        		   <fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="8cm"/>
        		   <fo:table-column column-width="9cm"/>
        		   <fo:table-body font-size="10pt" text-align="start" >
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell >
        		               <fo:block font-weight="700" ><xsl:value-of select="user/FIRSTNAME"/>&#160;&#160;<xsl:value-of select="user/LASTNAME"/></fo:block>
        					</fo:table-cell>
        				</fo:table-row>
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell >
        		            <fo:block font-weight="700" space-after="15mm"  >
                           <xsl:value-of select="service/SER_LIBELLE"/>&#160;(<xsl:value-of select="service/SER_CODE"/>)
                        </fo:block>
        					</fo:table-cell>
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table>

       		    <fo:block space-after="15mm" />
        				
        
               <fo:block space-after="5mm">
                  ${tr.BelowListYourOverdueLoans}
               </fo:block>
               <fo:block space-after="5mm">
                  ${tr.CheckItemsToKeepLongerAndReturnDocument}               
               </fo:block>

       		    <fo:block space-after="5mm" />

        		   <fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="8cm"/>
        		   <fo:table-column column-width="9cm"/>
        		   <fo:table-body font-size="10pt" text-align="start" >
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell >
        		               <fo:block ><xsl:value-of select="admin/MailAdmin_FIRSTNAME"/>&#160;&#160;<xsl:value-of select="admin/MailAdmin_LASTNAME"/></fo:block>
        					</fo:table-cell>
        				</fo:table-row>
        				<fo:table-row>
        					<fo:table-cell><fo:block/></fo:table-cell>
        					<fo:table-cell >
        		               <fo:block ><xsl:value-of select="admin/MailAdmin_EMAIL"/></fo:block>
        					</fo:table-cell>
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table>
        
       		    <fo:block space-after="15mm" />


              
        		   <fo:table table-layout="fixed" width="100%">
        		   <fo:table-column column-width="1cm"/>
        		   <fo:table-column column-width="3cm"/>
        		   <fo:table-column column-width="8cm"/>
        		   <fo:table-column column-width="3cm"/>
        		   <fo:table-column column-width="3cm"/>
        		   <fo:table-body font-size="9pt" font-weight="bold" font-style="italic" text-align="start" padding="1mm" >
        				<fo:table-row>
        					<fo:table-cell ><fo:block /></fo:table-cell>
        					<fo:table-cell 
    		            border-width="0.1mm"
    		            border-style="solid"
    		            border-color="black"
                  ><fo:block >${tr.Reference}</fo:block></fo:table-cell>
        					<fo:table-cell 
    		            border-width="0.1mm"
    		            border-style="solid"
    		            border-color="black"
                  ><fo:block >${tr.Title2}</fo:block></fo:table-cell>
        					<fo:table-cell 
    		            border-width="0.1mm"
    		            border-style="solid"
    		            border-color="black"
                  ><fo:block >${tr.LoanDate}</fo:block></fo:table-cell>
        					<fo:table-cell 
    		            border-width="0.1mm"
    		            border-style="solid"
    		            border-color="black"
                  ><fo:block >${tr.LoanDueDate}</fo:block></fo:table-cell>
        				</fo:table-row>
        		   </fo:table-body>
        		   </fo:table>


					     <xsl:apply-templates select="boites/boite"  mode="liste"  />
					     <xsl:apply-templates select="documents/document"  mode="liste"  />


				</fo:flow>
			</fo:page-sequence>

		</fo:root>
	</xsl:template>



	<xsl:template match="document|boite" mode="liste" >

		   <fo:table table-layout="fixed" width="100%"
       >
		   <fo:table-column column-width="1cm"/>
		   <fo:table-column column-width="3cm"/>
		   <fo:table-column column-width="8cm"/>
		   <fo:table-column column-width="3cm"/>
		   <fo:table-column column-width="3cm"/>
		   <fo:table-body font-size="9pt" text-align="start" >
				<fo:table-row>
					<fo:table-cell 
		            border-width="0.1mm"
		            border-style="solid"
		            border-color="black"
          ><fo:block /></fo:table-cell>
					<fo:table-cell 
		            border-width="0.1mm"
		            border-style="solid"
		            border-color="black"
          ><fo:block ><xsl:value-of select="code"/></fo:block></fo:table-cell>
					<fo:table-cell 
		            border-width="0.1mm"
		            border-style="solid"
		            border-color="black"
          ><fo:block ><xsl:value-of select="label"/></fo:block></fo:table-cell>
					<fo:table-cell 
		            border-width="0.1mm"
		            border-style="solid"
		            border-color="black"
          ><fo:block text-align="center" ><xsl:value-of select="valdate"/></fo:block></fo:table-cell>
					<fo:table-cell 
		            border-width="0.1mm"
		            border-style="solid"
		            border-color="black"
          ><fo:block text-align="center" ><xsl:value-of select="retourprevu"/></fo:block></fo:table-cell>
				</fo:table-row>
		   </fo:table-body>
		   </fo:table>


	</xsl:template>




</xsl:stylesheet>

