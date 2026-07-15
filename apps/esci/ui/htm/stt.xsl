<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
	<xsl:output method="html" indent="yes" encoding="utf-8"/>
<!--
<params>
  <param>
    <DBName>${sd.dPortalDBName}</DBName>
    <TableName>STT_DEMO</TableName>
    <FieldList>all</FieldList>
    <Keys>${Keys}</Keys>
    <Mode>show</Mode>
  </param>
</params>
-->
	
	<xsl:template match="STT_DEMO">
<html>
	<head>
		<link rel="stylesheet" type="text/css" media="all" href="apps/esci/ui/css/stt.css" />
		<title>Speech To Text Viewer</title>
        <script type="text/javascript" src="apps/esci/ui/js/jquery-1.4.1.js"></script>
        <script type="text/javascript" src="apps/esci/ui/js/stt.js"></script>
	</head>
	<body>
		<xsl:apply-templates/>
		<input class="autoScroll" type="button" value="stop auto-scroll" onclick="changeAutoScroll()" />
		<p>Legende :</p>
		<p><span class="normal-noHover">Confiance forte</span><br/>
		<span class="middle-noHover">Confiance intermediaire</span><br/>
		<span class="error-noHover">Confiance faible</span></p>
	</body>
</html>
	</xsl:template>
	
	<xsl:template match="STT_TITLE">
	<h1><xsl:value-of select="."/></h1>
	<div id="media-contener">
	<xsl:if test="/STT_DEMO/record/TYPE = 'video'">
		<video id="media" controls="true" preload="true">
			<source src="AisManager?Action=ViewDoc&amp;Location=file://{/STT_DEMO/record/FILE_PATH/text()}.webm" type = 'video/webm; codecs="vp8, vorbis"'/>
			<source src="AisManager?Action=ViewDoc&amp;Location=file://{/STT_DEMO/record/FILE_PATH/text()}.ogv" type = 'video/ogg; codecs="theora, vorbis"'/>
			<source src="AisManager?Action=ViewDoc&amp;Location=file://{/STT_DEMO/record/FILE_PATH/text()}.mp4" type = 'video/mp4; codecs="avc1.42E01E, mp4a.40.2"'/>
		</video>
	</xsl:if>
	<xsl:if test="/STT_DEMO/record/TYPE = 'audio'">
		<audio id="media" controls = "true" preload = "true">
			<source src="AisManager?Action=ViewDoc&amp;Location=file://{/STT_DEMO/record/FILE_PATH}.ogg" type = 'audio/ogg'/>
			<source src="AisManager?Action=ViewDoc&amp;Location=file://{/STT_DEMO/record/FILE_PATH}.mp3" type = 'audio/mp3'/>
		</audio>
	</xsl:if>
	</div>
	</xsl:template>
	
	<xsl:template match="SegmentList">
	<div id="stt-text" class="stt-Text">
	<xsl:apply-templates/>
	</div>
	</xsl:template>
		
	<xsl:template match="SpeechSegment">
	<p>
		<xsl:apply-templates/>
	</p>
	</xsl:template>
	
	<xsl:template match="Word">
		<xsl:if test="@conf &gt;= 0.800">
			<span class="normal" id="{@stime}"><xsl:value-of select="text()" /></span>
		</xsl:if>
		<xsl:if test="@conf &gt; 0.500 and @conf &lt; 0.800">
			<span class="middle" id="{@stime}"><xsl:value-of select="text()" /></span>
		</xsl:if>
		<xsl:if test="@conf &lt;= 0.500">
			<span class="error" id="{@stime}"><xsl:value-of select="text()" /></span>
		</xsl:if>
	</xsl:template>
	
	<xsl:template match="TableDesc|DBTable|UKField|UKType|ReadOrder|DocsDBName|STT_KEY|UniqueKeyValue|CSUKFIELD |FirstRecNbr|LastRecNbr|NumberOfRecords|RecordCount|Page|CurrentPage|MaxRows|STT_TEXT|FILE_PATH|TYPE"/>
	
</xsl:stylesheet>