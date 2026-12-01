<?xml version="1.0" encoding="utf-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:variable name="foo">
    <xsl:variable name="bar" select="/foo/bar/text()" />
    <xsl:if test="$bar">baz</xsl:if>
  </xsl:variable>

  <xsl:template match="/" >
    <qux><xsl:value-of select="$foo"/></qux>
  </xsl:template>
</xsl:stylesheet>
