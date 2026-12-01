<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:NS1="http://www.example.com/schema/wibble/1">
     <xsl:output omit-xml-declaration="yes" indent="yes"/>
     <xsl:strip-space elements="*"/>
     <xsl:template match="node() | @*">
           <xsl:copy>
                <xsl:apply-templates select="node() | @*"/>
           </xsl:copy>
     </xsl:template>
     <xsl:template match="*[ancestor-or-self::wobble]">
           <xsl:element name="{name()}" namespace="http://www.example.com/schema/wibble/1">
                <xsl:apply-templates select="node() | @*"/>
           </xsl:element>
     </xsl:template>
</xsl:stylesheet>
