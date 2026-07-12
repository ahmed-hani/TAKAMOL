<?xml version="1.0" encoding="ISO-8859-1"?> 

<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"  version="1.0">
 <xsl:template name="subst">
	<xsl:param name="text"/>
	<xsl:param name="replace"/>
	<xsl:param name="with"/>
	<xsl:choose>
		<xsl:when test="string-length($replace) = 0">
			<xsl:value-of select="$text"/>
		</xsl:when>
		<xsl:when test="contains($text, $replace)">
			<xsl:variable name="before" select="substring-before($text, $replace)"/>
			<xsl:variable name="after" select="substring-after($text, $replace)"/>
			<xsl:value-of select="$before"/>
			<xsl:value-of select="$with"/>
			<xsl:call-template name="subst">
				<xsl:with-param name="text" select="$after"/>
				<xsl:with-param name="replace" select="$replace"/>
				<xsl:with-param name="with" select="$with"/>
			</xsl:call-template>
		</xsl:when>
		<xsl:otherwise>
			<xsl:value-of select="$text"/>
		</xsl:otherwise>
	</xsl:choose>
</xsl:template>
 <xsl:output method='html' 
 version='1.0'
 doctype-public="-//W3C//DTD XHTML 1.1//EN"
 doctype-system="http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd"
 indent="yes"
 />
  	
  	<xsl:template match="/">
 		
  		<html>			
			<head>

			<meta http-equiv='Content-Type' content='text/html; charset=UTF-8' />
				<meta http-equiv='Cache-Control' content='no-cache' />
				<meta http-equiv='Pragma' content='no-cache' />
				<meta http-equiv='Expires' content='-1' />
  	
                <script type="text/javascript" src="scripts/jquery-ui/js/jquery-1.6.2.min.js"/>

				<script type="text/javascript">
				<![CDATA[
				
					function styleContent(){								
						if (navigator.appName == "Microsoft Internet Explorer" && document.getElementById("content").offsetWidth > 950) {																			
							document.getElementById("content").style.marginLeft = '315px';
						}
					}
					
				]]>
					
				</script>
				
				<link rel="stylesheet" type="text/css" href="apps/xes/templates/xslTransform/commons/common_style.css" />

				
				<title>Publication : <xsl:value-of select="*/*/TITLE"/></title>
				
				<script type="text/javascript">
				<![CDATA[
				
				
    var n = 0;
	function searchWords() {
		var str = document.getElementById("SearchWords").innerHTML;
		//alert("#"+str+"#");   
	    if ((str != "") && (str.indexOf("${SearchWords") != 0)) {
		    findInPage(str);
	    }
		return false;
	}
	function findInPage(str) {
		var txt, i, found;
	    if (str != "") {
			if (document.all) {  //IE
				txt = window.document.body.createTextRange();
				for (i = 0; i <= n & (found = txt.findText(str)) != false; i++) {
					txt.moveStart("character", 1);
					txt.moveEnd("textedit");
				}
				if (found) {
					txt.moveStart("character", -1);
					txt.findText(str);
					txt.select();
					txt.scrollIntoView();
					n++;
				}
				else {
					if (n > 0) {
					    n = 0;
						findInPage(str);
					}
					else
						alert("Not found.");
				}
			}
			else { //FF
				if (!window.find(str)) while(window.find(str, false, true)) n++;
				else n++;
				if (n == 0)
					alert("Not found.");
			}
	    }
		return false;
	}
				]]>
					
				</script>
																
			</head>
			
			
			<!--
			<params>
				<param>
				  <DBName>${DBName}</DBName>
				  <TableName>${TableName}</TableName>
				  <ProfileURI>${sPrfURI}</ProfileURI>
				  <ProfileContext>${decode(ContextParams, R.ProfileContext)}</ProfileContext>
				  <Mode>query</Mode>
				  <FieldList>all</FieldList>
				  <Keys>${Keys}</Keys>
				  <rs>records</rs>
				  <LinkType>both</LinkType>
				</param>
			</params>
			-->			
			
  <body  onload="searchWords()">
  <div style="display:none" id="SearchWords">${SearchWords}</div>	
		 <div style=" width : 100%; float:left" class="header_title">			
            <span class="logo">	
            </span>
            <span class="titre">
            <xsl:value-of select="*/*/TITLE"/>
            </span>
        </div>
        
        <div style=" width : 100%; float:left" >
		<table class="content_layout"> 
			<tr class="content_row">
			
				<td id="content_col">
					<div id="content" class="content" >
						<xsl:apply-templates select="*/*/*/*/*" mode="doc"/>								
					</div>								
				</td>
				
			
			</tr>
		</table>
      </div>    	
        					
		<div id="dkey" style="display:none">
			<xsl:value-of select="*/*/DKEY"/>
		</div>
		</body>
	</html>
	</xsl:template>
	
	<xsl:template name="menu">	
		<xsl:for-each select="*/*/*/*/*/*">
			<li>
				<a href="#{generate-id(HEADING)}">
					<xsl:value-of select="HEADING"/>  
				</a>
			</li>
		</xsl:for-each>
	</xsl:template>
	
	<xsl:template name="description">	
		<a name="description_entete"></a>
		<div class="description">
			<span class="description_entete">
				Description générale
			</span>
			<span class="description_detail">
				<table width="99%">
					<tr>
						<td width="40%"><b>Typologie : </b></td>
						<td width="60%"><xsl:value-of select="*/*/TYPOLOGY"/> </td>
					</tr>
					<tr>
						<td><b>Titre : </b></td>
						<td><xsl:value-of select="*/*/TITLE"/></td>
					</tr>
					<tr>
						<td><b>Métier : </b></td>
						<td><xsl:value-of select="*/*/BUSINESS"/> </td>
					</tr>
					<tr>
						<td><b>Activité : </b></td>
						<td><xsl:value-of select="*/*/ACTIVITY"/> </td>
					</tr>	
					<tr>
						<td><b>Produit : </b></td>
						<td><xsl:value-of select="*/*/PRODUCT"/></td>
					</tr>	
					<tr>
						<td><b>Date de diffusion : </b></td>
						<td><xsl:value-of select="*/*/DIFFUSION_DATE"/></td>
					</tr>	
					<tr>
						<td><b>Date de création : </b></td>
						<td><xsl:value-of select="*/*/CREATE_DATE"/></td>
					</tr>	
					<tr>
						<td><b>Date de modification : </b></td>
						<td><xsl:value-of select="*/*/MODIFY_DATE"/></td>
					</tr>	
					<tr>
						<td><b>Résumé : </b></td>
						<td><xsl:value-of select="*/*/ABSTRACT"/></td>
					</tr>				
				</table>
			</span>
		</div>
	</xsl:template>
		

	<!-- Traitement du document mode="doc"-->
		
	<xsl:template match="text()"  mode="doc">
		<xsl:if test="normalize-space(.) != ''"> 
			<xsl:value-of select="." />
		</xsl:if>
		<xsl:if test=". = ' '"> 
            <xsl:value-of select="." />
        </xsl:if>
	</xsl:template>
	
    <xsl:template match="//*[substring(name(),1,3) = 'CHA']" mode="doc">
		<span class="chap" >			
			<xsl:apply-templates mode="doc"/>
		</span>
    </xsl:template>
       
   	<xsl:template match="HEADING" mode="doc">
		<div class="heading">		
			<span class="head_left" >			
			</span>
			<span class="head_num" >			
			</span>
			<span class="head_center" ><a name="{generate-id()}"/>
				<span class="head_text">
					<xsl:apply-templates mode="doc"/>
				</span>
			</span>
			<span class="head_right" >			
			</span>
			
		</div>		
		<xsl:variable  name="cssClass">
			<xsl:value-of select="//DIRECTION"/>
		</xsl:variable>
		<span class="{$cssClass}"></span> 
	</xsl:template>	 
		  
    <xsl:template match="BI" mode="doc">
			<xsl:apply-templates mode="doc"/>
 	</xsl:template>
	
  	<xsl:template match="BI_ROOT" mode="doc">
			<xsl:apply-templates mode="doc"/>
 	</xsl:template>
	 			
	<xsl:template match="PAR" mode="doc">
		<xsl:variable name="synth" select="count(ancestor::BLOC_SYNTH)"/>
		<!--!!!!!!<xsl:value-of select="$synth"/>!!!!!-->
		<xsl:choose>
			<xsl:when test="$synth=1">
				<div name="PAR_SYNTH" id="{generate-id()}" class="par">
					<xsl:apply-templates mode="doc"/>
				</div>
			</xsl:when>
			<xsl:otherwise>
				<div name="PAR" id="{generate-id()}" class="par">
					<xsl:apply-templates mode="doc"/>
				</div>
			</xsl:otherwise>
		</xsl:choose>
		
	</xsl:template>
	
	<xsl:template match="H1" mode="doc">
		<div name="H1" id="{generate-id()}" class="h1">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>
	
	<xsl:template match="H2" mode="doc">
		<div name="H2" id="{generate-id()}" class="h2">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>
	
	<xsl:template match="H3" mode="doc">
		<div name="H3" id="{generate-id()}" class="h3">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>
	
	<xsl:template match="H4" mode="doc">
		<div name="H4" id="{generate-id()}" class="h4">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>
	
	<xsl:template match="table" mode="doc">
		<div class="TABLE">
			<table class="tbl_table">
				<xsl:apply-templates mode="doc"/>
			</table>
		</div>
	</xsl:template>
	<xsl:template match="tr" mode="doc">
		<tr class="tbl_tr"  >
			<xsl:apply-templates mode="doc"/>
		</tr>
	</xsl:template>
	<xsl:template match="td" mode="doc">
		<td class="tbl_td" colspan="{@colspan}" rowspan="{@rowspan}">
			<div class="tbl_cell">
			<xsl:apply-templates mode="doc"/>
			</div>	
		</td>
	</xsl:template>
	
	<!--xsl:template match="SYNTHESE">
		<span>
			<span class="synthese">
				<span class="synthese_entete">
					Synthèse
				</span>		
				<span class="synthese_detail">
					<p class="par">
						<xsl:apply-templates/>
					</p>
				</span>
			</span>
		</span>
	</xsl:template-->	
			
	<xsl:template match="OBJECT" mode="doc">
		<p>
			<object data="{@data}" type="{@type}" height="1000" width="1400" />
  		</p>
	</xsl:template>
	
	<!-- les blocs sans le document -->
	<xsl:template match="BLOC_INFO|BLOC_NEWS|BLOC_NOTE|BLOC_QUEST|BLOC_WARN|BLOC_SYNTH" mode="doc">
		<div name="{name(.)}" class="{name(.)}  bloc">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>	

	
	<xsl:template match="FRAME" mode="doc">
		<div name="{name(.)}" class="{name(.)}">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>	
	
	<xsl:template match="TEMPHASE|TCITATION|BOLD|UNDERLINE|HIGHLIGHT|ESSENTIEL|BLOC|NOTE|ENCADRE" mode="doc">
		<div class="{name(.)}">
			<xsl:apply-templates mode="doc"/>
		</div>
	</xsl:template>
	
	<xsl:template match="CITATION" mode="doc">
		<div class="CITATION">
			"<xsl:apply-templates mode="doc"/>"
		</div>
	</xsl:template>	
	
	<xsl:template match="LIST" mode="doc">
		<div name="LIST" class="list">
			<xsl:apply-templates mode="doc"/>
		</div>				
	</xsl:template>
		
  	<xsl:template match="LISTITEM" mode="doc">
  		<div class="listitem">
			<xsl:apply-templates mode="doc"/>
		</div>			
	</xsl:template>
	
	<xsl:template match="a">
	</xsl:template>
	
	
	<xsl:template match="LINK" mode="doc">
		<a><xsl:value-of disable-output-escaping="yes" select="."/></a>
	</xsl:template>

	<xsl:template match="ILELT" mode="doc">
  		<xsl:choose>
	      	
			<xsl:when test="@csHLink">
	        	<!-- lien vers un signet -->
				<xsl:if test="@csAnchor">   	  
					<a HREF="#{@csAnchor}" title="{@csToolTip}"  class="chap_link" > 
						<xsl:value-of select="text()" />
						
					</a>
				</xsl:if>
			
				<!-- lien vers une adresse -->
				<xsl:if test="not(@csAnchor)">   	  
					<a HREF="{@csHLink}" title="{@csToolTip}" target="Open_DOC_LINKS"  class="chap_link"> 
						<xsl:value-of select="@csText" />
					</a>
				</xsl:if>
		  	</xsl:when>
	
		    <!-- mise en place d'un signet -->
		    <xsl:when test="@csAName">   	  
				<xsl:attribute name="title"><xsl:value-of select="@csToolTip" /></xsl:attribute>
				<!-- obligé de mettre deux ancres :
					une pour la table des indexs qui gère de id générés à la vollée et qui évite les doublons 
					la deuxième pour les liens internes de type csHlink / csAnchor -->
				<a name="{@csAName}"  class="chap_link"/>	   
				<a name="{generate-id(@csAName)}"  class="chap_link"/>
				
		    </xsl:when>
		    
		    <!-- lien vers des images -->
		    <xsl:when test="@csImgRef">      
			    <xsl:attribute name="title"><xsl:value-of select="@csToolTip" /></xsl:attribute>
				<b class="{name(.)}">
				<xsl:if test="@csImgLink">
					<a HREF="{@csImgLink}" title="{@csToolTip}" target="Open_DOC_LINKS"> <img src= "{@csImgRef}"/></a>
				</xsl:if >
				<xsl:if test="not(@csImgLink)">
					 <img src= "{@csImgRef}"/>
				</xsl:if >
				
				</b>
			</xsl:when>
			
			
		</xsl:choose>	
	</xsl:template>
	   
</xsl:stylesheet>	
	 