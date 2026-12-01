<?xml version="1.0"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method = "html" encoding="iso-8859-1" />

  <xsl:variable name = "x" select = "'1'" />
  <xsl:variable name = "y" select = "'4'" />
  <xsl:key name = "key_test" match ="test" use = "substring(date, $x, $y)" />

  <xsl:template match="/" >
    <wibble>
      <xsl:for-each select="key('key_test','2004')">
        <xsl:value-of select="date"/>
      </xsl:for-each>
    </wibble>
  </xsl:template>
</xsl:stylesheet>
